package com.gdg.textalk.domain.learning.controller;

import com.gdg.textalk.domain.learning.dto.*;
import com.gdg.textalk.domain.learning.service.LearningService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

// STEP 1~5 학습 세션 API
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/learning")
public class LearningController {

    private final LearningService learningService;

    // 오늘의 문장으로 세션 시작 (userId 는 로그인 전이라 쿼리로 받음 — 추후 인증으로 교체)
    @PostMapping("/sessions")
    public SessionResponseDto start(@RequestParam Long userId) {
        return learningService.startSession(userId);
    }

    // 세션 조회 (중단·재진입 시 currentStep 확인용)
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

    // STEP5 제출 → DB 선저장 후 완료 처리 (이후 STEP6 AI 피드백 호출)
    @PostMapping("/sessions/{sessionId}/step5")
    public SessionResponseDto step5(@PathVariable Long sessionId, @RequestBody Step5Request req) {
        return learningService.submitStep5(sessionId, req);
    }
}
