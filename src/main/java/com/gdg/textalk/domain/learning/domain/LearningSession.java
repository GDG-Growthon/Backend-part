package com.gdg.textalk.domain.learning.domain;

import com.gdg.textalk.domain.sentence.domain.DailySentence;
import com.gdg.textalk.domain.user.domain.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// "오늘의 문장" 1회 학습 = 한 세션. MVP: 한 세션 = 한 행(step1~5 컬럼 저장).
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

    // 현재 진행 단계(1~6). 중단·재진입 시 이어갈 지점.
    @Column(nullable = false)
    private int currentStep = 1;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    // STEP 1: 주제 이해
    @Column(columnDefinition = "TEXT")
    private String step1Explanation;

    // STEP 2: 스스로 질문하고 답하기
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

    // STEP 3: 직접 설명 (AI 역질문 + 답변)
    @Column(columnDefinition = "TEXT")
    private String step3AiQuestion;
    @Column(columnDefinition = "TEXT")
    private String step3UserAnswer;

    // STEP 4: 생각 구조화 (주장/근거/사례)
    @Column(columnDefinition = "TEXT")
    private String step4Claim;
    @Column(columnDefinition = "TEXT")
    private String step4Reason;
    @Column(columnDefinition = "TEXT")
    private String step4Example;

    // STEP 5: 내 생각 표현 (말하기/글쓰기 택1)
    @Enumerated(EnumType.STRING)
    @Column
    private Step5Mode step5Mode;
    @Column(columnDefinition = "TEXT")
    private String step5Writing;
    @Column(columnDefinition = "TEXT")
    private String step5SpeechText;   // STT 변환 결과

    // STEP 6: 종합 결과
    private Integer totalScore;       // 실패 시 null
    @Enumerated(EnumType.STRING)
    @Column
    private FeedbackStatus feedbackStatus;

    public LearningSession(User user, DailySentence dailySentence) {
        this.user = user;
        this.dailySentence = dailySentence;
    }

    // ---- 단계별 저장 (setter 대신 의도 있는 메서드) ----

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

    public void saveStep3(String aiQuestion, String userAnswer) {
        this.step3AiQuestion = aiQuestion;
        this.step3UserAnswer = userAnswer;
        touch(3);
    }

    // AI 역질문만 먼저 저장 (사용자 답변은 이후 STEP3 저장 API 에서)
    public void updateStep3Question(String aiQuestion) {
        this.step3AiQuestion = aiQuestion;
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

    // STEP6 결과 반영 (AI 피드백 서비스에서 호출)
    public void applyFeedbackResult(Integer totalScore, FeedbackStatus feedbackStatus) {
        this.totalScore = totalScore;
        this.feedbackStatus = feedbackStatus;
        this.updatedAt = LocalDateTime.now();
    }

    private void touch(int step) {
        this.currentStep = Math.max(this.currentStep, step);
        this.updatedAt = LocalDateTime.now();
    }

    public void complete() {
        this.status = SessionStatus.COMPLETED;
        this.updatedAt = LocalDateTime.now();
    }
}
