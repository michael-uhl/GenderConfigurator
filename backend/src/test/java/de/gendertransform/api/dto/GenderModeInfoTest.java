package de.gendertransform.api.dto;

import de.gendertransform.domain.model.GenderMode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Comprehensive test suite for GenderModeInfo DTO.
 * <p>
 * Tests record functionality, factory method for mapping from GenderMode enum, and validation.
 * Follows TDD approach - tests written before implementation.
 */
@DisplayName("GenderModeInfo DTO Tests")
class GenderModeInfoTest {

    @Nested
    @DisplayName("Record Konstruktion")
    class RecordConstruction {

        @Test
        @DisplayName("Sollte Record mit allen Feldern erstellen")
        void shouldCreateRecordWithAllFields() {
            // Arrange & Act
            GenderModeInfo info = new GenderModeInfo(
                "INTELLIGENT",
                "Intelligentes Gendern",
                "Kreutzer-System mit drei Formen",
                "Lehrerer/Lehrerin/Lehrer",
                true
            );

            // Assert
            assertThat(info).isNotNull();
            assertThat(info.name()).isEqualTo("INTELLIGENT");
            assertThat(info.displayName()).isEqualTo("Intelligentes Gendern");
            assertThat(info.description()).isEqualTo("Kreutzer-System mit drei Formen");
            assertThat(info.example()).isEqualTo("Lehrerer/Lehrerin/Lehrer");
            assertThat(info.recommended()).isTrue();
        }

        @Test
        @DisplayName("Sollte Record mit recommended=false erstellen")
        void shouldCreateRecordWithRecommendedFalse() {
            // Arrange & Act
            GenderModeInfo info = new GenderModeInfo(
                "GENDER_STERN",
                "Genderstern",
                "Asterisk als Trenner",
                "Lehrer*innen",
                false
            );

            // Assert
            assertThat(info.recommended()).isFalse();
        }

        @Test
        @DisplayName("Sollte Record mit verschiedenen Beispielen erstellen")
        void shouldCreateRecordWithDifferentExamples() {
            // Arrange & Act
            GenderModeInfo info1 = new GenderModeInfo(
                "BINNEN_I",
                "Binnen-I",
                "Großes I als Marker",
                "LehrerInnen",
                false
            );

            GenderModeInfo info2 = new GenderModeInfo(
                "LANGFORM",
                "Langform",
                "Beidnennung ausgeschrieben",
                "Lehrerinnen und Lehrer",
                false
            );

            // Assert
            assertThat(info1.example()).isEqualTo("LehrerInnen");
            assertThat(info2.example()).isEqualTo("Lehrerinnen und Lehrer");
        }
    }

    @Nested
    @DisplayName("Factory Method - from(GenderMode)")
    class FromGenderModeFactoryMethod {

        @Test
        @DisplayName("Sollte nicht-null Objekt für INTELLIGENT zurückgeben")
        void shouldReturnNonNullObjectForIntelligent() {
            // Act
            GenderModeInfo info = GenderModeInfo.from(GenderMode.INTELLIGENT);

            // Assert
            assertThat(info).isNotNull();
        }

        @Test
        @DisplayName("Sollte name korrekt von INTELLIGENT mappen")
        void shouldMapNameCorrectlyForIntelligent() {
            // Act
            GenderModeInfo info = GenderModeInfo.from(GenderMode.INTELLIGENT);

            // Assert
            assertThat(info.name()).isEqualTo("INTELLIGENT");
        }

        @Test
        @DisplayName("Sollte displayName korrekt von INTELLIGENT mappen")
        void shouldMapDisplayNameCorrectlyForIntelligent() {
            // Act
            GenderModeInfo info = GenderModeInfo.from(GenderMode.INTELLIGENT);

            // Assert
            assertThat(info.displayName()).isEqualTo(GenderMode.INTELLIGENT.getDisplayName());
            assertThat(info.displayName()).isEqualTo("Intelligentes Gendern");
        }

        @Test
        @DisplayName("Sollte description korrekt von INTELLIGENT mappen")
        void shouldMapDescriptionCorrectlyForIntelligent() {
            // Act
            GenderModeInfo info = GenderModeInfo.from(GenderMode.INTELLIGENT);

            // Assert
            assertThat(info.description()).isEqualTo(GenderMode.INTELLIGENT.getDescription());
        }

