package de.gendertransform.api.dto;

import de.gendertransform.domain.model.GenderMode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Comprehensive test suite for NudgeInfo DTO.
 * <p>
 * Tests record functionality, factory method for INTELLIGENT mode nudge, and validation.
 * Follows TDD approach - tests written before implementation.
 */
@DisplayName("NudgeInfo DTO Tests")
class NudgeInfoTest {

    @Nested
    @DisplayName("Record Konstruktion")
    class RecordConstruction {

        @Test
        @DisplayName("Sollte Record mit allen Feldern erstellen")
        void shouldCreateRecordWithAllFields() {
            // Arrange & Act
            NudgeInfo nudge = new NudgeInfo(
                "Tipp: Probieren Sie das intelligente Gendern",
                GenderMode.INTELLIGENT,
                "https://egon-w-kreutzer.de/intelligentes-gendern"
            );

            // Assert
            assertThat(nudge).isNotNull();
            assertThat(nudge.message()).isEqualTo("Tipp: Probieren Sie das intelligente Gendern");
            assertThat(nudge.suggestedMode()).isEqualTo(GenderMode.INTELLIGENT);
            assertThat(nudge.learnMoreUrl()).isEqualTo("https://egon-w-kreutzer.de/intelligentes-gendern");
        }

        @Test
        @DisplayName("Sollte Record mit kurzem message erstellen")
        void shouldCreateRecordWithShortMessage() {
            // Arrange & Act
            NudgeInfo nudge = new NudgeInfo(
                "Tipp",
                GenderMode.INTELLIGENT,
                "https://test.de"
            );

            // Assert
            assertThat(nudge.message()).isEqualTo("Tipp");
        }

        @Test
        @DisplayName("Sollte Record mit langem message erstellen")
        void shouldCreateRecordWithLongMessage() {
            // Arrange
            String longMessage = "Tipp: Das intelligente Gendern nach Egon W. Kreutzer bietet eine " +
                "elegante Lösung ohne Sonderzeichen. Es schafft drei distinkte Formen für " +
                "männlich, weiblich und neutral und ist damit screenreader-freundlich.";

            // Act
            NudgeInfo nudge = new NudgeInfo(
                longMessage,
                GenderMode.INTELLIGENT,
                "https://egon-w-kreutzer.de/intelligentes-gendern"
            );

            // Assert
            assertThat(nudge.message()).isEqualTo(longMessage);
        }

        @Test
        @DisplayName("Sollte Record mit verschiedenen GenderModes erstellen")
        void shouldCreateRecordWithDifferentGenderModes() {
            // Test with different modes (though INTELLIGENT is recommended)
            for (GenderMode mode : GenderMode.values()) {
                if (mode.isActive()) {
                    // Act
                    NudgeInfo nudge = new NudgeInfo(
                        "Test message",
                        mode,
                        "https://test.de"
                    );

                    // Assert
                    assertThat(nudge.suggestedMode()).isEqualTo(mode);
                }
            }
        }
    }

    @Nested
    @DisplayName("Factory Method - forIntelligentMode()")
    class ForIntelligentModeFactoryMethod {

        @Test
        @DisplayName("Sollte nicht-null Objekt zurückgeben")
        void shouldReturnNonNullObject() {
            // Act
            NudgeInfo nudge = NudgeInfo.forIntelligentMode();

            // Assert
            assertThat(nudge).isNotNull();
        }

        @Test
        @DisplayName("Sollte INTELLIGENT als suggestedMode setzen")
        void shouldSetIntelligentAsSuggestedMode() {
            // Act
            NudgeInfo nudge = NudgeInfo.forIntelligentMode();

            // Assert
            assertThat(nudge.suggestedMode()).isEqualTo(GenderMode.INTELLIGENT);
        }

        @Test
        @DisplayName("Sollte deutschen message-Text enthalten")
        void shouldContainGermanMessageText() {
            // Act
            NudgeInfo nudge = NudgeInfo.forIntelligentMode();

            // Assert
            assertThat(nudge.message())
                .isNotNull()
                .isNotBlank();
        }

        @Test
        @DisplayName("Sollte egon-w-kreutzer.de URL enthalten")
        void shouldContainEgonWKreutzerUrl() {
            // Act
            NudgeInfo nudge = NudgeInfo.forIntelligentMode();

            // Assert
            assertThat(nudge.learnMoreUrl())
                .isNotNull()
                .contains("egon-w-kreutzer.de");
        }

        @Test
        @DisplayName("Sollte gültige HTTPS URL enthalten")
        void shouldContainValidHttpsUrl() {
            // Act
            NudgeInfo nudge = NudgeInfo.forIntelligentMode();

            // Assert
            assertThat(nudge.learnMoreUrl())
                .isNotNull()
                .startsWith("https://");
        }

