package com.gdg.textalk.domain.report.service;

import com.gdg.textalk.domain.learning.domain.LearningType;
import com.gdg.textalk.domain.learning.domain.SessionStatus;
import com.gdg.textalk.domain.learning.repository.LearningSessionRepository;
import com.gdg.textalk.domain.learning.repository.StepFeedbackRepository;
import com.gdg.textalk.domain.learning.repository.StepFeedbackRepository.StepStatProjection;
import com.gdg.textalk.domain.learning.service.WordStatService;
import com.gdg.textalk.domain.report.dto.MonthlyReportResponse;
import com.gdg.textalk.domain.report.dto.MonthlyReportResponse.StepStat;
import com.gdg.textalk.domain.user.domain.User;
import com.gdg.textalk.domain.user.repository.UserRepository;
import com.gdg.textalk.global.exception.BusinessException;
import com.gdg.textalk.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MonthlyReportService {

    private final UserRepository userRepository;
    private final LearningSessionRepository sessionRepository;
    private final StepFeedbackRepository stepFeedbackRepository;
    private final WordStatService wordStatService;

    @Transactional(readOnly = true)
    public MonthlyReportResponse getMonthlyReport(Long userId, int year, int month) {
        if (year < 1000 || year > 9998 || month < 1 || month > 12) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        YearMonth target = YearMonth.of(year, month);
        LocalDateTime start = target.atDay(1).atStartOfDay();
        LocalDateTime end = target.plusMonths(1).atDay(1).atStartOfDay();

        long completedCount = sessionRepository.countByUserIdAndLearningTypeAndStatus(
                userId, LearningType.DAILY, SessionStatus.COMPLETED);

        List<StepStat> steps = stepFeedbackRepository
                .findMonthlyStepStats(userId, start, end)
                .stream()
                .map(this::toStepStat)
                .toList();

        String topWord = wordStatService.findMonthlyTopWord(userId, target);

        return new MonthlyReportResponse(
                year,
                month,
                Math.toIntExact(completedCount),
                user.getStreakDays(),
                topWord,
                steps);
    }

    private StepStat toStepStat(StepStatProjection p) {
        long total = p.getGood() + p.getNeedsWork();
        int goodRate = total == 0 ? 0 : (int) Math.round(p.getGood() * 100.0 / total);
        return new StepStat(p.getStepNo(), p.getGood(), p.getNeedsWork(), goodRate);
    }
}
