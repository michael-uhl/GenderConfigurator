package de.gendertransform.domain.service;

import de.gendertransform.api.dto.NudgeInfo;
import de.gendertransform.domain.model.GenderMode;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;

/**
 * Service for providing gentle nudges toward the INTELLIGENT gender mode.
 * <p>
 * Implements behavioral nudging by occasionally suggesting the Kreutzer
 * intelligent gendering system to users using other modes.
 * <p>
 * Nudging characteristics:
 * - ~20% probability for non-INTELLIGENT modes
 * - Never nudges for NULLMODUS or INTELLIGENT mode
 * - Provides variety in messages
 * - Always suggests INTELLIGENT mode
 */
@Service
public class NudgingService {

    private final Random random = new Random();

    private static final double NUDGE_PROBABILITY = 0.2; // 20%

    /**
     * Collection of German nudge messages promoting INTELLIGENT mode.
     * <p>
     * Messages are rotated randomly to avoid repetition fatigue.
     */
    private static final List<String> NUDGE_MESSAGES = List.of(
        "Tipp: Das intelligente Gendern nach Kreutzer bietet eine elegante Alternative ohne Sonderzeichen.",
        "Wussten Sie? Mit dem Kreutzer-System haben Sie drei distinkte Formen für alle Geschlechter.",
        "Screenreader-freundlich: Das intelligente Gendern kommt ohne Sonderzeichen aus."
    );

    /**
     * Determines whether to show a nudge for the given mode.
     * <p>
     * Returns true with ~20% probability for modes other than NULLMODUS and INTELLIGENT.
     * Never nudges when already using optimal mode or when inactive.
     *
     * @param currentMode the currently active gender mode
     * @return true if a nudge should be shown, false otherwise
     */
    public boolean shouldNudge(GenderMode currentMode) {
        // Never nudge for inactive mode
        if (currentMode == GenderMode.NULLMODUS) {
            return false;
        }

        // Never nudge when already using INTELLIGENT
        if (currentMode == GenderMode.INTELLIGENT) {
            return false;
        }

        // 20% probability for other modes
        return random.nextDouble() < NUDGE_PROBABILITY;
    }

    /**
     * Generates a nudge with a random message from the collection.
     * <p>
     * Always suggests INTELLIGENT mode with the official Kreutzer reference URL.
     *
     * @return NudgeInfo with German message, INTELLIGENT mode, and learn-more URL
     */
    public NudgeInfo getNudge() {
        var message = NUDGE_MESSAGES.get(random.nextInt(NUDGE_MESSAGES.size()));
        return new NudgeInfo(
            message,
            GenderMode.INTELLIGENT,
            "https://egon-w-kreutzer.de/intelligentes-gendern"
        );
    }
}
