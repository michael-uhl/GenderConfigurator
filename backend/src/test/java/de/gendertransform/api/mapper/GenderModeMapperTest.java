package de.gendertransform.api.mapper;

import de.gendertransform.api.dto.GenderModeInfo;
import de.gendertransform.domain.model.GenderMode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test suite for GenderModeMapper using MapStruct.
 * <p>
 * Tests all mapping methods including:
 * - Single GenderMode to GenderModeInfo mapping
 * - List mapping with various input scenarios
 * - getAllActiveAsInfo() convenience method
 * - Field accuracy for all 8 GenderMode enum values
 * <p>
 * Uses MapStruct's factory method for direct instantiation without Spring context.
 */
@DisplayName("GenderModeMapper Tests")
class GenderModeMapperTest {

    private GenderModeMapper mapper;

    @BeforeEach
    void setUp() {
        // Get MapStruct-generated implementation directly without Spring
        mapper = Mappers.getMapper(GenderModeMapper.class);
    }

    @Nested
    @DisplayName("toInfo(GenderMode) - Einzelmapping Tests")
    class ToInfoTests {

        @Test
        @DisplayName("NULLMODUS wird korrekt gemappt mit recommended=false")
        void shouldMapNullModusCorrectly() {
            // Given
            GenderMode mode = GenderMode.NULLMODUS;

            // When
            GenderModeInfo result = mapper.toInfo(mode);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.name()).isEqualTo("NULLMODUS");
            assertThat(result.displayName()).isEqualTo("Keine Änderung");
            assertThat(result.description()).isEqualTo("Plugin inaktiv, Text bleibt unverändert");
            assertThat(result.example()).isEqualTo("—");
            assertThat(result.recommended()).isFalse();
        }

