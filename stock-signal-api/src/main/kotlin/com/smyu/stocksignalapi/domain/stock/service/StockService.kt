package com.smyu.stocksignalapi.domain.stock.service

import com.smyu.stocksignalapi.domain.stock.dao.StockRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class StockService (
    private val stockRepository: StockRepository
) {

    fun findStockByName(name: String) = stockRepository.findStockByName(name)
}