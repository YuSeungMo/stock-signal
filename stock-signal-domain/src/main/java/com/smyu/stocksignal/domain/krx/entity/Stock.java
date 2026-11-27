package com.smyu.stocksignal.domain.krx.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "stock")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Stock {

    @Id
    @Column(length = 12)
    private String stockCode;

    @Column(length = 12)
    private String standardCode;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(length = 100)
    private String shortName;

    @Column(length = 200)
    private String englishName;

    @Column(length = 20)
    private String market;

    @Column(length = 50)
    private String securityGroup;      // 주권, 부동산투자회사 등

    @Column(length = 50)
    private String sectionType;

    @Column(length = 50)
    private String stockType;          // 보통주, 우선주 등

    private LocalDate listedDate;
    private Long parValue;             // 무액면이면 null
    private long listedShares;
}
