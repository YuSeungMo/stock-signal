package com.smyu.stocksignal.telegram.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record TelegramResponse(boolean ok, String description) {
}
