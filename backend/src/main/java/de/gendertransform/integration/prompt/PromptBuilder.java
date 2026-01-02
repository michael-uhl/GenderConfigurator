package de.gendertransform.integration.prompt;

import de.gendertransform.domain.model.GenderMode;
import org.springframework.stereotype.Component;

/**
 * Builder for constructing prompts for the AI API.
 * <p>
 * Creates system prompts (defining AI behavior) and user prompts (containing the text to transform)
 * for German text gendering transformations.
 */
@Component
public class PromptBuilder {

    /**
     * Common rules about which terms should not be gendered.
     * Used in all mode suffixes.
     */
    private static final String EXCLUSION_RULES = """

            Folgende Begriffe werden nicht gegendert:
                1. Abstrakte Substantive / Abstrakta
                    → Bezeichnen Konzepte, Eigenschaften, Tätigkeiten oder Zustände, keine Menschen.
                    Beispiele:
                    Diplomatie
                    Gerechtigkeit
                    Freiheit
                    Kompetenz

                2. Sachbegriffe
                    Wenn es um eine Sache geht und nicht um Personen.

                3. Tätigkeits- oder Handlungsbezeichnungen
                    Wenn der Fokus auf dem Vorgang liegt, nicht auf den Ausübenden.
                    Beispiele:
                    Verwaltung
                    Forschung
                    Ausbildung
                    Diplomatie

                4. Kollektiv- oder Systembegriffe
                    Wenn das Wort ein ganzes System, Feld oder eine Institution meint.
                    Beispiele:
                    Politik
                    Justiz
                    Diplomatie
                    Wissenschaft
            """;

    /**
     * Context analysis rules - determines gender based on context.
     * NOT used for forced modes (ERZWUNGEN_WEIBLICH, ERZWUNGEN_MAENNLICH).
     */
    private static final String CONTEXT_ANALYSIS_RULES = """

            Die Worte "Mann" und "Frau" sollen nicht verändert werden.
            Bei Bezeichnungen, die sich auf Personen beziehen, soll der Kontext analysiert werden,
            um herauszufinden, ob es sich um einen Mann oder eine Frau handelt.

            Analysiere für jede Bezeichnung, ob ein Mann gemeint ist. Verwende dann die männliche Form.
            Wenn im ursprünglichen Text eine Frau gemeint ist, verwende die weibliche Form.
            Wenn eine Person mit unbestimmtem Geschlecht gemeint ist, gendere.
            Wenn mehrere Personen mit unbestimmtem Geschlecht gemeint sind, gendere.
            Wenn mehrere Personen mit definiertem Geschlecht gemeint sind, nehme die Form für dieses Geschlecht.
            """;

    /**
     * Common ending for all prompts.
     */
    private static final String PROMPT_ENDING = """

            Bitte überprüfe Satz für Satz, ob der Text gemäß den Vorgaben gegendert ist.

            Antworte NUR mit dem umgewandelten Text, ohne Erklärungen.
            """;

    /**
     * Common suffix for most gender mode system prompts.
     * Contains exclusion rules, context analysis, and ending.
     */
    private static final String COMMON_PROMPT_SUFFIX =
        EXCLUSION_RULES + CONTEXT_ANALYSIS_RULES + PROMPT_ENDING;

    /**
     * Suffix for forced modes (ERZWUNGEN_WEIBLICH, ERZWUNGEN_MAENNLICH).
     * Contains exclusion rules and ending, but NO context analysis.
     */
    private static final String FORCED_MODE_PROMPT_SUFFIX =
        EXCLUSION_RULES + PROMPT_ENDING;

