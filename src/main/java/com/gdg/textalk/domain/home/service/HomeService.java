package com.gdg.textalk.domain.home.service;

import com.gdg.textalk.domain.home.dto.HomeResponse;
import com.gdg.textalk.domain.learning.domain.LearningType;
import com.gdg.textalk.domain.learning.domain.SessionStatus;
import com.gdg.textalk.domain.learning.repository.LearningSessionRepository;
import com.gdg.textalk.domain.learning.service.WordStatService;
import com.gdg.textalk.domain.user.domain.User;
import com.gdg.textalk.domain.user.repository.UserRepository;
import com.gdg.textalk.global.exception.BusinessException;
import com.gdg.textalk.global.exception.ErrorCode;
import com.gdg.textalk.global.util.TestDayResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;

@Service
@RequiredArgsConstructor
public class HomeService {

    private static final ZoneId KST = ZoneId.of("Asia/Seoul");

    private final UserRepository userRepository;
    private final LearningSessionRepository sessionRepository;
    private final WordStatService wordStatService;

    @Transactional(readOnly = true)
    public HomeResponse getHome(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new BusinessException(
                                ErrorCode.USER_NOT_FOUND
                        )
                );

        LocalDate today = LocalDate.now(KST);

        boolean todayCompleted =
                sessionRepository.countCompletedToday(
                        userId,
                        today
                ) > 0;

        long completedCount =
                sessionRepository.countByUserIdAndLearningTypeAndStatus(
                        userId,
                        LearningType.DAILY,
                        SessionStatus.COMPLETED
                );

        String testType = TestDayResolver.resolve(today);

        String topWord = wordStatService.findMonthlyTopWord(
                userId,
                YearMonth.from(today)
        );

        return new HomeResponse(
                user.getStreakDays(),
                todayCompleted,
                testType,
                Math.toIntExact(completedCount),
                topWord
        );
    }
}
