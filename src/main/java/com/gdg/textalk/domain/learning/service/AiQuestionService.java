package com.gdg.textalk.domain.learning.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gdg.textalk.domain.ai.client.GeminiClient;
import com.gdg.textalk.domain.ai.prompt.PromptLoader;
import com.gdg.textalk.domain.learning.domain.LearningSession;
import com.gdg.textalk.domain.learning.dto.AiQuestionResponse;
import com.gdg.textalk.domain.learning.repository.LearningSessionRepository;
import com.gdg.textalk.global.exception.BusinessException;
import com.gdg.textalk.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AiQuestionService {

    private final GeminiClient geminiClient;
    private final PromptLoader promptLoader;
    private final LearningSessionRepository sessionRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Transactional(readOnly = true)
    public AiQuestionResponse generateQuestion(Long sessionId) {

        LearningSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() ->
                        new BusinessException(
                                ErrorCode.SESSION_NOT_FOUND
                        )
                );

        String systemPrompt =
                promptLoader.load("step3-question.txt");

        String userInput = """
                주제: %s
                1단계 요약: %s
                2단계 자문자답: %s / %s
                """.formatted(
                session.getDailySentence()
                        .getSentence()
                        .getContent(),

                session.getStep1Explanation(),
                session.getStep2MyQuestion(),
                session.getStep2Answer1()
        );

        String raw = geminiClient.generateJson(
                systemPrompt,
                userInput,
                questionSchema()
        );

        String question = extractQuestion(raw);

        return new AiQuestionResponse(question);
    }

    private Map<String, Object> questionSchema() {

        return Map.of(
                "type", "object",
                "properties", Map.of(
                        "question", Map.of(
                                "type", "string"
                        )
                ),
                "required", List.of("question")
        );
    }

    private String extractQuestion(String raw) {

        try {
            Map<?, ?> map = objectMapper.readValue(
                    raw,
                    Map.class
            );

            if (map == null
                    || !(map.get("question") instanceof String question)
                    || question.isBlank()) {

                throw new BusinessException(
                        ErrorCode.AI_RESPONSE_ERROR
                );
            }

            return question.trim();

        } catch (JsonProcessingException e) {

            throw new BusinessException(
                    ErrorCode.AI_RESPONSE_ERROR, e
            );
        }
    }
}
