package de.gendertransform.api.dto;

import de.gendertransform.domain.model.GenderMode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Comprehensive test suite for TransformResponse DTO.
 * <p>
 * Tests record functionality, factory methods, and business logic validation.
 * Follows TDD approach - tests written before implementation.
 */
@DisplayName("TransformResponse DTO Tests")
class TransformResponseTest {

    @Nested
    @DisplayName("Record Konstruktion")
    class RecordConstruction {

        @Test
        @DisplayName("Sollte Record mit allen Feldern erstellen")
        void shouldCreateRecordWithAllFields() {
            // Arrange & Act
            TransformResponse response = new TransformResponse(
                "Die Lehrer",
                "Die Lehrerer/Lehrerinnen/Lehrer",
                GenderMode.INTELLIGENT,
                false,
                250L,
                new NudgeInfo("Test nudge", GenderMode.INTELLIGENT, "https://test.com")
            );

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.originalText()).isEqualTo("Die Lehrer");
            assertThat(response.transformedText()).isEqualTo("Die Lehrerer/Lehrerinnen/Lehrer");
            assertThat(response.appliedMode()).isEqualTo(GenderMode.INTELLIGENT);
            assertThat(response.fromCache()).isFalse();
            assertThat(response.processingTimeMs()).isEqualTo(250L);
            assertThat(response.nudge()).isNotNull();
        }

        @Test
        @DisplayName("Sollte Record mit null nudge erstellen")
        void shouldCreateRecordWithNullNudge() {
            // Arrange & Act
            TransformResponse response = new TransformResponse(
                "Die Schüler",
                "Die Schüler*innen",
                GenderMode.GENDER_STERN,
                true,
                0L,
                null
            );

            // Assert
            assertThat(response.nudge()).isNull();
        }

