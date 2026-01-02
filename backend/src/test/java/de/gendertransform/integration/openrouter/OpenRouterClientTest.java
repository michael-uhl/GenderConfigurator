package de.gendertransform.integration.openrouter;

import de.gendertransform.api.exception.TransformException;
import de.gendertransform.domain.model.GenderMode;
import de.gendertransform.integration.prompt.PromptBuilder;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * TDD Tests for OpenRouterClient - Testing HTTP communication with OpenRouter API.
 * <p>
 * Tests are written BEFORE implementation to define expected behavior.
 * Uses MockWebServer to simulate OpenRouter API responses without real HTTP calls.
 * <p>
 * Test coverage:
 * <ul>
 *   <li>Successful transformations with proper request/response handling</li>
 *   <li>HTTP error handling (401, 429, 500)</li>
 *   <li>Timeout scenarios</li>
 *   <li>Header verification (Authorization, Referer)</li>
 *   <li>Request body validation</li>
 *   <li>Edge cases (empty responses, malformed JSON)</li>
 * </ul>
 */
@DisplayName("OpenRouterClient")
class OpenRouterClientTest {

    private MockWebServer mockWebServer;
    private OpenRouterClient client;
    private OpenRouterConfig config;
    private PromptBuilder promptBuilder;
    private WebClient webClient;

    @BeforeEach
    void setUp() throws IOException {
        // Start MockWebServer
        mockWebServer = new MockWebServer();
        mockWebServer.start();

        // Configure OpenRouterConfig with mock server URL
        config = new OpenRouterConfig();
        config.setApiKey("test-api-key-123");
        config.setApiUrl(mockWebServer.url("/v1/chat/completions").toString());
        config.setModel("anthropic/claude-sonnet-4");
        config.setMaxTokens(2048);
        config.setTemperature(0.3);
        config.setTimeoutSeconds(5);
        config.setReferer("https://gendertransform.de");

        // Create WebClient pointing to mock server
        webClient = WebClient.builder()
            .baseUrl(config.getApiUrl())
            .build();

        // Create PromptBuilder
        promptBuilder = new PromptBuilder();

        // Create client under test
        client = new OpenRouterClient(webClient, config, promptBuilder);
    }

    @AfterEach
    void tearDown() throws IOException {
        mockWebServer.shutdown();
    }

    @Nested
    @DisplayName("Erfolgreiche Transformationen")
    class SuccessfulTransformationTests {

        @Test
        @DisplayName("sollte transformierten Text aus Response zurückgeben")
        void shouldReturnTransformedTextFromResponse() {
            // Arrange
            String originalText = "Die Lehrer und Schüler der Schule...";
            String transformedText = "Die Lehrer*innen und Schüler*innen der Schule...";

            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(createSuccessResponse(transformedText))
                .addHeader("Content-Type", "application/json"));

            // Act
            Mono<String> result = client.transform(originalText, GenderMode.GENDER_STERN, "formal");

            // Assert
            StepVerifier.create(result)
                .expectNext(transformedText)
                .verifyComplete();
        }

        @Test
        @DisplayName("sollte Authorization Header mit Bearer Token setzen")
        void shouldSetAuthorizationHeaderWithBearerToken() throws InterruptedException {
            // Arrange
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(createSuccessResponse("Transformed text"))
                .addHeader("Content-Type", "application/json"));

            // Act
            client.transform("Test text", GenderMode.GENDER_STERN, null).block();

