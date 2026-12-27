package com.gdg.textalk.domain.record.dto;

import com.gdg.textalk.domain.learning.domain.LearningSession;

import java.time.LocalDate;
import java.time.ZoneId;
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

            LocalDate learningDate = session.getCreatedAt()
                    .atZone(ZoneId.systemDefault())
                    .withZoneSameInstant(ZoneId.of("Asia/Seoul"))
                    .toLocalDate();

            return new RecordItem(
                    session.getId(),
                    learningDate,
                    session.getLearningType().name(),
                    session.getSentence().getContent()
            );
        }
    }
}
