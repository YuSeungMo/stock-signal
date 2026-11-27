package com.smyu.stocksignalapi.domain.dailyprice.controller

import com.smyu.stocksignalapi.test.IntegrationTest
import jakarta.transaction.Transactional
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.ResultActions
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultHandlers.print
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@DisplayName("DailyPrice API 통합 테스트")
class DailyPriceApiIntegrationTest: IntegrationTest() {

    @Test
    @DisplayName("GET /daily-prices 실제 호출")
    fun getDailyPrices() {
        // when
        val result: ResultActions = mockMvc.perform(
            get("/daily-prices")
                .param("stockName", "모아데이타")
                .param("tradeStartDate", "2026-11-15")
                .param("tradeEndDate", "2026-11-15")
                .accept(MediaType.APPLICATION_JSON)
        )

        // then
        result
            .andDo(print())
            .andExpect(status().isOk)
            .andExpect(jsonPath("$").isArray)
        // .andExpect(jsonPath("$[0].ticker").value("005930"))

        // 응답 본문을 직접 꺼내서 확인하고 싶을 때
        val body = result.andReturn().response.getContentAsString(Charsets.UTF_8)
        log.info("응답: {}", body)
    }
}