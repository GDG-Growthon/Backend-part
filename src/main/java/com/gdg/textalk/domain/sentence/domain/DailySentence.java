package com.gdg.textalk.domain.sentence.domain;

import com.gdg.textalk.domain.user.domain.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_daily_user_date",
                        columnNames = {"user_id", "date"}
                ),
                @UniqueConstraint(
                        name = "uk_daily_user_sentence_cycle",
                        columnNames = {"user_id", "sentence_id", "cycle"}
                )
        }
)
public class DailySentence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate date;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sentence_id", nullable = false)
    private Sentence sentence;

    @Column(nullable = false)
    private Long cycle;

    public DailySentence(
            LocalDate date,
            User user,
            Sentence sentence,
            Long cycle
    ) {
        this.date = date;
        this.user = user;
        this.sentence = sentence;
        this.cycle = cycle;
    }
}
