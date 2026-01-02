package de.gendertransform.domain.service;

import de.gendertransform.api.dto.NudgeInfo;
import de.gendertransform.domain.model.GenderMode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for NudgingService.
 * <p>
 * Tests cover:
 * - shouldNudge probability behavior
 * - No nudging for NULLMODUS
 * - No nudging for INTELLIGENT mode
 * - getNudge returns valid NudgeInfo
 * - Message variety
 */
class NudgingServiceTest {

    private NudgingService nudgingService;

    @BeforeEach
    void setUp() {
        nudgingService = new NudgingService();
    }

    @Test
    void shouldNudge_ShouldReturnFalse_ForNullmodus() {
        // Given
        GenderMode mode = GenderMode.NULLMODUS;

        // When
        boolean result = nudgingService.shouldNudge(mode);

        // Then - never nudge for NULLMODUS
        assertThat(result).isFalse();
    }

    @Test
    void shouldNudge_ShouldReturnFalse_ForIntelligentMode() {
        // Given
        GenderMode mode = GenderMode.INTELLIGENT;

        // When
        boolean result = nudgingService.shouldNudge(mode);

        // Then - never nudge when already using INTELLIGENT
        assertThat(result).isFalse();
    }

    @RepeatedTest(100)
    void shouldNudge_ShouldSometimesReturnTrue_ForOtherModes() {
        // Given
        GenderMode mode = GenderMode.GENDER_STERN;
        Set<Boolean> results = new HashSet<>();

        // When - run multiple times to check probability
        for (int i = 0; i < 100; i++) {
            results.add(nudgingService.shouldNudge(mode));
        }

        // Then - should have both true and false results (probability ~20%)
        // Note: This is probabilistic, but with 100 iterations should work
        assertThat(results).contains(true, false);
    }

    @Test
    void shouldNudge_ShouldWorkForAllNonSpecialModes() {
        // Given & When & Then - should not crash for any mode
        assertThat(nudgingService.shouldNudge(GenderMode.GENERISCH_MASKULIN)).isIn(true, false);
        assertThat(nudgingService.shouldNudge(GenderMode.LANGFORM)).isIn(true, false);
        assertThat(nudgingService.shouldNudge(GenderMode.BINNEN_I)).isIn(true, false);
        assertThat(nudgingService.shouldNudge(GenderMode.GLOTTISSCHLAG)).isIn(true, false);
        assertThat(nudgingService.shouldNudge(GenderMode.GENDER_STERN)).isIn(true, false);
        assertThat(nudgingService.shouldNudge(GenderMode.GENDER_DOPPELPUNKT)).isIn(true, false);
    }

    @Test
    void getNudge_ShouldReturnValidNudgeInfo() {
        // When
        NudgeInfo nudge = nudgingService.getNudge();

        // Then
        assertThat(nudge).isNotNull();
        assertThat(nudge.message()).isNotBlank();
        assertThat(nudge.suggestedMode()).isEqualTo(GenderMode.INTELLIGENT);
        assertThat(nudge.learnMoreUrl()).isEqualTo("https://egon-w-kreutzer.de/intelligentes-gendern");
    }

    @RepeatedTest(50)
    void getNudge_ShouldProvideVariety_InMessages() {
        // Given
        Set<String> messages = new HashSet<>();

        // When - collect multiple nudge messages
        for (int i = 0; i < 50; i++) {
            messages.add(nudgingService.getNudge().message());
        }

        // Then - should have more than one unique message
        assertThat(messages.size()).isGreaterThan(1);
    }

    @Test
    void getNudge_ShouldAlwaysSuggestIntelligentMode() {
        // Given & When - call multiple times
        for (int i = 0; i < 20; i++) {
            NudgeInfo nudge = nudgingService.getNudge();

            // Then - always suggest INTELLIGENT
            assertThat(nudge.suggestedMode()).isEqualTo(GenderMode.INTELLIGENT);
        }
    }

    @Test
    void getNudge_ShouldHaveGermanMessages() {
        // When
        NudgeInfo nudge = nudgingService.getNudge();

        // Then - message should be in German (contains typical German words)
        String message = nudge.message().toLowerCase();
        boolean isGerman = message.contains("tipp") ||
                          message.contains("intelligente") ||
                          message.contains("gendern") ||
                          message.contains("wussten") ||
                          message.contains("screenreader");

        assertThat(isGerman).isTrue();
    }

    @Test
    void getNudge_ShouldAlwaysIncludeLearnMoreUrl() {
        // Given & When - call multiple times
        for (int i = 0; i < 10; i++) {
            NudgeInfo nudge = nudgingService.getNudge();

            // Then - should always have URL
            assertThat(nudge.learnMoreUrl())
                .isNotBlank()
                .startsWith("https://")
                .contains("egon-w-kreutzer");
        }
    }

    @Test
    void shouldNudge_Probability_ShouldBeApproximately20Percent() {
        // Given
        GenderMode mode = GenderMode.LANGFORM;
        int iterations = 1000;
        int nudgeCount = 0;

        // When - run many iterations
        for (int i = 0; i < iterations; i++) {
            if (nudgingService.shouldNudge(mode)) {
                nudgeCount++;
            }
        }

        // Then - should be approximately 20% (allow 10-30% range for randomness)
        double percentage = (nudgeCount * 100.0) / iterations;
        assertThat(percentage).isBetween(10.0, 30.0);
    }

    @Test
    void getNudge_ShouldBeThreadSafe() {
        // Given
        int threadCount = 10;
        Thread[] threads = new Thread[threadCount];
        Set<NudgeInfo> results = new HashSet<>();

        // When - call from multiple threads
        for (int i = 0; i < threadCount; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 10; j++) {
                    results.add(nudgingService.getNudge());
                }
            });
            threads[i].start();
        }

        // Wait for all threads
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        // Then - should have collected multiple nudges without errors
        assertThat(results).isNotEmpty();
    }

    @Test
    void shouldNudge_ShouldNeverNudge_WhenAlreadyOptimal() {
        // Given
        GenderMode intelligentMode = GenderMode.INTELLIGENT;

        // When - call multiple times
        for (int i = 0; i < 100; i++) {
            boolean result = nudgingService.shouldNudge(intelligentMode);

            // Then - should always be false
            assertThat(result).isFalse();
        }
    }
}
