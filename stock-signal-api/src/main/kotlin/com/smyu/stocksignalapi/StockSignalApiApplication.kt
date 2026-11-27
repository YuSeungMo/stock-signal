package com.smyu.stocksignalapi

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.persistence.autoconfigure.EntityScan
import org.springframework.boot.runApplication
import org.springframework.data.jpa.repository.config.EnableJpaRepositories

@SpringBootApplication
@EntityScan(basePackages = ["com.smyu.stocksignal.domain"])
//@EnableJpaRepositories(basePackages = ["com.smyu.stocksignal", "com.smyu.stocksignalapi"])
class StockSignalApiApplication

fun main(args: Array<String>) {
    runApplication<StockSignalApiApplication>(*args)
}
