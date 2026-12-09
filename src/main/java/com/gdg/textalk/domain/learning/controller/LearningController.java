package com.gdg.textalk.domain.learning.controller;

import com.gdg.textalk.domain.learning.dto.*;
import com.gdg.textalk.domain.learning.service.LearningService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/learning")
public class LearningController {

    private final LearningService learningService;

    @PostMapping("/sessions")
    public SessionResponseDto start(@RequestParam Long userId) {
        return learningService.startSession(userId);
    }

    @GetMapping("/sessions/{sessionId}")
    public SessionResponseDto get(@PathVariable Long sessionId) {
        return learningService.getSession(sessionId);
    }

    @PutMapping("/sessions/{sessionId}/step1")
    public void step1(@PathVariable Long sessionId, @RequestBody Step1Request req) {
        learningService.saveStep1(sessionId, req);
    }

    @PutMapping("/sessions/{sessionId}/step2")
    public void step2(@PathVariable Long sessionId, @RequestBody Step2Request req) {
        learningService.saveStep2(sessionId, req);
    }

    @PutMapping("/sessions/{sessionId}/step3")
    public void step3(@PathVariable Long sessionId, @RequestBody Step3Request req) {
        learningService.saveStep3(sessionId, req);
    }

    @PutMapping("/sessions/{sessionId}/step4")
    public void step4(@PathVariable Long sessionId, @RequestBody Step4Request req) {
        learningService.saveStep4(sessionId, req);
    }

    @PostMapping("/sessions/{sessionId}/step5")
    public SessionResponseDto step5(@PathVariable Long sessionId, @RequestBody Step5Request req) {
        return learningService.submitStep5(sessionId, req);
    }
}
