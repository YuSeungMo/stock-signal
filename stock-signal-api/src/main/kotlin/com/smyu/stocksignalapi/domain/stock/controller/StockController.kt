package com.smyu.stocksignalapi.domain.stock.controller

import com.smyu.stocksignalapi.domain.stock.service.StockService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/stocks")
class StockController(
    private val stockService: StockService
) {
    @GetMapping("")
    fun getStockByName(name: String) = stockService.findStockByName(name)

}