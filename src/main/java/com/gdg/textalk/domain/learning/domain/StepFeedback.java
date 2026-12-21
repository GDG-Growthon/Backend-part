package com.gdg.textalk.domain.learning.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StepFeedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JoinColumn(name = "session_id", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY)
    private LearningSession session;

    @Column(nullable = false)
    private int stepNo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FeedbackBadge status;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String comment;

    @Column(nullable = false)
    private int score;

    public StepFeedback(LearningSession session, int stepNo,
                        FeedbackBadge status, String comment, int score) {
        this.session = session;
        this.stepNo = stepNo;
        this.status = status;
        this.comment = comment;
        this.score = score;
    }
}
