package com.gdg.textalk.domain.ai.dto;

import java.util.List;

public record FeedbackResult(
        List<FeedbackItem> feedbacks,
        int totalScore
) {}
