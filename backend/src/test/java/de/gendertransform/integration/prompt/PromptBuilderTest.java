package de.gendertransform.integration.prompt;

import de.gendertransform.domain.model.GenderMode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * TDD Tests for PromptBuilder - Testing prompt generation for OpenRouter API.
 * <p>
 * Tests are written BEFORE implementation to define expected behavior.
 * The PromptBuilder creates system and user prompts in German for AI-powered text transformation.
 */
@DisplayName("PromptBuilder")
class PromptBuilderTest {

    private PromptBuilder promptBuilder;

    @BeforeEach
    void setUp() {
        promptBuilder = new PromptBuilder();
    }

    @Nested
    @DisplayName("buildSystemPrompt()")
    class BuildSystemPromptTests {

        @Test
        @DisplayName("sollte IllegalArgumentException werfen für NULLMODUS")
        void shouldThrowExceptionForNullmodus() {
            // Act & Assert
            assertThatThrownBy(() -> promptBuilder.buildSystemPrompt(GenderMode.NULLMODUS))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("NULLMODUS");
        }

        @ParameterizedTest
        @EnumSource(
            value = GenderMode.class,
            names = {"NULLMODUS"},
            mode = EnumSource.Mode.EXCLUDE
        )
        @DisplayName("sollte nicht-leere Prompts für alle aktiven Modi zurückgeben")
        void shouldReturnNonEmptyPromptForAllActiveModes(GenderMode mode) {
            // Act
            String systemPrompt = promptBuilder.buildSystemPrompt(mode);

            // Assert
            assertThat(systemPrompt)
                .as("System prompt for mode %s should not be empty", mode)
                .isNotNull()
                .isNotBlank();
        }

        @ParameterizedTest
        @EnumSource(
            value = GenderMode.class,
            names = {"NULLMODUS"},
            mode = EnumSource.Mode.EXCLUDE
        )
        @DisplayName("sollte deutsche Anweisungen für alle aktiven Modi enthalten")
        void shouldContainGermanInstructionsForAllActiveModes(GenderMode mode) {
            // Act
            String systemPrompt = promptBuilder.buildSystemPrompt(mode);

            // Assert - check for common German instruction words
            assertThat(systemPrompt.toLowerCase())
                .as("System prompt for mode %s should contain German instructions", mode)
                .containsAnyOf("wandle", "transformiere", "ändere", "ersetze", "forme");
        }

        @ParameterizedTest
        @EnumSource(
            value = GenderMode.class,
            names = {"NULLMODUS"},
            mode = EnumSource.Mode.EXCLUDE
        )
        @DisplayName("sollte Beispiele für alle aktiven Modi enthalten")
        void shouldContainExamplesForAllActiveModes(GenderMode mode) {
            // Act
            String systemPrompt = promptBuilder.buildSystemPrompt(mode);

            // Assert - check for example indicators
            assertThat(systemPrompt.toLowerCase())
                .as("System prompt for mode %s should contain examples", mode)
                .containsAnyOf("beispiel", "z.b.", "etwa:");
        }

        @Nested
        @DisplayName("GENERISCH_MASKULIN")
        class GenerischMaskulinTests {

            @Test
            @DisplayName("sollte 'maskulin' und 'Grundform' enthalten")
            void shouldContainMasculineAndBaseForm() {
                // Act
                String systemPrompt = promptBuilder.buildSystemPrompt(GenderMode.GENERISCH_MASKULIN);

                // Assert
                assertThat(systemPrompt.toLowerCase())
                    .contains("maskulin")
                    .containsAnyOf("grundform", "basis");
            }

            @Test
            @DisplayName("sollte Beispiel 'Lehrer' enthalten")
            void shouldContainTeacherExample() {
                // Act
                String systemPrompt = promptBuilder.buildSystemPrompt(GenderMode.GENERISCH_MASKULIN);

                // Assert
                assertThat(systemPrompt)
                    .contains("Lehrer");
            }
        }

        @Nested
        @DisplayName("LANGFORM")
        class LangformTests {

            @Test
            @DisplayName("sollte 'Beidnennung' oder 'und' enthalten")
            void shouldContainDualNotation() {
                // Act
                String systemPrompt = promptBuilder.buildSystemPrompt(GenderMode.LANGFORM);

                // Assert
                assertThat(systemPrompt.toLowerCase())
                    .containsAnyOf("beidnennung", "und", "beide");
            }

