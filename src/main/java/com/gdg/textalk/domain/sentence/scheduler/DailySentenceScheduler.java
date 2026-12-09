package com.gdg.textalk.domain.sentence.scheduler;

import com.gdg.textalk.domain.sentence.service.DailySentenceConcurrency;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DailySentenceScheduler {

    private final DailySentenceConcurrency dailySentenceConcurrency;

    @Scheduled(cron = "0 0 0 * * *", zone = "Asia/Seoul")
    public void selectDailySentence() {
        dailySentenceConcurrency.getTodaySentence();
        log.info("오늘의 문장 선정 완료");
    }
}
