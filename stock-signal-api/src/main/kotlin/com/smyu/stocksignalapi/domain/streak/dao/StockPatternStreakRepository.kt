package com.smyu.stocksignalapi.domain.streak.dao

import com.smyu.stocksignal.domain.pattern.entity.StockPatternStreak
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface StockPatternStreakRepository : JpaRepository<StockPatternStreak, StockPatternStreak.Pk>, StockPatternStreakRepositoryCustom {
    fun findTop10ByOrderByStreakCountDesc(): List<StockPatternStreak>
}