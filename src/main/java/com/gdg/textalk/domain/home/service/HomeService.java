package com.gdg.textalk.domain.home.service;

import com.gdg.textalk.domain.home.dto.HomeResponse;
import com.gdg.textalk.domain.learning.domain.LearningType;
import com.gdg.textalk.domain.learning.domain.SessionStatus;
import com.gdg.textalk.domain.learning.repository.LearningSessionRepository;
import com.gdg.textalk.domain.user.domain.User;
import com.gdg.textalk.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;

@Service
@RequiredArgsConstructor
public class HomeService {

    private static final ZoneId KST = ZoneId.of("Asia/Seoul");
    private static final int MONTHLY_TEST_DAY = 27;

    private final UserRepository userRepository;
    private final LearningSessionRepository sessionRepository;

    @Transactional(readOnly = true)
    public HomeResponse getHome(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));

        LocalDate today = LocalDate.now(KST);

        boolean todayCompleted = sessionRepository.existsCompletedToday(userId, today);

        long completedCount = sessionRepository.countByUserIdAndLearningTypeAndStatus(
                userId, LearningType.DAILY, SessionStatus.COMPLETED);

        String testType = resolveTestType(today);

        return new HomeResponse(
                user.getStreakDays(),
                todayCompleted,
                testType,
                (int) completedCount,
                null);
    }

    private String resolveTestType(LocalDate today) {
        if (today.getDayOfMonth() == MONTHLY_TEST_DAY) {
            return "MONTHLY";
        }
        if (today.getDayOfWeek() == DayOfWeek.SUNDAY) {
            return "WEEKLY";
        }
        return null;
    }
}