            @Test
            @DisplayName("sollte Beispiel 'Lehrerinnen und Lehrer' enthalten")
            void shouldContainFullDualNotationExample() {
                // Act
                String systemPrompt = promptBuilder.buildSystemPrompt(GenderMode.LANGFORM);

                // Assert
                assertThat(systemPrompt)
                    .containsAnyOf("Lehrerinnen und Lehrer", "innen und ");
            }
        }

        @Nested
        @DisplayName("BINNEN_I")
        class BinnenITests {

            @Test
            @DisplayName("sollte 'großes I' oder 'Binnen' enthalten")
            void shouldContainCapitalIDescription() {
                // Act
                String systemPrompt = promptBuilder.buildSystemPrompt(GenderMode.BINNEN_I);

                // Assert
                assertThat(systemPrompt.toLowerCase())
                    .containsAnyOf("großes i", "binnen", "binnen-i");
            }

            @Test
            @DisplayName("sollte Beispiel 'LehrerInnen' enthalten")
            void shouldContainBinnenIExample() {
                // Act
                String systemPrompt = promptBuilder.buildSystemPrompt(GenderMode.BINNEN_I);

                // Assert
                assertThat(systemPrompt)
                    .contains("Innen");
            }
        }

        @Nested
        @DisplayName("GLOTTISSCHLAG")
        class GlottisschlagTests {

            @Test
            @DisplayName("sollte 'Apostroph' oder Apostroph-Zeichen enthalten")
            void shouldContainApostropheDescription() {
                // Act
                String systemPrompt = promptBuilder.buildSystemPrompt(GenderMode.GLOTTISSCHLAG);

                // Assert
                assertThat(systemPrompt.toLowerCase())
                    .containsAnyOf("apostroph", "'");
            }

            @Test
            @DisplayName("sollte Beispiel 'Lehrer'innen' enthalten")
            void shouldContainApostropheExample() {
                // Act
                String systemPrompt = promptBuilder.buildSystemPrompt(GenderMode.GLOTTISSCHLAG);

                // Assert
                assertThat(systemPrompt)
                    .contains("'innen");
            }
        }

        @Nested
        @DisplayName("GENDER_STERN")
        class GenderSternTests {

            @Test
            @DisplayName("sollte 'Stern' oder Asterisk-Zeichen enthalten")
            void shouldContainAsteriskDescription() {
                // Act
                String systemPrompt = promptBuilder.buildSystemPrompt(GenderMode.GENDER_STERN);

                // Assert
                assertThat(systemPrompt.toLowerCase())
                    .containsAnyOf("stern", "*", "asterisk");
            }

            @Test
            @DisplayName("sollte Beispiel 'Lehrer*innen' enthalten")
            void shouldContainAsteriskExample() {
                // Act
                String systemPrompt = promptBuilder.buildSystemPrompt(GenderMode.GENDER_STERN);

                // Assert
                assertThat(systemPrompt)
                    .contains("*innen");
            }
        }

        @Nested
        @DisplayName("GENDER_DOPPELPUNKT")
        class GenderDoppelpunktTests {

            @Test
            @DisplayName("sollte 'Doppelpunkt' oder Doppelpunkt-Zeichen enthalten")
            void shouldContainColonDescription() {
                // Act
                String systemPrompt = promptBuilder.buildSystemPrompt(GenderMode.GENDER_DOPPELPUNKT);

                // Assert
                assertThat(systemPrompt.toLowerCase())
                    .containsAnyOf("doppelpunkt", ":");
            }

            @Test
            @DisplayName("sollte Beispiel 'Lehrer:innen' enthalten")
            void shouldContainColonExample() {
                // Act
                String systemPrompt = promptBuilder.buildSystemPrompt(GenderMode.GENDER_DOPPELPUNKT);

                // Assert
                assertThat(systemPrompt)
                    .contains(":innen");
            }
        }

        @Nested
        @DisplayName("INTELLIGENT (Kreutzer-System)")
        class IntelligentTests {

            @Test
            @DisplayName("sollte 'Kreutzer' erwähnen")
            void shouldMentionKreutzer() {
                // Act
                String systemPrompt = promptBuilder.buildSystemPrompt(GenderMode.INTELLIGENT);

                // Assert
                assertThat(systemPrompt)
                    .containsIgnoringCase("Kreutzer");
            }

