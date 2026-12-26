package com.gdg.textalk.domain.record.dto;

import com.gdg.textalk.domain.learning.domain.LearningSession;

import java.time.LocalDate;
import java.util.List;

public record LearningRecordResponse(
        List<RecordItem> records,
        String todayTestType
) {
    public record RecordItem(
            Long id,
            LocalDate date,
            String type,
            String sentence
    ) {
        public static RecordItem from(LearningSession session) {
            return new RecordItem(
                    session.getId(),
                    session.getDailySentence().getDate(),
                    session.getLearningType().name(),
                    session.getDailySentence().getSentence().getContent());
        }
    }
}
