package com.smyu.stocksignal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class StockSignalBatchApplication {

    public static void main(String[] args) {
        SpringApplication.run(StockSignalBatchApplication.class, args);
    }

}
