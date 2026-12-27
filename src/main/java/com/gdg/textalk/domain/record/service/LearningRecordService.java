package com.gdg.textalk.domain.record.service;

import com.gdg.textalk.domain.learning.repository.LearningSessionRepository;
import com.gdg.textalk.domain.record.dto.LearningRecordResponse;
import com.gdg.textalk.domain.record.dto.LearningRecordResponse.RecordItem;
import com.gdg.textalk.global.util.TestDayResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LearningRecordService {

    private static final ZoneId KST = ZoneId.of("Asia/Seoul");

    private final LearningSessionRepository sessionRepository;

    @Transactional(readOnly = true)
    public LearningRecordResponse getMonthRecords(Long userId, int year, int month) {
        YearMonth target = YearMonth.of(year, month);
        LocalDate start = target.atDay(1);
        LocalDate end = target.atEndOfMonth();

        List<RecordItem> records = sessionRepository
                .findCompletedByUserAndDateRange(userId, start, end)
                .stream()
                .map(RecordItem::from)
                .toList();

        String todayTestType = TestDayResolver.resolve(LocalDate.now(KST));

        return new LearningRecordResponse(records, todayTestType);
    }
}
