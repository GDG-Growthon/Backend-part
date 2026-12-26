package com.gdg.textalk.domain.learning.service;

import com.gdg.textalk.domain.learning.domain.LearningSession;
import com.gdg.textalk.domain.learning.dto.*;
import com.gdg.textalk.domain.learning.repository.LearningSessionRepository;
import com.gdg.textalk.domain.sentence.domain.DailySentence;
import com.gdg.textalk.domain.sentence.repository.DailySentenceRepository;
import com.gdg.textalk.domain.user.domain.User;
import com.gdg.textalk.global.exception.BusinessException;
import com.gdg.textalk.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;

@Service
@RequiredArgsConstructor
public class LearningService {

    private final LearningSessionRepository sessionRepository;
    private final DailySentenceRepository dailySentenceRepository;
    private final LearningSessionAccessService sessionAccessService;

    @Transactional
    public SessionResponseDto startSession(
            Long userId,
            Long dailySentenceId
    ) {

        Long currentUserId =
                sessionAccessService.getCurrentUserId();

        if (!currentUserId.equals(userId)) {

            throw new BusinessException(
                    ErrorCode.ACCESS_DENIED
            );
        }

        DailySentence todaySentence =
                dailySentenceRepository.findById(dailySentenceId)
                        .orElseThrow(() ->
                                new BusinessException(
                                        ErrorCode.SENTENCE_NOT_FOUND
                                )
                        );

        User user = todaySentence.getUser();

        if (!user.getId().equals(currentUserId)) {

            throw new BusinessException(
                    ErrorCode.ACCESS_DENIED
            );
        }

        LearningSession session =
                new LearningSession(
                        user,
                        todaySentence
                );

        return SessionResponseDto.from(
                sessionRepository.save(session)
        );
    }

    @Transactional(readOnly = true)
    public SessionResponseDto getSession(Long sessionId) {

        LearningSession session =
                sessionAccessService.getOwnedSession(sessionId);

        return SessionResponseDto.from(session);
    }

    @Transactional
    public void saveStep1(
            Long sessionId,
            Step1Request req
    ) {

        LearningSession session =
                sessionAccessService.getOwnedSession(sessionId);

        session.saveStep1(
                req.explanation()
        );
    }

    @Transactional
    public void saveStep2(
            Long sessionId,
            Step2Request req
    ) {

        LearningSession session =
                sessionAccessService.getOwnedSession(sessionId);

        session.saveStep2(
                req.myQuestion(),
                req.templateQ1(),
                req.answer1(),
                req.templateQ2(),
                req.answer2()
        );
    }

    @Transactional
    public void saveStep3(
            Long sessionId,
            Step3Request req
    ) {

        LearningSession session =
                sessionAccessService.getOwnedSession(sessionId);

        session.saveStep3(
                req.userAnswer()
        );
    }

    @Transactional
    public void saveStep4(
            Long sessionId,
            Step4Request req
    ) {

        LearningSession session =
                sessionAccessService.getOwnedSession(sessionId);

        session.saveStep4(
                req.claim(),
                req.reason(),
                req.example()
        );
    }

    @Transactional
    public SessionResponseDto submitStep5(
            Long sessionId,
            Step5Request req
    ) {

        LearningSession session =
                sessionAccessService.getOwnedSession(sessionId);

        session.saveStep5(
                req.mode(),
                req.writing(),
                req.speechText()
        );

        session.complete();

        // 학습 완료 시 한국 시간 기준 연속 학습일 갱신
        User user = session.getUser();

        LocalDate today =
                LocalDate.now(ZoneId.of("Asia/Seoul"));

        user.updateStreak(today);

        user.updateStreak(today);

        return SessionResponseDto.from(session);
    }
}
