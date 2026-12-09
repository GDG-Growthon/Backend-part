package com.gdg.textalk.domain.ai.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gdg.textalk.domain.ai.config.GeminiProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

// Gemini API 호출 (webmvc 기반이라 RestClient 사용). 텍스트 생성 + 오디오(STT) 지원.
@Slf4j
@Component
public class GeminiClient {

    private static final int MAX_RETRY = 3;

    private final RestClient restClient;
    private final GeminiProperties props;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public GeminiClient(GeminiProperties props) {
        this.props = props;
        this.restClient = RestClient.builder()
                .baseUrl(props.getBaseUrl())
                .build();
    }

    // 텍스트 입력 → JSON 응답. responseSchema 로 출력 구조 강제.
    public String generateJson(String systemPrompt, String userInput, Map<String, Object> responseSchema) {
        Map<String, Object> body = Map.of(
                "system_instruction", Map.of("parts", List.of(Map.of("text", systemPrompt))),
                "contents", List.of(Map.of("role", "user",
                        "parts", List.of(Map.of("text", userInput)))),
                "generationConfig", schemaConfig(responseSchema)
        );
        return call(body);
    }

    // 오디오(STT) → 텍스트. base64 오디오 + mimeType(예: audio/webm, audio/mp3) 전달.
    public String transcribe(String base64Audio, String mimeType) {
        Map<String, Object> body = Map.of(
                "contents", List.of(Map.of("role", "user", "parts", List.of(
                        Map.of("text", "다음 음성을 한국어 텍스트로 받아써줘. 설명 없이 받아쓴 내용만 출력해."),
                        Map.of("inline_data", Map.of("mime_type", mimeType, "data", base64Audio))
                )))
        );
        String raw = call(body);
        return raw == null ? "" : raw.trim();
    }

    // 실제 호출 + 503/429 재시도 + 응답 텍스트 추출
    @SuppressWarnings("unchecked")
    private String call(Map<String, Object> body) {
        String path = "/v1beta/models/" + props.getModel() + ":generateContent";
        RuntimeException last = null;

        for (int attempt = 1; attempt <= MAX_RETRY; attempt++) {
            try {
                Map<String, Object> res = restClient.post()
                        .uri(uri -> uri.path(path).queryParam("key", props.getApiKey()).build())
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(body)
                        .retrieve()
                        .body(Map.class);

                List<Map<String, Object>> candidates = (List<Map<String, Object>>) res.get("candidates");
                if (candidates == null || candidates.isEmpty()) {
                    throw new IllegalStateException("Gemini 응답이 비어있습니다.");
                }
                Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
                List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");
                return (String) parts.get(0).get("text");

            } catch (Exception e) {
                last = new RuntimeException("Gemini 호출 실패: " + e.getMessage(), e);
                log.warn("Gemini 호출 실패, 재시도 {}/{} - {}", attempt, MAX_RETRY, e.getMessage());
                sleep(attempt);
            }
        }
        throw last;
    }

    private Map<String, Object> schemaConfig(Map<String, Object> schema) {
        if (schema == null) {
            return Map.of("responseMimeType", "application/json");
        }
        return Map.of("responseMimeType", "application/json", "responseSchema", schema);
    }

    private void sleep(int attempt) {
        try {
            Thread.sleep(1000L * attempt); // 1s, 2s, 3s
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }

    public String prettyIfValidJson(String raw) {
        try {
            Object tree = objectMapper.readValue(raw, Object.class);
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(tree);
        } catch (Exception e) {
            return raw;
        }
    }
}