        @Test
        @DisplayName("Sollte example korrekt von INTELLIGENT mappen")
        void shouldMapExampleCorrectlyForIntelligent() {
            // Act
            GenderModeInfo info = GenderModeInfo.from(GenderMode.INTELLIGENT);

            // Assert
            assertThat(info.example()).isEqualTo(GenderMode.INTELLIGENT.getExample());
        }

        @Test
        @DisplayName("Sollte recommended=true für INTELLIGENT setzen")
        void shouldSetRecommendedTrueForIntelligent() {
            // Act
            GenderModeInfo info = GenderModeInfo.from(GenderMode.INTELLIGENT);

            // Assert
            assertThat(info.recommended()).isTrue();
            assertThat(GenderMode.INTELLIGENT.isRecommended()).isTrue();
        }

        @Test
        @DisplayName("Sollte recommended=false für GENDER_STERN setzen")
        void shouldSetRecommendedFalseForGenderStern() {
            // Act
            GenderModeInfo info = GenderModeInfo.from(GenderMode.GENDER_STERN);

            // Assert
            assertThat(info.recommended()).isFalse();
            assertThat(GenderMode.GENDER_STERN.isRecommended()).isFalse();
        }

        @Test
        @DisplayName("Sollte alle GenderMode Werte korrekt mappen")
        void shouldMapAllGenderModesCorrectly() {
            // Test all enum values
            for (GenderMode mode : GenderMode.values()) {
                // Act
                GenderModeInfo info = GenderModeInfo.from(mode);

                // Assert
                assertThat(info).isNotNull();
                assertThat(info.name()).isEqualTo(mode.name());
                assertThat(info.displayName()).isEqualTo(mode.getDisplayName());
                assertThat(info.description()).isEqualTo(mode.getDescription());
                assertThat(info.example()).isEqualTo(mode.getExample());
                assertThat(info.recommended()).isEqualTo(mode.isRecommended());
            }
        }

        @Test
        @DisplayName("Sollte NULLMODUS korrekt mappen")
        void shouldMapNullmodusCorrectly() {
            // Act
            GenderModeInfo info = GenderModeInfo.from(GenderMode.NULLMODUS);

            // Assert
            assertThat(info.name()).isEqualTo("NULLMODUS");
            assertThat(info.displayName()).isEqualTo("Keine Änderung");
            assertThat(info.recommended()).isFalse();
        }

        @Test
        @DisplayName("Sollte GENERISCH_MASKULIN korrekt mappen")
        void shouldMapGenerischMaskulinCorrectly() {
            // Act
            GenderModeInfo info = GenderModeInfo.from(GenderMode.GENERISCH_MASKULIN);

            // Assert
            assertThat(info.name()).isEqualTo("GENERISCH_MASKULIN");
            assertThat(info.displayName()).isEqualTo("Generisches Maskulinum");
            assertThat(info.example()).isEqualTo("Lehrer");
            assertThat(info.recommended()).isFalse();
        }

        @Test
        @DisplayName("Sollte LANGFORM korrekt mappen")
        void shouldMapLangformCorrectly() {
            // Act
            GenderModeInfo info = GenderModeInfo.from(GenderMode.LANGFORM);

            // Assert
            assertThat(info.name()).isEqualTo("LANGFORM");
            assertThat(info.displayName()).isEqualTo("Langform");
            assertThat(info.example()).isEqualTo("Lehrerinnen und Lehrer");
            assertThat(info.recommended()).isFalse();
        }

        @Test
        @DisplayName("Sollte BINNEN_I korrekt mappen")
        void shouldMapBinnenICorrectly() {
            // Act
            GenderModeInfo info = GenderModeInfo.from(GenderMode.BINNEN_I);

            // Assert
            assertThat(info.name()).isEqualTo("BINNEN_I");
            assertThat(info.displayName()).isEqualTo("Binnen-I");
            assertThat(info.example()).isEqualTo("LehrerInnen");
            assertThat(info.recommended()).isFalse();
        }

