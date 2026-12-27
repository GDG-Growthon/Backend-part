package com.gdg.textalk.domain.record.service;

import com.gdg.textalk.domain.learning.domain.LearningSession;
import com.gdg.textalk.domain.learning.domain.StepFeedback;
import com.gdg.textalk.domain.learning.repository.LearningSessionRepository;
import com.gdg.textalk.domain.learning.repository.StepFeedbackRepository;
import com.gdg.textalk.domain.record.dto.LearningRecordResponse;
import com.gdg.textalk.domain.record.dto.LearningRecordResponse.RecordItem;
import com.gdg.textalk.domain.record.dto.RecordDetailResponse;
import com.gdg.textalk.global.exception.BusinessException;
import com.gdg.textalk.global.exception.ErrorCode;
import com.gdg.textalk.global.util.TestDayResolver;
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
public class LearningRecordService {

    private static final ZoneId KST = ZoneId.of("Asia/Seoul");

    private final LearningSessionRepository sessionRepository;
    private final StepFeedbackRepository stepFeedbackRepository;

    @Transactional(readOnly = true)
    public LearningRecordResponse getMonthRecords(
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

        List<RecordItem> records = sessionRepository
                .findCompletedByUserAndDateRange(
                        userId,
                        start,
                        end
                )
                .stream()
                .map(RecordItem::from)
                .toList();

        String todayTestType =
                TestDayResolver.resolve(LocalDate.now(KST));

        return new LearningRecordResponse(
                records,
                todayTestType
        );
    }

    @Transactional(readOnly = true)
    public RecordDetailResponse getRecordDetail(Long userId, Long sessionId) {
        LearningSession session = sessionRepository
                .findByIdAndUserId(sessionId, userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SESSION_NOT_FOUND));

        List<StepFeedback> feedbacks = stepFeedbackRepository
                .findBySessionIdOrderByStepNo(sessionId);

        return RecordDetailResponse.of(session, feedbacks);
    }
}
