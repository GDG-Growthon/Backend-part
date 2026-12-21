package com.gdg.textalk.domain.learning.dto;

public record Step2Request(
        String myQuestion,
        String templateQ1,
        String answer1,
        String templateQ2,
        String answer2
) {}
