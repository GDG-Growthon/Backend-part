package com.gdg.textalk.domain.learning.service;

import com.gdg.textalk.domain.learning.domain.LearningSession;
import com.gdg.textalk.domain.learning.repository.LearningSessionRepository;
import com.gdg.textalk.global.util.TopWordAnalyzer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WordStatService {

    private final LearningSessionRepository sessionRepository;

    @Transactional(readOnly = true)
    public String findMonthlyTopWord(Long userId, YearMonth month) {
        LocalDateTime start = month.atDay(1).atStartOfDay();
        LocalDateTime end = month.plusMonths(1).atDay(1).atStartOfDay();

        List<LearningSession> sessions =
                sessionRepository.findCompletedByUserAndDateRange(userId, start, end);

        List<String> texts = new ArrayList<>();
        for (LearningSession s : sessions) {
            texts.add(s.getStep1Explanation());
            texts.add(s.getStep2Answer1());
            texts.add(s.getStep2Answer2());
            texts.add(s.getStep3UserAnswer());
            texts.add(s.getStep4Claim());
            texts.add(s.getStep4Reason());
            texts.add(s.getStep4Example());
            texts.add(s.getStep5Writing());
            texts.add(s.getStep5SpeechText());
        }

        return TopWordAnalyzer.findTopWord(texts);
    }
}