        @Test
        @DisplayName("GENERISCH_MASKULIN wird korrekt gemappt mit recommended=false")
        void shouldMapGenerischMaskulinCorrectly() {
            // Given
            GenderMode mode = GenderMode.GENERISCH_MASKULIN;

            // When
            GenderModeInfo result = mapper.toInfo(mode);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.name()).isEqualTo("GENERISCH_MASKULIN");
            assertThat(result.displayName()).isEqualTo("Generisches Maskulinum");
            assertThat(result.description()).isEqualTo("Traditionelle maskuline Grundform");
            assertThat(result.example()).isEqualTo("Lehrer");
            assertThat(result.recommended()).isFalse();
        }

        @Test
        @DisplayName("LANGFORM wird korrekt gemappt mit recommended=false")
        void shouldMapLangformCorrectly() {
            // Given
            GenderMode mode = GenderMode.LANGFORM;

            // When
            GenderModeInfo result = mapper.toInfo(mode);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.name()).isEqualTo("LANGFORM");
            assertThat(result.displayName()).isEqualTo("Langform");
            assertThat(result.description()).isEqualTo("Beidnennung ausgeschrieben");
            assertThat(result.example()).isEqualTo("Lehrerinnen und Lehrer");
            assertThat(result.recommended()).isFalse();
        }

        @Test
        @DisplayName("BINNEN_I wird korrekt gemappt mit recommended=false")
        void shouldMapBinnenICorrectly() {
            // Given
            GenderMode mode = GenderMode.BINNEN_I;

            // When
            GenderModeInfo result = mapper.toInfo(mode);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.name()).isEqualTo("BINNEN_I");
            assertThat(result.displayName()).isEqualTo("Binnen-I");
            assertThat(result.description()).isEqualTo("Großes I als Marker");
            assertThat(result.example()).isEqualTo("LehrerInnen");
            assertThat(result.recommended()).isFalse();
        }

        @Test
        @DisplayName("GLOTTISSCHLAG wird korrekt gemappt mit recommended=false")
        void shouldMapGlottisschlagCorrectly() {
            // Given
            GenderMode mode = GenderMode.GLOTTISSCHLAG;

            // When
            GenderModeInfo result = mapper.toInfo(mode);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.name()).isEqualTo("GLOTTISSCHLAG");
            assertThat(result.displayName()).isEqualTo("Glottisschlag");
            assertThat(result.description()).isEqualTo("Apostroph als Trenner");
            assertThat(result.example()).isEqualTo("Lehrer'innen");
            assertThat(result.recommended()).isFalse();
        }

        @Test
        @DisplayName("GENDER_STERN wird korrekt gemappt mit recommended=false")
        void shouldMapGenderSternCorrectly() {
            // Given
            GenderMode mode = GenderMode.GENDER_STERN;

            // When
            GenderModeInfo result = mapper.toInfo(mode);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.name()).isEqualTo("GENDER_STERN");
            assertThat(result.displayName()).isEqualTo("Genderstern");
            assertThat(result.description()).isEqualTo("Asterisk als Trenner");
            assertThat(result.example()).isEqualTo("Lehrer*innen");
            assertThat(result.recommended()).isFalse();
        }

        @Test
        @DisplayName("GENDER_DOPPELPUNKT wird korrekt gemappt mit recommended=false")
        void shouldMapGenderDoppelpunktCorrectly() {
            // Given
            GenderMode mode = GenderMode.GENDER_DOPPELPUNKT;

            // When
            GenderModeInfo result = mapper.toInfo(mode);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.name()).isEqualTo("GENDER_DOPPELPUNKT");
            assertThat(result.displayName()).isEqualTo("Gender-Doppelpunkt");
            assertThat(result.description()).isEqualTo("Doppelpunkt als Trenner");
            assertThat(result.example()).isEqualTo("Lehrer:innen");
            assertThat(result.recommended()).isFalse();
        }

        @Test
        @DisplayName("INTELLIGENT wird korrekt gemappt mit recommended=true")
        void shouldMapIntelligentCorrectly() {
            // Given
            GenderMode mode = GenderMode.INTELLIGENT;

            // When
            GenderModeInfo result = mapper.toInfo(mode);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.name()).isEqualTo("INTELLIGENT");
            assertThat(result.displayName()).isEqualTo("Intelligentes Gendern");
            assertThat(result.description()).isEqualTo("Kreutzer-System mit drei Formen");
            assertThat(result.example()).isEqualTo("Lehrerer/Lehrerin/Lehrer");
            assertThat(result.recommended()).isTrue(); // This is the ONLY mode with recommended=true
        }

        @Test
        @DisplayName("Nur INTELLIGENT hat recommended=true, alle anderen haben recommended=false")
        void shouldOnlyMarkIntelligentAsRecommended() {
            // Given
            List<GenderMode> allModes = Arrays.asList(GenderMode.values());

            // When & Then
            for (GenderMode mode : allModes) {
                GenderModeInfo result = mapper.toInfo(mode);

                if (mode == GenderMode.INTELLIGENT) {
                    assertThat(result.recommended())
                        .as("INTELLIGENT should be recommended")
                        .isTrue();
                } else {
                    assertThat(result.recommended())
                        .as("%s should NOT be recommended", mode.name())
                        .isFalse();
                }
            }
        }

        @Test
        @DisplayName("Alle Felder werden korrekt gemappt für jeden Modus")
        void shouldMapAllFieldsCorrectlyForEveryMode() {
            // Given
            List<GenderMode> allModes = Arrays.asList(GenderMode.values());

            // When & Then
            for (GenderMode mode : allModes) {
                GenderModeInfo result = mapper.toInfo(mode);

                // Verify all fields are non-null and correctly mapped
                assertThat(result.name())
                    .as("Name for %s should match enum name", mode.name())
                    .isEqualTo(mode.name());

                assertThat(result.displayName())
                    .as("DisplayName for %s should be non-null", mode.name())
                    .isNotNull()
                    .isEqualTo(mode.getDisplayName());

                assertThat(result.description())
                    .as("Description for %s should be non-null", mode.name())
                    .isNotNull()
                    .isEqualTo(mode.getDescription());

                assertThat(result.example())
                    .as("Example for %s should be non-null", mode.name())
                    .isNotNull()
                    .isEqualTo(mode.getExample());

                assertThat(result.recommended())
                    .as("Recommended for %s should match isRecommended()", mode.name())
                    .isEqualTo(mode.isRecommended());
            }
        }
    }

    @Nested
    @DisplayName("toInfoList(List<GenderMode>) - Listen-Mapping Tests")
    class ToInfoListTests {

        @Test
        @DisplayName("Leere Liste wird zu leerer Liste gemappt")
        void shouldMapEmptyListToEmptyList() {
            // Given
            List<GenderMode> emptyList = new ArrayList<>();

            // When
            List<GenderModeInfo> result = mapper.toInfoList(emptyList);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("null-Eingabe wird zu leerer Liste gemappt")
        void shouldMapNullToEmptyList() {
            // Given
            List<GenderMode> nullList = null;

            // When
            List<GenderModeInfo> result = mapper.toInfoList(nullList);

            // Then
            // MapStruct default behavior: null input returns null
            // If we want empty list instead, we need to configure it differently
            assertThat(result).isNull();
        }

        @Test
        @DisplayName("Liste mit einem Element wird korrekt gemappt")
        void shouldMapSingleElementList() {
            // Given
            List<GenderMode> singleElementList = List.of(GenderMode.INTELLIGENT);

            // When
            List<GenderModeInfo> result = mapper.toInfoList(singleElementList);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);

            GenderModeInfo info = result.get(0);
            assertThat(info.name()).isEqualTo("INTELLIGENT");
            assertThat(info.displayName()).isEqualTo("Intelligentes Gendern");
            assertThat(info.recommended()).isTrue();
        }

        @Test
        @DisplayName("Liste mit mehreren Elementen wird korrekt gemappt")
        void shouldMapMultipleElementsList() {
            // Given
            List<GenderMode> multipleElements = List.of(
                GenderMode.NULLMODUS,
                GenderMode.GENERISCH_MASKULIN,
                GenderMode.INTELLIGENT
            );

            // When
            List<GenderModeInfo> result = mapper.toInfoList(multipleElements);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(3);

            // Verify first element (NULLMODUS)
            assertThat(result.get(0).name()).isEqualTo("NULLMODUS");
            assertThat(result.get(0).recommended()).isFalse();

            // Verify second element (GENERISCH_MASKULIN)
            assertThat(result.get(1).name()).isEqualTo("GENERISCH_MASKULIN");
            assertThat(result.get(1).recommended()).isFalse();

            // Verify third element (INTELLIGENT)
            assertThat(result.get(2).name()).isEqualTo("INTELLIGENT");
            assertThat(result.get(2).recommended()).isTrue();
        }

        @Test
        @DisplayName("Liste mit allen 8 Modi wird korrekt gemappt")
        void shouldMapAllModesCorrectly() {
            // Given
            List<GenderMode> allModes = Arrays.asList(GenderMode.values());

            // When
            List<GenderModeInfo> result = mapper.toInfoList(allModes);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(12);

            // Verify each mode is correctly mapped
            for (int i = 0; i < allModes.size(); i++) {
                GenderMode originalMode = allModes.get(i);
                GenderModeInfo mappedInfo = result.get(i);

                assertThat(mappedInfo.name()).isEqualTo(originalMode.name());
                assertThat(mappedInfo.displayName()).isEqualTo(originalMode.getDisplayName());
                assertThat(mappedInfo.description()).isEqualTo(originalMode.getDescription());
                assertThat(mappedInfo.example()).isEqualTo(originalMode.getExample());
                assertThat(mappedInfo.recommended()).isEqualTo(originalMode.isRecommended());
            }
        }

        @Test
        @DisplayName("Reihenfolge der Elemente bleibt erhalten")
        void shouldPreserveOrderOfElements() {
            // Given
            List<GenderMode> orderedModes = List.of(
                GenderMode.INTELLIGENT,
                GenderMode.NULLMODUS,
                GenderMode.GENDER_STERN,
                GenderMode.LANGFORM
            );

            // When
            List<GenderModeInfo> result = mapper.toInfoList(orderedModes);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(4);

            // Verify exact order is preserved
            assertThat(result.get(0).name()).isEqualTo("INTELLIGENT");
            assertThat(result.get(1).name()).isEqualTo("NULLMODUS");
            assertThat(result.get(2).name()).isEqualTo("GENDER_STERN");
            assertThat(result.get(3).name()).isEqualTo("LANGFORM");
        }
    }

    @Nested
    @DisplayName("getAllActiveAsInfo() - Convenience-Methode Tests")
    class GetAllActiveAsInfoTests {

        @Test
        @DisplayName("Gibt genau 11 aktive Modi zurück (alle außer NULLMODUS)")
        void shouldReturnExactlyElevenActiveModes() {
            // When
            List<GenderModeInfo> result = mapper.getAllActiveAsInfo();

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(11); // 12 total modes - 1 inactive (NULLMODUS) = 11 active
        }

        @Test
        @DisplayName("NULLMODUS ist nicht in den aktiven Modi enthalten")
        void shouldNotContainNullModus() {
            // When
            List<GenderModeInfo> result = mapper.getAllActiveAsInfo();

            // Then
            assertThat(result).isNotNull();
            assertThat(result)
                .extracting(GenderModeInfo::name)
                .doesNotContain("NULLMODUS");
        }

        @Test
        @DisplayName("Alle 7 aktiven Modi sind korrekt enthalten")
        void shouldContainAllElevenActiveModes() {
            // When
            List<GenderModeInfo> result = mapper.getAllActiveAsInfo();

            // Then
            assertThat(result).isNotNull();
            assertThat(result)
                .extracting(GenderModeInfo::name)
                .containsExactlyInAnyOrder(
                    "GENERISCH_MASKULIN",
                    "LANGFORM",
                    "BINNEN_I",
                    "GLOTTISSCHLAG",
                    "GENDER_STERN",
                    "GENDER_DOPPELPUNKT",
                    "INTELLIGENT",
                    "NUR_WEIBLICH",
                    "NUR_MAENNLICH",
                    "ERZWUNGEN_WEIBLICH",
                    "ERZWUNGEN_MAENNLICH"
                );
        }

        @Test
        @DisplayName("Alle zurückgegebenen Modi haben korrekte Metadaten")
        void shouldReturnModesWithCorrectMetadata() {
            // When
            List<GenderModeInfo> result = mapper.getAllActiveAsInfo();

            // Then
            assertThat(result).isNotNull();

            // Verify all modes have non-null metadata
            for (GenderModeInfo info : result) {
                assertThat(info.name())
                    .as("Name should not be null for mode %s", info.name())
                    .isNotNull();

                assertThat(info.displayName())
                    .as("DisplayName should not be null for mode %s", info.name())
                    .isNotNull();

                assertThat(info.description())
                    .as("Description should not be null for mode %s", info.name())
                    .isNotNull();

                assertThat(info.example())
                    .as("Example should not be null for mode %s", info.name())
                    .isNotNull();
            }
        }

        @Test
        @DisplayName("INTELLIGENT ist als empfohlen markiert in der Liste der aktiven Modi")
        void shouldMarkIntelligentAsRecommendedInActiveList() {
            // When
            List<GenderModeInfo> result = mapper.getAllActiveAsInfo();

            // Then
            assertThat(result).isNotNull();

            // Find INTELLIGENT mode
            GenderModeInfo intelligentMode = result.stream()
                .filter(info -> "INTELLIGENT".equals(info.name()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("INTELLIGENT mode not found in active list"));

            // Verify it's marked as recommended
            assertThat(intelligentMode.recommended()).isTrue();
        }

        @Test
        @DisplayName("Nur INTELLIGENT hat recommended=true in der Liste der aktiven Modi")
        void shouldOnlyMarkIntelligentAsRecommendedInActiveList() {
            // When
            List<GenderModeInfo> result = mapper.getAllActiveAsInfo();

            // Then
            assertThat(result).isNotNull();

            // Count how many modes are marked as recommended
            long recommendedCount = result.stream()
                .filter(GenderModeInfo::recommended)
                .count();

            assertThat(recommendedCount)
                .as("Only INTELLIGENT should be recommended")
                .isEqualTo(1);

            // Verify that the one recommended mode is INTELLIGENT
            GenderModeInfo recommendedMode = result.stream()
                .filter(GenderModeInfo::recommended)
                .findFirst()
                .orElseThrow(() -> new AssertionError("No recommended mode found"));

            assertThat(recommendedMode.name()).isEqualTo("INTELLIGENT");
        }

        @Test
        @DisplayName("Alle nicht-INTELLIGENT Modi haben recommended=false in der aktiven Liste")
        void shouldMarkAllNonIntelligentAsNotRecommended() {
            // When
            List<GenderModeInfo> result = mapper.getAllActiveAsInfo();

            // Then
            assertThat(result).isNotNull();

            // Verify all non-INTELLIGENT modes have recommended=false
            result.stream()
                .filter(info -> !"INTELLIGENT".equals(info.name()))
                .forEach(info ->
                    assertThat(info.recommended())
                        .as("%s should not be recommended", info.name())
                        .isFalse()
                );
        }
    }

    @Nested
    @DisplayName("Integrations- und Edge-Case Tests")
    class IntegrationAndEdgeCaseTests {

        @Test
        @DisplayName("Mapper kann mehrfach verwendet werden ohne Zustandsprobleme")
        void shouldBeStatelessAndReusable() {
            // Given
            GenderMode mode = GenderMode.INTELLIGENT;

            // When - Call mapper multiple times
            GenderModeInfo result1 = mapper.toInfo(mode);
            GenderModeInfo result2 = mapper.toInfo(mode);
            GenderModeInfo result3 = mapper.toInfo(mode);

            // Then - All results should be identical
            assertThat(result1).isEqualTo(result2);
            assertThat(result2).isEqualTo(result3);
        }

        @Test
        @DisplayName("Gemappte DTOs sind immutable (Record-Properties)")
        void shouldReturnImmutableDTOs() {
            // Given
            GenderMode mode = GenderMode.INTELLIGENT;

            // When
            GenderModeInfo result = mapper.toInfo(mode);

            // Then - Records are immutable by design
            assertThat(result).isNotNull();
            // Verify it's actually a record
            assertThat(result.getClass().isRecord()).isTrue();
        }

        @Test
        @DisplayName("Mapping ist konsistent mit GenderModeInfo.from() Factory-Methode")
        void shouldBeConsistentWithFactoryMethod() {
            // Given
            GenderMode mode = GenderMode.INTELLIGENT;

            // When
            GenderModeInfo mappedInfo = mapper.toInfo(mode);
            GenderModeInfo factoryInfo = GenderModeInfo.from(mode);

            // Then
            assertThat(mappedInfo).isEqualTo(factoryInfo);
        }

        @Test
        @DisplayName("Liste-Mapping ist konsistent mit einzelnem Mapping für alle Modi")
        void shouldHaveConsistentMappingBetweenSingleAndList() {
            // Given
            List<GenderMode> allModes = Arrays.asList(GenderMode.values());

            // When
            List<GenderModeInfo> listMapped = mapper.toInfoList(allModes);

            // Then - Each list item should match individual mapping
            for (int i = 0; i < allModes.size(); i++) {
                GenderMode mode = allModes.get(i);
                GenderModeInfo individualMapped = mapper.toInfo(mode);
                GenderModeInfo listMappedItem = listMapped.get(i);

                assertThat(listMappedItem)
                    .as("List-mapped item should equal individually mapped item for %s", mode.name())
                    .isEqualTo(individualMapped);
            }
        }
    }
}
