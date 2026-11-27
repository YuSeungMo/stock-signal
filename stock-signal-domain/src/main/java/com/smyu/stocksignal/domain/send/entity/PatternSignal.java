package com.smyu.stocksignal.domain.send.entity;

import com.smyu.stocksignal.domain.pattern.constant.PatternType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "pattern_signal",
        uniqueConstraints = @UniqueConstraint(columnNames = {"stock_code", "pattern_type", "signal_date"}))
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class PatternSignal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "stock_code", length = 12, nullable = false)
    private String stockCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "pattern_type", length = 50, nullable = false)
    private PatternType patternType;

    @Column(name = "signal_date", nullable = false)
    private LocalDate signalDate;

    @Column(name = "close_price", nullable = false)
    private Long closePrice;

    @Column(name = "notified", nullable = false)
    private boolean notified;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public void markNotified() {
        this.notified = true;
    }
}
