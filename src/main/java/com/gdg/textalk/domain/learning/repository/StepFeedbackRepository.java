package com.gdg.textalk.domain.learning.repository;

import com.gdg.textalk.domain.learning.domain.StepFeedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface StepFeedbackRepository extends JpaRepository<StepFeedback, Long> {

    List<StepFeedback> findBySessionIdOrderByStepNo(Long sessionId);

    @Query(value = """
            SELECT sf.step_no AS stepNo,
                   SUM(CASE WHEN sf.status = 'GOOD' THEN 1 ELSE 0 END) AS good,
                   SUM(CASE WHEN sf.status = 'NEEDS_WORK' THEN 1 ELSE 0 END) AS needsWork
            FROM step_feedback sf
            JOIN learning_session ls
                ON sf.session_id = ls.id
            WHERE ls.user_id = :userId
                AND ls.status = 'COMPLETED'
                AND ls.learning_type = 'DAILY'
                AND ls.created_at >= :start
                AND ls.created_at < :end
            GROUP BY sf.step_no
            ORDER BY sf.step_no
            """, nativeQuery = true)
    List<StepStatProjection> findMonthlyStepStats(
            @Param("userId") Long userId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    interface StepStatProjection {
        int getStepNo();
        long getGood();
        long getNeedsWork();
    }
}