            @Test
            @DisplayName("sollte 'drei Formen' oder 'drei distinkte' erwähnen")
            void shouldMentionThreeForms() {
                // Act
                String systemPrompt = promptBuilder.buildSystemPrompt(GenderMode.INTELLIGENT);

                // Assert
                assertThat(systemPrompt.toLowerCase())
                    .containsAnyOf("drei formen", "drei distinkte", "dreiteilung");
            }

            @Test
            @DisplayName("sollte '-erer' Endung für männliche Form erwähnen")
            void shouldMentionErererEnding() {
                // Act
                String systemPrompt = promptBuilder.buildSystemPrompt(GenderMode.INTELLIGENT);

                // Assert
                assertThat(systemPrompt)
                    .contains("-erer");
            }

            @Test
            @DisplayName("sollte Beispiele für alle drei Formen enthalten")
            void shouldContainExamplesForAllThreeForms() {
                // Act
                String systemPrompt = promptBuilder.buildSystemPrompt(GenderMode.INTELLIGENT);

                // Assert - should show masculine, feminine, neutral forms
                assertThat(systemPrompt)
                    .containsAnyOf("Lehrerer", "Fußgängerer", "Baggerführerer")
                    .containsAnyOf("Lehrerin", "Fußgängerin", "Baggerführerin")
                    .containsAnyOf("Lehrer", "Fußgänger", "Baggerführer");
            }

            @Test
            @DisplayName("sollte Verwendungsregeln erklären")
            void shouldExplainUsageRules() {
                // Act
                String systemPrompt = promptBuilder.buildSystemPrompt(GenderMode.INTELLIGENT);

                // Assert - should explain when to use which form
                assertThat(systemPrompt.toLowerCase())
                    .containsAnyOf("männlich", "weiblich", "neutral", "unbekannt", "irrelevant");
            }

            @Test
            @DisplayName("sollte Vorteile wie 'screenreader-freundlich' erwähnen")
            void shouldMentionBenefits() {
                // Act
                String systemPrompt = promptBuilder.buildSystemPrompt(GenderMode.INTELLIGENT);

                // Assert
                assertThat(systemPrompt.toLowerCase())
                    .containsAnyOf("screenreader", "kürzer", "keine sonderzeichen", "vorteil");
            }
        }
    }

    @Nested
    @DisplayName("buildUserPrompt()")
    class BuildUserPromptTests {

        @Test
        @DisplayName("sollte nur Text zurückgeben wenn context null ist")
        void shouldReturnOnlyTextWhenContextIsNull() {
            // Arrange
            String text = "Die Lehrer und Schüler der Schule...";

            // Act
            String userPrompt = promptBuilder.buildUserPrompt(text, null);

            // Assert
            assertThat(userPrompt)
                .isEqualTo(text)
                .doesNotContain("Kontext:");
        }

        @Test
        @DisplayName("sollte nur Text zurückgeben wenn context leer ist")
        void shouldReturnOnlyTextWhenContextIsEmpty() {
            // Arrange
            String text = "Die Lehrer und Schüler der Schule...";

            // Act
            String userPrompt = promptBuilder.buildUserPrompt(text, "");

            // Assert
            assertThat(userPrompt)
                .isEqualTo(text)
                .doesNotContain("Kontext:");
        }

        @Test
        @DisplayName("sollte nur Text zurückgeben wenn context nur Whitespace ist")
        void shouldReturnOnlyTextWhenContextIsWhitespace() {
            // Arrange
            String text = "Die Lehrer und Schüler der Schule...";

            // Act
            String userPrompt = promptBuilder.buildUserPrompt(text, "   ");

            // Assert
            assertThat(userPrompt)
                .isEqualTo(text)
                .doesNotContain("Kontext:");
        }

        @Test
        @DisplayName("sollte Text mit Kontext zurückgeben wenn context vorhanden ist")
        void shouldReturnTextWithContextWhenContextProvided() {
            // Arrange
            String text = "Die Lehrer und Schüler der Schule...";
            String context = "formal";

            // Act
            String userPrompt = promptBuilder.buildUserPrompt(text, context);

            // Assert
            assertThat(userPrompt)
                .contains("Kontext:")
                .contains(context)
                .contains("Text")
                .contains(text);
        }

