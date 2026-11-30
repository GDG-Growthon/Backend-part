package com.gdg.textalk.domain.sentence.domain;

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
                        columnNames = {"sentence_id", "cycle"}
                )
        }
)
public class DailySentence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private LocalDate date;

    @JoinColumn(name = "sentence_id", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY)
    private Sentence sentence;

    @Column(nullable = false)
    private Long cycle;

    public DailySentence(LocalDate date, Sentence sentence, Long cycle) {
        this.date = date;
        this.sentence = sentence;
        this.cycle = cycle;
    }
}
