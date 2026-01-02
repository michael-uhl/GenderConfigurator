package de.gendertransform.api.controller;

import de.gendertransform.api.dto.GenderModeInfo;
import de.gendertransform.api.dto.NudgeInfo;
import de.gendertransform.api.dto.TransformRequest;
import de.gendertransform.api.dto.TransformResponse;
import de.gendertransform.api.exception.TransformException;
import de.gendertransform.api.mapper.GenderModeMapper;
import de.gendertransform.domain.model.GenderMode;
import de.gendertransform.domain.service.GenderTransformService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests for the TransformController REST API.
 * <p>
 * Uses WebFluxTest for reactive controller testing with WebTestClient.
 * Mocks the service layer to test controller behavior in isolation.
 */
@WebFluxTest(controllers = TransformController.class)
@Import(TestConfig.class)
@DisplayName("TransformController Tests")
class TransformControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private GenderTransformService transformService;

    @MockBean
    private GenderModeMapper genderModeMapper;

    // ==================== POST /api/v1/transform Tests ====================

    @Test
    @DisplayName("POST /transform - Valider Request gibt 200 OK mit TransformResponse zurück")
    void transform_validRequest_returns200WithResponse() {
        // Given
        TransformRequest request = new TransformRequest(
            "Die Lehrer und Schüler der Schule",
            GenderMode.INTELLIGENT,
            "formal"
        );

        TransformResponse expectedResponse = TransformResponse.fresh(
            "Die Lehrer und Schüler der Schule",
            "Die Lehrer und Schüler der Schule",
            GenderMode.INTELLIGENT,
            230L,
            null
        );

        when(transformService.transform(any(TransformRequest.class)))
            .thenReturn(Mono.just(expectedResponse));

        // When & Then
        webTestClient.post()
            .uri("/api/v1/transform")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .exchange()
            .expectStatus().isOk()
            .expectHeader().contentType(MediaType.APPLICATION_JSON)
            .expectBody(TransformResponse.class)
            .value(response -> {
                assertThat(response.originalText()).isEqualTo("Die Lehrer und Schüler der Schule");
                assertThat(response.transformedText()).isEqualTo("Die Lehrer und Schüler der Schule");
                assertThat(response.appliedMode()).isEqualTo(GenderMode.INTELLIGENT);
                assertThat(response.processingTimeMs()).isEqualTo(230L);
                assertThat(response.fromCache()).isFalse();
            });

        verify(transformService).transform(any(TransformRequest.class));
    }

    @Test
    @DisplayName("POST /transform - Leerer Text gibt 400 Bad Request zurück")
    void transform_emptyText_returns400() {
        // Given - empty text violates @NotBlank constraint
        String requestBody = """
            {
                "text": "",
                "targetMode": "INTELLIGENT",
                "context": "formal"
            }
            """;

        // When & Then
        webTestClient.post()
            .uri("/api/v1/transform")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(requestBody)
            .exchange()
            .expectStatus().isBadRequest();
    }

    @Test
    @DisplayName("POST /transform - Blank Text (nur Leerzeichen) gibt 400 Bad Request zurück")
    void transform_blankText_returns400() {
        // Given - blank text violates @NotBlank constraint
        String requestBody = """
            {
                "text": "   ",
                "targetMode": "INTELLIGENT",
                "context": "formal"
            }
            """;

        // When & Then
        webTestClient.post()
            .uri("/api/v1/transform")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(requestBody)
            .exchange()
            .expectStatus().isBadRequest();
    }

    @Test
    @DisplayName("POST /transform - Null targetMode gibt 400 Bad Request zurück")
    void transform_nullTargetMode_returns400() {
        // Given - null targetMode violates @NotNull constraint
        String requestBody = """
            {
                "text": "Die Lehrer",
                "targetMode": null,
                "context": "formal"
            }
            """;

        // When & Then
        webTestClient.post()
            .uri("/api/v1/transform")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(requestBody)
            .exchange()
            .expectStatus().isBadRequest();
    }

    @Test
    @DisplayName("POST /transform - Fehlendes targetMode gibt 400 Bad Request zurück")
    void transform_missingTargetMode_returns400() {
        // Given - missing targetMode field
        String requestBody = """
            {
                "text": "Die Lehrer",
                "context": "formal"
            }
            """;

        // When & Then
        webTestClient.post()
            .uri("/api/v1/transform")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(requestBody)
            .exchange()
            .expectStatus().isBadRequest();
    }

    @Test
    @DisplayName("POST /transform - Service wirft RATE_LIMIT_EXCEEDED gibt 429 zurück")
    void transform_rateLimitExceeded_returns429() {
        // Given
        TransformRequest request = new TransformRequest(
            "Die Lehrer",
            GenderMode.INTELLIGENT,
            null
        );

        when(transformService.transform(any(TransformRequest.class)))
            .thenReturn(Mono.error(new TransformException(
                "Rate limit exceeded",
                TransformException.ErrorCode.RATE_LIMIT_EXCEEDED
            )));

        // When & Then
        webTestClient.post()
            .uri("/api/v1/transform")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .exchange()
            .expectStatus().isEqualTo(429);
    }

    @Test
    @DisplayName("POST /transform - Service wirft TIMEOUT gibt 504 zurück")
    void transform_timeout_returns504() {
        // Given
        TransformRequest request = new TransformRequest(
            "Die Lehrer",
            GenderMode.INTELLIGENT,
            null
        );

        when(transformService.transform(any(TransformRequest.class)))
            .thenReturn(Mono.error(new TransformException(
                "Request timeout",
                TransformException.ErrorCode.TIMEOUT
            )));

        // When & Then
        webTestClient.post()
            .uri("/api/v1/transform")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .exchange()
            .expectStatus().isEqualTo(504);
    }

    @Test
    @DisplayName("POST /transform - Service wirft AI_SERVICE_ERROR gibt 500 zurück")
    void transform_aiServiceError_returns500() {
        // Given
        TransformRequest request = new TransformRequest(
            "Die Lehrer",
            GenderMode.INTELLIGENT,
            null
        );

        when(transformService.transform(any(TransformRequest.class)))
            .thenReturn(Mono.error(new TransformException(
                "AI service error",
                TransformException.ErrorCode.AI_SERVICE_ERROR
            )));

        // When & Then
        webTestClient.post()
            .uri("/api/v1/transform")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .exchange()
            .expectStatus().isEqualTo(500);
    }

    @Test
    @DisplayName("POST /transform - Service wirft CACHE_ERROR gibt 500 zurück")
    void transform_cacheError_returns500() {
        // Given
        TransformRequest request = new TransformRequest(
            "Die Lehrer",
            GenderMode.INTELLIGENT,
            null
        );

        when(transformService.transform(any(TransformRequest.class)))
            .thenReturn(Mono.error(new TransformException(
                "Cache error",
                TransformException.ErrorCode.CACHE_ERROR
            )));

        // When & Then
        webTestClient.post()
            .uri("/api/v1/transform")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .exchange()
            .expectStatus().isEqualTo(500);
    }

    @Test
    @DisplayName("POST /transform - Service wirft INVALID_MODE gibt 500 zurück")
    void transform_invalidMode_returns500() {
        // Given
        TransformRequest request = new TransformRequest(
            "Die Lehrer",
            GenderMode.INTELLIGENT,
            null
        );

        when(transformService.transform(any(TransformRequest.class)))
            .thenReturn(Mono.error(new TransformException(
                "Invalid mode",
                TransformException.ErrorCode.INVALID_MODE
            )));

        // When & Then
        webTestClient.post()
            .uri("/api/v1/transform")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .exchange()
            .expectStatus().isEqualTo(500);
    }

    @Test
    @DisplayName("POST /transform - Request mit context wird korrekt verarbeitet")
    void transform_requestWithContext_processedCorrectly() {
        // Given
        TransformRequest request = new TransformRequest(
            "Der Student",
            GenderMode.GENDER_STERN,
            "academic"
        );

        TransformResponse expectedResponse = TransformResponse.fresh(
            "Der Student",
            "Der*die Student*in",
            GenderMode.GENDER_STERN,
            150L,
            null
        );

        when(transformService.transform(any(TransformRequest.class)))
            .thenReturn(Mono.just(expectedResponse));

        // When & Then
        webTestClient.post()
            .uri("/api/v1/transform")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .exchange()
            .expectStatus().isOk()
            .expectBody(TransformResponse.class)
            .value(response -> {
                assertThat(response.originalText()).isEqualTo("Der Student");
                assertThat(response.transformedText()).isEqualTo("Der*die Student*in");
                assertThat(response.appliedMode()).isEqualTo(GenderMode.GENDER_STERN);
            });

        verify(transformService).transform(any(TransformRequest.class));
    }

    @Test
    @DisplayName("POST /transform - NULLMODUS Request funktioniert")
    void transform_nullModusRequest_works() {
        // Given
        TransformRequest request = new TransformRequest(
            "Die Lehrer",
            GenderMode.NULLMODUS,
            null
        );

        TransformResponse expectedResponse = TransformResponse.cached(
            "Die Lehrer",
            "Die Lehrer",
            GenderMode.NULLMODUS
        );

        when(transformService.transform(any(TransformRequest.class)))
            .thenReturn(Mono.just(expectedResponse));

        // When & Then
        webTestClient.post()
            .uri("/api/v1/transform")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .exchange()
            .expectStatus().isOk()
            .expectBody(TransformResponse.class)
            .value(response -> {
                assertThat(response.originalText()).isEqualTo("Die Lehrer");
                assertThat(response.transformedText()).isEqualTo("Die Lehrer");
                assertThat(response.appliedMode()).isEqualTo(GenderMode.NULLMODUS);
                assertThat(response.fromCache()).isTrue();
            });
    }

    @Test
    @DisplayName("POST /transform - Response mit Nudge-Information")
    void transform_responseWithNudge_returnsNudgeInfo() {
        // Given
        TransformRequest request = new TransformRequest(
            "Die Lehrer",
            GenderMode.GENDER_STERN,
            null
        );

        NudgeInfo nudge = new NudgeInfo(
            "Tipp: Das intelligente Gendern nach Kreutzer bietet eine elegante Alternative",
            GenderMode.INTELLIGENT,
            "https://egon-w-kreutzer.de/intelligentes-gendern"
        );

        TransformResponse expectedResponse = TransformResponse.fresh(
            "Die Lehrer",
            "Die Lehrer*innen",
            GenderMode.GENDER_STERN,
            200L,
            nudge
        );

        when(transformService.transform(any(TransformRequest.class)))
            .thenReturn(Mono.just(expectedResponse));

        // When & Then
        webTestClient.post()
            .uri("/api/v1/transform")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .exchange()
            .expectStatus().isOk()
            .expectBody(TransformResponse.class)
            .value(response -> {
                assertThat(response.nudge()).isNotNull();
                assertThat(response.nudge().message()).contains("intelligente Gendern");
                assertThat(response.nudge().suggestedMode()).isEqualTo(GenderMode.INTELLIGENT);
                assertThat(response.nudge().learnMoreUrl()).contains("egon-w-kreutzer.de");
            });
    }

    // ==================== GET /api/v1/modes Tests ====================

    @Test
    @DisplayName("GET /modes - Gibt Liste mit aktiven Modi zurück")
    void getModes_returnsListOfActiveModes() {
        // Given - all active modes (excluding NULLMODUS)
        List<GenderModeInfo> expectedModes = List.of(
            new GenderModeInfo("GENERISCH_MASKULIN", "Generisches Maskulinum",
                "Traditionelle maskuline Grundform", "Lehrer", false),
            new GenderModeInfo("LANGFORM", "Langform",
                "Beidnennung ausgeschrieben", "Lehrerinnen und Lehrer", false),
            new GenderModeInfo("BINNEN_I", "Binnen-I",
                "Großes I als Marker", "LehrerInnen", false),
            new GenderModeInfo("GLOTTISSCHLAG", "Glottisschlag",
                "Apostroph als Trenner", "Lehrer'innen", false),
            new GenderModeInfo("GENDER_STERN", "Genderstern",
                "Asterisk als Trenner", "Lehrer*innen", false),
            new GenderModeInfo("GENDER_DOPPELPUNKT", "Gender-Doppelpunkt",
                "Doppelpunkt als Trenner", "Lehrer:innen", false),
            new GenderModeInfo("INTELLIGENT", "Intelligentes Gendern",
                "Kreutzer-System mit drei Formen", "Lehrerer/Lehrerin/Lehrer", true)
        );

        when(genderModeMapper.getAllActiveAsInfo())
            .thenReturn(expectedModes);

        // When & Then
        webTestClient.get()
            .uri("/api/v1/modes")
            .exchange()
            .expectStatus().isOk()
            .expectHeader().contentType(MediaType.APPLICATION_JSON)
            .expectBodyList(GenderModeInfo.class)
            .hasSize(7)
            .value(modes -> {
                assertThat(modes).hasSize(7);
                assertThat(modes).extracting(GenderModeInfo::name)
                    .doesNotContain("NULLMODUS");
            });

        verify(genderModeMapper).getAllActiveAsInfo();
    }

    @Test
    @DisplayName("GET /modes - NULLMODUS ist nicht in der Liste enthalten")
    void getModes_doesNotIncludeNullModus() {
        // Given
        List<GenderModeInfo> expectedModes = GenderMode.getAllActive().stream()
            .map(mode -> new GenderModeInfo(
                mode.name(),
                mode.getDisplayName(),
                mode.getDescription(),
                mode.getExample(),
                mode.isRecommended()
            ))
            .toList();

        when(genderModeMapper.getAllActiveAsInfo())
            .thenReturn(expectedModes);

        // When & Then
        webTestClient.get()
            .uri("/api/v1/modes")
            .exchange()
            .expectStatus().isOk()
            .expectBodyList(GenderModeInfo.class)
            .value(modes -> {
                assertThat(modes).noneMatch(mode -> mode.name().equals("NULLMODUS"));
            });
    }

    @Test
    @DisplayName("GET /modes - INTELLIGENT ist als recommended markiert")
    void getModes_intelligentIsMarkedAsRecommended() {
        // Given
        List<GenderModeInfo> expectedModes = GenderMode.getAllActive().stream()
            .map(mode -> new GenderModeInfo(
                mode.name(),
                mode.getDisplayName(),
                mode.getDescription(),
                mode.getExample(),
                mode.isRecommended()
            ))
            .toList();

        when(genderModeMapper.getAllActiveAsInfo())
            .thenReturn(expectedModes);

        // When & Then
        webTestClient.get()
            .uri("/api/v1/modes")
            .exchange()
            .expectStatus().isOk()
            .expectBodyList(GenderModeInfo.class)
            .value(modes -> {
                GenderModeInfo intelligentMode = modes.stream()
                    .filter(mode -> mode.name().equals("INTELLIGENT"))
                    .findFirst()
                    .orElseThrow();

                assertThat(intelligentMode.recommended()).isTrue();

                // Verify other modes are not recommended
                long recommendedCount = modes.stream()
                    .filter(GenderModeInfo::recommended)
                    .count();
                assertThat(recommendedCount).isEqualTo(1);
            });
    }

    @Test
    @DisplayName("GET /modes - Content-Type ist application/json")
    void getModes_contentTypeIsJson() {
        // Given
        when(genderModeMapper.getAllActiveAsInfo())
            .thenReturn(List.of());

        // When & Then
        webTestClient.get()
            .uri("/api/v1/modes")
            .exchange()
            .expectStatus().isOk()
            .expectHeader().contentType(MediaType.APPLICATION_JSON);
    }

    // ==================== GET /api/v1/health Tests ====================

    @Test
    @DisplayName("GET /health - Gibt 200 OK zurück")
    void health_returns200() {
        // When & Then
        webTestClient.get()
            .uri("/api/v1/health")
            .exchange()
            .expectStatus().isOk();
    }

    @Test
    @DisplayName("GET /health - Response enthält status UP")
    void health_responseContainsStatusUp() {
        // When & Then
        webTestClient.get()
            .uri("/api/v1/health")
            .exchange()
            .expectStatus().isOk()
            .expectHeader().contentType(MediaType.APPLICATION_JSON)
            .expectBody(Map.class)
            .value(response -> {
                assertThat(response).containsEntry("status", "UP");
            });
    }

    @Test
    @DisplayName("GET /health - Content-Type ist application/json")
    void health_contentTypeIsJson() {
        // When & Then
        webTestClient.get()
            .uri("/api/v1/health")
            .exchange()
            .expectStatus().isOk()
            .expectHeader().contentType(MediaType.APPLICATION_JSON);
    }
}