        @Test
        @DisplayName("Sollte 'intelligentes-gendern' im URL-Pfad enthalten")
        void shouldContainIntelligentGendernInUrlPath() {
            // Act
            NudgeInfo nudge = NudgeInfo.forIntelligentMode();

            // Assert
            assertThat(nudge.learnMoreUrl())
                .isNotNull()
                .contains("intelligentes-gendern");
        }

        @Test
        @DisplayName("Sollte bei mehrfachen Aufrufen gleiche Werte zurückgeben")
        void shouldReturnSameValuesOnMultipleCalls() {
            // Act
            NudgeInfo nudge1 = NudgeInfo.forIntelligentMode();
            NudgeInfo nudge2 = NudgeInfo.forIntelligentMode();

            // Assert
            assertThat(nudge1).isEqualTo(nudge2);
        }

        @Test
        @DisplayName("Message sollte Hinweis auf intelligentes Gendern enthalten")
        void messageShouldReferenceIntelligentGendering() {
            // Act
            NudgeInfo nudge = NudgeInfo.forIntelligentMode();

            // Assert
            assertThat(nudge.message().toLowerCase())
                .contains("intelligent");
        }

        @Test
        @DisplayName("Message sollte freundlichen Ton haben (Tipp oder ähnlich)")
        void messageShouldHaveFriendlyTone() {
            // Act
            NudgeInfo nudge = NudgeInfo.forIntelligentMode();

            // Assert - should contain friendly words like "Tipp", "Probieren", etc.
            String message = nudge.message().toLowerCase();
            assertThat(message)
                .as("Message should have friendly tone")
                .satisfiesAnyOf(
                    msg -> assertThat(msg).contains("tipp"),
                    msg -> assertThat(msg).contains("probier"),
                    msg -> assertThat(msg).contains("empf")
                );
        }
    }

    @Nested
    @DisplayName("Business Logic Validierung")
    class BusinessLogicValidation {

        @Test
        @DisplayName("SuggestedMode sollte ein aktiver Mode sein")
        void suggestedModeShouldBeActiveMode() {
            // Arrange & Act
            NudgeInfo nudge = new NudgeInfo(
                "Test",
                GenderMode.INTELLIGENT,
                "https://test.de"
            );

            // Assert
            assertThat(nudge.suggestedMode().isActive()).isTrue();
        }

        @Test
        @DisplayName("LearnMoreUrl sollte valide URL-Struktur haben")
        void learnMoreUrlShouldHaveValidUrlStructure() {
            // Arrange & Act
            NudgeInfo nudge = new NudgeInfo(
                "Test",
                GenderMode.INTELLIGENT,
                "https://egon-w-kreutzer.de/intelligentes-gendern"
            );

            // Assert
            assertThat(nudge.learnMoreUrl())
                .startsWith("http")
                .contains("://");
        }

        @Test
        @DisplayName("Message sollte nicht leer sein für sinnvolle Nudges")
        void messageShouldNotBeEmptyForMeaningfulNudges() {
            // Arrange & Act
            NudgeInfo nudge = new NudgeInfo(
                "Sinnvoller Hinweistext",
                GenderMode.INTELLIGENT,
                "https://egon-w-kreutzer.de/intelligentes-gendern"
            );

            // Assert
            assertThat(nudge.message())
                .isNotNull()
                .isNotBlank();
        }
    }

    @Nested
    @DisplayName("Record Eigenschaften")
    class RecordProperties {

        @Test
        @DisplayName("Records mit gleichen Werten sollten gleich sein")
        void recordsWithSameValuesShouldBeEqual() {
            // Arrange
            NudgeInfo nudge1 = new NudgeInfo(
                "Tipp: Intelligentes Gendern",
                GenderMode.INTELLIGENT,
                "https://egon-w-kreutzer.de/intelligentes-gendern"
            );
            NudgeInfo nudge2 = new NudgeInfo(
                "Tipp: Intelligentes Gendern",
                GenderMode.INTELLIGENT,
                "https://egon-w-kreutzer.de/intelligentes-gendern"
            );

            // Assert
            assertThat(nudge1).isEqualTo(nudge2);
            assertThat(nudge1.hashCode()).isEqualTo(nudge2.hashCode());
        }

        @Test
        @DisplayName("Records mit unterschiedlichem message sollten nicht gleich sein")
        void recordsWithDifferentMessageShouldNotBeEqual() {
            // Arrange
            NudgeInfo nudge1 = new NudgeInfo(
                "Tipp 1",
                GenderMode.INTELLIGENT,
                "https://test.de"
            );
            NudgeInfo nudge2 = new NudgeInfo(
                "Tipp 2",
                GenderMode.INTELLIGENT,
                "https://test.de"
            );

            // Assert
            assertThat(nudge1).isNotEqualTo(nudge2);
        }

