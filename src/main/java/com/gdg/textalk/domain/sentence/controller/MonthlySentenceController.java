package com.gdg.textalk.domain.sentence.controller;

import com.gdg.textalk.domain.sentence.dto.MonthlySentenceResponseDto;
import com.gdg.textalk.domain.sentence.service.MonthlySentenceConcurrency;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/sentences")
public class MonthlySentenceController {

    private final MonthlySentenceConcurrency monthlySentenceConcurrency;

    @Operation(
            summary = "이달의 문장 조회",
            description = "매월 27일부터 공개되는 월간 테스트용 딜레마 문장을 반환합니다."
    )
    @GetMapping("/monthly")
    public MonthlySentenceResponseDto getMonthlySentence() {

        return monthlySentenceConcurrency.getMonthlySentence();
    }
}