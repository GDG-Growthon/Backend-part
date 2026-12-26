package com.gdg.textalk.domain.learning.dto;

public record Step4Request(
        String claim,
        String reason,
        String example,
        String content
) {
}