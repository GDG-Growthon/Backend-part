package com.gdg.textalk.domain.user.controller;

import com.gdg.textalk.domain.user.dto.LoginRequest;
import com.gdg.textalk.domain.user.dto.UserResponse;
import com.gdg.textalk.domain.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    @Operation(
            summary = "로그인",
            description = "닉네임으로 로그인합니다. 해당 닉네임이 없으면 새로 생성하고 userId를 반환합니다."
    )
    @PostMapping("/login")
    public UserResponse login(@RequestBody LoginRequest req) {
        return userService.login(req);
    }

    @Operation(
            summary = "유저 조회",
            description = "userId로 닉네임과 연속 학습일수를 조회합니다."
    )
    @GetMapping("/{userId}")
    public UserResponse getUser(@PathVariable Long userId) {
        return userService.getUser(userId);
    }
}
