package com.smyu.stocksignal.krx.controller;

import com.smyu.stocksignal.krx.dto.KrxStockInfoDto;
import com.smyu.stocksignal.krx.service.DailyPriceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class DailyPriceController {
    private final DailyPriceService dailyPriceService;

    @PostMapping("/collect")
    public List<KrxStockInfoDto.Item> collect(@RequestParam LocalDate date) {
        return dailyPriceService.collect(date);
    }
}
