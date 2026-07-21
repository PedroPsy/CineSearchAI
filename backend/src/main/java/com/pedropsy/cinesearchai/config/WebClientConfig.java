package com.pedropsy.cinesearchai.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Objects;

/**
 * Provides a shared WebClient configured for TMDb integration.
 */
@Configuration
public class WebClientConfig {

    @Bean
    public WebClient tmdbWebClient(@Value("${cinesearch.tmdb.base-url}") String baseUrl) {
        return WebClient.builder()
            .baseUrl(Objects.requireNonNull(baseUrl))
                .exchangeStrategies(ExchangeStrategies.builder()
                        .codecs(codecs -> codecs.defaultCodecs().maxInMemorySize(2 * 1024 * 1024))
                        .build())
                .build();
    }
}
