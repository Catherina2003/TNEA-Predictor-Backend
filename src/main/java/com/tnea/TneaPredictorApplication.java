package com.tnea;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TneaPredictorApplication {
    public static void main(String[] args) {
        SpringApplication.run(TneaPredictorApplication.class, args);
    }
}