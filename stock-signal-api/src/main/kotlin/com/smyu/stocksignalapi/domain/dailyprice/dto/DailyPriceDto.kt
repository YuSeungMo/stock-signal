package com.smyu.stocksignalapi.domain.dailyprice.dto

import com.smyu.stocksignal.domain.krx.entity.DailyPrice
import java.math.BigDecimal
import java.time.LocalDate

data class DailyPriceDto(
    val stockCode: String,
    val tradeDate: LocalDate,
    val stockName: String?,
    val market: String?,
    val sectionType: String?,
    val closePrice: Long,
    val priceChange: Long?,
    val changeRate: BigDecimal?,
    val openPrice: Long,
    val highPrice: Long,
    val lowPrice: Long,
    val volume: Long,
    val tradeValue: Long?,
    val marketCap: Long?,
    val listedShares: Long?,
) {
    companion object {
        fun from(p: DailyPrice) = DailyPriceDto(
            stockCode = p.stockCode,
            tradeDate = p.tradeDate,
            stockName = p.stockName,
            market = p.market,
            sectionType = p.sectionType,
            closePrice = p.closePrice,
            priceChange = p.priceChange,
            changeRate = p.changeRate,
            openPrice = p.openPrice,
            highPrice = p.highPrice,
            lowPrice = p.lowPrice,
            volume = p.volume,
            tradeValue = p.tradeValue,
            marketCap = p.marketCap,
            listedShares = p.listedShares,
        )
    }
}