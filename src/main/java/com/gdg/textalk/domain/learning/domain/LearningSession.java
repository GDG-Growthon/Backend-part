package com.gdg.textalk.domain.learning.domain;

import com.gdg.textalk.domain.sentence.domain.DailySentence;
import com.gdg.textalk.domain.user.domain.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LearningSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JoinColumn(name = "user_id", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY)
    private User user;

    @JoinColumn(name = "daily_sentence_id", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY)
    private DailySentence dailySentence;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SessionStatus status = SessionStatus.IN_PROGRESS;

    @Column(nullable = false)
    private int currentStep = 1;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    @Column(columnDefinition = "TEXT")
    private String step1Explanation;

    @Column(columnDefinition = "TEXT")
    private String step2MyQuestion;
    @Column(columnDefinition = "TEXT")
    private String step2TemplateQ1;
    @Column(columnDefinition = "TEXT")
    private String step2Answer1;
    @Column(columnDefinition = "TEXT")
    private String step2TemplateQ2;
    @Column(columnDefinition = "TEXT")
    private String step2Answer2;

    @Column(columnDefinition = "TEXT")
    private String step3UserAnswer;

    @Column(columnDefinition = "TEXT")
    private String step4Claim;
    @Column(columnDefinition = "TEXT")
    private String step4Reason;
    @Column(columnDefinition = "TEXT")
    private String step4Example;

    @Enumerated(EnumType.STRING)
    @Column
    private Step5Mode step5Mode;
    @Column(columnDefinition = "TEXT")
    private String step5Writing;
    @Column(columnDefinition = "TEXT")
    private String step5SpeechText;

    private Integer totalScore;
    @Enumerated(EnumType.STRING)
    @Column
    private FeedbackStatus feedbackStatus;

    public LearningSession(User user, DailySentence dailySentence) {
        this.user = user;
        this.dailySentence = dailySentence;
    }

    public void saveStep1(String explanation) {
        this.step1Explanation = explanation;
        touch(1);
    }

    public void saveStep2(String myQuestion, String templateQ1, String answer1,
                          String templateQ2, String answer2) {
        this.step2MyQuestion = myQuestion;
        this.step2TemplateQ1 = templateQ1;
        this.step2Answer1 = answer1;
        this.step2TemplateQ2 = templateQ2;
        this.step2Answer2 = answer2;
        touch(2);
    }

    public void saveStep3(String userAnswer) {
        this.step3UserAnswer = userAnswer;
        touch(3);
    }

    public void saveStep4(String claim, String reason, String example) {
        this.step4Claim = claim;
        this.step4Reason = reason;
        this.step4Example = example;
        touch(4);
    }

    public void saveStep5(Step5Mode mode, String writing, String speechText) {
        this.step5Mode = mode;
        this.step5Writing = writing;
        this.step5SpeechText = speechText;
        touch(5);
    }

    private void touch(int step) {
        this.currentStep = Math.max(this.currentStep, step);
        this.updatedAt = LocalDateTime.now();
    }

    public void complete() {
        this.status = SessionStatus.COMPLETED;
        this.updatedAt = LocalDateTime.now();
    }

    public void applyFeedbackResult(Integer totalScore, FeedbackStatus feedbackStatus) {
        this.totalScore = totalScore;
        this.feedbackStatus = feedbackStatus;
        this.updatedAt = LocalDateTime.now();
    }
}
