package com.gdg.textalk.domain.learning.controller;

import com.gdg.textalk.domain.ai.client.GeminiClient;
import com.gdg.textalk.domain.learning.dto.FeedbackResponse;
import com.gdg.textalk.domain.learning.dto.TranscribeRequest;
import com.gdg.textalk.domain.learning.service.FeedbackService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/learning")
public class FeedbackController {

    private final FeedbackService feedbackService;
    private final GeminiClient geminiClient;

    @PostMapping("/sessions/{sessionId}/feedback")
    public FeedbackResponse feedback(@PathVariable Long sessionId) {
        return feedbackService.createFeedback(sessionId);
    }

    @PostMapping("/transcribe")
    public Map<String, String> transcribe(@RequestBody TranscribeRequest req) {
        return Map.of("text", geminiClient.transcribe(req.base64Audio(), req.mimeType()));
    }
}
