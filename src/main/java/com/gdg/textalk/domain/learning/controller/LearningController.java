package com.gdg.textalk.domain.learning.controller;

import com.gdg.textalk.domain.learning.domain.LearningType;
import com.gdg.textalk.domain.learning.dto.*;
import com.gdg.textalk.domain.learning.service.AiQuestionService;
import com.gdg.textalk.domain.learning.service.LearningService;
import com.gdg.textalk.domain.sentence.dto.DailySentenceResponseDto;
import com.gdg.textalk.domain.sentence.service.DailySentenceConcurrency;
import com.gdg.textalk.domain.sentence.service.MonthlySentenceConcurrency;
import com.gdg.textalk.global.exception.BusinessException;
import com.gdg.textalk.global.exception.ErrorCode;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/learning")
public class LearningController {

    private final LearningService learningService;
    private final DailySentenceConcurrency dailySentenceConcurrency;
    private final AiQuestionService aiQuestionService;
    private final MonthlySentenceConcurrency monthlySentenceConcurrency;

    @Operation(
            summary = "학습 세션 생성",
            description = "학습 종류에 따라 세션을 생성합니다. 기본값은 DAILY입니다."
    )
    @PostMapping("/sessions")
    public SessionResponseDto start(
            @AuthenticationPrincipal Long userId,
            @RequestBody(required = false) StartSessionRequest request
    ) {
        LearningType learningType =
                request == null || request.learningType() == null
                        ? LearningType.DAILY
                        : request.learningType();

        return switch (learningType) {

            case DAILY -> {
                DailySentenceResponseDto dailySentence =
                        dailySentenceConcurrency.getTodaySentence(userId);

                yield learningService.startSession(
                        userId,
                        dailySentence.id()
                );
            }

            case MONTHLY -> {
                Long monthlySentenceId =
                        monthlySentenceConcurrency
                                .getMonthlySentence()
                                .id();

                yield learningService.startMonthlySession(
                        monthlySentenceId
                );
            }

            case WEEKLY -> throw new BusinessException(
                    ErrorCode.INVALID_INPUT
            );
        };
    }

    @Operation(
            summary = "학습 세션 조회"
    )
    @GetMapping("/sessions/{sessionId}")
    public SessionResponseDto get(@PathVariable Long sessionId) {
        return learningService.getSession(sessionId);
    }

    @Operation(
            summary = "1단계 주제 이해 답변 저장"
    )
    @PutMapping("/sessions/{sessionId}/step1")
    public void step1(
            @PathVariable Long sessionId,
            @RequestBody Step1Request req
    ) {
        learningService.saveStep1(sessionId, req);
    }

    @Operation(
            summary = "2단계 질문과 답변 저장"
    )
    @PutMapping("/sessions/{sessionId}/step2")
    public void step2(
            @PathVariable Long sessionId,
            @RequestBody Step2Request req
    ) {
        learningService.saveStep2(sessionId, req);
    }

    @Operation(
            summary = "3단계 AI 역질문 생성",
            description = "1~2단계 답변을 바탕으로 AI가 생성한 역질문 한 개를 반환합니다."
    )
    @PostMapping("/sessions/{sessionId}/step3/question")
    public AiQuestionResponse step3Question(
            @PathVariable Long sessionId
    ) {
        return aiQuestionService.generateQuestion(sessionId);
    }

    @Operation(
            summary = "3단계 역질문 답변 저장"
    )
    @PutMapping("/sessions/{sessionId}/step3")
    public void step3(
            @PathVariable Long sessionId,
            @RequestBody Step3Request req
    ) {
        learningService.saveStep3(sessionId, req);
    }

    @Operation(
            summary = "4단계 생각 구조화 답변 저장"
    )
    @PutMapping("/sessions/{sessionId}/step4")
    public void step4(
            @PathVariable Long sessionId,
            @RequestBody Step4Request req
    ) {
        learningService.saveStep4(sessionId, req);
    }

    @Operation(
            summary = "5단계 오늘의 발표 상황 조회",
            description = "현재 학습 문장에 배정된 발표 상황을 반환합니다."
    )
    @GetMapping("/sessions/{sessionId}/presentation-situation")
    public Map<String, String> getPresentationSituation(
            @PathVariable Long sessionId
    ) {
        String situation =
                learningService.getPresentationSituation(sessionId);

        return Map.of("situation", situation);
    }

    @Operation(
            summary = "5단계 최종 답변 제출"
    )
    @PostMapping("/sessions/{sessionId}/step5")
    public SessionResponseDto step5(
            @PathVariable Long sessionId,
            @RequestBody Step5Request req
    ) {
        return learningService.submitStep5(sessionId, req);
    }
}
