package de.gendertransform.integration.openrouter.dto;

import java.util.List;

/**
 * Response record for OpenRouter API chat completions endpoint.
 * <p>
 * This is a STUB implementation - tests are written first (TDD approach).
 * <p>
 * Represents the JSON structure returned by OpenRouter's /chat/completions endpoint.
 * Follows OpenAI's chat completion API response format.
 *
 * @param id unique identifier for this completion
 * @param choices list of completion choices (usually one)
 * @param usage token usage information (optional)
 */
public record OpenRouterResponse(
    String id,
    List<Choice> choices,
    Usage usage
) {

    /**
     * A single completion choice.
     *
     * @param index the index of this choice
     * @param message the assistant's response message
     * @param finishReason reason for completion (e.g., "stop", "length")
     */
    public record Choice(
        Integer index,
        Message message,
        String finishReason
    ) {}

    /**
     * Message in a completion choice.
     *
     * @param role the message role (typically "assistant")
     * @param content the message content
     */
    public record Message(
        String role,
        String content
    ) {}

    /**
     * Token usage statistics.
     *
     * @param promptTokens tokens used in the prompt
     * @param completionTokens tokens used in the completion
     * @param totalTokens total tokens used
     */
    public record Usage(
        Integer promptTokens,
        Integer completionTokens,
        Integer totalTokens
    ) {}
}
