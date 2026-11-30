package com.gdg.textalk.domain.sentence.repository;

import com.gdg.textalk.domain.sentence.domain.Sentence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SentenceRepository
        extends JpaRepository<Sentence, Long> {

    @Query("SELECT s FROM Sentence s WHERE s.id NOT IN " +
            "(SELECT d.sentence.id FROM DailySentence d WHERE d.cycle = :cycle)")
    List<Sentence> findUnselectedSentences(@Param("cycle") Long cycle);
}
