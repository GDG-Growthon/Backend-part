package com.gdg.textalk.domain.sentence.controller;

import com.gdg.textalk.domain.sentence.dto.DailySentenceResponseDto;
import com.gdg.textalk.domain.sentence.service.DailySentenceConcurrency;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/sentences")
public class DailySentenceController {

    private final DailySentenceConcurrency dailySentenceConcurrency;

    @Operation(
            summary = "오늘의 문장 조회",
            description = "오늘 날짜에 선정된 문장의 ID, 날짜, 내용을 반환합니다."
    )
    @GetMapping("/today")
    public DailySentenceResponseDto getTodaySentence() {
        return dailySentenceConcurrency.getTodaySentence();
    }
}
