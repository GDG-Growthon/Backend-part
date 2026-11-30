package com.gdg.textalk.domain.sentence.dto;

import com.gdg.textalk.domain.sentence.domain.DailySentence;

import java.time.LocalDate;

public record DailySentenceResponseDto(
        Long id,
        LocalDate date,
        String content
) {
    public static DailySentenceResponseDto from(DailySentence dailySentence) {
        return new DailySentenceResponseDto(
                dailySentence.getId(),
                dailySentence.getDate(),
                dailySentence.getSentence().getContent()
        );
    }
}
