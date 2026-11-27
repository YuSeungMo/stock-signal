package com.smyu.stocksignalapi.domain.streak.dto

import java.time.LocalDate

data class StreakRankResponse(
    val stockCode: String,
    val stockName: String?,
    val market: String?,
    val streakCount: Int,
    val lastTradeDate: LocalDate,
)
