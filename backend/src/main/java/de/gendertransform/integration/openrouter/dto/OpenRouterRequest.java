package de.gendertransform.integration.openrouter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Request record for OpenRouter API chat completions endpoint.
 * <p>
 * This is a STUB implementation - tests are written first (TDD approach).
 * <p>
 * Represents the JSON structure expected by OpenRouter's /chat/completions endpoint.
 * Follows OpenAI's chat completion API format.
 *
 * @param model the AI model identifier (e.g., "anthropic/claude-sonnet-4")
 * @param messages list of chat messages (system, user, assistant)
 * @param maxTokens maximum tokens in the response
 * @param temperature creativity setting (0.0-1.0)
 */
public record OpenRouterRequest(
    String model,
    List<Message> messages,
    @JsonProperty("max_tokens") Integer maxTokens,
    Double temperature
) {

    /**
     * Single message in the chat conversation.
     *
     * @param role the message role (system, user, assistant)
     * @param content the message content
     */
    public record Message(
        String role,
        String content
    ) {
        /**
         * Creates a system message with instructions for the AI.
         *
         * @param content the system instructions
         * @return a Message with role "system"
         */
        public static Message system(String content) {
            return new Message("system", content);
        }

        /**
         * Creates a user message with the text to transform.
         *
         * @param content the user's text
         * @return a Message with role "user"
         */
        public static Message user(String content) {
            return new Message("user", content);
        }
    }
}
