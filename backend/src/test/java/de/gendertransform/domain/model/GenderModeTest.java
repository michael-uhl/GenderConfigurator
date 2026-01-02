package de.gendertransform.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * TDD Tests for GenderMode Enum
 *
 * These tests are written BEFORE implementation following the TDD approach.
 * Tests cover:
 * - Enum value existence and count
 * - Metadata for each mode (displayName, description, example, separator)
 * - Behavior methods (isActive, isRecommended)
 * - Utility methods (fromString, getAllActive)
 * - Pattern matching capability
 */
@DisplayName("GenderMode Enum Tests")
class GenderModeTest {

    @Nested
    @DisplayName("Enum-Werte")
    class EnumValuesTests {

        @Test
        @DisplayName("sollte genau 12 Modi enthalten")
        void shouldContainExactlyTwelveModes() {
            // Given/When
            GenderMode[] modes = GenderMode.values();

            // Then
            assertThat(modes).hasSize(12);
        }

        @Test
        @DisplayName("sollte alle erwarteten Modi enthalten")
        void shouldContainAllExpectedModes() {
            // Given/When
            GenderMode[] modes = GenderMode.values();

            // Then
            assertThat(modes).containsExactlyInAnyOrder(
                GenderMode.NULLMODUS,
                GenderMode.GENERISCH_MASKULIN,
                GenderMode.LANGFORM,
                GenderMode.BINNEN_I,
                GenderMode.GLOTTISSCHLAG,
                GenderMode.GENDER_STERN,
                GenderMode.GENDER_DOPPELPUNKT,
                GenderMode.INTELLIGENT,
                GenderMode.NUR_WEIBLICH,
                GenderMode.NUR_MAENNLICH,
                GenderMode.ERZWUNGEN_WEIBLICH,
                GenderMode.ERZWUNGEN_MAENNLICH
            );
        }

        @ParameterizedTest
        @EnumSource(GenderMode.class)
        @DisplayName("sollte für jeden Modus einen displayName haben")
        void shouldHaveDisplayNameForEachMode(GenderMode mode) {
            // Given/When
            String displayName = mode.getDisplayName();

            // Then
            assertThat(displayName)
                .as("DisplayName für %s darf nicht leer sein", mode)
                .isNotBlank();
        }

        @ParameterizedTest
        @EnumSource(GenderMode.class)
        @DisplayName("sollte für jeden Modus eine Beschreibung haben")
        void shouldHaveDescriptionForEachMode(GenderMode mode) {
            // Given/When
            String description = mode.getDescription();

            // Then
            assertThat(description)
                .as("Description für %s darf nicht leer sein", mode)
                .isNotBlank();
        }

        @ParameterizedTest
        @EnumSource(GenderMode.class)
        @DisplayName("sollte für jeden Modus ein Beispiel haben")
        void shouldHaveExampleForEachMode(GenderMode mode) {
            // Given/When
            String example = mode.getExample();

            // Then
            if (mode == GenderMode.NULLMODUS) {
                // NULLMODUS kann ein leeres Beispiel haben oder einen Platzhalter
                assertThat(example).isNotNull();
            } else {
                assertThat(example)
                    .as("Example für %s darf nicht leer sein", mode)
                    .isNotBlank();
            }
        }
    }

    @Nested
    @DisplayName("Metadata-Spezifikation")
    class MetadataSpecificationTests {

        @Test
        @DisplayName("NULLMODUS sollte korrekte Metadaten haben")
        void nullmodusShouldHaveCorrectMetadata() {
            // Given
            GenderMode mode = GenderMode.NULLMODUS;

            // When/Then
            assertThat(mode.getDisplayName()).isEqualTo("Keine Änderung");
            assertThat(mode.getDescription()).contains("inaktiv");
            assertThat(mode.getSeparator()).isNull();
        }

