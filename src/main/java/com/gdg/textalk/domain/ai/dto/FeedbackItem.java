package com.gdg.textalk.domain.ai.dto;

public record FeedbackItem(
        int stepNo,
        String status,
        String comment,
        int score
) {}
