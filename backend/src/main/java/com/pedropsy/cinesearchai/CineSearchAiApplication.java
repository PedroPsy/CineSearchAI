package com.pedropsy.cinesearchai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Application entry point for the CineSearch AI backend.
 */
@EnableAsync
@EnableCaching
@EnableJpaAuditing
@SpringBootApplication
public class CineSearchAiApplication {

    public static void main(String[] args) {
        SpringApplication.run(CineSearchAiApplication.class, args);
    }
}
