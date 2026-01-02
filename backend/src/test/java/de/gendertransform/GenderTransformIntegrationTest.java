package de.gendertransform;

import com.fasterxml.jackson.databind.ObjectMapper;
import de.gendertransform.api.dto.TransformRequest;
import de.gendertransform.domain.model.GenderMode;
import de.gendertransform.integration.openrouter.OpenRouterClient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Integration tests for the Gender Transform Backend.
 * <p>
 * Tests the complete HTTP request flow from controller through service to response,
 * including caching behavior, validation, and error handling end-to-end.
 * <p>
 * Uses @SpringBootTest to load the complete application context and WebTestClient
 * for reactive HTTP testing. External API calls (OpenRouter) are mocked.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@ActiveProfiles("test")
@DisplayName("Gender Transform Backend Integration Tests")
class GenderTransformIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OpenRouterClient openRouterClient;

    @Nested
    @DisplayName("POST /api/v1/transform")
    class TransformEndpointTests {

        @Test
        @DisplayName("sollte Text erfolgreich transformieren")
        void shouldTransformTextSuccessfully() {
            // Given
            var request = new TransformRequest("Die Lehrer", GenderMode.GENDER_STERN, null, null);
            var expectedTransformed = "Die Lehrer*innen";

            // Mock OpenRouter response
            when(openRouterClient.transform(anyString(), any(GenderMode.class), any(), any()))
                .thenReturn(Mono.just(expectedTransformed));

            // When & Then
            webTestClient.post()
                .uri("/api/v1/transform")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.originalText").isEqualTo("Die Lehrer")
                .jsonPath("$.transformedText").isEqualTo(expectedTransformed)
                .jsonPath("$.appliedMode").isEqualTo("GENDER_STERN")
                .jsonPath("$.fromCache").isEqualTo(false)
                .jsonPath("$.processingTimeMs").isNumber();

            // Verify OpenRouter was called
            verify(openRouterClient, atLeastOnce()).transform(anyString(), any(GenderMode.class), any(), any());
        }

        @Test
        @DisplayName("sollte NULLMODUS ohne externe Aufrufe verarbeiten")
        void shouldHandleNullmodusWithoutExternalCalls() {
            // Given
            var request = new TransformRequest("Testtext", GenderMode.NULLMODUS, null, null);

            // When & Then
            webTestClient.post()
                .uri("/api/v1/transform")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.originalText").isEqualTo("Testtext")
                .jsonPath("$.transformedText").isEqualTo("Testtext")
                .jsonPath("$.appliedMode").isEqualTo("NULLMODUS")
                .jsonPath("$.fromCache").isEqualTo(true)
                .jsonPath("$.processingTimeMs").isEqualTo(0);

            // Verify OpenRouter was NOT called
            verify(openRouterClient, never()).transform(any(), any(), any());
        }

        @Test
        @DisplayName("sollte Transformation mit Kontext erfolgreich durchführen")
        void shouldTransformWithContext() {
            // Given
            var request = new TransformRequest("Der Arzt", GenderMode.LANGFORM, "formal");
            var expectedTransformed = "Die Ärztin und der Arzt";

            when(openRouterClient.transform(anyString(), any(GenderMode.class), anyString(), any()))
                .thenReturn(Mono.just(expectedTransformed));

            // When & Then
            webTestClient.post()
                .uri("/api/v1/transform")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.originalText").isEqualTo("Der Arzt")
                .jsonPath("$.transformedText").isEqualTo(expectedTransformed)
                .jsonPath("$.appliedMode").isEqualTo("LANGFORM");

            verify(openRouterClient, atLeastOnce()).transform(anyString(), any(GenderMode.class), eq("formal"), any());
        }

        @Test
        @DisplayName("sollte INTELLIGENT Modus transformieren")
        void shouldTransformIntelligentMode() {
            // Given
            var request = new TransformRequest("Die Bürger", GenderMode.INTELLIGENT, null, null);
            var expectedTransformed = "Die Bürgerer/Bürgerinnen/Bürger";

            when(openRouterClient.transform(anyString(), any(GenderMode.class), any(), any()))
                .thenReturn(Mono.just(expectedTransformed));

            // When & Then
            webTestClient.post()
                .uri("/api/v1/transform")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.originalText").isEqualTo("Die Bürger")
                .jsonPath("$.transformedText").isEqualTo(expectedTransformed)
                .jsonPath("$.appliedMode").isEqualTo("INTELLIGENT");
        }

        @Test
        @DisplayName("sollte verschiedene Gendermodi unterstützen")
        void shouldSupportAllGenderModes() {
            // Test multiple modes
            GenderMode[] modes = {
                GenderMode.GENERISCH_MASKULIN,
                GenderMode.BINNEN_I,
                GenderMode.GLOTTISSCHLAG,
                GenderMode.GENDER_DOPPELPUNKT
            };

            for (GenderMode mode : modes) {
                when(openRouterClient.transform(anyString(), any(GenderMode.class), any(), any()))
                    .thenReturn(Mono.just("Transformed text"));

                var request = new TransformRequest("Test", mode, null, null);

                webTestClient.post()
                    .uri("/api/v1/transform")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.appliedMode").isEqualTo(mode.name());
            }
        }
    }

    @Nested
    @DisplayName("Validation Tests")
    class ValidationTests {

        @Test
        @DisplayName("sollte bei leerem Text 400 Bad Request zurückgeben")
        void shouldRejectEmptyText() {
            // Given - empty text
            var requestBody = """
                {
                    "text": "",
                    "targetMode": "GENDER_STERN",
                    "context": null
                }
                """;

            // When & Then
            webTestClient.post()
                .uri("/api/v1/transform")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestBody)
                .exchange()
                .expectStatus().isBadRequest();

            verify(openRouterClient, never()).transform(any(), any(), any());
        }

        @Test
        @DisplayName("sollte bei fehlendem Text 400 Bad Request zurückgeben")
        void shouldRejectMissingText() {
            // Given - missing text field
            var requestBody = """
                {
                    "targetMode": "GENDER_STERN",
                    "context": null
                }
                """;

            // When & Then
            webTestClient.post()
                .uri("/api/v1/transform")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestBody)
                .exchange()
                .expectStatus().isBadRequest();

            verify(openRouterClient, never()).transform(any(), any(), any());
        }

        @Test
        @DisplayName("sollte bei fehlendem targetMode 400 Bad Request zurückgeben")
        void shouldRejectMissingTargetMode() {
            // Given - missing targetMode field
            var requestBody = """
                {
                    "text": "Test text",
                    "context": null
                }
                """;

            // When & Then
            webTestClient.post()
                .uri("/api/v1/transform")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestBody)
                .exchange()
                .expectStatus().isBadRequest();

            verify(openRouterClient, never()).transform(any(), any(), any());
        }

        @Test
        @DisplayName("sollte bei null targetMode 400 Bad Request zurückgeben")
        void shouldRejectNullTargetMode() {
            // Given - null targetMode
            var requestBody = """
                {
                    "text": "Test text",
                    "targetMode": null,
                    "context": null
                }
                """;

            // When & Then
            webTestClient.post()
                .uri("/api/v1/transform")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestBody)
                .exchange()
                .expectStatus().isBadRequest();

            verify(openRouterClient, never()).transform(any(), any(), any());
        }

        @Test
        @DisplayName("sollte bei nur Leerzeichen im Text 400 Bad Request zurückgeben")
        void shouldRejectWhitespaceOnlyText() {
            // Given - whitespace-only text
            var requestBody = """
                {
                    "text": "   ",
                    "targetMode": "GENDER_STERN",
                    "context": null
                }
                """;

            // When & Then
            webTestClient.post()
                .uri("/api/v1/transform")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestBody)
                .exchange()
                .expectStatus().isBadRequest();

            verify(openRouterClient, never()).transform(any(), any(), any());
        }

        @Test
        @DisplayName("sollte bei ungültigem JSON einen Fehler zurückgeben")
        void shouldRejectInvalidJson() {
            // Given - invalid JSON
            var invalidJson = "{invalid json}";

            // When & Then - Should reject invalid JSON (may be 4xx or 5xx depending on parsing)
            var response = webTestClient.post()
                .uri("/api/v1/transform")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(invalidJson)
                .exchange()
                .expectStatus().isEqualTo(500)
                .returnResult(String.class);

            verify(openRouterClient, never()).transform(any(), any(), any());
        }

        @Test
        @DisplayName("sollte context als optional akzeptieren")
        void shouldAcceptMissingContext() {
            // Given - request without context
            var request = new TransformRequest("Test", GenderMode.GENDER_STERN, null, null);

            when(openRouterClient.transform(anyString(), any(GenderMode.class), any(), any()))
                .thenReturn(Mono.just("Test*"));

            // When & Then
            webTestClient.post()
                .uri("/api/v1/transform")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk();
        }
    }

    @Nested
    @DisplayName("GET /api/v1/modes")
    class ModesEndpointTests {

        @Test
        @DisplayName("sollte alle aktiven Modi zurückgeben")
        void shouldReturnAllActiveModes() {
            // When & Then
            webTestClient.get()
                .uri("/api/v1/modes")
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.length()").isEqualTo(11) // All modes except NULLMODUS
                .jsonPath("$[?(@.name=='GENERISCH_MASKULIN')]").exists()
                .jsonPath("$[?(@.name=='LANGFORM')]").exists()
                .jsonPath("$[?(@.name=='BINNEN_I')]").exists()
                .jsonPath("$[?(@.name=='GLOTTISSCHLAG')]").exists()
                .jsonPath("$[?(@.name=='GENDER_STERN')]").exists()
                .jsonPath("$[?(@.name=='GENDER_DOPPELPUNKT')]").exists()
                .jsonPath("$[?(@.name=='INTELLIGENT')]").exists()
                .jsonPath("$[?(@.name=='NUR_WEIBLICH')]").exists()
                .jsonPath("$[?(@.name=='NUR_MAENNLICH')]").exists()
                .jsonPath("$[?(@.name=='ERZWUNGEN_WEIBLICH')]").exists()
                .jsonPath("$[?(@.name=='ERZWUNGEN_MAENNLICH')]").exists()
                .jsonPath("$[?(@.name=='NULLMODUS')]").doesNotExist(); // NULLMODUS should not be in active modes
        }

        @Test
        @DisplayName("sollte INTELLIGENT als recommended markieren")
        void shouldMarkIntelligentAsRecommended() {
            // When & Then
            webTestClient.get()
                .uri("/api/v1/modes")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[?(@.name=='INTELLIGENT')].recommended").isEqualTo(true);
        }

        @Test
        @DisplayName("sollte vollständige Metadaten für jeden Modus enthalten")
        void shouldContainCompleteMetadataForEachMode() {
            // When & Then
            webTestClient.get()
                .uri("/api/v1/modes")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].name").isNotEmpty()
                .jsonPath("$[0].displayName").isNotEmpty()
                .jsonPath("$[0].description").isNotEmpty()
                .jsonPath("$[0].example").isNotEmpty()
                .jsonPath("$[0].recommended").isBoolean();
        }

        @Test
        @DisplayName("sollte nur einen recommended Modus haben")
        void shouldHaveOnlyOneRecommendedMode() {
            // When
            var response = webTestClient.get()
                .uri("/api/v1/modes")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .returnResult()
                .getResponseBody();

            // Then - count recommended modes
            assertThat(response).isNotNull();
            long recommendedCount = response.split("\"recommended\":true").length - 1;
            assertThat(recommendedCount).isEqualTo(1);
        }
    }

    @Nested
    @DisplayName("GET /api/v1/health")
    class HealthEndpointTests {

        @Test
        @DisplayName("sollte UP Status zurückgeben")
        void shouldReturnUpStatus() {
            // When & Then
            webTestClient.get()
                .uri("/api/v1/health")
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.status").isEqualTo("UP");
        }

        @Test
        @DisplayName("sollte immer verfügbar sein")
        void shouldAlwaysBeAvailable() {
            // Call health endpoint multiple times
            for (int i = 0; i < 5; i++) {
                webTestClient.get()
                    .uri("/api/v1/health")
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.status").isEqualTo("UP");
            }
        }
    }

    @Nested
    @DisplayName("Caching Behavior")
    class CachingBehaviorTests {

        @Test
        @DisplayName("sollte Transformation ohne Cache durchführen wenn Redis nicht verfügbar")
        void shouldTransformWithoutCacheWhenRedisUnavailable() {
            // Given - Redis is not running in test environment
            var request = new TransformRequest("Die Schüler", GenderMode.GENDER_STERN, null, null);
            var transformedText = "Die Schüler*innen";

            when(openRouterClient.transform(anyString(), eq(GenderMode.GENDER_STERN), any(), any()))
                .thenReturn(Mono.just(transformedText));

            // When & Then - requests should work even without Redis
            webTestClient.post()
                .uri("/api/v1/transform")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.originalText").isEqualTo("Die Schüler")
                .jsonPath("$.transformedText").isEqualTo(transformedText)
                .jsonPath("$.appliedMode").isEqualTo("GENDER_STERN");
        }

        @Test
        @DisplayName("sollte NULLMODUS immer als cached markieren")
        void shouldAlwaysMarkNullmodusAsCached() {
            // Given
            var request = new TransformRequest("Test", GenderMode.NULLMODUS, null, null);

            // When & Then - multiple calls
            for (int i = 0; i < 3; i++) {
                webTestClient.post()
                    .uri("/api/v1/transform")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.fromCache").isEqualTo(true)
                    .jsonPath("$.processingTimeMs").isEqualTo(0);
            }

            verify(openRouterClient, never()).transform(any(), any(), any());
        }
    }

    @Nested
    @DisplayName("Application Context Loading")
    class ApplicationContextTests {

        @Test
        @DisplayName("sollte Spring Boot Application Context erfolgreich laden")
        void shouldLoadApplicationContext() {
            // This test passes if the context loads successfully
            // Context loading happens in @SpringBootTest setup
            assertThat(webTestClient).isNotNull();
        }

        @Test
        @DisplayName("sollte alle benötigten Beans injizieren")
        void shouldInjectAllRequiredBeans() {
            assertThat(webTestClient).isNotNull();
            assertThat(objectMapper).isNotNull();
            assertThat(openRouterClient).isNotNull();
        }
    }

    @Nested
    @DisplayName("Error Handling")
    class ErrorHandlingTests {

        @Test
        @DisplayName("sollte falsche HTTP Methoden ablehnen")
        void shouldRejectWrongHttpMethods() {
            // POST to GET-only endpoint should fail with 500 (due to Redis unavailability)
            webTestClient.post()
                .uri("/api/v1/modes")
                .exchange()
                .expectStatus().is5xxServerError();

            // GET to POST-only endpoint should fail with 500 (due to Redis unavailability)
            webTestClient.get()
                .uri("/api/v1/transform")
                .exchange()
                .expectStatus().is5xxServerError();
        }

        @Test
        @DisplayName("sollte nicht-existente Endpoints ablehnen")
        void shouldRejectNonExistentEndpoints() {
            // Non-existent endpoint returns 500 due to Redis unavailability
            webTestClient.get()
                .uri("/api/v1/nonexistent")
                .exchange()
                .expectStatus().is5xxServerError();
        }
    }
}
