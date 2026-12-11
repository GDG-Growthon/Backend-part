package com.gdg.textalk.domain.learning.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gdg.textalk.domain.ai.client.GeminiClient;
import com.gdg.textalk.domain.ai.prompt.PromptLoader;
import com.gdg.textalk.domain.learning.domain.*;
import com.gdg.textalk.domain.learning.dto.FeedbackResponse;
import com.gdg.textalk.domain.learning.repository.LearningSessionRepository;
import com.gdg.textalk.domain.learning.repository.StepFeedbackRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class FeedbackService {

    private final GeminiClient geminiClient;
    private final PromptLoader promptLoader;
    private final LearningSessionRepository sessionRepository;
    private final StepFeedbackRepository stepFeedbackRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Transactional(noRollbackFor = Exception.class)
    public FeedbackResponse createFeedback(Long sessionId) {
        LearningSession s = findSession(sessionId);

        try {
            String systemPrompt = promptLoader.load("step6-feedback.txt");
            String userInput = buildUserInput(s);
            String raw = geminiClient.generateJson(systemPrompt, userInput, feedbackSchema());

            Parsed parsed = objectMapper.readValue(raw, Parsed.class);
            List<StepFeedback> saved = new ArrayList<>();
            for (ParsedItem f : parsed.feedbacks()) {
                saved.add(stepFeedbackRepository.save(
                        new StepFeedback(s, f.stepNo(), badge(f.status()), f.comment(), f.score())));
            }
            s.applyFeedbackResult(parsed.totalScore(), FeedbackStatus.DONE);
            return FeedbackResponse.done(parsed.totalScore(), saved);

        } catch (Exception e) {
            log.warn("STEP6 피드백 최종 실패, 생략 처리 - session={} : {}", sessionId, e.getMessage());
            s.applyFeedbackResult(null, FeedbackStatus.SKIPPED);
            return FeedbackResponse.skipped();
        }
    }

    private String buildUserInput(LearningSession s) {
        String step5 = s.getStep5Mode() == Step5Mode.WRITING ? s.getStep5Writing() : s.getStep5SpeechText();
        return """
                오늘의 문장: %s
                Step1 설명: %s
                Step2 질문/답변: %s / %s
                Step3 답변: %s
                Step4 주장/이유/사례: %s / %s / %s
                Step5 표현: %s
                """.formatted(
                s.getDailySentence().getSentence().getContent(),
                s.getStep1Explanation(),
                s.getStep2MyQuestion(), s.getStep2Answer1(),
                s.getStep3UserAnswer(),
                s.getStep4Claim(), s.getStep4Reason(), s.getStep4Example(),
                step5);
    }

    private Map<String, Object> feedbackSchema() {
        Map<String, Object> item = Map.of(
                "type", "object",
                "properties", Map.of(
                        "stepNo", Map.of("type", "integer"),
                        "status", Map.of("type", "string", "enum", List.of("GOOD", "NEEDS_WORK")),
                        "comment", Map.of("type", "string"),
                        "score", Map.of("type", "integer")),
                "required", List.of("stepNo", "status", "comment", "score"));
        return Map.of(
                "type", "object",
                "properties", Map.of(
                        "feedbacks", Map.of("type", "array", "items", item),
                        "totalScore", Map.of("type", "integer")),
                "required", List.of("feedbacks", "totalScore"));
    }

    private FeedbackBadge badge(String status) {
        return "NEEDS_WORK".equalsIgnoreCase(status) ? FeedbackBadge.NEEDS_WORK : FeedbackBadge.GOOD;
    }

    private LearningSession findSession(Long sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("세션을 찾을 수 없습니다."));
    }

    private record Parsed(List<ParsedItem> feedbacks, int totalScore) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record ParsedItem(int stepNo, String status, String comment, int score) {}
}
