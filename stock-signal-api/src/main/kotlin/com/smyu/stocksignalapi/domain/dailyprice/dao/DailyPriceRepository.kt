package com.smyu.stocksignalapi.domain.dailyprice.dao

import com.smyu.stocksignal.domain.krx.entity.DailyPrice
import com.smyu.stocksignal.domain.krx.entity.DailyPriceId
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
interface DailyPriceRepository : JpaRepository<DailyPrice, DailyPriceId> {
    fun findByStockNameAndTradeDateBetweenOrderByTradeDateAsc(
        stockName: String,
        startDate: LocalDate,
        endDate: LocalDate,
    ): List<DailyPrice>
}