package com.smyu.stocksignalapi.modularity

import com.smyu.stocksignalapi.StockSignalApiApplication
import org.junit.jupiter.api.Test
import org.springframework.modulith.core.ApplicationModules
import org.springframework.modulith.docs.Documenter

class ModularityTest {

    private val modules = ApplicationModules.of(StockSignalApiApplication::class.java)

    @Test
    fun `모듈_경계_검증`() {
        modules.forEach { println(it) }   // 인식된 모듈 목록 출력
        modules.verify()
    }

    @Test
    fun `모듈_문서_생성`() {
        Documenter(modules, Documenter.Options.defaults().withOutputFolder("docs/modules"))
            .writeDocumentation()
    }
}