package com.gdg.textalk.domain.learning.dto;

import com.gdg.textalk.domain.learning.domain.LearningSession;
import com.gdg.textalk.domain.learning.domain.LearningType;
import com.gdg.textalk.domain.learning.domain.SessionStatus;

public record SessionResponseDto(
        Long sessionId,
        Long dailySentenceId,
        Long monthlySentenceId,
        LearningType learningType,
        String sentence,
        SessionStatus status,
        int currentStep
) {
    public static SessionResponseDto from(LearningSession s) {
        return new SessionResponseDto(
                s.getId(),
                s.getDailySentence() == null
                        ? null
                        : s.getDailySentence().getId(),
                s.getMonthlySentence() == null
                        ? null
                        : s.getMonthlySentence().getId(),
                s.getLearningType(),
                s.getSentence().getContent(),
                s.getStatus(),
                s.getCurrentStep()
        );
    }
}