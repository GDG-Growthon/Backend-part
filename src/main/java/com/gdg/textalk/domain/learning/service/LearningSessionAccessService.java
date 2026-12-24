package com.gdg.textalk.domain.learning.service;

import com.gdg.textalk.domain.learning.domain.LearningSession;
import com.gdg.textalk.domain.learning.repository.LearningSessionRepository;
import com.gdg.textalk.global.exception.BusinessException;
import com.gdg.textalk.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LearningSessionAccessService {

    private final LearningSessionRepository sessionRepository;

    public Long getCurrentUserId() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof Long userId)) {

            throw new BusinessException(
                    ErrorCode.UNAUTHORIZED
            );
        }

        return userId;
    }

    @Transactional(readOnly = true)
    public LearningSession getOwnedSession(Long sessionId) {

        Long userId = getCurrentUserId();

        return sessionRepository
                .findByIdAndUserId(sessionId, userId)
                .orElseThrow(() ->
                        new BusinessException(
                                ErrorCode.SESSION_NOT_FOUND
                        )
                );
    }
}
