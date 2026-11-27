package com.smyu.stocksignal.domain.krx.entity;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;

@Getter
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
public class DailyPriceId implements Serializable {
    private String stockCode;
    private LocalDate tradeDate;
}
