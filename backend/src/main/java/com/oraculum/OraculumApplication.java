package com.oraculum;

import com.oraculum.config.PredictionProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableConfigurationProperties(PredictionProperties.class)
@EnableScheduling
public class OraculumApplication {

    public static void main(String[] args) {
        SpringApplication.run(OraculumApplication.class, args);
    }
}
