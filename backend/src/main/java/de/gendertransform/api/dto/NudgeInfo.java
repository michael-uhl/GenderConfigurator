package de.gendertransform.api.dto;

import de.gendertransform.domain.model.GenderMode;

/**
 * Nudge information DTO to guide users toward recommended modes.
 * <p>
 * Immutable record containing a message, suggested mode, and learn-more URL.
 * Used to gently encourage users to try the INTELLIGENT gender mode.
 *
 * @param message German message explaining the suggestion
 * @param suggestedMode the recommended gender mode
 * @param learnMoreUrl URL to learn more about the suggested mode
 */
public record NudgeInfo(
    String message,
    GenderMode suggestedMode,
    String learnMoreUrl
) {

    /**
     * Factory method for creating a standard nudge toward INTELLIGENT mode.
     * <p>
     * Returns a pre-configured nudge recommending the Kreutzer intelligent gendering system.
     *
     * @return NudgeInfo for INTELLIGENT mode with standard message and learn-more URL
     */
    public static NudgeInfo forIntelligentMode() {
        return new NudgeInfo(
            "Tipp: Das intelligente Gendern nach Kreutzer bietet eine elegante Alternative ohne Sonderzeichen.",
            GenderMode.INTELLIGENT,
            "https://egon-w-kreutzer.de/intelligentes-gendern"
        );
    }
}
