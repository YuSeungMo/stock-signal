package com.smyu.stocksignal.job;

import com.smyu.stocksignal.global.config.KafkaTopicConfig;
import com.smyu.stocksignal.kafka.dto.TelegramMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.listener.JobExecutionListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class JobFailureNotifyListener implements JobExecutionListener {

    private final KafkaTemplate<String, TelegramMessage> kafkaTemplate;

    @Override
    public void afterJob(JobExecution jobExecution) {
        if (jobExecution.getStatus() != BatchStatus.FAILED) {
            return;
        }

        String error = jobExecution.getAllFailureExceptions().stream()
                .findFirst()
                .map(e -> e.getClass().getSimpleName() + ": " + e.getMessage())
                .orElse("원인 미상");
        if (error.length() > 500) {
            error = error.substring(0, 500) + "...";
        }

        String msg = """
                🚨 [stock-signal] 배치 실패
                Job: %s
                기준일: %s
                원인: %s""".formatted(
                jobExecution.getJobInstance().getJobName(),
                jobExecution.getJobParameters().getLocalDate("baseDate"),
                error);

        try {
            kafkaTemplate.send(KafkaTopicConfig.SEND_TELEGRAM_TOPIC, new TelegramMessage(msg)).join();
        } catch (Exception e) {
            log.error("실패 알림 발행 실패", e);
        }
    }
}
