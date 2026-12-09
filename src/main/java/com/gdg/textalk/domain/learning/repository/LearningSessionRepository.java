package com.gdg.textalk.domain.learning.repository;

import com.gdg.textalk.domain.learning.domain.LearningSession;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LearningSessionRepository extends JpaRepository<LearningSession, Long> {
}
