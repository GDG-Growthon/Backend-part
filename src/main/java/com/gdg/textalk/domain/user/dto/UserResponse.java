package com.gdg.textalk.domain.user.dto;

import com.gdg.textalk.domain.user.domain.User;

public record UserResponse(
        Long userId,
        String email,
        String nickname,
        String picture,
        int streakDays,
        @com.fasterxml.jackson.annotation.JsonProperty("isNewUser") boolean isNewUser
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getNickname(),
                user.getPicture(),
                user.getStreakDays(),
                user.requiresTerms());
    }
}