            // Assert
            RecordedRequest request = mockWebServer.takeRequest();
            assertThat(request.getHeader("Authorization"))
                .isEqualTo("Bearer test-api-key-123");
        }

        @Test
        @DisplayName("sollte HTTP-Referer Header setzen")
        void shouldSetHttpRefererHeader() throws InterruptedException {
            // Arrange
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(createSuccessResponse("Transformed text"))
                .addHeader("Content-Type", "application/json"));

            // Act
            client.transform("Test text", GenderMode.GENDER_STERN, null).block();

            // Assert
            RecordedRequest request = mockWebServer.takeRequest();
            assertThat(request.getHeader("HTTP-Referer"))
                .isEqualTo("https://gendertransform.de");
        }

        @Test
        @DisplayName("sollte Content-Type application/json Header setzen")
        void shouldSetContentTypeJsonHeader() throws InterruptedException {
            // Arrange
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(createSuccessResponse("Transformed text"))
                .addHeader("Content-Type", "application/json"));

            // Act
            client.transform("Test text", GenderMode.GENDER_STERN, null).block();

            // Assert
            RecordedRequest request = mockWebServer.takeRequest();
            assertThat(request.getHeader("Content-Type"))
                .contains("application/json");
        }

        @Test
        @DisplayName("sollte korrektes Model im Request-Body senden")
        void shouldSendCorrectModelInRequestBody() throws InterruptedException {
            // Arrange
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(createSuccessResponse("Transformed text"))
                .addHeader("Content-Type", "application/json"));

            // Act
            client.transform("Test text", GenderMode.GENDER_STERN, null).block();

            // Assert
            RecordedRequest request = mockWebServer.takeRequest();
            String requestBody = request.getBody().readUtf8();
            assertThat(requestBody)
                .contains("\"model\":\"anthropic/claude-sonnet-4\"");
        }

        @Test
        @DisplayName("sollte max_tokens im Request-Body senden")
        void shouldSendMaxTokensInRequestBody() throws InterruptedException {
            // Arrange
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(createSuccessResponse("Transformed text"))
                .addHeader("Content-Type", "application/json"));

            // Act
            client.transform("Test text", GenderMode.GENDER_STERN, null).block();

            // Assert
            RecordedRequest request = mockWebServer.takeRequest();
            String requestBody = request.getBody().readUtf8();
            assertThat(requestBody)
                .contains("\"max_tokens\":2048");
        }

        @Test
        @DisplayName("sollte temperature im Request-Body senden")
        void shouldSendTemperatureInRequestBody() throws InterruptedException {
            // Arrange
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(createSuccessResponse("Transformed text"))
                .addHeader("Content-Type", "application/json"));

            // Act
            client.transform("Test text", GenderMode.GENDER_STERN, null).block();

            // Assert
            RecordedRequest request = mockWebServer.takeRequest();
            String requestBody = request.getBody().readUtf8();
            assertThat(requestBody)
                .contains("\"temperature\":0.3");
        }

        @Test
        @DisplayName("sollte messages Array mit system und user messages senden")
        void shouldSendMessagesArrayWithSystemAndUserMessages() throws InterruptedException {
            // Arrange
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(createSuccessResponse("Transformed text"))
                .addHeader("Content-Type", "application/json"));

            // Act
            client.transform("Test text", GenderMode.GENDER_STERN, "formal").block();

            // Assert
            RecordedRequest request = mockWebServer.takeRequest();
            String requestBody = request.getBody().readUtf8();
            assertThat(requestBody)
                .contains("\"messages\":")
                .contains("\"role\":\"system\"")
                .contains("\"role\":\"user\"");
        }

        @Test
        @DisplayName("sollte Originaltext im user message senden")
        void shouldSendOriginalTextInUserMessage() throws InterruptedException {
            // Arrange
            String originalText = "Die Lehrer und Schüler gehen zur Schule.";
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(createSuccessResponse("Transformed text"))
                .addHeader("Content-Type", "application/json"));

            // Act
            client.transform(originalText, GenderMode.GENDER_STERN, null).block();

            // Assert
            RecordedRequest request = mockWebServer.takeRequest();
            String requestBody = request.getBody().readUtf8();
            assertThat(requestBody)
                .contains(originalText);
        }

        @Test
        @DisplayName("sollte Context im user message senden wenn vorhanden")
        void shouldSendContextInUserMessageWhenProvided() throws InterruptedException {
            // Arrange
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(createSuccessResponse("Transformed text"))
                .addHeader("Content-Type", "application/json"));

            // Act
            client.transform("Test text", GenderMode.GENDER_STERN, "formal").block();

            // Assert
            RecordedRequest request = mockWebServer.takeRequest();
            String requestBody = request.getBody().readUtf8();
            assertThat(requestBody)
                .contains("formal");
        }

        @Test
        @DisplayName("sollte POST Request senden")
        void shouldSendPostRequest() throws InterruptedException {
            // Arrange
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(createSuccessResponse("Transformed text"))
                .addHeader("Content-Type", "application/json"));

            // Act
            client.transform("Test text", GenderMode.GENDER_STERN, null).block();

            // Assert
            RecordedRequest request = mockWebServer.takeRequest();
            assertThat(request.getMethod()).isEqualTo("POST");
        }

        @Test
        @DisplayName("sollte zur konfigurierten API URL senden")
        void shouldSendToConfiguredApiUrl() throws InterruptedException {
            // Arrange
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(createSuccessResponse("Transformed text"))
                .addHeader("Content-Type", "application/json"));

            // Act
            client.transform("Test text", GenderMode.GENDER_STERN, null).block();

            // Assert
            RecordedRequest request = mockWebServer.takeRequest();
            assertThat(request.getPath())
                .contains("/v1/chat/completions");
        }
    }

    @Nested
    @DisplayName("Fehlerbehandlung - HTTP Status Codes")
    class HttpErrorHandlingTests {

        @Test
        @DisplayName("sollte TransformException mit AI_SERVICE_ERROR werfen bei 401 Unauthorized")
        void shouldThrowTransformExceptionWithAiServiceErrorOn401() {
            // Arrange
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(401)
                .setBody("{\"error\": {\"message\": \"Invalid API key\"}}"));

            // Act
            Mono<String> result = client.transform("Test text", GenderMode.GENDER_STERN, null);

            // Assert
            StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                    throwable instanceof TransformException &&
                    ((TransformException) throwable).getErrorCode() == TransformException.ErrorCode.AI_SERVICE_ERROR)
                .verify();
        }

        @Test
        @DisplayName("sollte TransformException mit RATE_LIMIT_EXCEEDED werfen bei 429")
        void shouldThrowTransformExceptionWithRateLimitExceededOn429() {
            // Arrange
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(429)
                .setBody("{\"error\": {\"message\": \"Rate limit exceeded\"}}"));

            // Act
            Mono<String> result = client.transform("Test text", GenderMode.GENDER_STERN, null);

            // Assert
            StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                    throwable instanceof TransformException &&
                    ((TransformException) throwable).getErrorCode() == TransformException.ErrorCode.RATE_LIMIT_EXCEEDED)
                .verify();
        }

        @Test
        @DisplayName("sollte TransformException mit AI_SERVICE_ERROR werfen bei 500 Server Error")
        void shouldThrowTransformExceptionWithAiServiceErrorOn500() {
            // Arrange
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(500)
                .setBody("{\"error\": {\"message\": \"Internal server error\"}}"));

            // Act
            Mono<String> result = client.transform("Test text", GenderMode.GENDER_STERN, null);

            // Assert
            StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                    throwable instanceof TransformException &&
                    ((TransformException) throwable).getErrorCode() == TransformException.ErrorCode.AI_SERVICE_ERROR)
                .verify();
        }

        @Test
        @DisplayName("sollte TransformException mit AI_SERVICE_ERROR werfen bei 502 Bad Gateway")
        void shouldThrowTransformExceptionWithAiServiceErrorOn502() {
            // Arrange
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(502)
                .setBody("{\"error\": {\"message\": \"Bad gateway\"}}"));

            // Act
            Mono<String> result = client.transform("Test text", GenderMode.GENDER_STERN, null);

            // Assert
            StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                    throwable instanceof TransformException &&
                    ((TransformException) throwable).getErrorCode() == TransformException.ErrorCode.AI_SERVICE_ERROR)
                .verify();
        }

        @Test
        @DisplayName("sollte TransformException mit AI_SERVICE_ERROR werfen bei 503 Service Unavailable")
        void shouldThrowTransformExceptionWithAiServiceErrorOn503() {
            // Arrange
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(503)
                .setBody("{\"error\": {\"message\": \"Service unavailable\"}}"));

            // Act
            Mono<String> result = client.transform("Test text", GenderMode.GENDER_STERN, null);

            // Assert
            StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                    throwable instanceof TransformException &&
                    ((TransformException) throwable).getErrorCode() == TransformException.ErrorCode.AI_SERVICE_ERROR)
                .verify();
        }

        @Test
        @DisplayName("sollte aussagekräftige Fehlermeldung bei 401 enthalten")
        void shouldContainMeaningfulErrorMessageOn401() {
            // Arrange
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(401)
                .setBody("{\"error\": {\"message\": \"Invalid API key\"}}"));

            // Act
            Mono<String> result = client.transform("Test text", GenderMode.GENDER_STERN, null);

            // Assert
            StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                    throwable instanceof TransformException &&
                    throwable.getMessage().toLowerCase().contains("401") ||
                    throwable.getMessage().toLowerCase().contains("unauthorized") ||
                    throwable.getMessage().toLowerCase().contains("api key"))
                .verify();
        }

        @Test
        @DisplayName("sollte aussagekräftige Fehlermeldung bei 429 enthalten")
        void shouldContainMeaningfulErrorMessageOn429() {
            // Arrange
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(429)
                .setBody("{\"error\": {\"message\": \"Rate limit exceeded\"}}"));

            // Act
            Mono<String> result = client.transform("Test text", GenderMode.GENDER_STERN, null);

            // Assert
            StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                    throwable instanceof TransformException &&
                    (throwable.getMessage().toLowerCase().contains("429") ||
                     throwable.getMessage().toLowerCase().contains("rate limit")))
                .verify();
        }
    }

    @Nested
    @DisplayName("Timeout-Handling")
    class TimeoutHandlingTests {

        @BeforeEach
        void setUpShortTimeout() {
            // Use shorter timeout for timeout tests to avoid MockWebServer shutdown issues
            config.setTimeoutSeconds(1);
            client = new OpenRouterClient(webClient, config, promptBuilder);
        }

        @Test
        @DisplayName("sollte TransformException mit TIMEOUT werfen bei Timeout")
        void shouldThrowTransformExceptionWithTimeoutOnTimeout() {
            // Arrange - delay response longer than 1 second timeout
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(createSuccessResponse("Transformed text"))
                .setBodyDelay(3, TimeUnit.SECONDS)); // Delay longer than 1 second timeout

            // Act
            Mono<String> result = client.transform("Test text", GenderMode.GENDER_STERN, null);

            // Assert
            StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                    throwable instanceof TransformException &&
                    ((TransformException) throwable).getErrorCode() == TransformException.ErrorCode.TIMEOUT)
                .verify(Duration.ofSeconds(2));
        }

        @Test
        @DisplayName("sollte aussagekräftige Fehlermeldung bei Timeout enthalten")
        void shouldContainMeaningfulErrorMessageOnTimeout() {
            // Arrange - delay response longer than 1 second timeout
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(createSuccessResponse("Transformed text"))
                .setBodyDelay(3, TimeUnit.SECONDS));

            // Act
            Mono<String> result = client.transform("Test text", GenderMode.GENDER_STERN, null);

            // Assert
            StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                    throwable instanceof TransformException &&
                    throwable.getMessage().toLowerCase().contains("timeout"))
                .verify(Duration.ofSeconds(2));
        }

        @Test
        @DisplayName("sollte konfigurierte Timeout-Dauer einhalten")
        void shouldRespectConfiguredTimeoutDuration() {
            // Arrange - already using 1 second timeout from @BeforeEach
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(createSuccessResponse("Transformed text"))
                .setBodyDelay(3, TimeUnit.SECONDS));

            // Act
            Mono<String> result = client.transform("Test text", GenderMode.GENDER_STERN, null);

            // Assert - should timeout before 3 seconds delay completes
            StepVerifier.create(result)
                .expectError(TransformException.class)
                .verify(Duration.ofSeconds(2));
        }
    }

    @Nested
    @DisplayName("Reaktive Programmierung")
    class ReactiveProgrammingTests {

        @Test
        @DisplayName("sollte Mono zurückgeben (non-blocking)")
        void shouldReturnMonoNonBlocking() {
            // Arrange
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(createSuccessResponse("Transformed text"))
                .addHeader("Content-Type", "application/json"));

            // Act
            Mono<String> result = client.transform("Test text", GenderMode.GENDER_STERN, null);

            // Assert
            assertThat(result).isInstanceOf(Mono.class);
        }

        @Test
        @DisplayName("sollte nicht blockieren bis subscribe aufgerufen wird")
        void shouldNotBlockUntilSubscribe() throws InterruptedException {
            // Arrange
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(createSuccessResponse("Transformed text"))
                .addHeader("Content-Type", "application/json"));

            // Act - create Mono but don't subscribe
            Mono<String> result = client.transform("Test text", GenderMode.GENDER_STERN, null);
            Thread.sleep(100); // Give time for potential execution

            // Assert - no request should have been made yet
            assertThat(mockWebServer.getRequestCount()).isEqualTo(0);

            // Now subscribe
            result.block();

            // Assert - now request should have been made
            assertThat(mockWebServer.getRequestCount()).isEqualTo(1);
        }

        @Test
        @DisplayName("sollte mehrere parallele Requests unterstützen")
        void shouldSupportMultipleParallelRequests() {
            // Arrange
            for (int i = 0; i < 3; i++) {
                mockWebServer.enqueue(new MockResponse()
                    .setResponseCode(200)
                    .setBody(createSuccessResponse("Transformed text " + i))
                    .addHeader("Content-Type", "application/json"));
            }

            // Act - create multiple Monos
            Mono<String> result1 = client.transform("Text 1", GenderMode.GENDER_STERN, null);
            Mono<String> result2 = client.transform("Text 2", GenderMode.LANGFORM, null);
            Mono<String> result3 = client.transform("Text 3", GenderMode.INTELLIGENT, null);

            // Assert - all should complete successfully
            StepVerifier.create(Mono.zip(result1, result2, result3))
                .expectNextMatches(tuple ->
                    tuple.getT1().contains("Transformed text") &&
                    tuple.getT2().contains("Transformed text") &&
                    tuple.getT3().contains("Transformed text"))
                .verifyComplete();
        }
    }

    @Nested
    @DisplayName("Edge Cases und Spezialfälle")
    class EdgeCaseTests {

        @Test
        @DisplayName("sollte leere Response behandeln")
        void shouldHandleEmptyResponse() {
            // Arrange
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody("{}")
                .addHeader("Content-Type", "application/json"));

            // Act
            Mono<String> result = client.transform("Test text", GenderMode.GENDER_STERN, null);

            // Assert - should handle gracefully, either return empty or throw error
            StepVerifier.create(result)
                .expectError(TransformException.class)
                .verify();
        }

        @Test
        @DisplayName("sollte Response ohne choices Array behandeln")
        void shouldHandleResponseWithoutChoicesArray() {
            // Arrange
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody("{\"id\": \"gen-123\"}")
                .addHeader("Content-Type", "application/json"));

            // Act
            Mono<String> result = client.transform("Test text", GenderMode.GENDER_STERN, null);

            // Assert
            StepVerifier.create(result)
                .expectError(TransformException.class)
                .verify();
        }

        @Test
        @DisplayName("sollte Response mit leerem choices Array behandeln")
        void shouldHandleResponseWithEmptyChoicesArray() {
            // Arrange
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody("{\"id\": \"gen-123\", \"choices\": []}")
                .addHeader("Content-Type", "application/json"));

            // Act
            Mono<String> result = client.transform("Test text", GenderMode.GENDER_STERN, null);

            // Assert
            StepVerifier.create(result)
                .expectError(TransformException.class)
                .verify();
        }

        @Test
        @DisplayName("sollte Response mit null content behandeln")
        void shouldHandleResponseWithNullContent() {
            // Arrange
            String responseBody = """
                {
                  "id": "gen-123",
                  "choices": [
                    {
                      "message": {
                        "role": "assistant",
                        "content": null
                      }
                    }
                  ]
                }
                """;

            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(responseBody)
                .addHeader("Content-Type", "application/json"));

            // Act
            Mono<String> result = client.transform("Test text", GenderMode.GENDER_STERN, null);

            // Assert
            StepVerifier.create(result)
                .expectError(TransformException.class)
                .verify();
        }

        @Test
        @DisplayName("sollte ungültiges JSON in Response behandeln")
        void shouldHandleInvalidJsonInResponse() {
            // Arrange
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody("This is not valid JSON")
                .addHeader("Content-Type", "application/json"));

            // Act
            Mono<String> result = client.transform("Test text", GenderMode.GENDER_STERN, null);

            // Assert
            StepVerifier.create(result)
                .expectError(TransformException.class)
                .verify();
        }

        @Test
        @DisplayName("sollte leeren Text transformieren können")
        void shouldHandleEmptyTextTransformation() {
            // Arrange
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(createSuccessResponse(""))
                .addHeader("Content-Type", "application/json"));

            // Act
            Mono<String> result = client.transform("", GenderMode.GENDER_STERN, null);

            // Assert
            StepVerifier.create(result)
                .expectNext("")
                .verifyComplete();
        }

        @Test
        @DisplayName("sollte null Text ohne NPE behandeln")
        void shouldHandleNullTextWithoutNpe() {
            // Arrange
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(createSuccessResponse(""))
                .addHeader("Content-Type", "application/json"));

            // Act & Assert - should not throw NullPointerException
            Mono<String> result = client.transform(null, GenderMode.GENDER_STERN, null);

            StepVerifier.create(result)
                .expectNextCount(1)
                .verifyComplete();
        }

        @Test
        @DisplayName("sollte sehr langen Text verarbeiten können")
        void shouldHandleVeryLongText() {
            // Arrange
            String longText = "Die Lehrer und Schüler ".repeat(100);
            String transformedText = "Die Lehrer*innen und Schüler*innen ".repeat(100);

            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(createSuccessResponse(transformedText))
                .addHeader("Content-Type", "application/json"));

            // Act
            Mono<String> result = client.transform(longText, GenderMode.GENDER_STERN, null);

            // Assert
            StepVerifier.create(result)
                .expectNext(transformedText)
                .verifyComplete();
        }

        @Test
        @DisplayName("sollte Sonderzeichen im Text korrekt verarbeiten")
        void shouldHandleSpecialCharactersInText() {
            // Arrange
            String textWithSpecialChars = "Die Schüler*innen & Lehrer:innen (m/w/d) – eine Übersicht! €100 für \"Material\".";

            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(createSuccessResponse(textWithSpecialChars))
                .addHeader("Content-Type", "application/json"));

            // Act
            Mono<String> result = client.transform(textWithSpecialChars, GenderMode.GENDER_STERN, null);

            // Assert
            StepVerifier.create(result)
                .expectNext(textWithSpecialChars)
                .verifyComplete();
        }

        @Test
        @DisplayName("sollte Umlaute und ß korrekt verarbeiten")
        void shouldHandleGermanUmlautsCorrectly() {
            // Arrange
            String textWithUmlauts = "Ärzte, Köche, Bäcker, Bürovorstände, große Straßen";
            String transformedText = "Ärzt*innen, Köch*innen, Bäcker*innen, Bürovorstände, große Straßen";

            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(createSuccessResponse(transformedText))
                .addHeader("Content-Type", "application/json"));

            // Act
            Mono<String> result = client.transform(textWithUmlauts, GenderMode.GENDER_STERN, null);

            // Assert
            StepVerifier.create(result)
                .expectNext(transformedText)
                .verifyComplete();
        }
    }

    @Nested
    @DisplayName("Integration mit PromptBuilder")
    class PromptBuilderIntegrationTests {

        @Test
        @DisplayName("sollte PromptBuilder für System-Prompt aufrufen")
        void shouldCallPromptBuilderForSystemPrompt() throws InterruptedException {
            // Arrange
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(createSuccessResponse("Transformed text"))
                .addHeader("Content-Type", "application/json"));

            // Act
            client.transform("Test text", GenderMode.GENDER_STERN, null).block();

            // Assert - verify system prompt is in request
            RecordedRequest request = mockWebServer.takeRequest();
            String requestBody = request.getBody().readUtf8();
            assertThat(requestBody)
                .contains("\"role\":\"system\"");
        }

        @Test
        @DisplayName("sollte PromptBuilder für User-Prompt aufrufen")
        void shouldCallPromptBuilderForUserPrompt() throws InterruptedException {
            // Arrange
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(createSuccessResponse("Transformed text"))
                .addHeader("Content-Type", "application/json"));

            // Act
            client.transform("Test text", GenderMode.GENDER_STERN, "formal").block();

            // Assert - verify user prompt is in request
            RecordedRequest request = mockWebServer.takeRequest();
            String requestBody = request.getBody().readUtf8();
            assertThat(requestBody)
                .contains("\"role\":\"user\"")
                .contains("Test text");
        }

        @Test
        @DisplayName("sollte verschiedene Modi zu unterschiedlichen System-Prompts führen")
        void shouldUseDifferentSystemPromptsForDifferentModes() throws InterruptedException {
            // Arrange
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(createSuccessResponse("Text 1"))
                .addHeader("Content-Type", "application/json"));

            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(createSuccessResponse("Text 2"))
                .addHeader("Content-Type", "application/json"));

            // Act
            client.transform("Test", GenderMode.GENDER_STERN, null).block();
            client.transform("Test", GenderMode.INTELLIGENT, null).block();

            // Assert
            RecordedRequest request1 = mockWebServer.takeRequest();
            RecordedRequest request2 = mockWebServer.takeRequest();

            String body1 = request1.getBody().readUtf8();
            String body2 = request2.getBody().readUtf8();

            // System prompts should be different
            assertThat(body1).isNotEqualTo(body2);
        }
    }

    @Nested
    @DisplayName("Verschiedene Gender-Modi")
    class DifferentGenderModesTests {

        @Test
        @DisplayName("sollte GENDER_STERN Modus unterstützen")
        void shouldSupportGenderSternMode() {
            // Arrange
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(createSuccessResponse("Lehrer*innen"))
                .addHeader("Content-Type", "application/json"));

            // Act
            Mono<String> result = client.transform("Lehrer", GenderMode.GENDER_STERN, null);

            // Assert
            StepVerifier.create(result)
                .expectNext("Lehrer*innen")
                .verifyComplete();
        }

        @Test
        @DisplayName("sollte LANGFORM Modus unterstützen")
        void shouldSupportLangformMode() {
            // Arrange
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(createSuccessResponse("Lehrerinnen und Lehrer"))
                .addHeader("Content-Type", "application/json"));

            // Act
            Mono<String> result = client.transform("Lehrer", GenderMode.LANGFORM, null);

            // Assert
            StepVerifier.create(result)
                .expectNext("Lehrerinnen und Lehrer")
                .verifyComplete();
        }

        @Test
        @DisplayName("sollte INTELLIGENT Modus unterstützen")
        void shouldSupportIntelligentMode() {
            // Arrange
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(createSuccessResponse("Lehrerer"))
                .addHeader("Content-Type", "application/json"));

            // Act
            Mono<String> result = client.transform("Lehrer", GenderMode.INTELLIGENT, null);

            // Assert
            StepVerifier.create(result)
                .expectNext("Lehrerer")
                .verifyComplete();
        }

        @Test
        @DisplayName("sollte BINNEN_I Modus unterstützen")
        void shouldSupportBinnenIMode() {
            // Arrange
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(createSuccessResponse("LehrerInnen"))
                .addHeader("Content-Type", "application/json"));

            // Act
            Mono<String> result = client.transform("Lehrer", GenderMode.BINNEN_I, null);

            // Assert
            StepVerifier.create(result)
                .expectNext("LehrerInnen")
                .verifyComplete();
        }

        @Test
        @DisplayName("sollte GLOTTISSCHLAG Modus unterstützen")
        void shouldSupportGlottisschlagMode() {
            // Arrange
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(createSuccessResponse("Lehrer'innen"))
                .addHeader("Content-Type", "application/json"));

            // Act
            Mono<String> result = client.transform("Lehrer", GenderMode.GLOTTISSCHLAG, null);

            // Assert
            StepVerifier.create(result)
                .expectNext("Lehrer'innen")
                .verifyComplete();
        }

        @Test
        @DisplayName("sollte GENDER_DOPPELPUNKT Modus unterstützen")
        void shouldSupportGenderDoppelpunktMode() {
            // Arrange
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(createSuccessResponse("Lehrer:innen"))
                .addHeader("Content-Type", "application/json"));

            // Act
            Mono<String> result = client.transform("Lehrer", GenderMode.GENDER_DOPPELPUNKT, null);

            // Assert
            StepVerifier.create(result)
                .expectNext("Lehrer:innen")
                .verifyComplete();
        }

        @Test
        @DisplayName("sollte GENERISCH_MASKULIN Modus unterstützen")
        void shouldSupportGenerischMaskulinMode() {
            // Arrange
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(createSuccessResponse("Lehrer"))
                .addHeader("Content-Type", "application/json"));

            // Act
            Mono<String> result = client.transform("Lehrer", GenderMode.GENERISCH_MASKULIN, null);

            // Assert
            StepVerifier.create(result)
                .expectNext("Lehrer")
                .verifyComplete();
        }
    }

    /**
     * Helper method to create a successful OpenRouter API response JSON.
     *
     * @param transformedText the transformed text content
     * @return JSON response string
     */
    private String createSuccessResponse(String transformedText) {
        return String.format("""
            {
              "id": "gen-abc123def456",
              "choices": [
                {
                  "message": {
                    "role": "assistant",
                    "content": "%s"
                  },
                  "finishReason": "stop"
                }
              ],
              "usage": {
                "promptTokens": 150,
                "completionTokens": 75,
                "totalTokens": 225
              }
            }
            """, transformedText.replace("\"", "\\\""));
    }
}
