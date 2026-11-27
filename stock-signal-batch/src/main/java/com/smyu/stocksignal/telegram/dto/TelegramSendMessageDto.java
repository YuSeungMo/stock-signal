package com.smyu.stocksignal.telegram.dto;

public record TelegramSendMessageDto(
        String chat_id,
        String text
) {
    public TelegramSendMessageDto(String chat_id, String text) {
        this.chat_id = chat_id;
        this.text = text;
    }

}
