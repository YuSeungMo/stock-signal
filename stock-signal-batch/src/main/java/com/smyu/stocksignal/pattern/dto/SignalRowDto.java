package com.smyu.stocksignal.pattern.dto;

import java.math.BigDecimal;

public record SignalRowDto(long id, String code, String name, String market,
                           long close, BigDecimal changeRate) {
}
