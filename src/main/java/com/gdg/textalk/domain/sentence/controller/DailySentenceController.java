package com.gdg.textalk.domain.sentence.controller;

import com.gdg.textalk.domain.sentence.dto.DailySentenceResponseDto;
import com.gdg.textalk.domain.sentence.service.DailySentenceConcurrency;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/sentences")
public class DailySentenceController {

    private final DailySentenceConcurrency dailySentenceConcurrency;

    @Operation(
            summary = "오늘의 문장 조회",
            description = "사용자별로 오늘 배정된 문장을 반환합니다. " +
                    "최초 요청 시 미배정 문장 중 랜덤으로 선정합니다."
    )
    @GetMapping("/today")
    public DailySentenceResponseDto getTodaySentence(
            @RequestParam Long userId
    ) {
        return dailySentenceConcurrency.getTodaySentence(userId);
    }
}
