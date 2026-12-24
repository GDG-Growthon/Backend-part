package com.gdg.textalk.domain.sentence.service;

import com.gdg.textalk.domain.sentence.domain.MonthlySentence;
import com.gdg.textalk.domain.sentence.domain.Sentence;
import com.gdg.textalk.domain.sentence.dto.MonthlySentenceResponseDto;
import com.gdg.textalk.domain.sentence.repository.MonthlySentenceRepository;
import com.gdg.textalk.domain.sentence.repository.SentenceRepository;
import com.gdg.textalk.global.exception.BusinessException;
import com.gdg.textalk.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class MonthlySentenceService {

    private final SentenceRepository sentenceRepository;
    private final MonthlySentenceRepository monthlySentenceRepository;

    private static final ZoneId KOREA_ZONE = ZoneId.of("Asia/Seoul");
    private static final int TEST_DAY = 27;

    @Transactional
    public MonthlySentenceResponseDto getMonthlySentence() {

        String testMonth = getCurrentTestMonth();

        Optional<MonthlySentence> existing =
                monthlySentenceRepository.findByTestMonth(testMonth);

        if (existing.isPresent()) {
            return MonthlySentenceResponseDto.from(existing.get());
        }

        Long cycle = monthlySentenceRepository.findMaxCycle();

        if (cycle == null) {
            cycle = 1L;
        }

        List<Sentence> candidates =
                sentenceRepository.findUnselectedMonthlySentences(cycle);

        if (candidates.isEmpty()) {
            cycle++;

            candidates =
                    sentenceRepository.findUnselectedMonthlySentences(cycle);
        }

        if (candidates.isEmpty()) {
            throw new BusinessException(ErrorCode.SENTENCE_NOT_FOUND);
        }

        Random random = new Random();
        int randomIndex = random.nextInt(candidates.size());
        Sentence selected = candidates.get(randomIndex);

        MonthlySentence monthlySentence =
                new MonthlySentence(testMonth, selected, cycle);

        return MonthlySentenceResponseDto.from(
                monthlySentenceRepository.save(monthlySentence)
        );
    }

    private String getCurrentTestMonth() {

        LocalDate today = LocalDate.now(KOREA_ZONE);

        YearMonth testMonth = YearMonth.from(today);

        if (today.getDayOfMonth() < TEST_DAY) {
            testMonth = testMonth.minusMonths(1);
        }

        return testMonth.toString();
    }

    @Transactional(readOnly = true)
    public Optional<MonthlySentenceResponseDto> findMonthlySentence() {

        String testMonth = getCurrentTestMonth();

        return monthlySentenceRepository.findByTestMonth(testMonth)
                .map(MonthlySentenceResponseDto::from);
    }
}
