package com.gdg.textalk.domain.learning.service;

import com.gdg.textalk.domain.learning.domain.LearningSession;
import com.gdg.textalk.domain.learning.domain.LearningType;
import com.gdg.textalk.domain.learning.repository.LearningSessionRepository;
import com.gdg.textalk.global.util.TopWordAnalyzer;
import com.gdg.textalk.global.util.TopWordAnalyzer.WordCount;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WordStatService {

    private static final ZoneId KST =
            ZoneId.of("Asia/Seoul");

    private final LearningSessionRepository sessionRepository;

    @Transactional(readOnly = true)
    public String findMonthlyTopWord(
            Long userId,
            YearMonth month
    ) {

        LocalDateTime start = month
                .atDay(1)
                .atStartOfDay(KST)
                .withZoneSameInstant(ZoneId.systemDefault())
                .toLocalDateTime();

        LocalDateTime end = month
                .plusMonths(1)
                .atDay(1)
                .atStartOfDay(KST)
                .withZoneSameInstant(ZoneId.systemDefault())
                .toLocalDateTime();

        List<LearningSession> sessions =
                sessionRepository.findCompletedByUserAndDateRange(
                        userId,
                        start,
                        end
                );

        return findTopWord(sessions);
    }

    // 홈 화면용 최다 사용 단어
    public String findTopWord(
            List<LearningSession> sessions
    ) {

        return TopWordAnalyzer.findTopWord(
                extractTexts(sessions)
        );
    }

    // 월간 레포트용 상위 4개 단어
    public List<WordCount> findTopWords(
            List<LearningSession> sessions
    ) {

        return TopWordAnalyzer.findTopWords(
                extractTexts(sessions),
                4
        );
    }

    // 사용자 학습 답변 추출
    private List<String> extractTexts(
            List<LearningSession> sessions
    ) {

        List<String> texts = new ArrayList<>();

        for (LearningSession session : sessions) {

            texts.add(session.getStep1Explanation());

            texts.add(session.getStep2MyQuestion());
            texts.add(session.getStep2Answer1());
            texts.add(session.getStep2Answer2());

            texts.add(session.getStep3UserAnswer());

            if (session.getLearningType()
                    == LearningType.MONTHLY) {

                texts.add(session.getStep4Content());

            } else {

                texts.add(session.getStep4Claim());
                texts.add(session.getStep4Reason());
                texts.add(session.getStep4Example());
            }

            texts.add(session.getStep5Writing());
            texts.add(session.getStep5SpeechText());
        }

        return texts;
    }
}