        @Test
        @DisplayName("Sollte GLOTTISSCHLAG korrekt mappen")
        void shouldMapGlottisschlagCorrectly() {
            // Act
            GenderModeInfo info = GenderModeInfo.from(GenderMode.GLOTTISSCHLAG);

            // Assert
            assertThat(info.name()).isEqualTo("GLOTTISSCHLAG");
            assertThat(info.displayName()).isEqualTo("Glottisschlag");
            assertThat(info.example()).isEqualTo("Lehrer'innen");
            assertThat(info.recommended()).isFalse();
        }

        @Test
        @DisplayName("Sollte GENDER_STERN korrekt mappen")
        void shouldMapGenderSternCorrectly() {
            // Act
            GenderModeInfo info = GenderModeInfo.from(GenderMode.GENDER_STERN);

            // Assert
            assertThat(info.name()).isEqualTo("GENDER_STERN");
            assertThat(info.displayName()).isEqualTo("Genderstern");
            assertThat(info.example()).isEqualTo("Lehrer*innen");
            assertThat(info.recommended()).isFalse();
        }

        @Test
        @DisplayName("Sollte GENDER_DOPPELPUNKT korrekt mappen")
        void shouldMapGenderDoppelpunktCorrectly() {
            // Act
            GenderModeInfo info = GenderModeInfo.from(GenderMode.GENDER_DOPPELPUNKT);

            // Assert
            assertThat(info.name()).isEqualTo("GENDER_DOPPELPUNKT");
            assertThat(info.displayName()).isEqualTo("Gender-Doppelpunkt");
            assertThat(info.example()).isEqualTo("Lehrer:innen");
            assertThat(info.recommended()).isFalse();
        }
    }

    @Nested
    @DisplayName("Business Logic Validierung")
    class BusinessLogicValidation {

        @Test
        @DisplayName("Nur INTELLIGENT sollte recommended=true haben")
        void onlyIntelligentShouldBeRecommended() {
            // Act & Assert
            for (GenderMode mode : GenderMode.values()) {
                GenderModeInfo info = GenderModeInfo.from(mode);

                if (mode == GenderMode.INTELLIGENT) {
                    assertThat(info.recommended())
                        .as("INTELLIGENT should be recommended")
                        .isTrue();
                } else {
                    assertThat(info.recommended())
                        .as("Mode %s should not be recommended", mode)
                        .isFalse();
                }
            }
        }

        @Test
        @DisplayName("Name sollte dem Enum-Namen entsprechen")
        void nameShouldMatchEnumName() {
            // Act & Assert
            for (GenderMode mode : GenderMode.values()) {
                GenderModeInfo info = GenderModeInfo.from(mode);

                assertThat(info.name()).isEqualTo(mode.name());
            }
        }

        @Test
        @DisplayName("DisplayName sollte nicht leer sein")
        void displayNameShouldNotBeEmpty() {
            // Act & Assert
            for (GenderMode mode : GenderMode.values()) {
                GenderModeInfo info = GenderModeInfo.from(mode);

                assertThat(info.displayName())
                    .as("DisplayName for mode %s should not be empty", mode)
                    .isNotNull()
                    .isNotBlank();
            }
        }

        @Test
        @DisplayName("Description sollte nicht leer sein")
        void descriptionShouldNotBeEmpty() {
            // Act & Assert
            for (GenderMode mode : GenderMode.values()) {
                GenderModeInfo info = GenderModeInfo.from(mode);

                assertThat(info.description())
                    .as("Description for mode %s should not be empty", mode)
                    .isNotNull()
                    .isNotBlank();
            }
        }

        @Test
        @DisplayName("Example sollte nicht leer sein")
        void exampleShouldNotBeEmpty() {
            // Act & Assert
            for (GenderMode mode : GenderMode.values()) {
                GenderModeInfo info = GenderModeInfo.from(mode);

                assertThat(info.example())
                    .as("Example for mode %s should not be empty", mode)
                    .isNotNull()
                    .isNotBlank();
            }
        }

