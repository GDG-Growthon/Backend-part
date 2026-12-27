package com.gdg.textalk.domain.report.dto;

import com.gdg.textalk.global.util.TopWordAnalyzer.WordCount;

import java.util.List;

public record MonthlyReportResponse(
        int year,
        int month,
        int completedCount,
        int longestStreak,
        String topWord,
        List<WordCount> topWords,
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
