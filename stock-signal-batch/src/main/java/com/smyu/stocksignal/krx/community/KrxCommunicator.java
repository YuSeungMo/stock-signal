package com.smyu.stocksignal.krx.community;

import com.smyu.stocksignal.krx.dto.KrxStockInfoDto;
import com.smyu.stocksignal.krx.dto.KrxDailyPriceDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Component
public class KrxCommunicator {
    private static final DateTimeFormatter FMT = DateTimeFormatter.BASIC_ISO_DATE;
    private final RestClient restClient;

    public KrxCommunicator(@Value("${krx.api-key}") String apiKey, @Value("${krx.base-url}") String url) {
        this.restClient = RestClient.builder()
                .baseUrl(url)
                .defaultHeader("AUTH_KEY", apiKey)
                .build();
    }

    public List<KrxDailyPriceDto.Item> fetch(String path, LocalDate date) {
        log.info("Fetching stock info from KRX API: path={}, date={}", path, date);
        KrxDailyPriceDto res = restClient.get()
                .uri(path + "?basDd={d}", date.format(FMT))
                .retrieve()
                .body(KrxDailyPriceDto.class);
        log.info("Fetched {} items from KRX API: path={}, date={}", res == null || res.items() == null ? 0 : res.items().size(), path, date);
        return res == null || res.items() == null ? List.of() : res.items();
    }

    public List<KrxStockInfoDto.Item> fetchStocks(String path, LocalDate date) {
        log.info("Fetching stock info from KRX API: path={}, date={}", path, date);
        KrxStockInfoDto res = restClient.get()
                .uri(path + "?basDd={d}", date.format(FMT))
                .retrieve()
                .body(KrxStockInfoDto.class);
        return res == null || res.getItems() == null ? List.of() : res.getItems();
    }
}
