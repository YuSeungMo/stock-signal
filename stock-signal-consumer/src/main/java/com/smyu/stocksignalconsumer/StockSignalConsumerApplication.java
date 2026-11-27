package com.smyu.stocksignalconsumer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.kafka.annotation.EnableKafka;

@EnableKafka
@EntityScan("com.smyu.stocksignal.domain")
@SpringBootApplication
public class StockSignalConsumerApplication {

    public static void main(String[] args) {
        SpringApplication.run(StockSignalConsumerApplication.class, args);
    }

}
