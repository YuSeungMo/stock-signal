package com.smyu.stocksignal.krx.service;

import com.smyu.stocksignal.krx.community.KrxCommunicator;
import com.smyu.stocksignal.krx.constant.KrxApiEnum;
import com.smyu.stocksignal.krx.dao.DailyPriceBulkRepository;
import com.smyu.stocksignal.krx.dao.DailyPriceRepository;
import com.smyu.stocksignal.krx.dto.KrxStockInfoDto;
import com.smyu.stocksignal.krx.dao.StockBulkRepository;
import com.smyu.stocksignal.krx.dto.KrxDailyPriceDto;
import com.smyu.stocksignal.domain.krx.entity.DailyPrice;
import com.smyu.stocksignal.domain.krx.entity.Stock;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DailyPriceService {
    private final KrxCommunicator krxCommunicator;
    private final DailyPriceRepository dailyPriceRepository;
    private final DailyPriceBulkRepository dailyPriceBulkRepository;
    private final StockBulkRepository stockBulkRepository;

    @Transactional
    public List<KrxStockInfoDto.Item> collect(LocalDate date) {
        List<KrxStockInfoDto.Item> items = fetchStockInfo(KrxApiEnum.KSQ_ISU_BASE_INFO, date);
        fetchStockInfo(KrxApiEnum.STK_ISU_BASE_INFO, date);

        fetchDailyPrice(KrxApiEnum.KSQ_BYDD_TRD, date);
        List<KrxDailyPriceDto.Item> stkFetch = fetchDailyPrice(KrxApiEnum.STK_BYDD_TRD, date);

        return items;
    }

    private List<KrxStockInfoDto.Item> fetchStockInfo(KrxApiEnum krxApiEnum, LocalDate date) {
        List<KrxStockInfoDto.Item> ksqFetch = krxCommunicator.fetchStocks(krxApiEnum.getUrl(), date);

        List<Stock> ksqPrices = ksqFetch.stream()
                .map(i -> toEntity(i))
                .toList();
        stockBulkRepository.upsertAll(ksqPrices, 1000);

        return ksqFetch;
    }

    private List<KrxDailyPriceDto.Item> fetchDailyPrice(KrxApiEnum krxApiEnum, LocalDate date) {
        List<KrxDailyPriceDto.Item> ksqFetch = krxCommunicator.fetch(krxApiEnum.getUrl(), date);

        List<DailyPrice> ksqPrices = ksqFetch.stream()
                .map(i -> toEntity(i, date))
                .toList();
        dailyPriceBulkRepository.upsertAll(ksqPrices, 1000);

        return ksqFetch;
    }

    private Stock toEntity(KrxStockInfoDto.Item i) {
        return Stock.builder()
                .stockCode(i.getShortCode())
                .standardCode(i.getStandardCode())
                .name(i.getName())
                .shortName(i.getShortName())
                .englishName(i.getEnglishName())
                .market(i.getMarket())
                .securityGroup(i.getSecurityGroup())
                .sectionType(i.getSectionType())
                .stockType(i.getStockType())
                .listedDate(date(i.getListedDate()))
                .parValue(numOrNull(i.getParValue()))
                .listedShares(numOrNull(i.getListedShares()) == null ? 0 : numOrNull(i.getListedShares()))
                .build();
    }

    private DailyPrice toEntity(KrxDailyPriceDto.Item item, LocalDate date) {
        return DailyPrice.builder()
                .stockCode(item.code()).tradeDate(date)
                .stockName(item.name()).market(item.market())
                .openPrice(num(item.open())).highPrice(num(item.high()))
                .lowPrice(num(item.low())).closePrice(num(item.close()))
                .volume(num(item.volume())).tradeValue(num(item.tradeValue()))
                .changeRate(dec(item.changeRate())).marketCap(num(item.marketCap()))
                .sectionType(item.sectionType())
                .priceChange(num(item.priceChange()))
                .listedShares(num(item.listedShares()))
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