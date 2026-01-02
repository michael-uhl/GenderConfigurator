package de.gendertransform.api.dto;

import de.gendertransform.domain.model.GenderMode;

/**
 * Gender mode metadata DTO for the GET /modes endpoint.
 * <p>
 * Immutable record providing user-facing information about a gender mode,
 * including its name, display name, description, example, and recommendation status.
 *
 * @param name enum constant name (e.g., "INTELLIGENT")
 * @param displayName German display name for UI
 * @param description German description of the mode
 * @param example example transformation result
 * @param recommended whether this mode is recommended
 */
public record GenderModeInfo(
    String name,
    String displayName,
    String description,
    String example,
    boolean recommended
) {

    /**
     * Factory method to create GenderModeInfo from a GenderMode enum.
     * <p>
     * Maps the enum's metadata to a DTO suitable for API responses.
     *
     * @param mode the GenderMode enum value
     * @return GenderModeInfo DTO with mapped values
     */
    public static GenderModeInfo from(GenderMode mode) {
        return new GenderModeInfo(
            mode.name(),
            mode.getDisplayName(),
            mode.getDescription(),
            mode.getExample(),
            mode.isRecommended()
        );
    }
}
