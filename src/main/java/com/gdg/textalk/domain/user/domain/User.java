package com.gdg.textalk.domain.user.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

// 사용자 (최소 버전). 로그인은 추후, 지금은 식별 + 연속 학습일수만.
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String nickname;

    @Column(nullable = false)
    private int streakDays = 0;

    @Column
    private LocalDate lastLearnedDate;

    public User(String nickname) {
        this.nickname = nickname;
    }

    // 오늘 학습 시 연속 일수 갱신
    public void updateStreak(LocalDate today) {
        if (lastLearnedDate != null && lastLearnedDate.plusDays(1).equals(today)) {
            this.streakDays += 1;
        } else if (!today.equals(lastLearnedDate)) {
            this.streakDays = 1;
        }
        this.lastLearnedDate = today;
    }
}
