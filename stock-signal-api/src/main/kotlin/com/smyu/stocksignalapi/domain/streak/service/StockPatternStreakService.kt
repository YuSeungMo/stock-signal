package com.smyu.stocksignalapi.domain.streak.service

import com.smyu.stocksignal.domain.pattern.constant.PatternType
import com.smyu.stocksignalapi.domain.streak.dao.StockPatternStreakRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class StockPatternStreakService(
    private val StockPatternStreakRepository: StockPatternStreakRepository,
) {
    fun getTop10Streaks() = StockPatternStreakRepository.findTop10ByStreakCount(PatternType.FIVE_DAY_DECLINE)
}