package com.gdg.textalk.domain.user.dto;

import com.gdg.textalk.domain.user.domain.User;

public record UserResponse(
        Long userId,
        String nickname,
        int streakDays
) {
    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getNickname(), user.getStreakDays());
    }
}
