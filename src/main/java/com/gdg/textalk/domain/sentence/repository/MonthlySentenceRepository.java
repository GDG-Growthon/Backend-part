package com.gdg.textalk.domain.sentence.repository;

import com.gdg.textalk.domain.sentence.domain.MonthlySentence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface MonthlySentenceRepository
        extends JpaRepository<MonthlySentence, Long> {

    Optional<MonthlySentence> findByTestMonth(String testMonth);

    @Query("SELECT MAX(m.cycle) FROM MonthlySentence m")
    Long findMaxCycle();
}