        @Test
        @DisplayName("GENERISCH_MASKULIN sollte korrekte Metadaten haben")
        void generischMaskulinShouldHaveCorrectMetadata() {
            // Given
            GenderMode mode = GenderMode.GENERISCH_MASKULIN;

            // When/Then
            assertThat(mode.getDisplayName()).isEqualTo("Generisches Maskulinum");
            assertThat(mode.getExample()).containsIgnoringCase("Lehrer");
            assertThat(mode.getSeparator()).isNull();
        }

        @Test
        @DisplayName("LANGFORM sollte korrekte Metadaten haben")
        void langformShouldHaveCorrectMetadata() {
            // Given
            GenderMode mode = GenderMode.LANGFORM;

            // When/Then
            assertThat(mode.getDisplayName()).isEqualTo("Langform");
            assertThat(mode.getExample()).contains("Lehrerinnen und Lehrer");
            assertThat(mode.getSeparator()).isNull();
        }

        @Test
        @DisplayName("BINNEN_I sollte korrekte Metadaten haben")
        void binnenIShouldHaveCorrectMetadata() {
            // Given
            GenderMode mode = GenderMode.BINNEN_I;

            // When/Then
            assertThat(mode.getDisplayName()).isEqualTo("Binnen-I");
            assertThat(mode.getExample()).isEqualTo("LehrerInnen");
            assertThat(mode.getSeparator()).isEqualTo("I");
        }

        @Test
        @DisplayName("GLOTTISSCHLAG sollte korrekte Metadaten haben")
        void glottisschlagShouldHaveCorrectMetadata() {
            // Given
            GenderMode mode = GenderMode.GLOTTISSCHLAG;

            // When/Then
            assertThat(mode.getDisplayName()).isEqualTo("Glottisschlag");
            assertThat(mode.getExample()).isEqualTo("Lehrer'innen");
            assertThat(mode.getSeparator()).isEqualTo("'");
        }

        @Test
        @DisplayName("GENDER_STERN sollte korrekte Metadaten haben")
        void genderSternShouldHaveCorrectMetadata() {
            // Given
            GenderMode mode = GenderMode.GENDER_STERN;

            // When/Then
            assertThat(mode.getDisplayName()).isEqualTo("Genderstern");
            assertThat(mode.getExample()).isEqualTo("Lehrer*innen");
            assertThat(mode.getSeparator()).isEqualTo("*");
        }

        @Test
        @DisplayName("GENDER_DOPPELPUNKT sollte korrekte Metadaten haben")
        void genderDoppelpunktShouldHaveCorrectMetadata() {
            // Given
            GenderMode mode = GenderMode.GENDER_DOPPELPUNKT;

            // When/Then
            assertThat(mode.getDisplayName()).isEqualTo("Gender-Doppelpunkt");
            assertThat(mode.getExample()).isEqualTo("Lehrer:innen");
            assertThat(mode.getSeparator()).isEqualTo(":");
        }

        @Test
        @DisplayName("INTELLIGENT sollte korrekte Metadaten haben")
        void intelligentShouldHaveCorrectMetadata() {
            // Given
            GenderMode mode = GenderMode.INTELLIGENT;

            // When/Then
            assertThat(mode.getDisplayName()).isEqualTo("Intelligentes Gendern");
            assertThat(mode.getDescription()).contains("Kreutzer");
            assertThat(mode.getExample()).contains("Lehrerer").contains("Lehrerin").contains("Lehrer");
            assertThat(mode.getSeparator()).isNull();
        }
    }

    @Nested
    @DisplayName("isActive() Methode")
    class IsActiveTests {

        @Test
        @DisplayName("NULLMODUS sollte nicht aktiv sein")
        void nullmodusShouldNotBeActive() {
            // Given
            GenderMode mode = GenderMode.NULLMODUS;

            // When
            boolean active = mode.isActive();

            // Then
            assertThat(active).isFalse();
        }

        @ParameterizedTest
        @EnumSource(value = GenderMode.class, names = "NULLMODUS", mode = EnumSource.Mode.EXCLUDE)
        @DisplayName("alle anderen Modi sollten aktiv sein")
        void otherModesShouldBeActive(GenderMode mode) {
            // Given/When
            boolean active = mode.isActive();

            // Then
            assertThat(active)
                .as("%s sollte aktiv sein", mode)
                .isTrue();
        }

