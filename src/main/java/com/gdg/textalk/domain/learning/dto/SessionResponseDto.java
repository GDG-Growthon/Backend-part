package com.gdg.textalk.domain.learning.dto;

import com.gdg.textalk.domain.learning.domain.LearningSession;
import com.gdg.textalk.domain.learning.domain.SessionStatus;

public record SessionResponseDto(
        Long sessionId,
        Long dailySentenceId,
        String sentence,
        SessionStatus status,
        int currentStep
) {
    public static SessionResponseDto from(LearningSession s) {
        return new SessionResponseDto(
                s.getId(),
                s.getDailySentence().getId(),
                s.getDailySentence().getSentence().getContent(),
                s.getStatus(),
                s.getCurrentStep()
        );
    }
}
