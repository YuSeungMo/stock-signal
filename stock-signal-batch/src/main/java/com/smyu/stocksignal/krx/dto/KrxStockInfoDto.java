package com.smyu.stocksignal.krx.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.smyu.stocksignal.domain.krx.entity.Stock;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class KrxStockInfoDto {

    @JsonProperty("OutBlock_1")
    private List<Item> items;

    @Getter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Item {
        @JsonProperty("ISU_CD")
        private String standardCode;   // 표준코드
        @JsonProperty("ISU_SRT_CD")
        private String shortCode;      // 단축코드
        @JsonProperty("ISU_NM")
        private String name;           // 종목명
        @JsonProperty("ISU_ABBRV")
        private String shortName;      // 종목약명
        @JsonProperty("ISU_ENG_NM")
        private String englishName;    // 영문명
        @JsonProperty("LIST_DD")
        private String listedDate;     // 상장일
        @JsonProperty("MKT_TP_NM")
        private String market;         // 시장구분
        @JsonProperty("SECUGRP_NM")
        private String securityGroup;  // 증권구분
        @JsonProperty("SECT_TP_NM")
        private String sectionType;    // 소속부
        @JsonProperty("KIND_STKCERT_TP_NM")
        private String stockType;      // 주식종류
        @JsonProperty("PARVAL")
        private String parValue;       // 액면가
        @JsonProperty("LIST_SHRS")
        private String listedShares;   // 상장주식수

        public Stock toEntity() {
            return Stock.builder()
                    .stockCode(shortCode)
                    .standardCode(standardCode)
                    .name(name)
                    .shortName(shortName)
                    .englishName(englishName)
                    .market(market)
                    .securityGroup(securityGroup)
                    .sectionType(sectionType)
                    .stockType(stockType)
                    .listedDate(date(listedDate))
                    .parValue(numOrNull(parValue))
                    .listedShares(numOrNull(listedShares) == null ? 0 : numOrNull(listedShares))
                    .build();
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
