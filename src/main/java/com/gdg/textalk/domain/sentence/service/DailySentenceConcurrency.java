package com.gdg.textalk.domain.sentence.service;

import com.gdg.textalk.domain.sentence.dto.DailySentenceResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DailySentenceConcurrency {

    private final DailySentenceService dailySentenceService;

    public DailySentenceResponseDto getTodaySentence() {

        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                return dailySentenceService.getTodaySentence();

            } catch (DataIntegrityViolationException |
                     CannotAcquireLockException e) {

                Optional<DailySentenceResponseDto> existing =
                        dailySentenceService.findTodaySentence();

                if (existing.isPresent()) {
                    return existing.get();
                }

                if (attempt == 2) {
                    throw e;
                }
            }
        }

        throw new IllegalStateException("문장 선정에 실패했습니다.");
    }
}