        @Test
        @DisplayName("DisplayName und description sollten deutsche Texte sein")
        void displayNameAndDescriptionShouldBeGermanTexts() {
            // Act
            GenderModeInfo info = GenderModeInfo.from(GenderMode.INTELLIGENT);

            // Assert - check for German umlauts or typical German words
            String combined = info.displayName() + " " + info.description();
            assertThat(combined)
                .as("Should contain German text")
                .satisfiesAnyOf(
                    text -> assertThat(text).containsAnyOf("ä", "ö", "ü", "ß"),
                    text -> assertThat(text).containsAnyOf("Intelligentes", "Gendern", "System")
                );
        }
    }

    @Nested
    @DisplayName("Record Eigenschaften")
    class RecordProperties {

        @Test
        @DisplayName("Records mit gleichen Werten sollten gleich sein")
        void recordsWithSameValuesShouldBeEqual() {
            // Arrange
            GenderModeInfo info1 = new GenderModeInfo(
                "INTELLIGENT",
                "Intelligentes Gendern",
                "Kreutzer-System",
                "Lehrerer/Lehrerin/Lehrer",
                true
            );
            GenderModeInfo info2 = new GenderModeInfo(
                "INTELLIGENT",
                "Intelligentes Gendern",
                "Kreutzer-System",
                "Lehrerer/Lehrerin/Lehrer",
                true
            );

            // Assert
            assertThat(info1).isEqualTo(info2);
            assertThat(info1.hashCode()).isEqualTo(info2.hashCode());
        }

        @Test
        @DisplayName("Records mit unterschiedlichem name sollten nicht gleich sein")
        void recordsWithDifferentNameShouldNotBeEqual() {
            // Arrange
            GenderModeInfo info1 = new GenderModeInfo(
                "INTELLIGENT",
                "Intelligentes Gendern",
                "Kreutzer-System",
                "Beispiel",
                true
            );
            GenderModeInfo info2 = new GenderModeInfo(
                "GENDER_STERN",
                "Intelligentes Gendern",
                "Kreutzer-System",
                "Beispiel",
                true
            );

            // Assert
            assertThat(info1).isNotEqualTo(info2);
        }

        @Test
        @DisplayName("Records mit unterschiedlichem recommended sollten nicht gleich sein")
        void recordsWithDifferentRecommendedShouldNotBeEqual() {
            // Arrange
            GenderModeInfo info1 = new GenderModeInfo(
                "INTELLIGENT",
                "Intelligentes Gendern",
                "Kreutzer-System",
                "Beispiel",
                true
            );
            GenderModeInfo info2 = new GenderModeInfo(
                "INTELLIGENT",
                "Intelligentes Gendern",
                "Kreutzer-System",
                "Beispiel",
                false
            );

            // Assert
            assertThat(info1).isNotEqualTo(info2);
        }

        @Test
        @DisplayName("toString sollte alle Felder enthalten")
        void toStringShouldContainAllFields() {
            // Arrange
            GenderModeInfo info = new GenderModeInfo(
                "INTELLIGENT",
                "Intelligentes Gendern",
                "Kreutzer-System",
                "Lehrerer/Lehrerin/Lehrer",
                true
            );

            // Act
            String toString = info.toString();

            // Assert
            assertThat(toString)
                .contains("INTELLIGENT")
                .contains("Intelligentes Gendern")
                .contains("true");
        }
    }

    @Nested
    @DisplayName("Immutability")
    class Immutability {

        @Test
        @DisplayName("Record sollte keine Setter haben")
        void recordShouldHaveNoSetters() {
            // Assert
            assertThat(GenderModeInfo.class.getMethods())
                .noneMatch(method -> method.getName().startsWith("set"));
        }

        @Test
        @DisplayName("Accessor sollte immer gleichen Wert zurückgeben")
        void accessorsShouldAlwaysReturnSameValue() {
            // Arrange
            GenderModeInfo info = new GenderModeInfo(
                "INTELLIGENT",
                "Intelligentes Gendern",
                "Kreutzer-System",
                "Lehrerer/Lehrerin/Lehrer",
                true
            );

            // Act & Assert
            assertThat(info.name()).isEqualTo("INTELLIGENT");
            assertThat(info.name()).isEqualTo("INTELLIGENT");

            assertThat(info.displayName()).isEqualTo("Intelligentes Gendern");
            assertThat(info.displayName()).isEqualTo("Intelligentes Gendern");

            assertThat(info.recommended()).isTrue();
            assertThat(info.recommended()).isTrue();
        }
    }

