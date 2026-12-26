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
    @jakarta.persistence.Column(name = "terms_pending", nullable = false)
    private boolean termsPending;

    public boolean requiresTerms() { return termsPending; }

    public void requireTerms() { termsPending = true; }

    public void acceptTerms() { termsPending = false; }


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String email;

    @Column
    private String nickname;

    @Column
    private String picture;

    @Column(nullable = false)
    private int streakDays = 0;

    @Column
    private LocalDate lastLearnedDate;

    public User(String email, String nickname, String picture) {
        this.email = email;
        this.nickname = nickname;
        this.picture = picture;
    }

    public void updateProfile(String nickname, String picture) {
        if (nickname != null) {
            this.nickname = nickname;
        }
        if (picture != null) {
            this.picture = picture;
        }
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