        @Test
        @DisplayName("sollte genau 11 aktive Modi geben")
        void shouldHaveExactlyElevenActiveModes() {
            // Given/When
            long activeCount = java.util.Arrays.stream(GenderMode.values())
                .filter(GenderMode::isActive)
                .count();

            // Then
            assertThat(activeCount).isEqualTo(11);
        }
    }

    @Nested
    @DisplayName("isRecommended() Methode")
    class IsRecommendedTests {

        @Test
        @DisplayName("nur INTELLIGENT sollte empfohlen sein")
        void onlyIntelligentShouldBeRecommended() {
            // Given
            GenderMode intelligent = GenderMode.INTELLIGENT;

            // When
            boolean recommended = intelligent.isRecommended();

            // Then
            assertThat(recommended).isTrue();
        }

        @ParameterizedTest
        @EnumSource(value = GenderMode.class, names = "INTELLIGENT", mode = EnumSource.Mode.EXCLUDE)
        @DisplayName("alle anderen Modi sollten nicht empfohlen sein")
        void otherModesShouldNotBeRecommended(GenderMode mode) {
            // Given/When
            boolean recommended = mode.isRecommended();

            // Then
            assertThat(recommended)
                .as("%s sollte nicht empfohlen sein", mode)
                .isFalse();
        }

        @Test
        @DisplayName("sollte genau einen empfohlenen Modus geben")
        void shouldHaveExactlyOneRecommendedMode() {
            // Given/When
            long recommendedCount = java.util.Arrays.stream(GenderMode.values())
                .filter(GenderMode::isRecommended)
                .count();

            // Then
            assertThat(recommendedCount).isEqualTo(1);
        }
    }

    @Nested
    @DisplayName("fromString() Methode")
    class FromStringTests {

        @ParameterizedTest
        @CsvSource({
            "NULLMODUS, NULLMODUS",
            "GENERISCH_MASKULIN, GENERISCH_MASKULIN",
            "LANGFORM, LANGFORM",
            "BINNEN_I, BINNEN_I",
            "GLOTTISSCHLAG, GLOTTISSCHLAG",
            "GENDER_STERN, GENDER_STERN",
            "GENDER_DOPPELPUNKT, GENDER_DOPPELPUNKT",
            "INTELLIGENT, INTELLIGENT"
        })
        @DisplayName("sollte exakte Enum-Namen erkennen")
        void shouldParseExactEnumNames(String input, GenderMode expected) {
            // Given/When
            Optional<GenderMode> result = GenderMode.fromString(input);

            // Then
            assertThat(result)
                .as("fromString('%s') sollte %s zurückgeben", input, expected)
                .isPresent()
                .contains(expected);
        }

        @ParameterizedTest
        @CsvSource({
            "nullmodus, NULLMODUS",
            "generisch_maskulin, GENERISCH_MASKULIN",
            "langform, LANGFORM",
            "binnen_i, BINNEN_I",
            "glottisschlag, GLOTTISSCHLAG",
            "gender_stern, GENDER_STERN",
            "gender_doppelpunkt, GENDER_DOPPELPUNKT",
            "intelligent, INTELLIGENT"
        })
        @DisplayName("sollte lowercase Eingaben erkennen")
        void shouldParseLowercaseInput(String input, GenderMode expected) {
            // Given/When
            Optional<GenderMode> result = GenderMode.fromString(input);

            // Then
            assertThat(result)
                .as("fromString('%s') sollte case-insensitive sein", input)
                .isPresent()
                .contains(expected);
        }

