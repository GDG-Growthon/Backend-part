package com.gdg.textalk.domain.user.controller;

import com.gdg.textalk.domain.user.dto.UpdateNicknameRequest;
import com.gdg.textalk.domain.user.dto.UserResponse;
import com.gdg.textalk.domain.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    @Operation(
            summary = "내 정보 조회",
            description = "로그인한 사용자(JWT)의 정보를 조회합니다. Authorization: Bearer {token} 헤더가 필요합니다."
    )
    @GetMapping("/me")
    public UserResponse getMyInfo(@AuthenticationPrincipal Long userId) {
        return userService.getMyInfo(userId);
    }

    @Operation(
            summary = "닉네임 변경"
    )
    @PatchMapping("/me/nickname")
    public UserResponse updateNickname(@AuthenticationPrincipal Long userId,
                                       @RequestBody UpdateNicknameRequest req) {
        return userService.updateNickname(userId, req.nickname());
    }

    @Operation(summary = "필수 약관 동의 완료")
    @PatchMapping("/me/terms")
    public UserResponse acceptTerms(@AuthenticationPrincipal Long userId) {
        return userService.acceptTerms(userId);
    }
}
