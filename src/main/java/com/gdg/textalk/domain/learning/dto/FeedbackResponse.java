package com.gdg.textalk.domain.learning.dto;

import com.gdg.textalk.domain.learning.domain.FeedbackStatus;
import com.gdg.textalk.domain.learning.domain.StepFeedback;

import java.util.List;
import java.util.Map;

public record FeedbackResponse(
        FeedbackStatus status,
        Integer totalScore,
        List<Item> feedbacks,
        Map<String, String> previousStepResults
) {

    public record Item(
            int stepNo,
            String status,
            String comment,
            int score
    ) {}

    public static FeedbackResponse done(
            Integer totalScore,
            List<StepFeedback> fbs
    ) {
        List<Item> items = fbs.stream()
                .map(f -> new Item(
                        f.getStepNo(),
                        f.getStatus().name(),
                        f.getComment(),
                        f.getScore()
                ))
                .toList();

        return new FeedbackResponse(
                FeedbackStatus.DONE,
                totalScore,
                items,
                Map.of()
        );
    }

    public static FeedbackResponse skipped() {
        return new FeedbackResponse(
                FeedbackStatus.SKIPPED,
                null,
                List.of(),
                Map.of()
        );
    }

    public FeedbackResponse withPreviousResults(
            Map<String, String> previousResults
    ) {
        return new FeedbackResponse(
                status,
                totalScore,
                feedbacks,
                Map.copyOf(previousResults)
        );
    }
}