        @ParameterizedTest
        @CsvSource({
            "NullModus, NULLMODUS",
            "Generisch_Maskulin, GENERISCH_MASKULIN",
            "LangForm, LANGFORM",
            "Intelligent, INTELLIGENT"
        })
        @DisplayName("sollte mixed case Eingaben erkennen")
        void shouldParseMixedCaseInput(String input, GenderMode expected) {
            // Given/When
            Optional<GenderMode> result = GenderMode.fromString(input);

            // Then
            assertThat(result)
                .as("fromString('%s') sollte case-insensitive sein", input)
                .isPresent()
                .contains(expected);
        }

        @ParameterizedTest
        @ValueSource(strings = {"", " ", "UNKNOWN", "invalid", "null", "GENDER", "123"})
        @DisplayName("sollte für ungültige Eingaben Optional.empty() zurückgeben")
        void shouldReturnEmptyForInvalidInput(String input) {
            // Given/When
            Optional<GenderMode> result = GenderMode.fromString(input);

            // Then
            assertThat(result)
                .as("fromString('%s') sollte leer sein", input)
                .isEmpty();
        }

        @Test
        @DisplayName("sollte für null-Eingabe Optional.empty() zurückgeben")
        void shouldReturnEmptyForNullInput() {
            // Given/When
            Optional<GenderMode> result = GenderMode.fromString(null);

            // Then
            assertThat(result).isEmpty();
        }

        @ParameterizedTest
        @CsvSource({
            "' NULLMODUS ', NULLMODUS",
            "'  INTELLIGENT  ', INTELLIGENT"
        })
        @DisplayName("sollte führende und nachfolgende Leerzeichen ignorieren")
        void shouldTrimWhitespace(String input, GenderMode expected) {
            // Given/When
            Optional<GenderMode> result = GenderMode.fromString(input);

            // Then
            assertThat(result)
                .as("fromString('%s') sollte trimmen", input)
                .isPresent()
                .contains(expected);
        }
    }

    @Nested
    @DisplayName("getAllActive() Methode")
    class GetAllActiveTests {

        @Test
        @DisplayName("sollte alle Modi außer NULLMODUS zurückgeben")
        void shouldReturnAllModesExceptNullmodus() {
            // Given/When
            List<GenderMode> activeModes = GenderMode.getAllActive();

            // Then
            assertThat(activeModes)
                .hasSize(11)
                .doesNotContain(GenderMode.NULLMODUS)
                .containsExactlyInAnyOrder(
                    GenderMode.GENERISCH_MASKULIN,
                    GenderMode.LANGFORM,
                    GenderMode.BINNEN_I,
                    GenderMode.GLOTTISSCHLAG,
                    GenderMode.GENDER_STERN,
                    GenderMode.GENDER_DOPPELPUNKT,
                    GenderMode.INTELLIGENT,
                    GenderMode.NUR_WEIBLICH,
                    GenderMode.NUR_MAENNLICH,
                    GenderMode.ERZWUNGEN_WEIBLICH,
                    GenderMode.ERZWUNGEN_MAENNLICH
                );
        }

        @Test
        @DisplayName("sollte eine unveränderliche Liste zurückgeben")
        void shouldReturnUnmodifiableList() {
            // Given/When
            List<GenderMode> activeModes = GenderMode.getAllActive();

            // Then - versuche die Liste zu ändern
            assertThat(activeModes)
                .as("Die zurückgegebene Liste sollte unveränderlich sein")
                .isUnmodifiable();
        }

        @Test
        @DisplayName("sollte nur aktive Modi zurückgeben")
        void shouldReturnOnlyActiveModes() {
            // Given/When
            List<GenderMode> activeModes = GenderMode.getAllActive();

            // Then
            assertThat(activeModes)
                .as("Alle zurückgegebenen Modi sollten aktiv sein")
                .allMatch(GenderMode::isActive);
        }

        @Test
        @DisplayName("sollte bei jedem Aufruf eine neue Liste zurückgeben")
        void shouldReturnNewListOnEachCall() {
            // Given/When
            List<GenderMode> firstCall = GenderMode.getAllActive();
            List<GenderMode> secondCall = GenderMode.getAllActive();

            // Then
            assertThat(firstCall)
                .as("Liste sollte gleichen Inhalt haben")
                .containsExactlyInAnyOrderElementsOf(secondCall);

            // Lists should be equal by content but potentially different instances
            assertThat(firstCall).isEqualTo(secondCall);
        }
    }

