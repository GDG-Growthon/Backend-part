package com.gdg.textalk.domain.ai.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gdg.textalk.domain.ai.client.GeminiClient;
import com.gdg.textalk.domain.ai.dto.FeedbackResult;
import com.gdg.textalk.domain.ai.dto.ReverseQuestion;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

// 실제 Gemini 연동. application.yaml 의 spring.profiles.active 가 "mock" 이 아닐 때 동작.
@Service
@Profile("!mock")
@RequiredArgsConstructor
public class GeminiAiService implements AiService {

    private final GeminiClient gemini;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public ReverseQuestion generateReverseQuestion(String sentence, String userExplanation) {
        // ▼ PM 프롬프트로 교체 (STEP3, 55자 이내)
        String systemPrompt = """
                너는 학생이 스스로 더 설명하도록 돕는 학습 코치다.
                정답을 알려주지 말고, 학생이 더 깊이 설명하게 만드는 역질문 한 개를 생성하라.
                반드시 지정된 JSON 형식으로만 답하라.
                """;
        String userInput = "오늘의 문장: %s\n학생의 설명: %s".formatted(sentence, userExplanation);

        Map<String, Object> schema = objSchema(Map.of(
                "question", strProp("역질문 한 문장"),
                "intent", strProp("이 질문의 의도")
        ), List.of("question"));

        String raw = gemini.generateJson(systemPrompt, userInput, schema);
        return parse(raw, ReverseQuestion.class);
    }

    @Override
    public FeedbackResult generateFeedback(String sentence, String step1, String step3Answer,
                                           String step4Claim, String step4Reason, String step4Example,
                                           String step5Content) {
        // ▼ PM 프롬프트로 교체 (STEP6, 50자 이내)
        String systemPrompt = """
                너는 글쓰기·사고력 피드백 코치다.
                학생의 단계별 답변을 평가하되, 대신 완성하지 말고
                각 단계(2~5)마다 status(GOOD/NEEDS_WORK), comment, score(0~100) 를 제공하라.
                마지막에 totalScore 도 제공하라. 반드시 지정된 JSON 형식으로만 답하라.
                """;
        String userInput = """
                오늘의 문장: %s
                STEP1 설명: %s
                STEP3 답변: %s
                STEP4 주장: %s / 근거: %s / 사례: %s
                STEP5 표현: %s
                """.formatted(sentence, step1, step3Answer, step4Claim, step4Reason, step4Example, step5Content);

        Map<String, Object> item = objSchema(Map.of(
                "stepNo", intProp("단계 번호(2~5)"),
                "status", enumProp("GOOD", "NEEDS_WORK"),
                "comment", strProp("피드백 코멘트"),
                "score", intProp("블록 점수(0~100)")
        ), List.of("stepNo", "status", "comment", "score"));

        Map<String, Object> schema = objSchema(Map.of(
                "feedbacks", Map.of("type", "array", "items", item),
                "totalScore", intProp("전체 점수(0~100)")
        ), List.of("feedbacks", "totalScore"));

        String raw = gemini.generateJson(systemPrompt, userInput, schema);
        return parse(raw, FeedbackResult.class);
    }

    @Override
    public String transcribe(String base64Audio, String mimeType) {
        return gemini.transcribe(base64Audio, mimeType);
    }

    // ---- helpers ----

    private <T> T parse(String raw, Class<T> type) {
        try {
            return objectMapper.readValue(raw, type);
        } catch (Exception e) {
            throw new RuntimeException("AI 응답 파싱 실패: " + raw, e);
        }
    }

    private Map<String, Object> objSchema(Map<String, Object> props, List<String> required) {
        return Map.of("type", "object", "properties", props, "required", required);
    }

    private Map<String, Object> strProp(String desc) {
        return Map.of("type", "string", "description", desc);
    }

    private Map<String, Object> intProp(String desc) {
        return Map.of("type", "integer", "description", desc);
    }

    private Map<String, Object> enumProp(String... values) {
        return Map.of("type", "string", "enum", List.of(values));
    }
}
