package com.smyu.stocksignal.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Slf4j
@Component
@RequiredArgsConstructor
public class PriceVolumeDeclineScheduler {

    private final JobOperator jobOperator;
    private final Job priceVolumeDeclineJob;

    @Scheduled(cron = "0 45 8 * * TUE-SAT", zone = "Asia/Seoul")
    public void run() throws Exception {
        LocalDate now = LocalDate.now().minusDays(1);
        JobParameters params = new JobParametersBuilder()
                .addLocalDate("baseDate", now)
                .addLong("runAt", System.currentTimeMillis())
                .toJobParameters();

        log.info("Starting priceVolumeDecline with parameters: {}", params);
        jobOperator.start(priceVolumeDeclineJob, params);
        log.info("Finished starting priceVolumeDecline with parameters: {}", params);
    }
}
