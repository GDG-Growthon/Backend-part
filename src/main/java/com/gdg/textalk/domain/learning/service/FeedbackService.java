package com.gdg.textalk.domain.learning.service;

import com.gdg.textalk.domain.ai.dto.FeedbackResult;
import com.gdg.textalk.domain.ai.dto.ReverseQuestion;
import com.gdg.textalk.domain.ai.service.AiService;
import com.gdg.textalk.domain.learning.domain.*;
import com.gdg.textalk.domain.learning.dto.FeedbackResponse;
import com.gdg.textalk.domain.learning.repository.LearningSessionRepository;
import com.gdg.textalk.domain.learning.repository.StepFeedbackRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// STEP3 역질문 / STEP6 피드백을 세션과 연결. AI 최종 실패 시 '생략 완료' 처리.
@Slf4j
@Service
@RequiredArgsConstructor
public class FeedbackService {

    private final AiService aiService;
    private final LearningSessionRepository sessionRepository;
    private final StepFeedbackRepository stepFeedbackRepository;

    // STEP3: 역질문 생성해서 세션에 저장
    @Transactional
    public ReverseQuestion createReverseQuestion(Long sessionId) {
        LearningSession s = findSession(sessionId);
        String sentence = s.getDailySentence().getSentence().getContent();

        ReverseQuestion rq = aiService.generateReverseQuestion(sentence, s.getStep1Explanation());
        s.updateStep3Question(rq.question()); // 역질문만 저장 (답변은 이후 STEP3 저장 API)
        return rq;
    }

    // STEP6: 종합 피드백. AI 실패하면 SKIPPED 로 '생략 완료'.
    // noRollbackFor: AI 실패 시 예외를 잡아 SKIPPED 로 저장하는데, 이 저장이 롤백되지 않도록 함.
    @Transactional(noRollbackFor = Exception.class)
    public FeedbackResponse createFeedback(Long sessionId) {
        LearningSession s = findSession(sessionId);
        String sentence = s.getDailySentence().getSentence().getContent();
        String step5 = s.getStep5Mode() == Step5Mode.WRITING ? s.getStep5Writing() : s.getStep5SpeechText();

        try {
            FeedbackResult result = aiService.generateFeedback(
                    sentence, s.getStep1Explanation(), s.getStep3UserAnswer(),
                    s.getStep4Claim(), s.getStep4Reason(), s.getStep4Example(), step5);

            List<StepFeedback> saved = result.feedbacks().stream()
                    .map(f -> stepFeedbackRepository.save(
                            new StepFeedback(s, f.stepNo(), badge(f.status()), f.comment(), f.score())))
                    .toList();

            s.applyFeedbackResult(result.totalScore(), FeedbackStatus.DONE);
            return FeedbackResponse.done(result.totalScore(), saved);

        } catch (Exception e) {
            // 재시도(클라이언트)까지 실패 → 피드백 생략, 학습은 완료 상태 유지
            log.warn("STEP6 피드백 최종 실패, 생략 처리 - session={} : {}", sessionId, e.getMessage());
            s.applyFeedbackResult(null, FeedbackStatus.SKIPPED);
            return FeedbackResponse.skipped();
        }
    }

    private FeedbackBadge badge(String status) {
        return "NEEDS_WORK".equalsIgnoreCase(status) ? FeedbackBadge.NEEDS_WORK : FeedbackBadge.GOOD;
    }

    private LearningSession findSession(Long sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("세션을 찾을 수 없습니다."));
    }
}
