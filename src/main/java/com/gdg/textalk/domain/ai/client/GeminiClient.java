package com.gdg.textalk.domain.ai.client;

import com.gdg.textalk.domain.ai.config.GeminiProperties;
import com.gdg.textalk.domain.ai.dto.GeminiDto;
import com.gdg.textalk.global.exception.BusinessException;
import com.gdg.textalk.global.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.util.retry.Retry;

import java.net.SocketTimeoutException;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeoutException;

@Slf4j
@Component
public class GeminiClient {

    private static final Set<Integer> RETRYABLE =
            Set.of(429, 500, 502, 503, 504);

    private static final int MAX_RETRY = 3;
    private static final Duration TIMEOUT = Duration.ofSeconds(60);

    private final WebClient webClient;
    private final GeminiProperties props;

    public GeminiClient(GeminiProperties props) {
        this.props = props;

        this.webClient = WebClient.builder()
                .baseUrl(props.getBaseUrl())
                .build();
    }

    public String generateJson(
            String systemPrompt,
            String userInput,
            Map<String, Object> responseSchema
    ) {

        GeminiDto.Request request = new GeminiDto.Request(
                GeminiDto.SystemInstruction.of(systemPrompt),
                List.of(GeminiDto.Content.userText(userInput)),
                new GeminiDto.GenerationConfig(
                        "application/json",
                        responseSchema
                )
        );

        GeminiDto.Response response = requestGemini(request);

        return extractText(response);
    }

    public String transcribe(
            String base64Audio,
            String mimeType
    ) {

        Map<String, Object> body = Map.of(
                "contents", List.of(
                        Map.of(
                                "role", "user",
                                "parts", List.of(
                                        Map.of(
                                                "text",
                                                "다음 음성을 한국어 텍스트로 받아써줘. 설명 없이 받아쓴 내용만 출력해."
                                        ),
                                        Map.of(
                                                "inline_data", Map.of(
                                                        "mime_type", mimeType,
                                                        "data", base64Audio
                                                )
                                        )
                                )
                        )
                )
        );

        GeminiDto.Response response = requestGemini(body);

        return extractText(response);
    }

    private GeminiDto.Response requestGemini(Object requestBody) {

        String path = "/v1beta/models/"
                + props.getModel()
                + ":generateContent";

        try {
            return webClient.post()
                    .uri(path)
                    .header("x-goog-api-key", props.getApiKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(GeminiDto.Response.class)
                    .timeout(TIMEOUT)
                    .retryWhen(
                            Retry.backoff(
                                            MAX_RETRY,
                                            Duration.ofSeconds(2)
                                    )
                                    .filter(this::isRetryable)
                                    .doBeforeRetry(sig ->
                                            log.warn(
                                                    "Gemini API 재시도 {}/{} - {}",
                                                    sig.totalRetries() + 1,
                                                    MAX_RETRY,
                                                    sig.failure()
                                                            .getClass()
                                                            .getSimpleName()
                                            )
                                    )
                                    .onRetryExhaustedThrow(
                                            (spec, signal) -> signal.failure()
                                    )
                    )
                    .block();

        } catch (Exception e) {
            throw convertException(e);
        }
    }

    private boolean isRetryable(Throwable t) {

        if (t instanceof WebClientResponseException e) {
            return RETRYABLE.contains(
                    e.getStatusCode().value()
            );
        }

        return t instanceof WebClientRequestException
                || t instanceof TimeoutException
                || t instanceof SocketTimeoutException;
    }

    private String extractText(GeminiDto.Response response) {

        if (response == null
                || response.candidates() == null
                || response.candidates().isEmpty()) {

            throw new BusinessException(
                    ErrorCode.AI_RESPONSE_ERROR
            );
        }

        var candidate = response.candidates().get(0);

        if (candidate == null
                || candidate.content() == null
                || candidate.content().parts() == null
                || candidate.content().parts().isEmpty()) {

            throw new BusinessException(
                    ErrorCode.AI_RESPONSE_ERROR
            );
        }

        var part = candidate.content().parts().get(0);

        if (part == null
                || part.text() == null
                || part.text().isBlank()) {

            throw new BusinessException(
                    ErrorCode.AI_RESPONSE_ERROR
            );
        }

        return part.text().trim();
    }

    private BusinessException convertException(Exception e) {

        Throwable cause = e;
        boolean networkError = false;

        while (cause != null) {

            if (cause instanceof TimeoutException
                    || cause instanceof SocketTimeoutException) {

                return new BusinessException(
                        ErrorCode.AI_TIMEOUT, e
                );
            }

            if (cause instanceof WebClientResponseException response) {

                int status = response.getStatusCode().value();

                if (status == 408 || status == 504) {
                    return new BusinessException(
                            ErrorCode.AI_TIMEOUT, e
                    );
                }

                if (status == 429 || status >= 500) {
                    return new BusinessException(
                            ErrorCode.AI_SERVICE_UNAVAILABLE, e
                    );
                }

                return new BusinessException(
                        ErrorCode.AI_RESPONSE_ERROR, e
                );
            }

            if (cause instanceof WebClientRequestException) {
                networkError = true;
            }

            if (cause.getCause() == cause) {
                break;
            }

            cause = cause.getCause();
        }

        if (networkError) {
            return new BusinessException(
                    ErrorCode.AI_SERVICE_UNAVAILABLE, e
            );
        }

        return new BusinessException(
                ErrorCode.AI_RESPONSE_ERROR, e
        );
    }
}
