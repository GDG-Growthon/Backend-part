package com.gdg.textalk.domain.sentence.service;

import com.gdg.textalk.domain.sentence.domain.DailySentence;
import com.gdg.textalk.domain.sentence.domain.Sentence;
import com.gdg.textalk.domain.sentence.dto.DailySentenceResponseDto;
import com.gdg.textalk.domain.sentence.repository.DailySentenceRepository;
import com.gdg.textalk.domain.sentence.repository.SentenceRepository;
import com.gdg.textalk.domain.user.domain.User;
import com.gdg.textalk.domain.user.repository.UserRepository;
import com.gdg.textalk.global.exception.BusinessException;
import com.gdg.textalk.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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
    private final UserRepository userRepository;

    private static final ZoneId KOREA_ZONE = ZoneId.of("Asia/Seoul");

    @Transactional
    public DailySentenceResponseDto getTodaySentence(Long userId) {

        LocalDate today = LocalDate.now(KOREA_ZONE);

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new BusinessException(ErrorCode.USER_NOT_FOUND));

        Optional<DailySentence> existing =
                dailySentenceRepository.findByUserIdAndDate(
                        userId, today
                );

        if (existing.isPresent()) {
            return DailySentenceResponseDto.from(existing.get());
        }

        Long cycle =
                dailySentenceRepository.findMaxCycleByUserId(userId);

        if (cycle == null) {
            cycle = 1L;
        }

        List<Sentence> candidates =
                sentenceRepository.findUnselectedSentences(
                        userId, cycle
                );

        if (candidates.isEmpty()) {
            cycle++;

            candidates =
                    sentenceRepository.findUnselectedSentences(
                            userId, cycle
                    );
        }

        if (candidates.isEmpty()) {
            throw new BusinessException(ErrorCode.SENTENCE_NOT_FOUND);
        }

        Random random = new Random();
        int randomIndex = random.nextInt(candidates.size());
        Sentence selected = candidates.get(randomIndex);

        DailySentence dailySentence =
                new DailySentence(today, user, selected, cycle);

        return DailySentenceResponseDto.from(
                dailySentenceRepository.save(dailySentence)
        );
    }

    @Transactional(readOnly = true)
    public Optional<DailySentenceResponseDto> findTodaySentence(
            Long userId
    ) {

        LocalDate today = LocalDate.now(KOREA_ZONE);

        return dailySentenceRepository
                .findByUserIdAndDate(userId, today)
                .map(DailySentenceResponseDto::from);
    }
}
