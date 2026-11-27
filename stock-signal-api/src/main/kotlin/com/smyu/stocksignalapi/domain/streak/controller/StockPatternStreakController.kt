package com.smyu.stocksignalapi.domain.streak.controller

import com.smyu.stocksignalapi.domain.streak.service.StockPatternStreakService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/streaks")
class StockPatternStreakController(
    private val stockPatternStreakService: StockPatternStreakService
) {

    @GetMapping("/top10")
    fun getTop10Streaks() = stockPatternStreakService.getTop10Streaks();

}