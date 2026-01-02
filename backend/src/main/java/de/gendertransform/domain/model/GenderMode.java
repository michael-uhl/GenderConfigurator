package de.gendertransform.domain.model;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Gender transformation modes for German text.
 * <p>
 * Supports 8 different modes from traditional generic masculine to modern intelligent gendering.
 * Each mode has metadata including display name, description, example, and optional separator.
 * <p>
 * The INTELLIGENT mode (Kreutzer system) is the recommended approach, providing three distinct forms
 * for masculine, feminine, and neutral references without overloading the generic masculine.
 *
 * @see <a href="https://egon-w-kreutzer.de/intelligentes-gendern">Intelligentes Gendern</a>
 */
public enum GenderMode {

    /**
     * No transformation - plugin inactive, text remains unchanged.
     */
    NULLMODUS(
        "Keine Änderung",
        "Plugin inaktiv, Text bleibt unverändert",
        "—",
        null
    ),

    /**
     * Generic masculine - traditional masculine base form.
     */
    GENERISCH_MASKULIN(
        "Generisches Maskulinum",
        "Traditionelle maskuline Grundform",
        "Lehrer",
        null
    ),

    /**
     * Long form - both forms written out (dual notation).
     */
    LANGFORM(
        "Langform",
        "Beidnennung ausgeschrieben",
        "Lehrerinnen und Lehrer",
        null
    ),

    /**
     * Binnen-I - capital I as gender marker.
     */
    BINNEN_I(
        "Binnen-I",
        "Großes I als Marker",
        "LehrerInnen",
        "I"
    ),

    /**
     * Glottal stop - apostrophe as separator.
     */
    GLOTTISSCHLAG(
        "Glottisschlag",
        "Apostroph als Trenner",
        "Lehrer'innen",
        "'"
    ),

    /**
     * Gender star - asterisk as separator.
     */
    GENDER_STERN(
        "Genderstern",
        "Asterisk als Trenner",
        "Lehrer*innen",
        "*"
    ),

    /**
     * Gender colon - colon as separator.
     */
    GENDER_DOPPELPUNKT(
        "Gender-Doppelpunkt",
        "Doppelpunkt als Trenner",
        "Lehrer:innen",
        ":"
    ),

    /**
     * Intelligent gendering - Kreutzer system with three distinct forms.
     * <p>
     * This is the RECOMMENDED mode. Creates three forms instead of overloading generic masculine:
     * <ul>
     * <li>Masculine: Lehrerer (new distinct form)</li>
     * <li>Feminine: Lehrerin (traditional feminine)</li>
     * <li>Neutral: Lehrer (base form for unknown/irrelevant/mixed gender)</li>
     * </ul>
     */
    INTELLIGENT(
        "Intelligentes Gendern",
        "Kreutzer-System mit drei Formen",
        "Lehrerer/Lehrerin/Lehrer",
        null
    ),

    /**
     * Female only - always use feminine forms regardless of actual gender.
     * <p>
     * Example: "Dieser Mann ist Lehrerin. Er erklärte den Stoff sehr gut."
     */
    NUR_WEIBLICH(
        "Nur weiblich",
        "Nur weibliche Formen",
        "Dieser Mann ist Lehrerin.",
        null
    ),

    /**
     * Male only - always use masculine forms regardless of actual gender.
     * <p>
     * Example: "Diese Frau ist Lehrer. Sie erklärte den Stoff sehr gut."
     */
    NUR_MAENNLICH(
        "Nur männlich",
        "Nur männliche Formen",
        "Diese Frau ist Lehrer.",
        null
    ),

    /**
     * Forced female - ALL person references in feminine form, ignoring context completely.
     * <p>
     * Unlike NUR_WEIBLICH, this mode does not analyze context at all.
     * Example: "Die Lehrerin erklärte..." (regardless of any context)
     */
    ERZWUNGEN_WEIBLICH(
        "Erzwungen weiblich",
        "Alle Formen weiblich, ohne Kontextanalyse",
        "Die Lehrerin (immer)",
        null
    ),

    /**
     * Forced male - ALL person references in masculine form, ignoring context completely.
     * <p>
     * Unlike NUR_MAENNLICH, this mode does not analyze context at all.
     * Example: "Der Lehrer erklärte..." (regardless of any context)
     */
    ERZWUNGEN_MAENNLICH(
        "Erzwungen männlich",
        "Alle Formen männlich, ohne Kontextanalyse",
        "Der Lehrer (immer)",
        null
    );

    private final String displayName;
    private final String description;
    private final String example;
    private final String separator;

    /**
     * Constructor for GenderMode enum values.
     *
     * @param displayName user-facing German display name
     * @param description German description of the mode
     * @param example example transformation result
     * @param separator separator character/string used in this mode (null if not applicable)
     */
    GenderMode(String displayName, String description, String example, String separator) {
        this.displayName = displayName;
        this.description = description;
        this.example = example;
        this.separator = separator;
    }

    /**
     * Gets the user-facing display name in German.
     *
     * @return German display name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Gets the description of this gender mode in German.
     *
     * @return German description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Gets an example transformation result for this mode.
     *
     * @return example text
     */
    public String getExample() {
        return example;
    }

    /**
     * Gets the separator character/string used in this mode.
     *
     * @return separator string, or null if this mode doesn't use a separator
     */
    public String getSeparator() {
        return separator;
    }

    /**
     * Checks if this mode is active (performs transformations).
     * Only NULLMODUS is inactive.
     *
     * @return true if active, false if inactive (NULLMODUS)
     */
    public boolean isActive() {
        return this != NULLMODUS;
    }

    /**
     * Checks if this mode is the recommended approach.
     * Only INTELLIGENT mode is recommended.
     *
     * @return true if this is the recommended mode (INTELLIGENT)
     */
    public boolean isRecommended() {
        return this == INTELLIGENT;
    }

    /**
     * Parses a string to a GenderMode enum value.
     * <p>
     * Case-insensitive matching. Trims leading and trailing whitespace.
     *
     * @param value string representation of the mode (can be null)
     * @return Optional containing the parsed GenderMode, or empty if not found/invalid
     */
    public static Optional<GenderMode> fromString(String value) {
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }

        String trimmed = value.trim();

        return Arrays.stream(values())
            .filter(mode -> mode.name().equalsIgnoreCase(trimmed))
            .findFirst();
    }

    /**
     * Gets all active gender modes (excludes NULLMODUS).
     * <p>
     * Returns an unmodifiable list of all modes that perform transformations.
     *
     * @return unmodifiable list of active modes
     */
    public static List<GenderMode> getAllActive() {
        return Arrays.stream(values())
            .filter(GenderMode::isActive)
            .toList();
    }
}
