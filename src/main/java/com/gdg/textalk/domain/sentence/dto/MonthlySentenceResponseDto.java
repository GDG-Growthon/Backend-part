package com.gdg.textalk.domain.sentence.dto;

import com.gdg.textalk.domain.sentence.domain.MonthlySentence;

public record MonthlySentenceResponseDto(
        Long id,
        String testMonth,
        String content
) {
    public static MonthlySentenceResponseDto from(
            MonthlySentence monthlySentence
    ) {
        return new MonthlySentenceResponseDto(
                monthlySentence.getId(),
                monthlySentence.getTestMonth(),
                monthlySentence.getSentence().getContent()
        );
    }
}