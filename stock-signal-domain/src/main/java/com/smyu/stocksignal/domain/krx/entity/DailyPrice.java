package com.smyu.stocksignal.domain.krx.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "daily_price")
@IdClass(DailyPriceId.class)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
@Getter
public class DailyPrice {
    /**
     * ISU_CD: 종목코드
     */
    @Id
    @Column(name = "stock_code", length = 12)
    private String stockCode;

    /**
     * BAS_DD: 기준일자
     */
    @Id
    private LocalDate tradeDate;

    /**
     * ISU_NM: 종목명
     */
    @Column(nullable = false, length = 100)
    private String stockName;

    /**
     * MKT_NM: 시장구분 (KOSPI, KOSDAQ)
     */
    @Column(nullable = false, length = 20)
    private String market;

    /**
     * SECT_TP_NM: 소속부
     */
    @Column(length = 50)
    private String sectionType;

    /**
     * TDD_CLSPRC: 종가
     */
    private long closePrice;

    /**
     * CMPPREVDD_PRC: 전일 대비 (음수 가능)
     */
    private long priceChange;

    /**
     * FLUC_RT: 등락률 (%)
     */
    @Column(precision = 8, scale = 2)
    private BigDecimal changeRate;

    /**
     * TDD_OPNPRC: 시가
     */
    private long openPrice;

    /**
     * TDD_HGPRC: 고가
     */
    private long highPrice;

    /**
     * TDD_LWPRC: 저가
     */
    private long lowPrice;

    /**
     * ACC_TRDVOL: 거래량
     */
    private long volume;

    /**
     * ACC_TRDVAL: 거래대금
     */
    private long tradeValue;

    /**
     * MKTCAP: 시가총액
     */
    private long marketCap;

    /**
     * LIST_SHRS: 상장주식수
     */
    private long listedShares;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stock_code", insertable = false, updatable = false)
    private Stock stock;
}
