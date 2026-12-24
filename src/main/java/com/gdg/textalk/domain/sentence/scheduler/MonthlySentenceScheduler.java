package com.gdg.textalk.domain.sentence.scheduler;

import com.gdg.textalk.domain.sentence.service.MonthlySentenceConcurrency;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class MonthlySentenceScheduler {

    private final MonthlySentenceConcurrency monthlySentenceConcurrency;

    @Scheduled(cron = "0 0 0 27 * *", zone = "Asia/Seoul")
    public void selectMonthlySentence() {

        monthlySentenceConcurrency.getMonthlySentence();

        log.info("이달의 문장 선정 완료");
    }
}