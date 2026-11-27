package com.smyu.stocksignal.global.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {
    public static final String SEND_TELEGRAM_TOPIC = "send-telegram";

    @Bean
    public NewTopic telegramMessageTopic() {
        return TopicBuilder.name(SEND_TELEGRAM_TOPIC)
                .partitions(1)
                .replicas(1)
                .build();
    }
}
