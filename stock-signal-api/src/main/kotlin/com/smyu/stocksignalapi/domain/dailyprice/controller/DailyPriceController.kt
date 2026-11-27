package com.smyu.stocksignalapi.domain.dailyprice.controller

import com.smyu.stocksignalapi.domain.dailyprice.service.DailyPriceService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate

@RestController
@RequestMapping("/daily-prices")
class DailyPriceController(
    private val dailyPriceService: DailyPriceService
) {

    @GetMapping()
    fun getDailyPriceByStockId(
        stockName: String,
        tradeStartDate: String,
        tradeEndDate: String
    ) = dailyPriceService.findDailyPriceByStockName(
        stockName = stockName,
        tradeStartDate = LocalDate.parse(tradeStartDate),
        tradeEndDate = LocalDate.parse(tradeEndDate)
    )
}