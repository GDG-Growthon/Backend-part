package com.gdg.textalk.domain.record.dto;

import com.gdg.textalk.domain.learning.domain.LearningSession;
import com.gdg.textalk.domain.learning.domain.LearningType;
import com.gdg.textalk.domain.learning.domain.Step5Mode;
import com.gdg.textalk.domain.learning.domain.StepFeedback;
import lombok.Builder;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

public record RecordDetailResponse(
        Long sessionId,
        LocalDate date,
        String type,
        String sentence,
        List<StepDetail> steps,
        Map<String, String> previousStepResults
) {

    @Builder
    public record StepDetail(
            int step,
            String answer,
            String feedbackStatus,
            String feedbackComment,

            // STEP 2
            String question1,
            String answer1,
            String question2,
            String answer2,

            // STEP 3
            String aiQuestion,

            // STEP 4
            String claim,
            String reason,
            String example,
            String content,

            // STEP 5
            String mode
    ) {
    }

    public static RecordDetailResponse of(
            LearningSession session,
            List<StepFeedback> feedbacks,
            Map<String, String> previousStepResults
    ) {

        List<StepDetail> steps = List.of(
                buildStep(session, 1, feedbacks),
                buildStep(session, 2, feedbacks),
                buildStep(session, 3, feedbacks),
                buildStep(session, 4, feedbacks),
                buildStep(session, 5, feedbacks)
        );

        return new RecordDetailResponse(
                session.getId(),
                resolveDate(session),
                session.getLearningType().name(),
                session.getSentence().getContent(),
                steps,
                previousStepResults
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
            LearningSession session,
            int step,
            List<StepFeedback> feedbacks
    ) {

        StepDetail.StepDetailBuilder builder =
                StepDetail.builder()
                        .step(step);

        feedbacks.stream()
                .filter(f -> f.getStepNo() == step)
                .findFirst()
                .ifPresent(f -> {
                    builder.feedbackStatus(f.getStatus().name());
                    builder.feedbackComment(f.getComment());
                });

        switch (step) {

            case 1 -> builder
                    .answer(session.getStep1Explanation());

            case 2 -> builder
                    .answer(joinStep2(session))
                    .question1(resolveQuestion1(session))
                    .answer1(session.getStep2Answer1())
                    .question2(session.getStep2TemplateQ2())
                    .answer2(session.getStep2Answer2());

            case 3 -> builder
                    .answer(session.getStep3UserAnswer())
                    .aiQuestion(session.getStep3AiQuestion());

            case 4 -> {

                builder.answer(resolveStep4(session));

                if (session.getLearningType()
                        == LearningType.MONTHLY) {

                    builder.content(session.getStep4Content());

                } else {

                    builder.claim(session.getStep4Claim())
                            .reason(session.getStep4Reason())
                            .example(session.getStep4Example());
                }
            }

            case 5 -> builder
                    .answer(resolveStep5(session))
                    .mode(session.getStep5Mode() == null
                            ? null
                            : session.getStep5Mode().name());

            default -> throw new IllegalArgumentException(
                    "잘못된 학습 단계입니다."
            );
        }

        return builder.build();
    }

    private static String resolveQuestion1(
            LearningSession session
    ) {

        String myQuestion = session.getStep2MyQuestion();

        if (myQuestion != null && !myQuestion.isBlank()) {
            return myQuestion;
        }

        return session.getStep2TemplateQ1();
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
