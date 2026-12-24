package com.gdg.textalk.domain.sentence.service;

import com.gdg.textalk.domain.sentence.dto.DailySentenceResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DailySentenceConcurrency {

    private final DailySentenceService dailySentenceService;

    private static final int MAX_ATTEMPTS = 3;

    public DailySentenceResponseDto getTodaySentence(Long userId) {

        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {

            try {
                return dailySentenceService.getTodaySentence(userId);

            } catch (DataIntegrityViolationException |
                     CannotAcquireLockException e) {

                Optional<DailySentenceResponseDto> existing =
                        dailySentenceService.findTodaySentence(userId);

                if (existing.isPresent()) {
                    return existing.get();
                }

                if (attempt == MAX_ATTEMPTS) {
                    throw e;
                }
            }
        }

        throw new IllegalStateException(
                "오늘의 문장 선정에 실패했습니다."
        );
    }
}
