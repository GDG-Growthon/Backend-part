package com.gdg.textalk.domain.user.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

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

    public void updateStreak(LocalDate today) {
        if (lastLearnedDate != null && lastLearnedDate.plusDays(1).equals(today)) {
            this.streakDays += 1;
        } else if (!today.equals(lastLearnedDate)) {
            this.streakDays = 1;
        }
        this.lastLearnedDate = today;
    }
}
