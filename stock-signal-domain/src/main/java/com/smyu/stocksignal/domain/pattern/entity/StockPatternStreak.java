package com.smyu.stocksignal.domain.pattern.entity;

import com.smyu.stocksignal.domain.pattern.constant.PatternType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock_pattern_streak")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@IdClass(StockPatternStreak.Pk.class)
public class StockPatternStreak {

    @Id
    @Column(name = "stock_code", length = 12)
    private String stockCode;

    @Id
    @Enumerated(EnumType.STRING)
    @Column(name = "pattern_type", length = 50)
    private PatternType patternType;

    @Column(name = "streak_count", nullable = false)
    private int streakCount;

    @Column(name = "last_trade_date", nullable = false)
    private LocalDate lastTradeDate;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    @NoArgsConstructor
    @AllArgsConstructor
    @EqualsAndHashCode
    public static class Pk implements Serializable {
        private String stockCode;
        private PatternType patternType;
    }
}
