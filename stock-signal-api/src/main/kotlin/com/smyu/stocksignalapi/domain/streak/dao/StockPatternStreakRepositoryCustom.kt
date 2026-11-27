package com.smyu.stocksignalapi.domain.streak.dao

import com.smyu.stocksignal.domain.pattern.constant.PatternType
import com.smyu.stocksignalapi.domain.streak.dto.StreakRankResponse


interface StockPatternStreakRepositoryCustom {
    fun findTop10ByStreakCount(patternType: PatternType): List<StreakRankResponse>
}