package com.gdg.textalk.domain.record.dto;

import com.gdg.textalk.domain.learning.domain.LearningSession;
import com.gdg.textalk.domain.learning.domain.LearningType;
import com.gdg.textalk.domain.learning.domain.Step5Mode;
import com.gdg.textalk.domain.learning.domain.StepFeedback;

import java.time.LocalDate;
import java.time.ZoneId;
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

    public static RecordDetailResponse of(
            LearningSession session,
            List<StepFeedback> feedbacks
    ) {

        List<StepDetail> steps = List.of(
                buildStep(1, session.getStep1Explanation(), feedbacks),
                buildStep(2, joinStep2(session), feedbacks),
                buildStep(3, session.getStep3UserAnswer(), feedbacks),
                buildStep(4, resolveStep4(session), feedbacks),
                buildStep(5, resolveStep5(session), feedbacks)
        );

        return new RecordDetailResponse(
                session.getId(),
                resolveDate(session),
                session.getLearningType().name(),
                session.getSentence().getContent(),
                steps
        );
    }

    private static LocalDate resolveDate(
            LearningSession session
    ) {

        if (session.getLearningType() == LearningType.DAILY) {
            return session.getDailySentence().getDate();
        }

        return session.getCreatedAt()
                .atZone(ZoneId.systemDefault())
                .withZoneSameInstant(ZoneId.of("Asia/Seoul"))
                .toLocalDate();
    }

    private static StepDetail buildStep(
            int step,
            String answer,
            List<StepFeedback> feedbacks
    ) {

        return feedbacks.stream()
                .filter(f -> f.getStepNo() == step)
                .findFirst()
                .map(f -> new StepDetail(
                        step,
                        answer,
                        f.getStatus().name(),
                        f.getComment()
                ))
                .orElse(new StepDetail(
                        step,
                        answer,
                        null,
                        null
                ));
    }

    private static String joinStep2(
            LearningSession session
    ) {

        return String.join("\n",
                nullToEmpty(session.getStep2MyQuestion()),
                nullToEmpty(session.getStep2Answer1()),
                nullToEmpty(session.getStep2Answer2())
        ).trim();
    }

    private static String resolveStep4(
            LearningSession session
    ) {

        if (session.getLearningType() == LearningType.MONTHLY) {
            return nullToEmpty(session.getStep4Content());
        }

        return String.join("\n",
                nullToEmpty(session.getStep4Claim()),
                nullToEmpty(session.getStep4Reason()),
                nullToEmpty(session.getStep4Example())
        ).trim();
    }

    private static String resolveStep5(
            LearningSession session
    ) {

        if (session.getStep5Mode() == Step5Mode.SPEAKING) {
            return nullToEmpty(session.getStep5SpeechText());
        }

        return nullToEmpty(session.getStep5Writing());
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
