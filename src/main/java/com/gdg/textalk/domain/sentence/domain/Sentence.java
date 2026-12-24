package com.gdg.textalk.domain.sentence.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Sentence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SentenceType sentenceType = SentenceType.DAILY;

    public Sentence(String content) {
            this.content = content;
    }
}
