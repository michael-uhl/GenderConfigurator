package de.gendertransform.integration.openrouter;

import de.gendertransform.api.exception.TransformException;
import de.gendertransform.domain.model.GenderMode;
import de.gendertransform.integration.openrouter.dto.OpenRouterRequest;
import de.gendertransform.integration.openrouter.dto.OpenRouterResponse;
import de.gendertransform.integration.prompt.PromptBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.codec.DecodingException;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeoutException;

/**
 * Client for OpenRouter API integration.
 * <p>
 * Handles HTTP communication with OpenRouter's chat completions API for AI-powered
 * text transformation. Uses WebClient for non-blocking reactive HTTP calls.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OpenRouterClient {

    private final WebClient webClient;
    private final OpenRouterConfig config;
    private final PromptBuilder promptBuilder;

    /**
     * Transforms text to the specified gender mode using OpenRouter API.
     * <p>
     * Uses the default model from configuration.
     *
     * @param text the text to transform (can be null or empty)
     * @param mode the target gender mode (must not be NULLMODUS)
     * @param context optional context information (e.g., "formal", "informell")
     * @return Mono emitting the transformed text
     * @throws de.gendertransform.api.exception.TransformException if transformation fails
     */
    public Mono<String> transform(String text, GenderMode mode, String context) {
        return transform(text, mode, context, null);
    }

    /**
     * Transforms text to the specified gender mode using OpenRouter API with optional model override.
     * <p>
     * This method:
     * <ul>
     *   <li>Builds system and user prompts using PromptBuilder</li>
     *   <li>Sends HTTP POST request to OpenRouter API</li>
     *   <li>Sets Authorization header with API key</li>
     *   <li>Sets HTTP-Referer header</li>
     *   <li>Applies timeout from config</li>
     *   <li>Extracts transformed text from response</li>
     *   <li>Handles errors and maps to TransformException</li>
     * </ul>
     *
     * @param text the text to transform (can be null or empty)
     * @param mode the target gender mode (must not be NULLMODUS)
     * @param context optional context information (e.g., "formal", "informell")
     * @param modelOverride optional model to use instead of configured default
     * @return Mono emitting the transformed text
     * @throws de.gendertransform.api.exception.TransformException if transformation fails
     */
    public Mono<String> transform(String text, GenderMode mode, String context, String modelOverride) {
        var systemPrompt = promptBuilder.buildSystemPrompt(mode);
        var userPrompt = promptBuilder.buildUserPrompt(text, context);

        String effectiveModel = (modelOverride != null && !modelOverride.isBlank())
            ? modelOverride
            : config.getModel();

        log.debug("Using model: {}", effectiveModel);

        var request = new OpenRouterRequest(
            effectiveModel,
            List.of(
                new OpenRouterRequest.Message("system", systemPrompt),
                new OpenRouterRequest.Message("user", userPrompt)
            ),
            config.getMaxTokens(),
            config.getTemperature()
        );

        return webClient.post()
            .uri(config.getApiUrl())
            .header("Authorization", "Bearer " + config.getApiKey())
            .header("HTTP-Referer", config.getReferer())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .retrieve()
            .onStatus(status -> status.value() == 401,
                response -> Mono.error(new TransformException(
                    "API authentication failed: Invalid API key",
                    TransformException.ErrorCode.AI_SERVICE_ERROR)))
            .onStatus(status -> status.value() == 429,
                response -> Mono.error(new TransformException(
                    "Rate limit exceeded. Please try again later.",
                    TransformException.ErrorCode.RATE_LIMIT_EXCEEDED)))
            .onStatus(HttpStatusCode::is5xxServerError,
                response -> Mono.error(new TransformException(
                    "AI service error: Server returned " + response.statusCode(),
                    TransformException.ErrorCode.AI_SERVICE_ERROR)))
            .bodyToMono(OpenRouterResponse.class)
            .timeout(Duration.ofSeconds(config.getTimeoutSeconds()))
            .onErrorMap(TimeoutException.class, e -> new TransformException(
                "Request timeout after " + config.getTimeoutSeconds() + " seconds",
                TransformException.ErrorCode.TIMEOUT, e))
            .onErrorMap(DecodingException.class, e -> new TransformException(
                "Invalid JSON response from AI service",
                TransformException.ErrorCode.AI_SERVICE_ERROR, e))
            .map(this::extractContent)
            .doOnError(e -> log.error("OpenRouter call failed", e));
    }

    /**
     * Extracts the transformed content from the OpenRouter API response.
     *
     * @param response the OpenRouter API response
     * @return the transformed text content
     * @throws TransformException if response is invalid or empty
     */
    private String extractContent(OpenRouterResponse response) {
        if (response == null || response.choices() == null || response.choices().isEmpty()) {
            throw new TransformException("Empty response from AI service",
                TransformException.ErrorCode.AI_SERVICE_ERROR);
        }
        var content = response.choices().get(0).message().content();
        if (content == null) {
            throw new TransformException("No content in AI response",
                TransformException.ErrorCode.AI_SERVICE_ERROR);
        }
        return content;
    }
}
