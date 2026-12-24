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

@Service
@RequiredArgsConstructor
public class LearningService {

    private final LearningSessionRepository sessionRepository;
    private final UserRepository userRepository;
    private final DailySentenceRepository dailySentenceRepository;

    @Transactional
    public SessionResponseDto startSession(
            Long userId,
            Long dailySentenceId
    ) {

        DailySentence todaySentence =
                dailySentenceRepository.findById(dailySentenceId)
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "배정된 문장을 찾을 수 없습니다."
                                ));

        User user = todaySentence.getUser();

        if (!user.getId().equals(userId)) {
            throw new IllegalStateException(
                    "해당 사용자에게 배정된 문장이 아닙니다."
            );
        }

        LearningSession session =
                new LearningSession(user, todaySentence);

        return SessionResponseDto.from(
                sessionRepository.save(session)
        );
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
        s.saveStep3(req.userAnswer());
    }

    @Transactional
    public void saveStep4(Long sessionId, Step4Request req) {
        LearningSession s = findSession(sessionId);
        s.saveStep4(req.claim(), req.reason(), req.example());
    }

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
