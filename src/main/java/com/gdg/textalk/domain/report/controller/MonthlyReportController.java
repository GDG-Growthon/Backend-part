package com.gdg.textalk.domain.report.controller;

import com.gdg.textalk.domain.report.dto.MonthlyReportResponse;
import com.gdg.textalk.domain.report.service.MonthlyReportService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/reports")
public class MonthlyReportController {

    private final MonthlyReportService reportService;

    @Operation(
            summary = "월간 레포트 조회",
            description = "해당 연·월의 완료 학습 수, 단계별 성취 비율, 가장 많이 쓴 단어를 반환합니다."
    )
    @GetMapping("/monthly")
    public MonthlyReportResponse getMonthlyReport(
            @AuthenticationPrincipal Long userId,
            @RequestParam int year,
            @RequestParam int month) {
        return reportService.getMonthlyReport(userId, year, month);
    }
}
