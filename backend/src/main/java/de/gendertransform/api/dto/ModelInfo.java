package de.gendertransform.api.dto;

/**
 * DTO representing an AI model available for text transformation.
 *
 * @param id unique model identifier (e.g., "anthropic/claude-sonnet-4")
 * @param name human-readable display name (e.g., "Claude Sonnet 4")
 * @param description brief description of the model
 */
public record ModelInfo(
    String id,
    String name,
    String description
) {
}
