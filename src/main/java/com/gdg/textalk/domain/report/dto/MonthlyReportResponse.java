package com.gdg.textalk.domain.report.dto;

import java.util.List;

public record MonthlyReportResponse(
        int year,
        int month,
        int completedCount,
        int longestStreak,
        String topWord,
        List<StepStat> steps
) {
    public record StepStat(
            int step,
            long good,
            long needsWork,
            int goodRate
    ) {
    }
}
