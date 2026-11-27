package com.smyu.stocksignal.krx.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.smyu.stocksignal.domain.krx.entity.DailyPrice;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record KrxDailyPriceDto(
        @JsonProperty("OutBlock_1") List<Item> items) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Item(
            @JsonProperty("BAS_DD") String baseDate,
            @JsonProperty("ISU_CD") String code,
            @JsonProperty("ISU_NM") String name,
            @JsonProperty("MKT_NM") String market,
            @JsonProperty("TDD_OPNPRC") String open,
            @JsonProperty("TDD_HGPRC") String high,
            @JsonProperty("TDD_LWPRC") String low,
            @JsonProperty("TDD_CLSPRC") String close,
            @JsonProperty("ACC_TRDVOL") String volume,
            @JsonProperty("ACC_TRDVAL") String tradeValue,
            @JsonProperty("FLUC_RT") String changeRate,
            @JsonProperty("SECT_TP_NM") String sectionType,
            @JsonProperty("CMPPREVDD_PRC") String priceChange,
            @JsonProperty("LIST_SHRS") String listedShares,
            @JsonProperty("MKTCAP") String marketCap) {

        public DailyPrice toEntity() {
            return DailyPrice.builder()
                    .stockCode(code()).tradeDate(LocalDate.parse(baseDate, DateTimeFormatter.BASIC_ISO_DATE))
                    .stockName(name()).market(market())
                    .openPrice(num(open())).highPrice(num(high()))
                    .lowPrice(num(low())).closePrice(num(close()))
                    .volume(num(volume())).tradeValue(num(tradeValue()))
                    .changeRate(dec(changeRate())).marketCap(num(marketCap()))
                    .sectionType(sectionType())
                    .priceChange(num(priceChange()))
                    .listedShares(num(listedShares()))
                    .build();
        }

        public boolean isSuspended() {
            return toLong(volume) == 0L;
        }

        private static long toLong(String value) {
            if (value == null || value.isBlank() || "-".equals(value)) {
                return 0L;
            }
            return Long.parseLong(value.replace(",", ""));
        }

        private long num(String s) {
            return (s == null || s.isBlank() || s.equals("-")) ? 0 : Long.parseLong(s.replace(",", ""));
        }

        private BigDecimal dec(String s) {
            return (s == null || s.isBlank() || s.equals("-")) ? null : new BigDecimal(s.replace(",", ""));
        }

        private LocalDate date(String s) {
            return (s == null || s.isBlank()) ? null : LocalDate.parse(s.replace("/", ""), DateTimeFormatter.BASIC_ISO_DATE);
        }

        private Long numOrNull(String s) {
            if (s == null || s.isBlank()) return null;
            try {
                return Long.parseLong(s.replace(",", ""));
            } catch (NumberFormatException e) {
                return null;   // "무액면" 같은 문자 값
            }
        }
    }
}
