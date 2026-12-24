package com.gdg.textalk.domain.learning.repository;

import com.gdg.textalk.domain.learning.domain.LearningSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LearningSessionRepository
        extends JpaRepository<LearningSession, Long> {

    Optional<LearningSession> findByIdAndUserId(
            Long sessionId,
            Long userId
    );
}
