package com.gdg.textalk.domain.sentence.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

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
public class MonthlySentence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "test_month", nullable = false,
            unique = true, length = 7)
    private String testMonth;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sentence_id", nullable = false)
    private Sentence sentence;

    @Column(nullable = false)
    private Long cycle;

    public MonthlySentence(String testMonth,
                           Sentence sentence,
                           Long cycle) {
        this.testMonth = testMonth;
        this.sentence = sentence;
        this.cycle = cycle;
    }
}