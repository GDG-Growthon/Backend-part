package com.gdg.textalk.domain.learning.service;

import com.gdg.textalk.domain.learning.domain.LearningSession;
import com.gdg.textalk.domain.learning.dto.*;
import com.gdg.textalk.domain.learning.repository.LearningSessionRepository;
import com.gdg.textalk.domain.sentence.domain.DailySentence;
import com.gdg.textalk.domain.sentence.repository.DailySentenceRepository;
import com.gdg.textalk.domain.user.domain.User;
import com.gdg.textalk.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;

// STEP 1~5 세션 생성 및 단계별 저장. (STEP3 역질문·STEP6 피드백 AI 는 별도)
@Service
@RequiredArgsConstructor
public class LearningService {

    private final LearningSessionRepository sessionRepository;
    private final UserRepository userRepository;
    private final DailySentenceRepository dailySentenceRepository;

    // 오늘의 문장으로 새 학습 세션 시작
    @Transactional
    public SessionResponseDto startSession(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));

        LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));
        DailySentence todaySentence = dailySentenceRepository.findByDate(today)
                .orElseThrow(() -> new IllegalStateException("오늘의 문장이 아직 없습니다."));

        LearningSession session = new LearningSession(user, todaySentence);
        return SessionResponseDto.from(sessionRepository.save(session));
    }

    @Transactional(readOnly = true)
    public SessionResponseDto getSession(Long sessionId) {
        return SessionResponseDto.from(findSession(sessionId));
    }

    @Transactional
    public void saveStep1(Long sessionId, Step1Request req) {
        LearningSession s = findSession(sessionId);
        s.saveStep1(req.explanation());
    }

    @Transactional
    public void saveStep2(Long sessionId, Step2Request req) {
        LearningSession s = findSession(sessionId);
        s.saveStep2(req.myQuestion(), req.templateQ1(), req.answer1(),
                req.templateQ2(), req.answer2());
    }

    @Transactional
    public void saveStep3(Long sessionId, Step3Request req) {
        LearningSession s = findSession(sessionId);
        s.saveStep3(req.aiQuestion(), req.userAnswer());
    }

    @Transactional
    public void saveStep4(Long sessionId, Step4Request req) {
        LearningSession s = findSession(sessionId);
        s.saveStep4(req.claim(), req.reason(), req.example());
    }

    // STEP5 제출: DB 선저장(COMPLETED) 후 AI 호출(STEP6)로 넘김 → AI 실패해도 답변 보존
    @Transactional
    public SessionResponseDto submitStep5(Long sessionId, Step5Request req) {
        LearningSession s = findSession(sessionId);
        s.saveStep5(req.mode(), req.writing(), req.speechText());
        s.complete();
        return SessionResponseDto.from(s);
    }

    private LearningSession findSession(Long sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("세션을 찾을 수 없습니다."));
    }
}
