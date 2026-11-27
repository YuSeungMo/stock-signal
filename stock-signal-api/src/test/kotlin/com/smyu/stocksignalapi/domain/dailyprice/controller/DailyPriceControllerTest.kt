package com.smyu.stocksignalapi.domain.dailyprice.controller

import com.smyu.stocksignalapi.domain.dailyprice.service.DailyPriceService
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.mockito.BDDMockito.given
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import java.time.LocalDate
import java.util.stream.Stream

@WebMvcTest(DailyPriceController::class)
@DisplayName("DailyPrice API")
class DailyPriceControllerTest {

    companion object {
        private val log = LoggerFactory.getLogger(DailyPriceControllerTest::class.java)
    }

    @Autowired
    lateinit var mockMvc: MockMvc

    @MockitoBean
    lateinit var dailyPriceService: DailyPriceService

    @DisplayName("DailyPrice API 테스트")
    @Test
    fun testDailyPriceApi() {
        // given: 서비스가 반환할 값 지정 (실제 메서드명/반환 타입에 맞게 수정)
        given(
            dailyPriceService.findDailyPriceByStockName(
                "모아데이타",
                LocalDate.now(),
                LocalDate.now()
            )
        ).willReturn(Stream.empty())

        // when & then
        mockMvc.get("/daily-prices") {
            param("stockName", "모아데이타")
            param("tradeStartDate", "2026-11-15")
            param("tradeEndDate", "2026-11-15")
        }.andExpect {
            status { isOk() }
            content { contentTypeCompatibleWith("application/json") }
            // jsonPath("$[0].ticker") { value("005930") }
        }.andDo {
            print()
        }

        log.info("DailyPrice API 테스트 실행")
    }

}