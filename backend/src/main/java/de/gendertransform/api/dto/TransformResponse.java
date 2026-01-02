package de.gendertransform.api.dto;

import de.gendertransform.domain.model.GenderMode;

/**
 * Response DTO for text transformation.
 * <p>
 * Immutable record containing the transformation results including original and transformed text,
 * applied mode, cache status, processing time, and optional nudge information.
 *
 * @param originalText the original input text
 * @param transformedText the transformed text result
 * @param appliedMode the gender mode that was applied
 * @param fromCache whether the result was retrieved from cache
 * @param processingTimeMs processing time in milliseconds
 * @param nudge optional nudge information to guide users toward recommended modes
 */
public record TransformResponse(
    String originalText,
    String transformedText,
    GenderMode appliedMode,
    boolean fromCache,
    long processingTimeMs,
    NudgeInfo nudge
) {

    /**
     * Factory method for creating a response from cached results.
     *
     * @param originalText original input text
     * @param transformedText transformed result
     * @param appliedMode mode that was applied
     * @return response with fromCache=true and processingTimeMs=0
     */
    public static TransformResponse cached(String originalText, String transformedText, GenderMode appliedMode) {
        return new TransformResponse(originalText, transformedText, appliedMode, true, 0L, null);
    }

    /**
     * Factory method for creating a response from fresh transformation.
     *
     * @param originalText original input text
     * @param transformedText transformed result
     * @param appliedMode mode that was applied
     * @param processingTimeMs actual processing time in milliseconds
     * @param nudge optional nudge information
     * @return response with fromCache=false
     */
    public static TransformResponse fresh(String originalText, String transformedText,
                                         GenderMode appliedMode, long processingTimeMs,
                                         NudgeInfo nudge) {
        return new TransformResponse(originalText, transformedText, appliedMode, false, processingTimeMs, nudge);
    }
}
