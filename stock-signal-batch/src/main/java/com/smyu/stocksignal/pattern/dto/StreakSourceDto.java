package com.smyu.stocksignal.pattern.dto;

import java.time.LocalDate;

public record StreakSourceDto(
        String stockCode,
        LocalDate tradeDate,
        long close,
        long volume,
        long prevClose,
        long prevVolume,
        Integer currentCount,        // 카운터 행이 없으면 null
        LocalDate lastTradeDate      // 카운터 행이 없으면 null
) {}
