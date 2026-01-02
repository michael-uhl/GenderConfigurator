package de.gendertransform.api.controller;

import de.gendertransform.integration.openrouter.OpenRouterConfig;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/**
 * Test configuration for controller tests.
 * <p>
 * Provides test-specific beans to avoid loading full application context
 * with external dependencies like OpenRouter API.
 */
@TestConfiguration
public class TestConfig {

    /**
     * Provides a test OpenRouterConfig with mock values.
     * <p>
     * This prevents @WebFluxTest from failing due to missing API key configuration.
     *
     * @return OpenRouterConfig with test values
     */
    @Bean
    @Primary
    public OpenRouterConfig testOpenRouterConfig() {
        OpenRouterConfig config = new OpenRouterConfig();
        config.setApiKey("test-api-key");
        config.setApiUrl("https://test.openrouter.ai/api/v1/chat/completions");
        config.setModel("test-model");
        config.setMaxTokens(1024);
        config.setTemperature(0.3);
        config.setTimeoutSeconds(30);
        config.setReferer("https://test.gendertransform.de");
        return config;
    }
}
