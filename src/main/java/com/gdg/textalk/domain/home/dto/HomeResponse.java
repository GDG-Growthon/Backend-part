package com.gdg.textalk.domain.home.dto;

public record HomeResponse(
        int streak,
        boolean todayCompleted,
        String testType,
        int completedCount,
        String topWord
) {
}
