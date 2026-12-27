package com.gdg.textalk.domain.notification.service;

import com.gdg.textalk.domain.notification.domain.Notification;
import com.gdg.textalk.domain.notification.dto.NotificationResponse;
import com.gdg.textalk.domain.notification.repository.NotificationRepository;
import com.gdg.textalk.global.exception.BusinessException;
import com.gdg.textalk.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotifications(Long userId) {

        return notificationRepository
                .findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(NotificationResponse::from)
                .toList();
    }

    @Transactional
    public void markAsRead(Long userId, Long notificationId) {

        Notification notification = notificationRepository
                .findByIdAndUserId(notificationId, userId)
                .orElseThrow(() ->
                        new BusinessException(
                                ErrorCode.NOTIFICATION_NOT_FOUND
                        )
                );

        notification.markAsRead();
    }
}
