package com.gdg.textalk.domain.home.controller;

import com.gdg.textalk.domain.home.dto.HomeResponse;
import com.gdg.textalk.domain.home.service.HomeService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/home")
public class HomeController {

    private final HomeService homeService;

    @Operation(
            summary = "홈 화면 데이터 조회",
            description = "연속 학습일, 오늘 학습 완료 여부, 오늘이 주간/월간 테스트 날인지, 완료한 학습 횟수를 반환합니다."
    )
    @GetMapping
    public HomeResponse getHome(@AuthenticationPrincipal Long userId) {
        return homeService.getHome(userId);
    }
}
