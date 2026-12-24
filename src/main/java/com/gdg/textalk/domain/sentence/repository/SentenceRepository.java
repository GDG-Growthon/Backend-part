package com.gdg.textalk.domain.sentence.repository;

import com.gdg.textalk.domain.sentence.domain.Sentence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SentenceRepository
        extends JpaRepository<Sentence, Long> {

    @Query("""
            SELECT s FROM Sentence s
            WHERE s.sentenceType =
                com.gdg.textalk.domain.sentence.domain.SentenceType.DAILY
            AND s.id NOT IN (
                SELECT d.sentence.id
                FROM DailySentence d
                WHERE d.user.id = :userId
                AND d.cycle = :cycle
            )
            """)
    List<Sentence> findUnselectedSentences(
            @Param("userId") Long userId,
            @Param("cycle") Long cycle
    );

    @Query("""
            SELECT s FROM Sentence s
            WHERE s.sentenceType =
                com.gdg.textalk.domain.sentence.domain.SentenceType.MONTHLY_TEST
            AND s.id NOT IN (
                SELECT m.sentence.id
                FROM MonthlySentence m
                WHERE m.cycle = :cycle
            )
            """)
    List<Sentence> findUnselectedMonthlySentences(
            @Param("cycle") Long cycle
    );
}
