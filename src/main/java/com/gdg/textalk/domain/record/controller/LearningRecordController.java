package com.gdg.textalk.domain.record.controller;

import com.gdg.textalk.domain.record.dto.LearningRecordResponse;
import com.gdg.textalk.domain.record.service.LearningRecordService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/records")
public class LearningRecordController {

    private final LearningRecordService recordService;

    @Operation(
            summary = "월별 학습 기록 조회",
            description = "해당 연·월의 완료된 학습/테스트 기록을 날짜순으로 반환합니다. 캘린더 표시에 사용합니다."
    )
    @GetMapping
    public LearningRecordResponse getMonthRecords(
            @AuthenticationPrincipal Long userId,
            @RequestParam int year,
            @RequestParam int month) {
        return recordService.getMonthRecords(userId, year, month);
    }
}
