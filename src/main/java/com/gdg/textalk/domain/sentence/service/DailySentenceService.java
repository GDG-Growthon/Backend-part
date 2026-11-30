package com.gdg.textalk.domain.sentence.service;

import com.gdg.textalk.domain.sentence.domain.DailySentence;
import com.gdg.textalk.domain.sentence.domain.Sentence;
import com.gdg.textalk.domain.sentence.dto.DailySentenceResponseDto;
import com.gdg.textalk.domain.sentence.repository.DailySentenceRepository;
import com.gdg.textalk.domain.sentence.repository.SentenceRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class DailySentenceService {

    private final SentenceRepository sentenceRepository;
    private final DailySentenceRepository dailySentenceRepository;

    @Transactional
    public DailySentenceResponseDto getTodaySentence() {

        LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));

        Optional<DailySentence> existing =
                dailySentenceRepository.findByDate(today);

        if (existing.isPresent()) {
            return DailySentenceResponseDto.from(existing.get());
        }

        Long cycle = dailySentenceRepository.findMaxCycle();

        if (cycle == null) { // service 에서 사이클 초기화
            cycle = 1L;
        }

        List<Sentence> candidates =
                sentenceRepository.findUnselectedSentences(cycle);

        if (candidates.isEmpty()) {
            cycle++;
            candidates =
                    sentenceRepository.findUnselectedSentences(cycle);
        }

        if (candidates.isEmpty()) {
            throw new IllegalStateException("등록된 문장이 없습니다.");
        }

        Random random = new Random();
        int randomIndex = random.nextInt(candidates.size());

        Sentence selected = candidates.get(randomIndex);

        DailySentence dailySentence =
                new DailySentence(today, selected, cycle);

        return DailySentenceResponseDto.from(dailySentenceRepository.save(dailySentence));
    }

    @Transactional(readOnly = true)
    public Optional<DailySentenceResponseDto> findTodaySentence() {
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));

        return dailySentenceRepository.findByDate(today)
                .map(DailySentenceResponseDto::from);
    }
}
