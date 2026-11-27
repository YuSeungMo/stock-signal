package com.smyu.stocksignalapi.domain.dailyprice.service

import com.smyu.stocksignalapi.domain.dailyprice.dao.DailyPriceRepository
import com.smyu.stocksignalapi.domain.dailyprice.dto.DailyPriceDto
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Service
@Transactional(readOnly = true)
class DailyPriceService(
    private val dailyPriceRepository: DailyPriceRepository
) {
    fun findDailyPriceByStockName(
        stockName: String,
        tradeStartDate: LocalDate,
        tradeEndDate: LocalDate
    ) = dailyPriceRepository.findByStockNameAndTradeDateBetweenOrderByTradeDateAsc(
        stockName = stockName,
        startDate = tradeStartDate,
        endDate = tradeEndDate
    ).stream().map { DailyPriceDto.from(it) }
}