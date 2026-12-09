package com.gdg.textalk.domain.learning.repository;

import com.gdg.textalk.domain.learning.domain.StepFeedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StepFeedbackRepository extends JpaRepository<StepFeedback, Long> {

    List<StepFeedback> findBySessionIdOrderByStepNo(Long sessionId);
}