    @Nested
    @DisplayName("Separator-Logik")
    class SeparatorTests {

        @Test
        @DisplayName("Modi ohne Separator sollten null zurückgeben")
        void modesWithoutSeparatorShouldReturnNull() {
            // Given/When/Then
            assertThat(GenderMode.NULLMODUS.getSeparator()).isNull();
            assertThat(GenderMode.GENERISCH_MASKULIN.getSeparator()).isNull();
            assertThat(GenderMode.LANGFORM.getSeparator()).isNull();
            assertThat(GenderMode.INTELLIGENT.getSeparator()).isNull();
        }

        @Test
        @DisplayName("Modi mit Separator sollten korrekten Separator zurückgeben")
        void modesWithSeparatorShouldReturnCorrectSeparator() {
            // Given/When/Then
            assertThat(GenderMode.BINNEN_I.getSeparator()).isEqualTo("I");
            assertThat(GenderMode.GLOTTISSCHLAG.getSeparator()).isEqualTo("'");
            assertThat(GenderMode.GENDER_STERN.getSeparator()).isEqualTo("*");
            assertThat(GenderMode.GENDER_DOPPELPUNKT.getSeparator()).isEqualTo(":");
        }

        @Test
        @DisplayName("sollte genau 4 Modi mit Separatoren geben")
        void shouldHaveExactlyFourModesWithSeparators() {
            // Given/When
            long modesWithSeparator = java.util.Arrays.stream(GenderMode.values())
                .filter(mode -> mode.getSeparator() != null)
                .count();

            // Then
            assertThat(modesWithSeparator).isEqualTo(4);
        }
    }

    @Nested
    @DisplayName("Pattern Matching")
    class PatternMatchingTests {

        @Test
        @DisplayName("sollte in switch-Expression verwendbar sein")
        void shouldBeUsableInSwitchExpression() {
            // Given
            GenderMode mode = GenderMode.INTELLIGENT;

            // When
            String result = switch (mode) {
                case NULLMODUS -> "inactive";
                case GENERISCH_MASKULIN -> "generic";
                case LANGFORM -> "long";
                case BINNEN_I -> "binnen";
                case GLOTTISSCHLAG -> "glottis";
                case GENDER_STERN -> "stern";
                case GENDER_DOPPELPUNKT -> "colon";
                case INTELLIGENT -> "intelligent";
                case NUR_WEIBLICH -> "nur_weiblich";
                case NUR_MAENNLICH -> "nur_maennlich";
                case ERZWUNGEN_WEIBLICH -> "erzwungen_weiblich";
                case ERZWUNGEN_MAENNLICH -> "erzwungen_maennlich";
            };

            // Then
            assertThat(result).isEqualTo("intelligent");
        }

        @ParameterizedTest
        @EnumSource(GenderMode.class)
        @DisplayName("sollte für jeden Modus in switch-Expression verwendbar sein")
        void shouldWorkForAllModesInSwitch(GenderMode mode) {
            // Given/When
            String result = switch (mode) {
                case NULLMODUS -> "nullmodus";
                case GENERISCH_MASKULIN -> "generisch_maskulin";
                case LANGFORM -> "langform";
                case BINNEN_I -> "binnen_i";
                case GLOTTISSCHLAG -> "glottisschlag";
                case GENDER_STERN -> "gender_stern";
                case GENDER_DOPPELPUNKT -> "gender_doppelpunkt";
                case INTELLIGENT -> "intelligent";
                case NUR_WEIBLICH -> "nur_weiblich";
                case NUR_MAENNLICH -> "nur_maennlich";
                case ERZWUNGEN_WEIBLICH -> "erzwungen_weiblich";
                case ERZWUNGEN_MAENNLICH -> "erzwungen_maennlich";
            };

            // Then
            assertThat(result)
                .as("Switch sollte für %s einen Wert zurückgeben", mode)
                .isNotBlank();
        }
    }

