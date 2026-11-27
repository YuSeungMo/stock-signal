package com.smyu.stocksignalconsumer.telegram.community;

import com.smyu.stocksignalconsumer.telegram.dto.TelegramResponse;
import com.smyu.stocksignalconsumer.telegram.dto.TelegramSendMessageDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
public class TelegramCommunicator {

    private final RestClient restClient;
    private final String chatId;

    public TelegramCommunicator(@Value("${telegram.url}") String url, @Value("${telegram.token}") String token, @Value("${telegram.chat-id}") String chatId) {
        this.chatId = chatId;
        this.restClient = RestClient.builder()
                .baseUrl(url + "/bot" + token + "/sendMessage")
                .build();
    }

    public boolean sendMessage(String text) {
        try {
            TelegramResponse res = restClient.post()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new TelegramSendMessageDto(chatId, text))
                    .retrieve()
                    .body(TelegramResponse.class);

            if (res == null || !res.ok()) {
                log.error("텔레그램 발송 실패: {}", res == null ? "응답 없음" : res.description());
                return false;
            }
            return true;
        } catch (Exception e) {
            log.error("텔레그램 발송 중 오류: {}", e.getClass().getSimpleName());
            return false;
        }
    }
}
