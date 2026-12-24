package com.gdg.textalk.domain.sentence.repository;

import com.gdg.textalk.domain.sentence.domain.DailySentence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface DailySentenceRepository
        extends JpaRepository<DailySentence, Long> {

    Optional<DailySentence> findByUserIdAndDate(
            Long userId,
            LocalDate date
    );

    @Query("""
            SELECT MAX(d.cycle)
            FROM DailySentence d
            WHERE d.user.id = :userId
            """)
    Long findMaxCycleByUserId(
            @Param("userId") Long userId
    );
}