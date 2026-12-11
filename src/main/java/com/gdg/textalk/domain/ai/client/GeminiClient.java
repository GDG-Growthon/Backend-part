package com.gdg.textalk.domain.ai.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gdg.textalk.domain.ai.config.GeminiProperties;
import com.gdg.textalk.domain.ai.dto.GeminiDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.Map;
import java.util.Set;

@Slf4j
@Component
public class GeminiClient {

    private static final Set<Integer> RETRYABLE = Set.of(429, 500, 502, 503, 504);
    private static final int MAX_RETRY = 3;
    private static final Duration TIMEOUT = Duration.ofSeconds(60);

    private final WebClient webClient;
    private final GeminiProperties props;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public GeminiClient(GeminiProperties props) {
        this.props = props;
        this.webClient = WebClient.builder()
                .baseUrl(props.getBaseUrl())
                .build();
    }

    public String generateJson(String systemPrompt, String userInput, Map<String, Object> responseSchema) {
        GeminiDto.Request request = new GeminiDto.Request(
                GeminiDto.SystemInstruction.of(systemPrompt),
                java.util.List.of(GeminiDto.Content.userText(userInput)),
                new GeminiDto.GenerationConfig("application/json", responseSchema)
        );

        String path = "/v1beta/models/" + props.getModel() + ":generateContent";

        GeminiDto.Response response;
        try {
            response = webClient.post()
                    .uri(uriBuilder -> uriBuilder
                            .path(path)
                            .queryParam("key", props.getApiKey())
                            .build())
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(GeminiDto.Response.class)
                    .timeout(TIMEOUT)
                    .retryWhen(Retry.backoff(MAX_RETRY, Duration.ofSeconds(2))
                            .filter(this::isRetryable)
                            .doBeforeRetry(sig -> log.warn("일시적 오류로 재시도 {}/{} ... ({})",
                                    sig.totalRetries() + 1, MAX_RETRY, rootMessage(sig.failure()))))
                    .block();
        } catch (WebClientResponseException e) {
            throw new RuntimeException(
                    "Gemini 호출 실패: HTTP " + e.getStatusCode().value()
                            + " / 응답: " + e.getResponseBodyAsString(), e);
        } catch (Exception e) {
            throw new RuntimeException("Gemini 호출 실패: " + rootMessage(e), e);
        }

        if (response == null
                || response.candidates() == null
                || response.candidates().isEmpty()) {
            throw new RuntimeException("Gemini 응답이 비어있습니다. (키/모델/쿼터 확인)");
        }

        return response.candidates().get(0).content().parts().get(0).text();
    }

    public String transcribe(String base64Audio, String mimeType) {
        Map<String, Object> body = Map.of(
                "contents", java.util.List.of(Map.of("role", "user", "parts", java.util.List.of(
                        Map.of("text", "다음 음성을 한국어 텍스트로 받아써줘. 설명 없이 받아쓴 내용만 출력해."),
                        Map.of("inline_data", Map.of("mime_type", mimeType, "data", base64Audio))
                )))
        );

        String path = "/v1beta/models/" + props.getModel() + ":generateContent";
        GeminiDto.Response response;
        try {
            response = webClient.post()
                    .uri(uriBuilder -> uriBuilder
                            .path(path)
                            .queryParam("key", props.getApiKey())
                            .build())
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(GeminiDto.Response.class)
                    .timeout(TIMEOUT)
                    .retryWhen(Retry.backoff(MAX_RETRY, Duration.ofSeconds(2))
                            .filter(this::isRetryable))
                    .block();
        } catch (Exception e) {
            throw new RuntimeException("음성 변환 실패: " + rootMessage(e), e);
        }

        if (response == null || response.candidates() == null || response.candidates().isEmpty()) {
            throw new RuntimeException("음성 변환 응답이 비어있습니다.");
        }
        String text = response.candidates().get(0).content().parts().get(0).text();
        return text == null ? "" : text.trim();
    }

    public String prettyIfValidJson(String raw) {
        try {
            Object tree = objectMapper.readValue(raw, Object.class);
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(tree);
        } catch (Exception e) {
            return "[⚠ JSON 파싱 실패] 원본 응답:\n" + raw;
        }
    }

    private boolean isRetryable(Throwable t) {
        if (t instanceof WebClientResponseException e) {
            return RETRYABLE.contains(e.getStatusCode().value());
        }
        return true;
    }

    private String rootMessage(Throwable t) {
        Throwable cur = t;
        while (cur.getCause() != null && cur.getCause() != cur) {
            cur = cur.getCause();
        }
        return cur.getMessage();
    }
}
