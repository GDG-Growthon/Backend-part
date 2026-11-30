package com.gdg.textalk.domain.sentence.controller;

import com.gdg.textalk.domain.sentence.dto.DailySentenceResponseDto;
import com.gdg.textalk.domain.sentence.service.DailySentenceConcurrency;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/sentences")
public class DailySentenceController {

    private final DailySentenceConcurrency dailySentenceConcurrency;

    @GetMapping("/today")
    public DailySentenceResponseDto getTodaySentence() {
        return dailySentenceConcurrency.getTodaySentence();
    }
}
