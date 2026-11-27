package com.smyu.stocksignalconsumer.notification.listener;

import com.smyu.stocksignalconsumer.notification.dto.TelegramMessage;
import com.smyu.stocksignalconsumer.telegram.community.TelegramCommunicator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PatternSignalListener {

    private final TelegramCommunicator telegramCommunicator;

    @KafkaListener(
            topics = "send-telegram",
            groupId = "send-telegram-group"
    )
    public void listen(TelegramMessage msg) {
        log.info("msg: [{}]", msg);
        if (!telegramCommunicator.sendMessage(msg.message())) {
            throw new IllegalStateException("텔레그램 발송 실패");
        }
    }
}