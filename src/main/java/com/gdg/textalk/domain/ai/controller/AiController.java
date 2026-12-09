package com.gdg.textalk.domain.ai.controller;

import com.gdg.textalk.domain.ai.dto.ReverseQuestion;
import com.gdg.textalk.domain.ai.dto.TranscribeRequest;
import com.gdg.textalk.domain.ai.service.AiService;
import com.gdg.textalk.domain.learning.dto.FeedbackResponse;
import com.gdg.textalk.domain.learning.service.FeedbackService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

// AI 기능 API: STEP3 역질문, STEP6 피드백, STT
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;
    private final FeedbackService feedbackService;

    // STEP3: 세션의 STEP1 설명 기반으로 역질문 생성
    @PostMapping("/sessions/{sessionId}/reverse-question")
    public ReverseQuestion reverseQuestion(@PathVariable Long sessionId) {
        return feedbackService.createReverseQuestion(sessionId);
    }

    // STEP6: 세션 전체 답변 기반 피드백 생성 (실패 시 생략 처리 포함)
    @PostMapping("/sessions/{sessionId}/feedback")
    public FeedbackResponse feedback(@PathVariable Long sessionId) {
        return feedbackService.createFeedback(sessionId);
    }

    // STT: 음성 → 텍스트 (프론트가 녹음을 base64 로 보냄)
    @PostMapping("/transcribe")
    public Map<String, String> transcribe(@RequestBody TranscribeRequest req) {
        String text = aiService.transcribe(req.base64Audio(), req.mimeType());
        return Map.of("text", text);
    }
}
