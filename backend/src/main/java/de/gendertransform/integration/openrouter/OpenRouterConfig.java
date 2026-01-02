package de.gendertransform.integration.openrouter;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Configuration properties for AI API integration.
 *
 * Supports OpenAI-compatible APIs including Mistral AI and OpenRouter.
 * These properties are bound from application.yml or environment variables
 * with the prefix 'openrouter'.
 *
 * Example configuration for Mistral AI:
 * <pre>
 * openrouter:
 *   api-key: your-mistral-api-key
 *   api-url: https://api.mistral.ai/v1/chat/completions
 *   model: mistral-small-latest
 *   max-tokens: 2048
 *   temperature: 0.3
 * </pre>
 *
 * Example configuration for OpenRouter:
 * <pre>
 * openrouter:
 *   api-key: sk-or-...
 *   api-url: https://openrouter.ai/api/v1/chat/completions
 *   model: anthropic/claude-sonnet-4
 * </pre>
 */
@ConfigurationProperties(prefix = "openrouter")
@Validated
@Data
public class OpenRouterConfig {

    /**
     * API key (required).
     * Set via OPENROUTER_API_KEY environment variable or openrouter.api-key property.
     */
    @NotBlank(message = "API key must be configured")
    private String apiKey;

    /**
     * API endpoint URL.
     * Default: https://api.mistral.ai/v1/chat/completions (Mistral AI)
     */
    @NotBlank
    private String apiUrl = "https://api.mistral.ai/v1/chat/completions";

    /**
     * AI model to use for text transformation.
     * Default: mistral-small-latest (fast and cost-effective for German text)
     */
    @NotBlank
    private String model = "mistral-small-latest";

    /**
     * Maximum tokens in the AI response.
     * Default: 2048
     */
    private int maxTokens = 2048;

    /**
     * Temperature for AI creativity (0.0 = deterministic, 1.0 = creative).
     * Default: 0.3 (low creativity for consistent transformations)
     */
    private double temperature = 0.3;

    /**
     * Timeout for API calls in seconds.
     * Default: 30
     */
    private int timeoutSeconds = 30;

    /**
     * HTTP Referer header for OpenRouter API.
     * Default: https://gendertransform.de
     */
    private String referer = "https://gendertransform.de";
}
