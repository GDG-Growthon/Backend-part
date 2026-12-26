package com.gdg.textalk.domain.learning.dto;

import com.gdg.textalk.domain.learning.domain.LearningType;

public record StartSessionRequest(
        LearningType learningType
) {
}