package com.gdg.textalk.domain.learning.dto;

import com.gdg.textalk.domain.learning.domain.Step5Mode;

public record Step5Request(
        Step5Mode mode,
        String writing,
        String speechText
) {}
