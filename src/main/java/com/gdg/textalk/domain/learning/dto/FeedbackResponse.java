package com.gdg.textalk.domain.learning.dto;

import com.gdg.textalk.domain.learning.domain.FeedbackStatus;
import com.gdg.textalk.domain.learning.domain.StepFeedback;

import java.util.List;

// STEP6 피드백 응답. 실패 시 status=SKIPPED 로 '생략 완료' 전달.
public record FeedbackResponse(
        FeedbackStatus status,       // DONE / SKIPPED
        Integer totalScore,          // SKIPPED 면 null
        List<Item> feedbacks
) {
    public record Item(int stepNo, String status, String comment, int score) {}

    public static FeedbackResponse done(Integer totalScore, List<StepFeedback> fbs) {
        List<Item> items = fbs.stream()
                .map(f -> new Item(f.getStepNo(), f.getStatus().name(), f.getComment(), f.getScore()))
                .toList();
        return new FeedbackResponse(FeedbackStatus.DONE, totalScore, items);
    }

    public static FeedbackResponse skipped() {
        return new FeedbackResponse(FeedbackStatus.SKIPPED, null, List.of());
    }
}
