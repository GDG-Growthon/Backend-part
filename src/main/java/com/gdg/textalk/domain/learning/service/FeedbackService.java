package com.gdg.textalk.domain.learning.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gdg.textalk.domain.ai.client.GeminiClient;
import com.gdg.textalk.domain.ai.prompt.PromptLoader;
import com.gdg.textalk.domain.learning.domain.*;
import com.gdg.textalk.domain.learning.dto.FeedbackResponse;
import com.gdg.textalk.domain.learning.repository.StepFeedbackRepository;
import com.gdg.textalk.global.exception.BusinessException;
import com.gdg.textalk.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class FeedbackService {

    private final GeminiClient geminiClient;
    private final PromptLoader promptLoader;
    private final LearningSessionAccessService sessionAccessService;
    private final StepFeedbackRepository stepFeedbackRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Transactional
    public FeedbackResponse createFeedback(Long sessionId) {

        LearningSession session =
                sessionAccessService.getOwnedSession(sessionId);

        String systemPrompt =
                promptLoader.load("step6-feedback.txt");

        String userInput = buildUserInput(session);

        Parsed parsed;

        try {
            String raw = geminiClient.generateJson(
                    systemPrompt,
                    userInput,
                    feedbackSchema()
            );

            parsed = objectMapper.readValue(
                    raw,
                    Parsed.class
            );

            validateFeedback(parsed);

        } catch (BusinessException e) {

            if (e.getErrorCode() != ErrorCode.AI_RESPONSE_ERROR
                    && e.getErrorCode() != ErrorCode.AI_SERVICE_UNAVAILABLE
                    && e.getErrorCode() != ErrorCode.AI_TIMEOUT) {

                throw e;
            }

            log.warn(
                    "STEP6 AI 피드백 생성 실패 - session={}, code={}",
                    sessionId,
                    e.getErrorCode()
            );

            session.applyFeedbackResult(
                    null,
                    FeedbackStatus.SKIPPED
            );

            return addPreviousResults(
                    session,
                    FeedbackResponse.skipped()
            );

        } catch (JsonProcessingException e) {

            log.warn(
                    "STEP6 AI 응답 파싱 실패 - session={}",
                    sessionId
            );

            session.applyFeedbackResult(
                    null,
                    FeedbackStatus.SKIPPED
            );

            return addPreviousResults(
                    session,
                    FeedbackResponse.skipped()
            );
        }

        List<StepFeedback> saved = new ArrayList<>();

        for (ParsedItem item : parsed.feedbacks()) {

            StepFeedback feedback = new StepFeedback(
                    session,
                    item.stepNo(),
                    badge(item.status()),
                    item.comment(),
                    item.score()
            );

            saved.add(
                    stepFeedbackRepository.save(feedback)
            );
        }

        session.applyFeedbackResult(
                parsed.totalScore(),
                FeedbackStatus.DONE
        );

        return addPreviousResults(
                session,
                FeedbackResponse.done(
                        parsed.totalScore(),
                        saved
                )
        );
    }

    private FeedbackResponse addPreviousResults(
            LearningSession session,
            FeedbackResponse response
    ) {

        if (session.getLearningType() != LearningType.WEEKLY) {
            return response;
        }

        Long originalSessionId =
                session.getOriginalSessionId();

        if (originalSessionId == null) {
            return response;
        }

        LearningSession originalSession =
                sessionAccessService.getOwnedSession(
                        originalSessionId
                );

        if (originalSession.getFeedbackStatus()
                != FeedbackStatus.DONE) {
            return response;
        }

        List<StepFeedback> previousFeedbacks =
                stepFeedbackRepository
                        .findBySessionIdOrderByStepNo(
                                originalSessionId
                        );

        Map<String, String> previousResults =
                new LinkedHashMap<>();

        for (StepFeedback feedback : previousFeedbacks) {

            previousResults.putIfAbsent(
                    "step" + feedback.getStepNo(),
                    feedback.getStatus().name()
            );
        }

        return response.withPreviousResults(
                previousResults
        );
    }

    private String buildUserInput(LearningSession session) {

        String step5 = session.getStep5Mode() == Step5Mode.WRITING
                ? session.getStep5Writing()
                : session.getStep5SpeechText();

        String step4;

        if (session.getLearningType() == LearningType.MONTHLY) {

            step4 = "통합 답변: " + session.getStep4Content();

        } else {

            step4 = "주장/이유/사례: %s / %s / %s".formatted(
                    session.getStep4Claim(),
                    session.getStep4Reason(),
                    session.getStep4Example()
            );
        }

        return """
                오늘의 문장: %s
                Step1 설명: %s
                Step2 질문/답변: %s / %s
                Step3 답변: %s
                Step4 %s
                Step5 표현: %s
                """.formatted(
                session.getSentence().getContent(),
                session.getStep1Explanation(),
                session.getStep2MyQuestion(),
                session.getStep2Answer1(),
                session.getStep3UserAnswer(),
                step4,
                step5
        );
    }

    private Map<String, Object> feedbackSchema() {

        Map<String, Object> item = Map.of(
                "type", "object",

                "properties", Map.of(
                        "stepNo", Map.of(
                                "type", "integer"
                        ),

                        "status", Map.of(
                                "type", "string",
                                "enum", List.of(
                                        "GOOD",
                                        "NEEDS_WORK"
                                )
                        ),

                        "comment", Map.of(
                                "type", "string"
                        ),

                        "score", Map.of(
                                "type", "integer"
                        )
                ),

                "required", List.of(
                        "stepNo",
                        "status",
                        "comment",
                        "score"
                )
        );

        return Map.of(
                "type", "object",

                "properties", Map.of(
                        "feedbacks", Map.of(
                                "type", "array",
                                "items", item
                        ),

                        "totalScore", Map.of(
                                "type", "integer"
                        )
                ),

                "required", List.of(
                        "feedbacks",
                        "totalScore"
                )
        );
    }

    private void validateFeedback(Parsed parsed) {

        if (parsed == null
                || parsed.feedbacks() == null
                || parsed.feedbacks().isEmpty()
                || parsed.totalScore() == null) {

            throw new BusinessException(
                    ErrorCode.AI_RESPONSE_ERROR
            );
        }

        for (ParsedItem item : parsed.feedbacks()) {

            if (item == null
                    || item.stepNo() == null
                    || item.stepNo() < 1
                    || item.status() == null
                    || item.comment() == null
                    || item.comment().isBlank()
                    || item.score() == null) {

                throw new BusinessException(
                        ErrorCode.AI_RESPONSE_ERROR
                );
            }

            if (!"GOOD".equals(item.status())
                    && !"NEEDS_WORK".equals(item.status())) {

                throw new BusinessException(
                        ErrorCode.AI_RESPONSE_ERROR
                );
            }
        }
    }

    private FeedbackBadge badge(String status) {

        return "NEEDS_WORK".equals(status)
                ? FeedbackBadge.NEEDS_WORK
                : FeedbackBadge.GOOD;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record Parsed(
            List<ParsedItem> feedbacks,
            Integer totalScore
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record ParsedItem(
            Integer stepNo,
            String status,
            String comment,
            Integer score
    ) {
    }
}
