package com.smyu.stocksignalapi.domain.stock.dao

import com.smyu.stocksignal.domain.krx.entity.Stock
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface StockRepository : JpaRepository<Stock, Long> {
    fun findStockByName(name: String): Stock?
}