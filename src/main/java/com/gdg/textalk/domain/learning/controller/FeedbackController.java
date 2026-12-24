package com.gdg.textalk.domain.learning.controller;

import com.gdg.textalk.domain.ai.client.GeminiClient;
import com.gdg.textalk.domain.learning.dto.FeedbackResponse;
import com.gdg.textalk.domain.learning.service.FeedbackService;
import com.gdg.textalk.global.exception.BusinessException;
import com.gdg.textalk.global.exception.ErrorCode;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Base64;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/learning")
public class FeedbackController {

    private final FeedbackService feedbackService;
    private final GeminiClient geminiClient;

    @Operation(
            summary = "최종 AI 피드백 생성",
            description = "학습 세션의 답변을 바탕으로 AI 피드백을 생성합니다."
    )
    @PostMapping("/sessions/{sessionId}/feedback")
    public FeedbackResponse feedback(
            @PathVariable Long sessionId
    ) {

        return feedbackService.createFeedback(sessionId);
    }

    @Operation(
            summary = "음성 파일을 텍스트로 변환",
            description = "사용자가 업로드한 음성 파일을 텍스트로 변환합니다."
    )
    @PostMapping(
            value = "/transcribe",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public Map<String, String> transcribe(
            @RequestParam("file") MultipartFile file
    ) throws IOException {

        if (file.isEmpty()) {
            throw new BusinessException(
                    ErrorCode.EMPTY_AUDIO_FILE
            );
        }

        String mimeType = file.getContentType();

        if (mimeType == null || !mimeType.startsWith("audio/")) {

            throw new BusinessException(
                    ErrorCode.INVALID_AUDIO_FILE
            );
        }

        String base64Audio = Base64.getEncoder()
                .encodeToString(file.getBytes());

        String text = geminiClient.transcribe(
                base64Audio,
                mimeType
        );

        return Map.of("text", text);
    }
}