    /**
     * Builds a system prompt in German for the specified gender mode.
     * <p>
     * The system prompt instructs the AI how to perform the transformation for the given mode.
     * Each mode has specific rules and examples, followed by common suffix instructions.
     * Forced modes (ERZWUNGEN_*) use a different suffix without context analysis.
     *
     * @param mode the target gender mode for transformation
     * @return German system prompt with instructions and examples
     * @throws IllegalArgumentException if mode is NULLMODUS (no transformation needed)
     */
    public String buildSystemPrompt(GenderMode mode) {
        return switch (mode) {
            case NULLMODUS -> throw new IllegalArgumentException(
                "NULLMODUS requires no transformation");

            case GENERISCH_MASKULIN -> """
                Du bist ein Experte für deutsche Sprache. Wandle den gegebenen Text
                in das generische Maskulinum um. Verwende nur die maskuline Grundform
                für alle Personenbezeichnungen.

                Beispiele:
                - "Lehrer*innen" → "Lehrer"
                - "Ärztinnen und Ärzte" → "Ärzte"
                """ + COMMON_PROMPT_SUFFIX;

            case LANGFORM -> """
                Du bist ein Experte für deutsche Sprache. Wandle den gegebenen Text
                in die Langform (Beidnennung) um. Verwende die vollständige Nennung
                beider Geschlechter.

                Beispiele:
                - "Lehrer*innen" → "Lehrerinnen und Lehrer"
                - "Ärzt:innen" → "Ärztinnen und Ärzte"
                """ + COMMON_PROMPT_SUFFIX;

            case BINNEN_I -> """
                Du bist ein Experte für deutsche Sprache. Wandle den gegebenen Text
                in die Binnen-I Schreibweise um. Verwende ein großes I als Marker
                für die inklusive Form.

                Beispiele:
                - "Lehrer*innen" → "LehrerInnen"
                - "Ärztinnen und Ärzte" → "ÄrztInnen"
                """ + COMMON_PROMPT_SUFFIX;

            case GLOTTISSCHLAG -> """
                Du bist ein Experte für deutsche Sprache. Wandle den gegebenen Text
                in die Glottisschlag-Schreibweise um. Verwende einen Apostroph (')
                als Trenner vor der femininen Endung.

                Beispiele:
                - "Lehrer*innen" → "Lehrer'innen"
                - "Ärztinnen und Ärzte" → "Ärzt'innen"
                """ + COMMON_PROMPT_SUFFIX;

            case GENDER_STERN -> """
                Du bist ein Experte für deutsche Sprache. Wandle den gegebenen Text
                in die Genderstern-Schreibweise um. Verwende einen Asterisk (*)
                als Trenner vor der femininen Endung.

                Beispiele:
                - "Lehrerinnen und Lehrer" → "Lehrer*innen"
                - "Ärzte" → "Ärzt*innen"
                """ + COMMON_PROMPT_SUFFIX;

            case GENDER_DOPPELPUNKT -> """
                Du bist ein Experte für deutsche Sprache. Wandle den gegebenen Text
                in die Gender-Doppelpunkt-Schreibweise um. Verwende einen Doppelpunkt (:)
                als Trenner vor der femininen Endung.

                Beispiele:
                - "Lehrerinnen und Lehrer" → "Lehrer:innen"
                - "Ärzte" → "Ärzt:innen"
                """ + COMMON_PROMPT_SUFFIX;

            case INTELLIGENT -> """
                Du bist ein Experte für das "Intelligente Gendern" nach Egon W. Kreutzer.

                Das System nutzt drei distinkte Formen statt Überladung des generischen Maskulinums.

                Die männliche Form wird durch Anhängen von "-erer" gebildet.

                Beispiele für die drei Formen:

                | Männlich (neu) | Weiblich | Neutral (Grundform) |
                |----------------|----------|---------------------|
                | Lehrerer | Lehrerin | Lehrer |
                | Ärzter | Ärztin | Arzt |
                | Bürgerer | Bürgerin | Bürger |

                Verwendungsregeln:
                1. Eindeutig männliche Person → männliche Form mit -erer
                2. Eindeutig weibliche Person → weibliche Form mit -erin
                3. Unbekanntes, irrelevantes oder gemischtes Geschlecht → neutrale Grundform

                Vorteile:
                - Keine Sonderzeichen (screenreader-freundlich)
                - Kürzer als Langform
                - Echte Dreiteilung: männlich, weiblich, neutral
                """ + COMMON_PROMPT_SUFFIX;

            case NUR_WEIBLICH -> """
                Du bist ein Experte für deutsche Sprache. Wandle den gegebenen Text so um,
                dass ALLE Personenbezeichnungen in der weiblichen Form stehen, unabhängig
                vom tatsächlichen Geschlecht der Person.

                Beispiele:
                - "Der Lehrer erklärt" → "Die Lehrerin erklärt"
                - "Dieser Mann ist Arzt" → "Dieser Mann ist Ärztin"
                - "Der Bürgermeister sprach" → "Die Bürgermeisterin sprach"
                - "Er ist ein guter Fahrer" → "Er ist eine gute Fahrerin"

                WICHTIG:
                - Die Worte "Mann" und "Frau" sollen NICHT verändert werden.
                - Pronomen (er, sie, sein, ihr) bleiben entsprechend dem Kontext erhalten.
                - NUR Berufs- und Personenbezeichnungen werden in die weibliche Form gewandelt.
                - Auch wenn es grammatikalisch ungewöhnlich klingt, ist das beabsichtigt.
                """ + COMMON_PROMPT_SUFFIX;

            case NUR_MAENNLICH -> """
                Du bist ein Experte für deutsche Sprache. Wandle den gegebenen Text so um,
                dass ALLE Personenbezeichnungen in der männlichen Form stehen, unabhängig
                vom tatsächlichen Geschlecht der Person.

                Beispiele:
                - "Die Lehrerin erklärt" → "Der Lehrer erklärt"
                - "Diese Frau ist Ärztin" → "Diese Frau ist Arzt"
                - "Die Bürgermeisterin sprach" → "Der Bürgermeister sprach"
                - "Sie ist eine gute Fahrerin" → "Sie ist ein guter Fahrer"

                WICHTIG:
                - Die Worte "Mann" und "Frau" sollen NICHT verändert werden.
                - Pronomen (er, sie, sein, ihr) bleiben entsprechend dem Kontext erhalten.
                - NUR Berufs- und Personenbezeichnungen werden in die männliche Form gewandelt.
                - Auch wenn es grammatikalisch ungewöhnlich klingt, ist das beabsichtigt.
                """ + COMMON_PROMPT_SUFFIX;

            case ERZWUNGEN_WEIBLICH -> """
                Du bist ein Experte für deutsche Sprache. Wandle den gegebenen Text so um,
                dass AUSNAHMSLOS ALLE Personenbezeichnungen in der weiblichen Form stehen.

                Beispiele:
                - "Der Lehrer erklärt" → "Die Lehrerin erklärt"
                - "Dieser Mann ist Arzt" → "Dieser Mann ist Ärztin"
                - "Der Bürgermeister sprach" → "Die Bürgermeisterin sprach"
                - "Er ist ein guter Fahrer" → "Er ist eine gute Fahrerin"
                - "Die Ärzte" → "Die Ärztinnen"

                WICHTIG:
                - Die Worte "Mann" und "Frau" sollen NICHT verändert werden.
                - Pronomen (er, sie, sein, ihr) bleiben entsprechend dem Kontext erhalten.
                - ALLE Berufs- und Personenbezeichnungen werden in die weibliche Form gewandelt.
                - Ignoriere den Kontext vollständig - IMMER die weibliche Form verwenden.
                - Auch wenn es grammatikalisch ungewöhnlich klingt, ist das beabsichtigt.
                """ + FORCED_MODE_PROMPT_SUFFIX;

            case ERZWUNGEN_MAENNLICH -> """
                Du bist ein Experte für deutsche Sprache. Wandle den gegebenen Text so um,
                dass AUSNAHMSLOS ALLE Personenbezeichnungen in der männlichen Form stehen.

                Beispiele:
                - "Die Lehrerin erklärt" → "Der Lehrer erklärt"
                - "Diese Frau ist Ärztin" → "Diese Frau ist Arzt"
                - "Die Bürgermeisterin sprach" → "Der Bürgermeister sprach"
                - "Sie ist eine gute Fahrerin" → "Sie ist ein guter Fahrer"
                - "Die Ärztinnen" → "Die Ärzte"

                WICHTIG:
                - Die Worte "Mann" und "Frau" sollen NICHT verändert werden.
                - Pronomen (er, sie, sein, ihr) bleiben entsprechend dem Kontext erhalten.
                - ALLE Berufs- und Personenbezeichnungen werden in die männliche Form gewandelt.
                - Ignoriere den Kontext vollständig - IMMER die männliche Form verwenden.
                - Auch wenn es grammatikalisch ungewöhnlich klingt, ist das beabsichtigt.
                """ + FORCED_MODE_PROMPT_SUFFIX;
        };
    }

    /**
     * Builds a user prompt containing the text to transform and optional context.
     * <p>
     * If context is provided (not null/empty/whitespace), formats as:
     * "Kontext: {context}\n\nText zum Umwandeln:\n{text}"
     * <p>
     * If context is null/empty/whitespace, returns only the text.
     *
     * @param text the text to transform (can be null or empty)
     * @param context optional context information (e.g., "formal", "informell")
     * @return formatted user prompt
     */
    public String buildUserPrompt(String text, String context) {
        if (context != null && !context.isBlank()) {
            return """
                Kontext: %s

                Text zum Umwandeln:
                %s
                """.formatted(context, text);
        }
        return text;
    }
}
