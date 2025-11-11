package com.example.crawler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync   //spring异步功能
@SpringBootApplication
public class HealthDataSystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(HealthDataSystemApplication.class, args);
    }
}