        @Test
        @DisplayName("Sollte Record mit Nullmodus erstellen")
        void shouldCreateRecordWithNullmodus() {
            // Arrange & Act
            TransformResponse response = new TransformResponse(
                "Die Lehrer",
                "Die Lehrer",
                GenderMode.NULLMODUS,
                false,
                5L,
                null
            );

            // Assert
            assertThat(response.appliedMode()).isEqualTo(GenderMode.NULLMODUS);
            assertThat(response.originalText()).isEqualTo(response.transformedText());
        }
    }

    @Nested
    @DisplayName("Factory Method - cached()")
    class CachedFactoryMethod {

        @Test
        @DisplayName("Sollte cached Response mit fromCache=true erstellen")
        void shouldCreateCachedResponseWithFromCacheTrue() {
            // Arrange & Act
            TransformResponse response = TransformResponse.cached(
                "Die Lehrer",
                "Die Lehrer*innen",
                GenderMode.GENDER_STERN
            );

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.fromCache()).isTrue();
        }

        @Test
        @DisplayName("Sollte cached Response mit processingTimeMs=0 erstellen")
        void shouldCreateCachedResponseWithZeroProcessingTime() {
            // Arrange & Act
            TransformResponse response = TransformResponse.cached(
                "Die Schüler",
                "Die Schülerinnen und Schüler",
                GenderMode.LANGFORM
            );

            // Assert
            assertThat(response.processingTimeMs()).isZero();
        }

        @Test
        @DisplayName("Sollte cached Response mit null nudge erstellen")
        void shouldCreateCachedResponseWithNullNudge() {
            // Arrange & Act
            TransformResponse response = TransformResponse.cached(
                "Die Lehrer",
                "Die LehrerInnen",
                GenderMode.BINNEN_I
            );

            // Assert
            assertThat(response.nudge()).isNull();
        }

        @Test
        @DisplayName("Sollte cached Response mit korrekten Texten erstellen")
        void shouldCreateCachedResponseWithCorrectTexts() {
            // Arrange
            String original = "Die Bürger wählen";
            String transformed = "Die Bürger:innen wählen";

            // Act
            TransformResponse response = TransformResponse.cached(
                original,
                transformed,
                GenderMode.GENDER_DOPPELPUNKT
            );

            // Assert
            assertThat(response.originalText()).isEqualTo(original);
            assertThat(response.transformedText()).isEqualTo(transformed);
            assertThat(response.appliedMode()).isEqualTo(GenderMode.GENDER_DOPPELPUNKT);
        }

        @Test
        @DisplayName("Sollte cached Response mit leerem Text erstellen")
        void shouldCreateCachedResponseWithEmptyText() {
            // Arrange & Act
            TransformResponse response = TransformResponse.cached(
                "",
                "",
                GenderMode.NULLMODUS
            );

            // Assert
            assertThat(response.originalText()).isEmpty();
            assertThat(response.transformedText()).isEmpty();
        }

        @Test
        @DisplayName("Sollte cached Response für alle GenderModes erstellen")
        void shouldCreateCachedResponseForAllGenderModes() {
            // Test all enum values
            for (GenderMode mode : GenderMode.values()) {
                // Act
                TransformResponse response = TransformResponse.cached(
                    "Test text",
                    "Transformed text",
                    mode
                );

                // Assert
                assertThat(response)
                    .as("Should create cached response for mode %s", mode)
                    .isNotNull();
                assertThat(response.appliedMode()).isEqualTo(mode);
                assertThat(response.fromCache()).isTrue();
            }
        }
    }

    @Nested
    @DisplayName("Factory Method - fresh()")
    class FreshFactoryMethod {

        @Test
        @DisplayName("Sollte fresh Response mit fromCache=false erstellen")
        void shouldCreateFreshResponseWithFromCacheFalse() {
            // Arrange & Act
            TransformResponse response = TransformResponse.fresh(
                "Die Lehrer",
                "Die Lehrerer/Lehrerinnen/Lehrer",
                GenderMode.INTELLIGENT,
                350L,
                null
            );

            // Assert
            assertThat(response.fromCache()).isFalse();
        }

        @Test
        @DisplayName("Sollte fresh Response mit angegebener processingTime erstellen")
        void shouldCreateFreshResponseWithSpecifiedProcessingTime() {
            // Arrange
            long processingTime = 450L;

            // Act
            TransformResponse response = TransformResponse.fresh(
                "Die Schüler",
                "Die Schüler'innen",
                GenderMode.GLOTTISSCHLAG,
                processingTime,
                null
            );

            // Assert
            assertThat(response.processingTimeMs()).isEqualTo(processingTime);
        }

        @Test
        @DisplayName("Sollte fresh Response mit nudge erstellen")
        void shouldCreateFreshResponseWithNudge() {
            // Arrange
            NudgeInfo nudge = new NudgeInfo(
                "Tipp: Probieren Sie das intelligente Gendern",
                GenderMode.INTELLIGENT,
                "https://egon-w-kreutzer.de/intelligentes-gendern"
            );

            // Act
            TransformResponse response = TransformResponse.fresh(
                "Die Bürger",
                "Die Bürger*innen",
                GenderMode.GENDER_STERN,
                200L,
                nudge
            );

            // Assert
            assertThat(response.nudge()).isNotNull();
            assertThat(response.nudge()).isEqualTo(nudge);
        }

        @Test
        @DisplayName("Sollte fresh Response mit null nudge erstellen")
        void shouldCreateFreshResponseWithNullNudge() {
            // Arrange & Act
            TransformResponse response = TransformResponse.fresh(
                "Die Lehrer",
                "Die Lehrer",
                GenderMode.GENERISCH_MASKULIN,
                100L,
                null
            );

            // Assert
            assertThat(response.nudge()).isNull();
        }

        @Test
        @DisplayName("Sollte fresh Response mit korrekten Texten erstellen")
        void shouldCreateFreshResponseWithCorrectTexts() {
            // Arrange
            String original = "Die Fußgänger überqueren die Straße";
            String transformed = "Die Fußgängerinnen und Fußgänger überqueren die Straße";

            // Act
            TransformResponse response = TransformResponse.fresh(
                original,
                transformed,
                GenderMode.LANGFORM,
                380L,
                null
            );

            // Assert
            assertThat(response.originalText()).isEqualTo(original);
            assertThat(response.transformedText()).isEqualTo(transformed);
            assertThat(response.appliedMode()).isEqualTo(GenderMode.LANGFORM);
        }

        @Test
        @DisplayName("Sollte fresh Response mit sehr kurzer processingTime erstellen")
        void shouldCreateFreshResponseWithVeryShortProcessingTime() {
            // Arrange & Act
            TransformResponse response = TransformResponse.fresh(
                "Text",
                "Text",
                GenderMode.NULLMODUS,
                1L,
                null
            );

            // Assert
            assertThat(response.processingTimeMs()).isEqualTo(1L);
        }

        @Test
        @DisplayName("Sollte fresh Response mit sehr langer processingTime erstellen")
        void shouldCreateFreshResponseWithVeryLongProcessingTime() {
            // Arrange & Act
            TransformResponse response = TransformResponse.fresh(
                "Very long text requiring extensive processing",
                "Transformed very long text",
                GenderMode.INTELLIGENT,
                5000L,
                null
            );

            // Assert
            assertThat(response.processingTimeMs()).isEqualTo(5000L);
        }
    }

    @Nested
    @DisplayName("Business Logic Validierung")
    class BusinessLogicValidation {

        @Test
        @DisplayName("ProcessingTimeMs sollte nicht negativ sein")
        void processingTimeMsShouldNotBeNegative() {
            // Arrange & Act
            TransformResponse response = new TransformResponse(
                "Die Lehrer",
                "Die Lehrer*innen",
                GenderMode.GENDER_STERN,
                false,
                0L,
                null
            );

            // Assert
            assertThat(response.processingTimeMs()).isGreaterThanOrEqualTo(0L);
        }

        @Test
        @DisplayName("Cached Response sollte immer processingTimeMs=0 haben")
        void cachedResponseShouldAlwaysHaveZeroProcessingTime() {
            // Arrange & Act
            TransformResponse response = TransformResponse.cached(
                "Test",
                "Test",
                GenderMode.NULLMODUS
            );

            // Assert
            assertThat(response.fromCache()).isTrue();
            assertThat(response.processingTimeMs()).isZero();
        }

        @Test
        @DisplayName("Fresh Response sollte fromCache=false haben")
        void freshResponseShouldHaveFromCacheFalse() {
            // Arrange & Act
            TransformResponse response = TransformResponse.fresh(
                "Test",
                "Test",
                GenderMode.NULLMODUS,
                100L,
                null
            );

            // Assert
            assertThat(response.fromCache()).isFalse();
        }

        @Test
        @DisplayName("OriginalText und transformedText können identisch sein bei NULLMODUS")
        void originalAndTransformedCanBeIdenticalForNullmodus() {
            // Arrange
            String text = "Die Lehrer gehen in die Schule";

            // Act
            TransformResponse response = new TransformResponse(
                text,
                text,
                GenderMode.NULLMODUS,
                false,
                5L,
                null
            );

            // Assert
            assertThat(response.originalText()).isEqualTo(response.transformedText());
        }
    }

    @Nested
    @DisplayName("Record Eigenschaften")
    class RecordProperties {

        @Test
        @DisplayName("Records mit gleichen Werten sollten gleich sein")
        void recordsWithSameValuesShouldBeEqual() {
            // Arrange
            NudgeInfo nudge = new NudgeInfo("Test", GenderMode.INTELLIGENT, "url");

            TransformResponse response1 = new TransformResponse(
                "Die Lehrer",
                "Die Lehrerer",
                GenderMode.INTELLIGENT,
                false,
                200L,
                nudge
            );
            TransformResponse response2 = new TransformResponse(
                "Die Lehrer",
                "Die Lehrerer",
                GenderMode.INTELLIGENT,
                false,
                200L,
                nudge
            );

            // Assert
            assertThat(response1).isEqualTo(response2);
            assertThat(response1.hashCode()).isEqualTo(response2.hashCode());
        }

        @Test
        @DisplayName("Records mit unterschiedlichem originalText sollten nicht gleich sein")
        void recordsWithDifferentOriginalTextShouldNotBeEqual() {
            // Arrange
            TransformResponse response1 = new TransformResponse(
                "Die Lehrer",
                "Die Lehrer*innen",
                GenderMode.GENDER_STERN,
                false,
                200L,
                null
            );
            TransformResponse response2 = new TransformResponse(
                "Die Schüler",
                "Die Lehrer*innen",
                GenderMode.GENDER_STERN,
                false,
                200L,
                null
            );

            // Assert
            assertThat(response1).isNotEqualTo(response2);
        }

        @Test
        @DisplayName("Records mit unterschiedlichem fromCache sollten nicht gleich sein")
        void recordsWithDifferentFromCacheShouldNotBeEqual() {
            // Arrange
            TransformResponse response1 = new TransformResponse(
                "Die Lehrer",
                "Die Lehrer*innen",
                GenderMode.GENDER_STERN,
                true,
                0L,
                null
            );
            TransformResponse response2 = new TransformResponse(
                "Die Lehrer",
                "Die Lehrer*innen",
                GenderMode.GENDER_STERN,
                false,
                200L,
                null
            );

            // Assert
            assertThat(response1).isNotEqualTo(response2);
        }

        @Test
        @DisplayName("toString sollte wichtige Felder enthalten")
        void toStringShouldContainImportantFields() {
            // Arrange
            TransformResponse response = new TransformResponse(
                "Die Lehrer",
                "Die Lehrerer",
                GenderMode.INTELLIGENT,
                false,
                250L,
                null
            );

            // Act
            String toString = response.toString();

            // Assert
            assertThat(toString)
                .contains("Die Lehrer")
                .contains("Die Lehrerer")
                .contains("INTELLIGENT")
                .contains("false")
                .contains("250");
        }
    }

    @Nested
    @DisplayName("Immutability")
    class Immutability {

        @Test
        @DisplayName("Record sollte keine Setter haben")
        void recordShouldHaveNoSetters() {
            // Assert
            assertThat(TransformResponse.class.getMethods())
                .noneMatch(method -> method.getName().startsWith("set"));
        }

        @Test
        @DisplayName("Accessor sollte immer gleichen Wert zurückgeben")
        void accessorsShouldAlwaysReturnSameValue() {
            // Arrange
            TransformResponse response = new TransformResponse(
                "Die Lehrer",
                "Die Lehrerer",
                GenderMode.INTELLIGENT,
                false,
                200L,
                null
            );

            // Act & Assert
            assertThat(response.originalText()).isEqualTo("Die Lehrer");
            assertThat(response.originalText()).isEqualTo("Die Lehrer");

            assertThat(response.processingTimeMs()).isEqualTo(200L);
            assertThat(response.processingTimeMs()).isEqualTo(200L);

            assertThat(response.fromCache()).isFalse();
            assertThat(response.fromCache()).isFalse();
        }
    }

    @Nested
    @DisplayName("Factory Methods Vergleich")
    class FactoryMethodsComparison {

        @Test
        @DisplayName("cached() und fresh() sollten unterschiedliche fromCache Werte haben")
        void cachedAndFreshShouldHaveDifferentFromCacheValues() {
            // Arrange
            String original = "Die Lehrer";
            String transformed = "Die Lehrer*innen";
            GenderMode mode = GenderMode.GENDER_STERN;

            // Act
            TransformResponse cached = TransformResponse.cached(original, transformed, mode);
            TransformResponse fresh = TransformResponse.fresh(original, transformed, mode, 200L, null);

            // Assert
            assertThat(cached.fromCache()).isTrue();
            assertThat(fresh.fromCache()).isFalse();
        }

        @Test
        @DisplayName("cached() sollte immer processingTimeMs=0 haben, fresh() nicht")
        void cachedShouldAlwaysHaveZeroProcessingTimeFreshNot() {
            // Arrange
            String original = "Die Lehrer";
            String transformed = "Die Lehrerer";

            // Act
            TransformResponse cached = TransformResponse.cached(original, transformed, GenderMode.INTELLIGENT);
            TransformResponse fresh = TransformResponse.fresh(original, transformed, GenderMode.INTELLIGENT, 300L, null);

            // Assert
            assertThat(cached.processingTimeMs()).isZero();
            assertThat(fresh.processingTimeMs()).isEqualTo(300L);
        }

        @Test
        @DisplayName("Beide Factory Methods sollten korrekte Texte und Mode setzen")
        void bothFactoryMethodsShouldSetCorrectTextsAndMode() {
            // Arrange
            String original = "Die Bürger";
            String transformed = "Die Bürger:innen";
            GenderMode mode = GenderMode.GENDER_DOPPELPUNKT;

            // Act
            TransformResponse cached = TransformResponse.cached(original, transformed, mode);
            TransformResponse fresh = TransformResponse.fresh(original, transformed, mode, 150L, null);

            // Assert
            assertThat(cached.originalText()).isEqualTo(original);
            assertThat(cached.transformedText()).isEqualTo(transformed);
            assertThat(cached.appliedMode()).isEqualTo(mode);

            assertThat(fresh.originalText()).isEqualTo(original);
            assertThat(fresh.transformedText()).isEqualTo(transformed);
            assertThat(fresh.appliedMode()).isEqualTo(mode);
        }
    }
}