        @Test
        @DisplayName("sollte Kontext vor Text platzieren")
        void shouldPlaceContextBeforeText() {
            // Arrange
            String text = "Die Lehrer und Schüler der Schule...";
            String context = "formal";

            // Act
            String userPrompt = promptBuilder.buildUserPrompt(text, context);

            // Assert
            int contextIndex = userPrompt.indexOf("Kontext:");
            int textIndex = userPrompt.indexOf(text);
            assertThat(contextIndex)
                .as("Context should appear before text")
                .isLessThan(textIndex);
        }

        @Test
        @DisplayName("sollte Newlines zwischen Kontext und Text enthalten")
        void shouldContainNewlinesBetweenContextAndText() {
            // Arrange
            String text = "Die Lehrer und Schüler der Schule...";
            String context = "formal";

            // Act
            String userPrompt = promptBuilder.buildUserPrompt(text, context);

            // Assert
            assertThat(userPrompt)
                .matches("(?s).*Kontext:.*\\n+.*Text.*\\n+.*Die Lehrer.*");
        }

        @Test
        @DisplayName("sollte verschiedene Context-Werte korrekt verarbeiten")
        void shouldHandleDifferentContextValues() {
            // Arrange
            String text = "Die Lehrer und Schüler der Schule...";
            String[] contexts = {"formal", "informell", "wissenschaftlich", "Marketing-Text"};

            for (String context : contexts) {
                // Act
                String userPrompt = promptBuilder.buildUserPrompt(text, context);

                // Assert
                assertThat(userPrompt)
                    .as("Should contain context value: %s", context)
                    .contains(context);
            }
        }

        @Test
        @DisplayName("sollte leeren Text akzeptieren")
        void shouldAcceptEmptyText() {
            // Act
            String userPrompt = promptBuilder.buildUserPrompt("", "formal");

            // Assert
            assertThat(userPrompt)
                .isNotNull()
                .contains("Kontext:");
        }

        @Test
        @DisplayName("sollte null Text behandeln ohne Exception")
        void shouldHandleNullTextWithoutException() {
            // Act & Assert - should not throw
            String userPrompt = promptBuilder.buildUserPrompt(null, "formal");
            assertThat(userPrompt).isNotNull();
        }
    }

    @Nested
    @DisplayName("Edge Cases und Spezialfälle")
    class EdgeCaseTests {

        @Test
        @DisplayName("sollte identische System-Prompts für gleichen Modus zurückgeben (Idempotenz)")
        void shouldReturnIdenticalPromptsForSameMode() {
            // Act
            String prompt1 = promptBuilder.buildSystemPrompt(GenderMode.INTELLIGENT);
            String prompt2 = promptBuilder.buildSystemPrompt(GenderMode.INTELLIGENT);

            // Assert
            assertThat(prompt1).isEqualTo(prompt2);
        }

        @Test
        @DisplayName("sollte unterschiedliche System-Prompts für verschiedene Modi zurückgeben")
        void shouldReturnDifferentPromptsForDifferentModes() {
            // Act
            String promptIntelligent = promptBuilder.buildSystemPrompt(GenderMode.INTELLIGENT);
            String promptStern = promptBuilder.buildSystemPrompt(GenderMode.GENDER_STERN);

            // Assert
            assertThat(promptIntelligent).isNotEqualTo(promptStern);
        }

        @Test
        @DisplayName("sollte sehr lange Texte in User-Prompts verarbeiten")
        void shouldHandleVeryLongTexts() {
            // Arrange
            String longText = "Die Lehrer und Schüler ".repeat(100);

            // Act
            String userPrompt = promptBuilder.buildUserPrompt(longText, "formal");

            // Assert
            assertThat(userPrompt)
                .contains(longText)
                .contains("Kontext:");
        }

        @Test
        @DisplayName("sollte Sonderzeichen in Text und Context korrekt verarbeiten")
        void shouldHandleSpecialCharactersInTextAndContext() {
            // Arrange
            String textWithSpecialChars = "Die Schüler*innen & Lehrer:innen (m/w/d) – eine Übersicht!";
            String contextWithSpecialChars = "formal & höflich";

            // Act
            String userPrompt = promptBuilder.buildUserPrompt(textWithSpecialChars, contextWithSpecialChars);

            // Assert
            assertThat(userPrompt)
                .contains(textWithSpecialChars)
                .contains(contextWithSpecialChars);
        }
    }
}
