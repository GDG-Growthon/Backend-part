package com.gdg.textalk.domain.sentence.service;

import com.gdg.textalk.domain.sentence.dto.MonthlySentenceResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MonthlySentenceConcurrency {

    private final MonthlySentenceService monthlySentenceService;

    private static final int MAX_ATTEMPTS = 3;

    public MonthlySentenceResponseDto getMonthlySentence() {

        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {

            try {
                return monthlySentenceService.getMonthlySentence();

            } catch (DataIntegrityViolationException |
                     CannotAcquireLockException e) {

                Optional<MonthlySentenceResponseDto> existing =
                        monthlySentenceService.findMonthlySentence();

                if (existing.isPresent()) {
                    return existing.get();
                }

                if (attempt == MAX_ATTEMPTS) {
                    throw e;
                }
            }
        }

        throw new IllegalStateException(
                "월간 테스트 문장 선정에 실패했습니다."
        );
    }
}