    @Nested
    @DisplayName("Integration mit GenderMode Enum")
    class GenderModeEnumIntegration {

        @Test
        @DisplayName("Factory Method sollte mit GenderMode.values() funktionieren")
        void factoryMethodShouldWorkWithGenderModeValues() {
            // Act & Assert
            for (GenderMode mode : GenderMode.values()) {
                GenderModeInfo info = GenderModeInfo.from(mode);

                assertThat(info)
                    .as("Should create info for mode %s", mode)
                    .isNotNull();
            }
        }

        @Test
        @DisplayName("Sollte mit getAllActive() kompatibel sein")
        void shouldBeCompatibleWithGetAllActive() {
            // Act
            var activeModes = GenderMode.getAllActive();

            // Assert
            for (GenderMode mode : activeModes) {
                GenderModeInfo info = GenderModeInfo.from(mode);

                assertThat(info).isNotNull();
                assertThat(info.name()).isNotEqualTo("NULLMODUS");
            }
        }

        @Test
        @DisplayName("Sollte konsistente Daten mit GenderMode enum haben")
        void shouldHaveConsistentDataWithGenderModeEnum() {
            // Act & Assert
            for (GenderMode mode : GenderMode.values()) {
                GenderModeInfo info = GenderModeInfo.from(mode);

                // Verify consistency
                assertThat(info.displayName()).isEqualTo(mode.getDisplayName());
                assertThat(info.description()).isEqualTo(mode.getDescription());
                assertThat(info.example()).isEqualTo(mode.getExample());
                assertThat(info.recommended()).isEqualTo(mode.isRecommended());
            }
        }

        @Test
        @DisplayName("Mapping sollte idempotent sein")
        void mappingShouldBeIdempotent() {
            // Act
            GenderModeInfo info1 = GenderModeInfo.from(GenderMode.INTELLIGENT);
            GenderModeInfo info2 = GenderModeInfo.from(GenderMode.INTELLIGENT);

            // Assert
            assertThat(info1).isEqualTo(info2);
        }
    }

    @Nested
    @DisplayName("API Response Szenarien")
    class ApiResponseScenarios {

        @Test
        @DisplayName("Sollte für GET /modes endpoint geeignet sein")
        void shouldBeSuitableForGetModesEndpoint() {
            // Arrange - simulate converting all modes for API response
            var allModeInfos = java.util.Arrays.stream(GenderMode.values())
                .map(GenderModeInfo::from)
                .toList();

            // Assert
            assertThat(allModeInfos).hasSize(GenderMode.values().length);
            assertThat(allModeInfos)
                .allMatch(info -> info.name() != null)
                .allMatch(info -> info.displayName() != null)
                .allMatch(info -> info.description() != null)
                .allMatch(info -> info.example() != null);
        }

        @Test
        @DisplayName("Sollte recommended Mode leicht identifizierbar machen")
        void shouldMakeRecommendedModeEasilyIdentifiable() {
            // Arrange
            var allModeInfos = java.util.Arrays.stream(GenderMode.values())
                .map(GenderModeInfo::from)
                .toList();

            // Act
            var recommendedModes = allModeInfos.stream()
                .filter(GenderModeInfo::recommended)
                .toList();

            // Assert
            assertThat(recommendedModes).hasSize(1);
            assertThat(recommendedModes.get(0).name()).isEqualTo("INTELLIGENT");
        }

        @Test
        @DisplayName("Alle Felder sollten JSON-serialisierbar sein")
        void allFieldsShouldBeJsonSerializable() {
            // Arrange
            GenderModeInfo info = GenderModeInfo.from(GenderMode.INTELLIGENT);

            // Assert - verify all fields are of serializable types
            assertThat(info.name()).isInstanceOf(String.class);
            assertThat(info.displayName()).isInstanceOf(String.class);
            assertThat(info.description()).isInstanceOf(String.class);
            assertThat(info.example()).isInstanceOf(String.class);
            // boolean is primitive, always serializable
        }
    }
}
