package de.gendertransform.domain.service;

import de.gendertransform.domain.model.GenderMode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

/**
 * Service for rule-based text transformations.
 * <p>
 * Provides simple dictionary-based transformations for common terms.
 * Currently conservative - delegates most transformations to AI for better quality.
 * <p>
 * Future enhancements may include:
 * - Pattern-based transformations
 * - Morphological analysis
 * - Expanded dictionary
 */
@Service
@Slf4j
public class RuleEngineService {

    /**
     * Dictionary for simple rule-based transformations.
     * <p>
     * Maps source text to target transformations by gender mode.
     * Currently minimal to ensure AI handles complex cases.
     */
    private static final Map<String, Map<GenderMode, String>> DICTIONARY = Map.of(
        "Lehrer*innen", Map.of(
            GenderMode.GENERISCH_MASKULIN, "Lehrer",
            GenderMode.LANGFORM, "Lehrerinnen und Lehrer",
            GenderMode.BINNEN_I, "LehrerInnen"
        ),
        "Schüler*innen", Map.of(
            GenderMode.GENERISCH_MASKULIN, "Schüler",
            GenderMode.LANGFORM, "Schülerinnen und Schüler",
            GenderMode.BINNEN_I, "SchülerInnen"
        )
    );

    /**
     * Checks if this service can handle the transformation.
     * <p>
     * Conservative approach: Returns false for most cases to delegate to AI.
     * Only returns true if text is in dictionary and target mode is supported.
     *
     * @param text the text to transform
     * @param targetMode the target gender mode
     * @return true if can handle, false otherwise
     */
    public boolean canHandle(String text, GenderMode targetMode) {
        // Conservative approach: delegate complex cases to AI
        // Could be enhanced in future with pattern matching, etc.
        if (text == null || text.isBlank()) {
            return false;
        }

        // For now, return false to always use AI
        // This ensures high quality transformations
        return false;
    }

    /**
     * Transforms text using rule-based dictionary.
     * <p>
     * Returns empty if text is not in dictionary or mode is not supported.
     *
     * @param text the text to transform
     * @param targetMode the target gender mode
     * @return Optional containing transformed text, or empty if not available
     */
    public Optional<String> transform(String text, GenderMode targetMode) {
        if (!canHandle(text, targetMode)) {
            return Optional.empty();
        }

        // Conservative: currently returns empty to delegate to AI
        // Dictionary lookups could be implemented here in future
        return Optional.empty();
    }

    /**
     * Checks if a word is in the dictionary.
     * <p>
     * Helper method for future dictionary-based transformations.
     *
     * @param word the word to check
     * @return true if word exists in dictionary
     */
    private boolean isInDictionary(String word) {
        return DICTIONARY.containsKey(word);
    }

    /**
     * Gets transformation from dictionary.
     * <p>
     * Helper method for future dictionary-based transformations.
     *
     * @param word the word to look up
     * @param mode the target gender mode
     * @return Optional containing transformation, or empty if not found
     */
    private Optional<String> getDictionaryTransformation(String word, GenderMode mode) {
        return Optional.ofNullable(DICTIONARY.get(word))
            .map(modeMap -> modeMap.get(mode));
    }
}
