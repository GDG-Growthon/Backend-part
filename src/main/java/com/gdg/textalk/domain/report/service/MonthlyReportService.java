package com.gdg.textalk.domain.report.service;

import com.gdg.textalk.domain.learning.domain.LearningSession;
import com.gdg.textalk.domain.learning.domain.LearningType;
import com.gdg.textalk.domain.learning.repository.LearningSessionRepository;
import com.gdg.textalk.domain.learning.repository.StepFeedbackRepository;
import com.gdg.textalk.domain.learning.repository.StepFeedbackRepository.StepStatProjection;
import com.gdg.textalk.domain.learning.service.WordStatService;
import com.gdg.textalk.domain.report.dto.MonthlyReportResponse;
import com.gdg.textalk.domain.report.dto.MonthlyReportResponse.StepStat;
import com.gdg.textalk.domain.user.repository.UserRepository;
import com.gdg.textalk.global.exception.BusinessException;
import com.gdg.textalk.global.exception.ErrorCode;
import com.gdg.textalk.global.util.TopWordAnalyzer.WordCount;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MonthlyReportService {

    private static final ZoneId KST =
            ZoneId.of("Asia/Seoul");

    private final UserRepository userRepository;
    private final LearningSessionRepository sessionRepository;
    private final StepFeedbackRepository stepFeedbackRepository;
    private final WordStatService wordStatService;

    @Transactional(readOnly = true)
    public MonthlyReportResponse getMonthlyReport(
            Long userId,
            int year,
            int month
    ) {

        if (year < 1000 || year > 9998
                || month < 1 || month > 12) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT
            );
        }

        if (!userRepository.existsById(userId)) {

            throw new BusinessException(
                    ErrorCode.USER_NOT_FOUND
            );
        }

        YearMonth target = YearMonth.of(year, month);

        LocalDateTime start = target
                .atDay(1)
                .atStartOfDay(KST)
                .withZoneSameInstant(ZoneId.systemDefault())
                .toLocalDateTime();

        LocalDateTime end = target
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

        List<LearningSession> dailySessions =
                sessions.stream()
                        .filter(session ->
                                session.getLearningType()
                                        == LearningType.DAILY)
                        .toList();

        int completedCount = dailySessions.size();

        int longestStreak =
                calculateLongestStreak(dailySessions);

        List<StepStat> steps = stepFeedbackRepository
                .findMonthlyStepStats(userId, start, end)
                .stream()
                .map(this::toStepStat)
                .toList();

        List<WordCount> topWords =
                wordStatService.findTopWords(sessions);

        String topWord = topWords.isEmpty()
                ? null
                : topWords.getFirst().word();

        return new MonthlyReportResponse(
                year,
                month,
                completedCount,
                longestStreak,
                topWord,
                topWords,
                steps
        );
    }

    private int calculateLongestStreak(
            List<LearningSession> sessions
    ) {

        List<LocalDate> dates = sessions.stream()
                .map(session -> session.getCreatedAt()
                        .atZone(ZoneId.systemDefault())
                        .withZoneSameInstant(KST)
                        .toLocalDate())
                .distinct()
                .sorted()
                .toList();

        int longest = 0;
        int current = 0;

        LocalDate previous = null;

        for (LocalDate date : dates) {

            if (previous != null
                    && previous.plusDays(1).equals(date)) {

                current++;

            } else {

                current = 1;
            }

            longest = Math.max(longest, current);

            previous = date;
        }

        return longest;
    }

    private StepStat toStepStat(
            StepStatProjection projection
    ) {

        long good = projection.getGood();

        long needsWork = projection.getNeedsWork();

        long total = good + needsWork;

        int goodRate = total == 0
                ? 0
                : (int) Math.round(good * 100.0 / total);

        return new StepStat(
                projection.getStepNo(),
                good,
                needsWork,
                goodRate
        );
    }
}
