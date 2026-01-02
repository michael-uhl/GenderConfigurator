package de.gendertransform.domain.service;

import de.gendertransform.domain.model.GenderMode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for RuleEngineService.
 * <p>
 * Tests cover:
 * - canHandle method for various text complexities
 * - transform method for simple dictionary lookups
 * - Edge cases and fallback behavior
 * - Conservative handling (delegates complex cases to AI)
 */
class RuleEngineServiceTest {

    private RuleEngineService ruleEngineService;

    @BeforeEach
    void setUp() {
        ruleEngineService = new RuleEngineService();
    }

    @Test
    void canHandle_ShouldReturnFalse_ForComplexSentences() {
        // Given
        String complexText = "Die Lehrer und Schüler der Schule gehen gemeinsam zum Unterricht.";
        GenderMode mode = GenderMode.GENERISCH_MASKULIN;

        // When
        boolean result = ruleEngineService.canHandle(complexText, mode);

        // Then - conservative approach: delegate complex texts to AI
        assertThat(result).isFalse();
    }

    @Test
    void canHandle_ShouldReturnFalse_ForSimpleWords() {
        // Given - even simple words should go to AI for now (conservative)
        String simpleText = "Lehrer*innen";
        GenderMode mode = GenderMode.GENERISCH_MASKULIN;

        // When
        boolean result = ruleEngineService.canHandle(simpleText, mode);

        // Then
        assertThat(result).isFalse();
    }

    @Test
    void canHandle_ShouldReturnFalse_ForAllModes() {
        // Given
        String text = "Schüler*innen";

        // When & Then - conservative for all modes
        assertThat(ruleEngineService.canHandle(text, GenderMode.GENERISCH_MASKULIN)).isFalse();
        assertThat(ruleEngineService.canHandle(text, GenderMode.LANGFORM)).isFalse();
        assertThat(ruleEngineService.canHandle(text, GenderMode.BINNEN_I)).isFalse();
        assertThat(ruleEngineService.canHandle(text, GenderMode.GLOTTISSCHLAG)).isFalse();
        assertThat(ruleEngineService.canHandle(text, GenderMode.GENDER_STERN)).isFalse();
        assertThat(ruleEngineService.canHandle(text, GenderMode.GENDER_DOPPELPUNKT)).isFalse();
        assertThat(ruleEngineService.canHandle(text, GenderMode.INTELLIGENT)).isFalse();
        assertThat(ruleEngineService.canHandle(text, GenderMode.NULLMODUS)).isFalse();
    }

    @Test
    void transform_ShouldReturnEmpty_WhenCannotHandle() {
        // Given
        String text = "Die Lehrer der Schule";
        GenderMode mode = GenderMode.INTELLIGENT;

        // When
        Optional<String> result = ruleEngineService.transform(text, mode);

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void transform_ShouldReturnEmpty_ForAllCurrentImplementations() {
        // Given - current implementation is conservative
        String text = "Lehrer*innen";

        // When & Then - all should return empty (delegate to AI)
        assertThat(ruleEngineService.transform(text, GenderMode.GENERISCH_MASKULIN)).isEmpty();
        assertThat(ruleEngineService.transform(text, GenderMode.LANGFORM)).isEmpty();
        assertThat(ruleEngineService.transform(text, GenderMode.BINNEN_I)).isEmpty();
        assertThat(ruleEngineService.transform(text, GenderMode.GLOTTISSCHLAG)).isEmpty();
        assertThat(ruleEngineService.transform(text, GenderMode.GENDER_STERN)).isEmpty();
        assertThat(ruleEngineService.transform(text, GenderMode.GENDER_DOPPELPUNKT)).isEmpty();
        assertThat(ruleEngineService.transform(text, GenderMode.INTELLIGENT)).isEmpty();
    }

    @Test
    void transform_ShouldReturnEmpty_ForNullmodus() {
        // Given
        String text = "Unverändert";
        GenderMode mode = GenderMode.NULLMODUS;

        // When
        Optional<String> result = ruleEngineService.transform(text, mode);

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void canHandle_ShouldReturnFalse_ForEmptyText() {
        // Given
        String text = "";
        GenderMode mode = GenderMode.INTELLIGENT;

        // When
        boolean result = ruleEngineService.canHandle(text, mode);

        // Then
        assertThat(result).isFalse();
    }

    @Test
    void canHandle_ShouldReturnFalse_ForNullText() {
        // Given
        String text = null;
        GenderMode mode = GenderMode.INTELLIGENT;

        // When
        boolean result = ruleEngineService.canHandle(text, mode);

        // Then
        assertThat(result).isFalse();
    }

    @Test
    void transform_ShouldReturnEmpty_ForEmptyText() {
        // Given
        String text = "";
        GenderMode mode = GenderMode.LANGFORM;

        // When
        Optional<String> result = ruleEngineService.transform(text, mode);

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void transform_ShouldReturnEmpty_ForNullText() {
        // Given
        String text = null;
        GenderMode mode = GenderMode.BINNEN_I;

        // When
        Optional<String> result = ruleEngineService.transform(text, mode);

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void canHandle_ShouldBeConsistent_WithTransform() {
        // Given
        String text = "Irgendein Text";
        GenderMode mode = GenderMode.INTELLIGENT;

        // When
        boolean canHandle = ruleEngineService.canHandle(text, mode);
        Optional<String> transformed = ruleEngineService.transform(text, mode);

        // Then - if canHandle is false, transform should return empty
        if (!canHandle) {
            assertThat(transformed).isEmpty();
        }
    }

    /**
     * Future test case for when dictionary is implemented.
     * Currently commented out as dictionary is not yet active.
     */
    // @Test
    // void transform_ShouldTransformKnownWords_FromDictionary() {
    //     // Given
    //     String text = "Lehrer*innen";
    //     GenderMode mode = GenderMode.GENERISCH_MASKULIN;
    //
    //     // When
    //     Optional<String> result = ruleEngineService.transform(text, mode);
    //
    //     // Then
    //     assertThat(result).isPresent();
    //     assertThat(result.get()).isEqualTo("Lehrer");
    // }

    /**
     * Future test case for when dictionary is implemented.
     * Currently commented out as dictionary is not yet active.
     */
    // @Test
    // void canHandle_ShouldReturnTrue_ForDictionaryWords() {
    //     // Given
    //     String text = "Schüler*innen";
    //     GenderMode mode = GenderMode.LANGFORM;
    //
    //     // When
    //     boolean result = ruleEngineService.canHandle(text, mode);
    //
    //     // Then
    //     assertThat(result).isTrue();
    // }
}
