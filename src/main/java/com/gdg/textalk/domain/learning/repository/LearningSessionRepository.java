package com.gdg.textalk.domain.learning.repository;

import com.gdg.textalk.domain.learning.domain.LearningSession;
import com.gdg.textalk.domain.learning.domain.LearningType;
import com.gdg.textalk.domain.learning.domain.SessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface LearningSessionRepository
        extends JpaRepository<LearningSession, Long> {

    Optional<LearningSession> findByIdAndUserId(
            Long sessionId,
            Long userId
    );

    @Query("""
            SELECT ls
            FROM LearningSession ls
            LEFT JOIN FETCH ls.dailySentence ds
            LEFT JOIN FETCH ds.sentence
            LEFT JOIN FETCH ls.monthlySentence ms
            LEFT JOIN FETCH ms.sentence
            WHERE ls.user.id = :userId
                AND ls.status = com.gdg.textalk.domain.learning.domain.SessionStatus.COMPLETED
                AND ls.createdAt >= :startDate
                AND ls.createdAt < :endDate
            ORDER BY ls.createdAt ASC, ls.id ASC
            """)
    List<LearningSession> findCompletedByUserAndDateRange(
            @Param("userId") Long userId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    @Query(value = """
            SELECT COUNT(*)
            FROM learning_session ls
            JOIN daily_sentence ds
                ON ls.daily_sentence_id = ds.id
            WHERE ls.user_id = :userId
                AND ds.user_id = :userId
                AND ls.learning_type = 'DAILY'
                AND ls.status = 'COMPLETED'
                AND ds.date = :today
            """, nativeQuery = true)
    long countCompletedToday(
            @Param("userId") Long userId,
            @Param("today") LocalDate today
    );

    long countByUserIdAndLearningTypeAndStatus(
            Long userId,
            LearningType learningType,
            SessionStatus status
    );

    @Query(value = """
            SELECT ls.id
            FROM learning_session ls
            JOIN daily_sentence ds
                ON ls.daily_sentence_id = ds.id
            JOIN step_feedback sf
                ON ls.id = sf.session_id
            WHERE ls.user_id = :userId
                AND ds.user_id = :userId
                AND ls.learning_type = 'DAILY'
                AND ls.status = 'COMPLETED'
                AND ls.feedback_status = 'DONE'
                AND ds.date BETWEEN :startDate AND :endDate
            GROUP BY ls.id, ds.date
            ORDER BY
                COUNT(
                    DISTINCT CASE
                        WHEN sf.status = 'NEEDS_WORK'
                        THEN sf.step_no
                    END
                ) DESC,
                ds.date DESC,
                ls.id DESC
            LIMIT 1
            """, nativeQuery = true)
    Optional<Long> findWeeklyTargetSessionId(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query(value = """
            SELECT ls.id
            FROM learning_session ls
            JOIN daily_sentence ds
                ON ls.daily_sentence_id = ds.id
            WHERE ls.user_id = :userId
                AND ds.user_id = :userId
                AND ds.sentence_id = :sentenceId
                AND ls.learning_type = 'DAILY'
                AND ls.status = 'COMPLETED'
            ORDER BY ds.date ASC, ls.id ASC
            LIMIT 1
            """, nativeQuery = true)
    Optional<Long> findOriginalSessionId(
            @Param("userId") Long userId,
            @Param("sentenceId") Long sentenceId
    );
}
