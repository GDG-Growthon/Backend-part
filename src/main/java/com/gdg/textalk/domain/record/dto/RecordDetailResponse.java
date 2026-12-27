package com.gdg.textalk.domain.record.dto;

import com.gdg.textalk.domain.learning.domain.LearningSession;
import com.gdg.textalk.domain.learning.domain.StepFeedback;

import java.time.LocalDate;
import java.util.List;

public record RecordDetailResponse(
        Long sessionId,
        LocalDate date,
        String type,
        String sentence,
        List<StepDetail> steps
) {
    public record StepDetail(
            int step,
            String answer,
            String feedbackStatus,
            String feedbackComment
    ) {
    }

    public static RecordDetailResponse of(LearningSession session, List<StepFeedback> feedbacks) {
        List<StepDetail> steps = List.of(
                buildStep(1, session.getStep1Explanation(), feedbacks),
                buildStep(2, joinStep2(session), feedbacks),
                buildStep(3, session.getStep3UserAnswer(), feedbacks),
                buildStep(4, joinStep4(session), feedbacks),
                buildStep(5, resolveStep5(session), feedbacks));

        return new RecordDetailResponse(
                session.getId(),
                session.getDailySentence().getDate(),
                session.getLearningType().name(),
                session.getDailySentence().getSentence().getContent(),
                steps);
    }

    private static StepDetail buildStep(int step, String answer, List<StepFeedback> feedbacks) {
        return feedbacks.stream()
                .filter(f -> f.getStepNo() == step)
                .findFirst()
                .map(f -> new StepDetail(step, answer, f.getStatus().name(), f.getComment()))
                .orElse(new StepDetail(step, answer, null, null));
    }

    private static String joinStep2(LearningSession s) {
        return String.join("\n",
                nullToEmpty(s.getStep2MyQuestion()),
                nullToEmpty(s.getStep2Answer1()),
                nullToEmpty(s.getStep2Answer2())).trim();
    }

    private static String joinStep4(LearningSession s) {
        return String.join("\n",
                nullToEmpty(s.getStep4Claim()),
                nullToEmpty(s.getStep4Reason()),
                nullToEmpty(s.getStep4Example())).trim();
    }

    private static String resolveStep5(LearningSession s) {
        String writing = s.getStep5Writing();
        return writing != null ? writing : s.getStep5SpeechText();
    }

    private static String nullToEmpty(String v) {
        return v == null ? "" : v;
    }
}