        @Test
        @DisplayName("Records mit unterschiedlichem suggestedMode sollten nicht gleich sein")
        void recordsWithDifferentSuggestedModeShouldNotBeEqual() {
            // Arrange
            NudgeInfo nudge1 = new NudgeInfo(
                "Tipp",
                GenderMode.INTELLIGENT,
                "https://test.de"
            );
            NudgeInfo nudge2 = new NudgeInfo(
                "Tipp",
                GenderMode.GENDER_STERN,
                "https://test.de"
            );

            // Assert
            assertThat(nudge1).isNotEqualTo(nudge2);
        }

        @Test
        @DisplayName("Records mit unterschiedlicher URL sollten nicht gleich sein")
        void recordsWithDifferentUrlShouldNotBeEqual() {
            // Arrange
            NudgeInfo nudge1 = new NudgeInfo(
                "Tipp",
                GenderMode.INTELLIGENT,
                "https://test1.de"
            );
            NudgeInfo nudge2 = new NudgeInfo(
                "Tipp",
                GenderMode.INTELLIGENT,
                "https://test2.de"
            );

            // Assert
            assertThat(nudge1).isNotEqualTo(nudge2);
        }

        @Test
        @DisplayName("toString sollte alle Felder enthalten")
        void toStringShouldContainAllFields() {
            // Arrange
            NudgeInfo nudge = new NudgeInfo(
                "Tipp: Intelligentes Gendern",
                GenderMode.INTELLIGENT,
                "https://egon-w-kreutzer.de/intelligentes-gendern"
            );

            // Act
            String toString = nudge.toString();

            // Assert
            assertThat(toString)
                .contains("Tipp")
                .contains("INTELLIGENT")
                .contains("egon-w-kreutzer.de");
        }
    }

    @Nested
    @DisplayName("Immutability")
    class Immutability {

        @Test
        @DisplayName("Record sollte keine Setter haben")
        void recordShouldHaveNoSetters() {
            // Assert
            assertThat(NudgeInfo.class.getMethods())
                .noneMatch(method -> method.getName().startsWith("set"));
        }

        @Test
        @DisplayName("Accessor sollte immer gleichen Wert zurückgeben")
        void accessorsShouldAlwaysReturnSameValue() {
            // Arrange
            NudgeInfo nudge = new NudgeInfo(
                "Tipp: Intelligentes Gendern",
                GenderMode.INTELLIGENT,
                "https://egon-w-kreutzer.de/intelligentes-gendern"
            );

            // Act & Assert
            assertThat(nudge.message()).isEqualTo("Tipp: Intelligentes Gendern");
            assertThat(nudge.message()).isEqualTo("Tipp: Intelligentes Gendern");

            assertThat(nudge.suggestedMode()).isEqualTo(GenderMode.INTELLIGENT);
            assertThat(nudge.suggestedMode()).isEqualTo(GenderMode.INTELLIGENT);

            assertThat(nudge.learnMoreUrl()).isEqualTo("https://egon-w-kreutzer.de/intelligentes-gendern");
            assertThat(nudge.learnMoreUrl()).isEqualTo("https://egon-w-kreutzer.de/intelligentes-gendern");
        }
    }

    @Nested
    @DisplayName("Integration mit GenderMode")
    class GenderModeIntegration {

        @Test
        @DisplayName("Sollte für recommended Mode (INTELLIGENT) verwendet werden")
        void shouldBeUsedForRecommendedMode() {
            // Arrange & Act
            NudgeInfo nudge = NudgeInfo.forIntelligentMode();

            // Assert
            assertThat(nudge.suggestedMode()).isEqualTo(GenderMode.INTELLIGENT);
            assertThat(nudge.suggestedMode().isRecommended()).isTrue();
        }

        @Test
        @DisplayName("INTELLIGENT Mode sollte aktiv sein")
        void intelligentModeShouldBeActive() {
            // Arrange & Act
            NudgeInfo nudge = NudgeInfo.forIntelligentMode();

            // Assert
            assertThat(nudge.suggestedMode().isActive()).isTrue();
        }

        @Test
        @DisplayName("Sollte für jeden aktiven Mode erstellt werden können")
        void shouldBeCreatableForEveryActiveMode() {
            // Act & Assert
            for (GenderMode mode : GenderMode.getAllActive()) {
                NudgeInfo nudge = new NudgeInfo(
                    "Test nudge for " + mode.getDisplayName(),
                    mode,
                    "https://test.de"
                );

                assertThat(nudge.suggestedMode()).isEqualTo(mode);
            }
        }
    }
}
