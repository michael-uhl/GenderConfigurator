package de.gendertransform.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Configuration for WebClient used in reactive HTTP calls.
 * <p>
 * Provides a WebClient bean configured for OpenRouter API integration.
 * Increases default memory buffer size to handle larger responses.
 */
@Configuration
public class WebClientConfig {

    /**
     * Creates a WebClient bean for reactive HTTP communication.
     * <p>
     * Configuration:
     * <ul>
     *   <li>Max in-memory size: 16MB (for large AI responses)</li>
     *   <li>No base URL (configured per-request in OpenRouterClient)</li>
     * </ul>
     *
     * @return configured WebClient instance
     */
    @Bean
    public WebClient webClient() {
        return WebClient.builder()
            .codecs(configurer -> configurer.defaultCodecs()
                .maxInMemorySize(16 * 1024 * 1024))
            .build();
    }
}
