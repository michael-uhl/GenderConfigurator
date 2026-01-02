package de.gendertransform.api.dto;

import de.gendertransform.domain.model.GenderMode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Request DTO for text transformation.
 * <p>
 * Immutable record containing the text to transform, target gender mode, and optional context.
 * Uses Jakarta Validation for input validation.
 *
 * @param text text to be transformed (required, not blank)
 * @param targetMode gender mode to transform to (required)
 * @param context optional context information for transformation (e.g., "formal", "informal")
 * @param model optional AI model override (e.g., "anthropic/claude-sonnet-4")
 */
public record TransformRequest(
    @NotBlank(message = "Text must not be blank")
    String text,

    @NotNull(message = "Target mode must not be null")
    GenderMode targetMode,

    String context,

    String model
) {
    /**
     * Creates a TransformRequest without model override (for backward compatibility).
     *
     * @param text text to be transformed
     * @param targetMode gender mode to transform to
     * @param context optional context information
     */
    public TransformRequest(String text, GenderMode targetMode, String context) {
        this(text, targetMode, context, null);
    }
}
