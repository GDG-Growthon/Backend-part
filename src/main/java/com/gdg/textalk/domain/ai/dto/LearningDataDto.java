package com.gdg.textalk.domain.ai.dto;

// 미래에 학습데이터를 활용하는 메서드 추가할 가능성 있음 -> DTO record로 한번에 묶어서 관리.
public record LearningDataDto(
        String todaySentence,
        String userExplanation,
        String selfQuestion,
        String selfAnswer,
        String aiQuestion,
        String userAnswer,
        String claim,
        String reason,
        String example,
        String finalExpression
) {
}
