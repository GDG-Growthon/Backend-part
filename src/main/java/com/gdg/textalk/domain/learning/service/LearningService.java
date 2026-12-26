package com.gdg.textalk.domain.learning.service;

import com.gdg.textalk.domain.learning.domain.LearningSession;
import com.gdg.textalk.domain.learning.domain.LearningType;
import com.gdg.textalk.domain.learning.dto.*;
import com.gdg.textalk.domain.learning.repository.LearningSessionRepository;
import com.gdg.textalk.domain.sentence.domain.DailySentence;
import com.gdg.textalk.domain.sentence.domain.MonthlySentence;
import com.gdg.textalk.domain.sentence.repository.DailySentenceRepository;
import com.gdg.textalk.domain.sentence.repository.MonthlySentenceRepository;
import com.gdg.textalk.domain.user.domain.User;
import com.gdg.textalk.domain.user.repository.UserRepository;
import com.gdg.textalk.global.exception.BusinessException;
import com.gdg.textalk.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LearningService {

    private final LearningSessionRepository sessionRepository;
    private final DailySentenceRepository dailySentenceRepository;
    private final LearningSessionAccessService sessionAccessService;
    private final MonthlySentenceRepository monthlySentenceRepository;
    private final UserRepository userRepository;

    private static final List<String> PRESENTATION_SITUATIONS = List.of(
            "친구들 앞에서 오늘의 주제에 대한 자신의 생각을 발표하는 상황입니다.",
            "토론 수업에서 반대 의견을 가진 상대방을 설득하는 상황입니다.",
            "면접관에게 오늘의 주제와 관련된 자신의 가치관을 설명하는 상황입니다.",
            "라디오 방송에 출연해 청취자들에게 자신의 의견을 전달하는 상황입니다.",
            "동아리 회의에서 자신의 의견을 제안하고 구성원들을 설득하는 상황입니다.",
            "처음 만난 사람에게 오늘의 주제를 알기 쉽게 설명하는 상황입니다.",
            "학교 발표 수업에서 구체적인 사례를 들어 자신의 주장을 설명하는 상황입니다.",
            "친구와 대화하며 서로 다른 의견에 대해 자신의 생각을 전달하는 상황입니다.",
            "강연자로서 청중에게 자신의 경험과 생각을 공유하는 상황입니다.",
            "인터뷰에서 기자의 질문에 자신의 입장을 논리적으로 설명하는 상황입니다."
    );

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

    @Transactional
    public SessionResponseDto startMonthlySession(
            Long monthlySentenceId
    ) {
        Long userId = sessionAccessService.getCurrentUserId();

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new BusinessException(
                                ErrorCode.USER_NOT_FOUND
                        )
                );

        MonthlySentence monthlySentence =
                monthlySentenceRepository.findById(monthlySentenceId)
                        .orElseThrow(() ->
                                new BusinessException(
                                        ErrorCode.SENTENCE_NOT_FOUND
                                )
                        );

        LearningSession session =
                LearningSession.createMonthly(
                        user,
                        monthlySentence
                );

        return SessionResponseDto.from(
                sessionRepository.save(session)
        );
    }

    @Transactional
    public SessionResponseDto startWeeklySession() {

        Long userId = sessionAccessService.getCurrentUserId();

        LocalDate today =
                LocalDate.now(ZoneId.of("Asia/Seoul"));

        LocalDate startOfWeek = today.with(
                TemporalAdjusters.previousOrSame(
                        DayOfWeek.MONDAY
                )
        );

        Long targetSessionId =
                sessionRepository.findWeeklyTargetSessionId(
                        userId,
                        startOfWeek,
                        today
                ).orElseThrow(() ->
                        new BusinessException(
                                ErrorCode.WEEKLY_TARGET_NOT_FOUND
                        )
                );

        LearningSession targetSession =
                sessionAccessService.getOwnedSession(
                        targetSessionId
                );

        Long sentenceId =
                targetSession.getSentence().getId();

        Long originalSessionId =
                sessionRepository.findOriginalSessionId(
                        userId,
                        sentenceId
                ).orElseThrow(() ->
                        new BusinessException(
                                ErrorCode.WEEKLY_TARGET_NOT_FOUND
                        )
                );

        LearningSession weeklySession =
                LearningSession.createWeekly(
                        targetSession,
                        originalSessionId
                );

        return SessionResponseDto.from(
                sessionRepository.save(weeklySession)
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

        if (session.getLearningType() == LearningType.MONTHLY) {

            if (req.content() == null || req.content().isBlank()) {
                throw new BusinessException(
                        ErrorCode.INVALID_INPUT
                );
            }

            session.saveMonthlyStep4(req.content());

            return;
        }

        if (req.content() != null) {
            throw new BusinessException(
                    ErrorCode.INVALID_INPUT
            );
        }

        session.saveStep4(
                req.claim(),
                req.reason(),
                req.example()
        );
    }

    @Transactional(readOnly = true)
    public String getPresentationSituation(Long sessionId) {

        LearningSession session =
                sessionAccessService.getOwnedSession(sessionId);

        Long sentenceId = session.getSentence().getId();

        int index = Math.floorMod(
                sentenceId,
                PRESENTATION_SITUATIONS.size()
        );

        return PRESENTATION_SITUATIONS.get(index);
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

        return SessionResponseDto.from(session);
    }
}
