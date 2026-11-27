package com.smyu.stocksignalapi.domain.streak.dao

import com.querydsl.core.types.Projections
import com.querydsl.jpa.JPAExpressions
import com.querydsl.jpa.impl.JPAQueryFactory
import com.smyu.stocksignal.domain.krx.entity.QStock
import com.smyu.stocksignal.domain.pattern.constant.PatternType
import com.smyu.stocksignal.domain.pattern.entity.QStockPatternStreak
import com.smyu.stocksignalapi.domain.streak.dto.StreakRankResponse
import org.springframework.stereotype.Repository

@Repository
class StockPatternStreakRepositoryCustomImpl(
    private val queryFactory: JPAQueryFactory,
): StockPatternStreakRepositoryCustom {
    private val streak = QStockPatternStreak.stockPatternStreak
    private val stock = QStock.stock

    override fun findTop10ByStreakCount(patternType: PatternType): List<StreakRankResponse> =
        queryFactory
            .select(
                Projections.constructor(
                    StreakRankResponse::class.java,
                    streak.stockCode,
                    stock.name,
                    stock.market,
                    streak.streakCount,
                    streak.lastTradeDate,
                )
            )
            .from(streak)
            .join(stock).on(stock.stockCode.eq(streak.stockCode))
            .where(
                streak.patternType.eq(patternType),
                streak.lastTradeDate.eq(latestTradeDate()),
            )
            .orderBy(streak.streakCount.desc(), streak.stockCode.asc())
            .limit(10)
            .fetch()

    private fun latestTradeDate() =
        JPAExpressions.select(streak.lastTradeDate.max())
            .from(streak)
}