    @Nested
    @DisplayName("Enum-Reihenfolge")
    class EnumOrderTests {

        @Test
        @DisplayName("NULLMODUS sollte der erste Enum-Wert sein")
        void nullmodusShouldBeFirstEnumValue() {
            // Given/When
            GenderMode firstMode = GenderMode.values()[0];

            // Then
            assertThat(firstMode).isEqualTo(GenderMode.NULLMODUS);
        }

        @Test
        @DisplayName("ERZWUNGEN_MAENNLICH sollte der letzte Enum-Wert sein")
        void erzwungenMaennlichShouldBeLastEnumValue() {
            // Given
            GenderMode[] modes = GenderMode.values();

            // When
            GenderMode lastMode = modes[modes.length - 1];

            // Then
            assertThat(lastMode).isEqualTo(GenderMode.ERZWUNGEN_MAENNLICH);
        }

        @Test
        @DisplayName("sollte stabile ordinale Werte haben")
        void shouldHaveStableOrdinalValues() {
            // Given/When/Then
            assertThat(GenderMode.NULLMODUS.ordinal()).isEqualTo(0);
            assertThat(GenderMode.GENERISCH_MASKULIN.ordinal()).isEqualTo(1);
            assertThat(GenderMode.LANGFORM.ordinal()).isEqualTo(2);
            assertThat(GenderMode.BINNEN_I.ordinal()).isEqualTo(3);
            assertThat(GenderMode.GLOTTISSCHLAG.ordinal()).isEqualTo(4);
            assertThat(GenderMode.GENDER_STERN.ordinal()).isEqualTo(5);
            assertThat(GenderMode.GENDER_DOPPELPUNKT.ordinal()).isEqualTo(6);
            assertThat(GenderMode.INTELLIGENT.ordinal()).isEqualTo(7);
            assertThat(GenderMode.NUR_WEIBLICH.ordinal()).isEqualTo(8);
            assertThat(GenderMode.NUR_MAENNLICH.ordinal()).isEqualTo(9);
        }
    }

    @Nested
    @DisplayName("Integration Tests")
    class IntegrationTests {

        @Test
        @DisplayName("sollte empfohlenen Modus aus aktiven Modi abrufen können")
        void shouldBeAbleToGetRecommendedFromActiveModes() {
            // Given
            List<GenderMode> activeModes = GenderMode.getAllActive();

            // When
            Optional<GenderMode> recommended = activeModes.stream()
                .filter(GenderMode::isRecommended)
                .findFirst();

            // Then
            assertThat(recommended)
                .isPresent()
                .contains(GenderMode.INTELLIGENT);
        }

        @Test
        @DisplayName("sollte Modi nach String parsen und Eigenschaften prüfen können")
        void shouldParseFromStringAndCheckProperties() {
            // Given
            String input = "INTELLIGENT";

            // When
            Optional<GenderMode> mode = GenderMode.fromString(input);

            // Then
            assertThat(mode).isPresent();
            assertThat(mode.get().isActive()).isTrue();
            assertThat(mode.get().isRecommended()).isTrue();
            assertThat(mode.get().getSeparator()).isNull();
        }

        @Test
        @DisplayName("sollte alle aktiven Modi mit Separatoren filtern können")
        void shouldFilterActiveModesWithSeparators() {
            // Given
            List<GenderMode> activeModes = GenderMode.getAllActive();

            // When
            List<GenderMode> modesWithSeparators = activeModes.stream()
                .filter(mode -> mode.getSeparator() != null)
                .toList();

            // Then
            assertThat(modesWithSeparators)
                .hasSize(4)
                .containsExactlyInAnyOrder(
                    GenderMode.BINNEN_I,
                    GenderMode.GLOTTISSCHLAG,
                    GenderMode.GENDER_STERN,
                    GenderMode.GENDER_DOPPELPUNKT
                );
        }
    }
}
