package de.gendertransform.api.dto;

import de.gendertransform.domain.model.GenderMode;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Comprehensive test suite for TransformRequest DTO.
 * <p>
 * Tests record functionality, Jakarta validation constraints, and immutability.
 * Follows TDD approach - tests written before implementation.
 */
@DisplayName("TransformRequest DTO Tests")
class TransformRequestTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        // Initialize Jakarta Validation validator
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            validator = factory.getValidator();
        }
    }

    @Nested
    @DisplayName("Record Konstruktion")
    class RecordConstruction {

        @Test
        @DisplayName("Sollte Record mit allen Feldern erstellen")
        void shouldCreateRecordWithAllFields() {
            // Arrange & Act
            TransformRequest request = new TransformRequest(
                "Die Lehrer gehen in die Schule",
                GenderMode.INTELLIGENT,
                "formal"
            );

            // Assert
            assertThat(request).isNotNull();
            assertThat(request.text()).isEqualTo("Die Lehrer gehen in die Schule");
            assertThat(request.targetMode()).isEqualTo(GenderMode.INTELLIGENT);
            assertThat(request.context()).isEqualTo("formal");
        }

        @Test
        @DisplayName("Sollte Record mit null context erstellen")
        void shouldCreateRecordWithNullContext() {
            // Arrange & Act
            TransformRequest request = new TransformRequest(
                "Die Schüler lernen",
                GenderMode.GENDER_STERN,
                null
            );

            // Assert
            assertThat(request).isNotNull();
            assertThat(request.text()).isEqualTo("Die Schüler lernen");
            assertThat(request.targetMode()).isEqualTo(GenderMode.GENDER_STERN);
            assertThat(request.context()).isNull();
        }

        @Test
        @DisplayName("Sollte Record mit minimalem Text erstellen")
        void shouldCreateRecordWithMinimalText() {
            // Arrange & Act
            TransformRequest request = new TransformRequest(
                "A",
                GenderMode.GENERISCH_MASKULIN,
                null
            );

            // Assert
            assertThat(request.text()).isEqualTo("A");
        }
    }

    @Nested
    @DisplayName("Validierung - Text Feld")
    class TextValidation {

        @Test
        @DisplayName("Sollte fehlschlagen bei null text")
        void shouldFailValidationWithNullText() {
            // Arrange
            TransformRequest request = new TransformRequest(
                null,
                GenderMode.INTELLIGENT,
                "formal"
            );

            // Act
            Set<ConstraintViolation<TransformRequest>> violations = validator.validate(request);

            // Assert
            assertThat(violations)
                .isNotEmpty()
                .hasSize(1);

            ConstraintViolation<TransformRequest> violation = violations.iterator().next();
            assertThat(violation.getPropertyPath().toString()).isEqualTo("text");
            assertThat(violation.getMessage()).contains("must not be blank");
        }

        @Test
        @DisplayName("Sollte fehlschlagen bei leerem text")
        void shouldFailValidationWithEmptyText() {
            // Arrange
            TransformRequest request = new TransformRequest(
                "",
                GenderMode.INTELLIGENT,
                null
            );

            // Act
            Set<ConstraintViolation<TransformRequest>> violations = validator.validate(request);

            // Assert
            assertThat(violations).isNotEmpty();
            assertThat(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("text")))
                .isTrue();
        }

        @Test
        @DisplayName("Sollte fehlschlagen bei text mit nur Whitespace")
        void shouldFailValidationWithWhitespaceOnlyText() {
            // Arrange
            TransformRequest request = new TransformRequest(
                "   ",
                GenderMode.GENDER_DOPPELPUNKT,
                null
            );

            // Act
            Set<ConstraintViolation<TransformRequest>> violations = validator.validate(request);

            // Assert
            assertThat(violations).isNotEmpty();
            assertThat(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("text")))
                .isTrue();
        }

        @Test
        @DisplayName("Sollte erfolgreich sein bei text mit Whitespace am Anfang/Ende")
        void shouldPassValidationWithSurroundingWhitespace() {
            // Arrange
            TransformRequest request = new TransformRequest(
                "  Die Lehrer  ",
                GenderMode.LANGFORM,
                null
            );

            // Act
            Set<ConstraintViolation<TransformRequest>> violations = validator.validate(request);

            // Assert
            assertThat(violations).isEmpty();
        }

        @Test
        @DisplayName("Sollte erfolgreich sein bei langem text")
        void shouldPassValidationWithLongText() {
            // Arrange
            String longText = "Die Lehrer und Schüler der Schule. ".repeat(100);
            TransformRequest request = new TransformRequest(
                longText,
                GenderMode.INTELLIGENT,
                null
            );

            // Act
            Set<ConstraintViolation<TransformRequest>> violations = validator.validate(request);

            // Assert
            assertThat(violations).isEmpty();
        }

        @Test
        @DisplayName("Sollte erfolgreich sein bei text mit Sonderzeichen")
        void shouldPassValidationWithSpecialCharacters() {
            // Arrange
            TransformRequest request = new TransformRequest(
                "Die Lehrer & Schüler: äöü ß €!?",
                GenderMode.GLOTTISSCHLAG,
                null
            );

            // Act
            Set<ConstraintViolation<TransformRequest>> violations = validator.validate(request);

            // Assert
            assertThat(violations).isEmpty();
        }
    }

    @Nested
    @DisplayName("Validierung - TargetMode Feld")
    class TargetModeValidation {

        @Test
        @DisplayName("Sollte fehlschlagen bei null targetMode")
        void shouldFailValidationWithNullTargetMode() {
            // Arrange
            TransformRequest request = new TransformRequest(
                "Die Lehrer",
                null,
                null
            );

            // Act
            Set<ConstraintViolation<TransformRequest>> violations = validator.validate(request);

            // Assert
            assertThat(violations)
                .isNotEmpty()
                .hasSize(1);

            ConstraintViolation<TransformRequest> violation = violations.iterator().next();
            assertThat(violation.getPropertyPath().toString()).isEqualTo("targetMode");
            assertThat(violation.getMessage()).contains("must not be null");
        }

        @Test
        @DisplayName("Sollte erfolgreich sein mit NULLMODUS")
        void shouldPassValidationWithNullmodus() {
            // Arrange
            TransformRequest request = new TransformRequest(
                "Die Lehrer",
                GenderMode.NULLMODUS,
                null
            );

            // Act
            Set<ConstraintViolation<TransformRequest>> violations = validator.validate(request);

            // Assert
            assertThat(violations).isEmpty();
        }

        @Test
        @DisplayName("Sollte erfolgreich sein mit allen GenderMode Werten")
        void shouldPassValidationWithAllGenderModes() {
            // Test all enum values
            for (GenderMode mode : GenderMode.values()) {
                // Arrange
                TransformRequest request = new TransformRequest(
                    "Die Lehrer",
                    mode,
                    null
                );

                // Act
                Set<ConstraintViolation<TransformRequest>> violations = validator.validate(request);

                // Assert
                assertThat(violations)
                    .as("Mode %s should pass validation", mode)
                    .isEmpty();
            }
        }
    }

    @Nested
    @DisplayName("Validierung - Context Feld")
    class ContextValidation {

        @Test
        @DisplayName("Context ist optional - sollte erfolgreich sein mit null")
        void contextIsOptionalShouldPassWithNull() {
            // Arrange
            TransformRequest request = new TransformRequest(
                "Die Lehrer",
                GenderMode.INTELLIGENT,
                null
            );

            // Act
            Set<ConstraintViolation<TransformRequest>> violations = validator.validate(request);

            // Assert
            assertThat(violations).isEmpty();
        }

        @Test
        @DisplayName("Sollte erfolgreich sein mit leerem context")
        void shouldPassValidationWithEmptyContext() {
            // Arrange
            TransformRequest request = new TransformRequest(
                "Die Lehrer",
                GenderMode.INTELLIGENT,
                ""
            );

            // Act
            Set<ConstraintViolation<TransformRequest>> violations = validator.validate(request);

            // Assert
            assertThat(violations).isEmpty();
        }

        @Test
        @DisplayName("Sollte erfolgreich sein mit gültigem context")
        void shouldPassValidationWithValidContext() {
            // Arrange
            TransformRequest request = new TransformRequest(
                "Die Lehrer",
                GenderMode.INTELLIGENT,
                "formal"
            );

            // Act
            Set<ConstraintViolation<TransformRequest>> violations = validator.validate(request);

            // Assert
            assertThat(violations).isEmpty();
        }

        @Test
        @DisplayName("Sollte erfolgreich sein mit langem context")
        void shouldPassValidationWithLongContext() {
            // Arrange
            String longContext = "informal, educational, youth audience, modern style";
            TransformRequest request = new TransformRequest(
                "Die Lehrer",
                GenderMode.INTELLIGENT,
                longContext
            );

            // Act
            Set<ConstraintViolation<TransformRequest>> violations = validator.validate(request);

            // Assert
            assertThat(violations).isEmpty();
        }
    }

    @Nested
    @DisplayName("Record Eigenschaften")
    class RecordProperties {

        @Test
        @DisplayName("Records mit gleichen Werten sollten gleich sein")
        void recordsWithSameValuesShouldBeEqual() {
            // Arrange
            TransformRequest request1 = new TransformRequest(
                "Die Lehrer",
                GenderMode.INTELLIGENT,
                "formal"
            );
            TransformRequest request2 = new TransformRequest(
                "Die Lehrer",
                GenderMode.INTELLIGENT,
                "formal"
            );

            // Assert
            assertThat(request1).isEqualTo(request2);
            assertThat(request1.hashCode()).isEqualTo(request2.hashCode());
        }

        @Test
        @DisplayName("Records mit unterschiedlichem text sollten nicht gleich sein")
        void recordsWithDifferentTextShouldNotBeEqual() {
            // Arrange
            TransformRequest request1 = new TransformRequest(
                "Die Lehrer",
                GenderMode.INTELLIGENT,
                null
            );
            TransformRequest request2 = new TransformRequest(
                "Die Schüler",
                GenderMode.INTELLIGENT,
                null
            );

            // Assert
            assertThat(request1).isNotEqualTo(request2);
        }

        @Test
        @DisplayName("Records mit unterschiedlichem targetMode sollten nicht gleich sein")
        void recordsWithDifferentTargetModeShouldNotBeEqual() {
            // Arrange
            TransformRequest request1 = new TransformRequest(
                "Die Lehrer",
                GenderMode.INTELLIGENT,
                null
            );
            TransformRequest request2 = new TransformRequest(
                "Die Lehrer",
                GenderMode.GENDER_STERN,
                null
            );

            // Assert
            assertThat(request1).isNotEqualTo(request2);
        }

        @Test
        @DisplayName("Records mit unterschiedlichem context sollten nicht gleich sein")
        void recordsWithDifferentContextShouldNotBeEqual() {
            // Arrange
            TransformRequest request1 = new TransformRequest(
                "Die Lehrer",
                GenderMode.INTELLIGENT,
                "formal"
            );
            TransformRequest request2 = new TransformRequest(
                "Die Lehrer",
                GenderMode.INTELLIGENT,
                "informal"
            );

            // Assert
            assertThat(request1).isNotEqualTo(request2);
        }

        @Test
        @DisplayName("Record mit null context sollte gleich sein zu anderem mit null context")
        void recordsWithNullContextShouldBeEqual() {
            // Arrange
            TransformRequest request1 = new TransformRequest(
                "Die Lehrer",
                GenderMode.INTELLIGENT,
                null
            );
            TransformRequest request2 = new TransformRequest(
                "Die Lehrer",
                GenderMode.INTELLIGENT,
                null
            );

            // Assert
            assertThat(request1).isEqualTo(request2);
            assertThat(request1.hashCode()).isEqualTo(request2.hashCode());
        }

        @Test
        @DisplayName("toString sollte alle Felder enthalten")
        void toStringShouldContainAllFields() {
            // Arrange
            TransformRequest request = new TransformRequest(
                "Die Lehrer",
                GenderMode.INTELLIGENT,
                "formal"
            );

            // Act
            String toString = request.toString();

            // Assert
            assertThat(toString)
                .contains("Die Lehrer")
                .contains("INTELLIGENT")
                .contains("formal");
        }
    }

    @Nested
    @DisplayName("Immutability")
    class Immutability {

        @Test
        @DisplayName("Record sollte keine Setter haben")
        void recordShouldHaveNoSetters() {
            // Assert - verify no setter methods exist
            assertThat(TransformRequest.class.getMethods())
                .noneMatch(method -> method.getName().startsWith("set"));
        }

        @Test
        @DisplayName("Accessor sollte immer gleichen Wert zurückgeben")
        void accessorsShouldAlwaysReturnSameValue() {
            // Arrange
            TransformRequest request = new TransformRequest(
                "Die Lehrer",
                GenderMode.INTELLIGENT,
                "formal"
            );

            // Act & Assert
            assertThat(request.text()).isEqualTo("Die Lehrer");
            assertThat(request.text()).isEqualTo("Die Lehrer");

            assertThat(request.targetMode()).isEqualTo(GenderMode.INTELLIGENT);
            assertThat(request.targetMode()).isEqualTo(GenderMode.INTELLIGENT);

            assertThat(request.context()).isEqualTo("formal");
            assertThat(request.context()).isEqualTo("formal");
        }
    }

    @Nested
    @DisplayName("Kombinierte Validierung")
    class CombinedValidation {

        @Test
        @DisplayName("Sollte mehrere Validierungsfehler gleichzeitig melden")
        void shouldReportMultipleValidationErrors() {
            // Arrange
            TransformRequest request = new TransformRequest(
                null,
                null,
                null
            );

            // Act
            Set<ConstraintViolation<TransformRequest>> violations = validator.validate(request);

            // Assert
            assertThat(violations).hasSize(2);
            assertThat(violations.stream()
                .map(v -> v.getPropertyPath().toString()))
                .containsExactlyInAnyOrder("text", "targetMode");
        }

        @Test
        @DisplayName("Sollte erfolgreich sein bei vollständig gültigem Request")
        void shouldPassValidationWithCompletelyValidRequest() {
            // Arrange
            TransformRequest request = new TransformRequest(
                "Die Lehrer und Schüler gehen in die Schule. " +
                "Die Bürger wählen ihre Vertreter. " +
                "Alle Fußgänger benutzen den Zebrastreifen.",
                GenderMode.INTELLIGENT,
                "formal, educational context"
            );

            // Act
            Set<ConstraintViolation<TransformRequest>> violations = validator.validate(request);

            // Assert
            assertThat(violations).isEmpty();
        }
    }
}
