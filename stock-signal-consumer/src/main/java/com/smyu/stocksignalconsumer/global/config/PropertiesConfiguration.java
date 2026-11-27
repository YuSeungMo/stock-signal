package com.smyu.stocksignalconsumer.global.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Configuration
@PropertySource(ignoreResourceNotFound = true,
        value = {
                "classpath:application-data.yaml",
                "classpath:application-data-${spring.profiles.active}.yaml"
        }, factory = YamlPropertySourceFactory.class)
public class PropertiesConfiguration {
}