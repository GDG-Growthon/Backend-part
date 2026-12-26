package com.gdg.textalk.domain.notification.controller;

import com.gdg.textalk.domain.notification.dto.NotificationResponse;
import com.gdg.textalk.domain.notification.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    @Operation(
            summary = "알림 목록 조회",
            description = "로그인한 사용자의 알림을 최신순으로 반환합니다."
    )
    @GetMapping
    public List<NotificationResponse> getNotifications(@AuthenticationPrincipal Long userId) {
        return notificationService.getNotifications(userId);
    }

    @Operation(
            summary = "알림 읽음 처리"
    )
    @PatchMapping("/{notificationId}/read")
    public void markAsRead(@AuthenticationPrincipal Long userId,
                           @PathVariable Long notificationId) {
        notificationService.markAsRead(userId, notificationId);
    }
}
