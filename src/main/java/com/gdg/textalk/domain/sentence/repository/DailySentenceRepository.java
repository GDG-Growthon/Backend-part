package com.gdg.textalk.domain.sentence.repository;

import com.gdg.textalk.domain.sentence.domain.DailySentence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.Optional;

public interface DailySentenceRepository
        extends JpaRepository<DailySentence, Long> {

    Optional<DailySentence> findByDate(LocalDate date);

    long countByCycle(Long cycle);

    @Query("SELECT MAX(d.cycle) FROM DailySentence d") // JPQL로 처리
    Long findMaxCycle();
}
