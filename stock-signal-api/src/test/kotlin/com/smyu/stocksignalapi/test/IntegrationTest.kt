package com.smyu.stocksignalapi.test

import com.smyu.stocksignalapi.StockSignalApiApplication
import com.smyu.stocksignalapi.domain.dailyprice.controller.DailyPriceApiIntegrationTest
import org.junit.jupiter.api.Disabled
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.context.annotation.Import
import org.springframework.test.web.servlet.MockMvc
import org.springframework.transaction.annotation.Transactional

@SpringBootTest(classes = [StockSignalApiApplication::class])
@AutoConfigureMockMvc
@Import
@Transactional
@Disabled
class IntegrationTest {

    companion object {
        val log = LoggerFactory.getLogger(DailyPriceApiIntegrationTest::class.java)
    }

    @Autowired
    lateinit var mockMvc: MockMvc
}