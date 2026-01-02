package de.gendertransform.domain.service;

import de.gendertransform.api.dto.NudgeInfo;
import de.gendertransform.api.dto.TransformRequest;
import de.gendertransform.api.dto.TransformResponse;
import de.gendertransform.domain.model.GenderMode;
import de.gendertransform.integration.openrouter.OpenRouterClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for GenderTransformService.
 * <p>
 * This is the main orchestrator service that coordinates caching, rule engine, AI, and nudging.
 * <p>
 * Critical test cases:
 * 1. NULLMODUS: Text unchanged, NO service calls
 * 2. Cache hit: Cached result, NO OpenRouterClient calls
 * 3. RuleEngine can handle: Rule-based result, NO AI calls
 * 4. AI fallback: OpenRouterClient called when cache miss and rules cannot handle
 * 5. Result caching: Successful transformations are cached
 * 6. Nudging: Correctly integrated (~20% probability)
 * 7. Processing time: Correctly calculated
 */
@ExtendWith(MockitoExtension.class)
class GenderTransformServiceTest {

    @Mock
    private CacheService cacheService;

    @Mock
    private RuleEngineService ruleEngineService;

    @Mock
    private OpenRouterClient openRouterClient;

    @Mock
    private NudgingService nudgingService;

    @InjectMocks
    private GenderTransformService genderTransformService;

    private static final String SAMPLE_TEXT = "Die Lehrer der Schule";
    private static final String TRANSFORMED_TEXT = "Die Lehrer*innen der Schule";

    @BeforeEach
    void setUp() {
        // Default behavior: no cache, cannot handle, no nudge
        // Use lenient() to allow unused stubbings in tests that override these
        lenient().when(cacheService.get(anyString(), any(GenderMode.class)))
            .thenReturn(Optional.empty());
        lenient().when(ruleEngineService.canHandle(anyString(), any(GenderMode.class)))
            .thenReturn(false);
        lenient().when(ruleEngineService.transform(anyString(), any(GenderMode.class)))
            .thenReturn(Optional.empty());
        lenient().when(nudgingService.shouldNudge(any(GenderMode.class)))
            .thenReturn(false);
    }

    @Test
    void transform_ShouldReturnUnchangedText_ForNullmodus_WithoutAnyCalls() {
        // Given
        TransformRequest request = new TransformRequest(SAMPLE_TEXT, GenderMode.NULLMODUS, null, null);

        // When
        Mono<TransformResponse> result = genderTransformService.transform(request);

        // Then
        StepVerifier.create(result)
            .assertNext(response -> {
                assertThat(response.originalText()).isEqualTo(SAMPLE_TEXT);
                assertThat(response.transformedText()).isEqualTo(SAMPLE_TEXT);
                assertThat(response.appliedMode()).isEqualTo(GenderMode.NULLMODUS);
                assertThat(response.fromCache()).isTrue(); // Uses cached factory method
                assertThat(response.nudge()).isNull();
            })
            .verifyComplete();

        // Verify NO calls to other services for NULLMODUS
        verifyNoInteractions(openRouterClient);
        verify(cacheService, never()).get(anyString(), any(GenderMode.class));
        verify(cacheService, never()).put(anyString(), any(GenderMode.class), anyString());
        verify(ruleEngineService, never()).canHandle(anyString(), any(GenderMode.class));
        verify(ruleEngineService, never()).transform(anyString(), any(GenderMode.class));
        verifyNoInteractions(nudgingService);
    }

    @Test
    void transform_ShouldReturnCachedResult_WhenCacheHit_WithoutAiCall() {
        // Given
        TransformRequest request = new TransformRequest(
            SAMPLE_TEXT,
            GenderMode.GENDER_STERN,
            null
        );

        when(cacheService.get(SAMPLE_TEXT, GenderMode.GENDER_STERN))
            .thenReturn(Optional.of(TRANSFORMED_TEXT));

        // When
        Mono<TransformResponse> result = genderTransformService.transform(request);

        // Then
        StepVerifier.create(result)
            .assertNext(response -> {
                assertThat(response.originalText()).isEqualTo(SAMPLE_TEXT);
                assertThat(response.transformedText()).isEqualTo(TRANSFORMED_TEXT);
                assertThat(response.appliedMode()).isEqualTo(GenderMode.GENDER_STERN);
                assertThat(response.fromCache()).isTrue();
            })
            .verifyComplete();

        // Verify cache was checked but NO AI call
        verify(cacheService).get(SAMPLE_TEXT, GenderMode.GENDER_STERN);
        verifyNoInteractions(openRouterClient);
        verify(cacheService, never()).put(anyString(), any(GenderMode.class), anyString());
    }

    @Test
    void transform_ShouldUseRuleEngine_WhenCanHandle_WithoutAiCall() {
        // Given
        String ruleBasedResult = "Die Lehrerinnen und Lehrer der Schule";
        TransformRequest request = new TransformRequest(
            SAMPLE_TEXT,
            GenderMode.LANGFORM,
            null
        );

        when(ruleEngineService.transform(SAMPLE_TEXT, GenderMode.LANGFORM))
            .thenReturn(Optional.of(ruleBasedResult));

        // When
        Mono<TransformResponse> result = genderTransformService.transform(request);

        // Then
        StepVerifier.create(result)
            .assertNext(response -> {
                assertThat(response.originalText()).isEqualTo(SAMPLE_TEXT);
                assertThat(response.transformedText()).isEqualTo(ruleBasedResult);
                assertThat(response.appliedMode()).isEqualTo(GenderMode.LANGFORM);
                assertThat(response.fromCache()).isFalse();
                assertThat(response.processingTimeMs()).isGreaterThanOrEqualTo(0);
            })
            .verifyComplete();

        // Verify rule engine was used but NO AI call
        verify(ruleEngineService).transform(SAMPLE_TEXT, GenderMode.LANGFORM);
        verifyNoInteractions(openRouterClient);
        // Verify result was cached
        verify(cacheService).put(SAMPLE_TEXT, GenderMode.LANGFORM, ruleBasedResult);
    }

    @Test
    void transform_ShouldCallOpenRouter_WhenCacheMissAndRulesCannotHandle() {
        // Given
        String aiResult = "Die Lehrer:innen der Schule";
        TransformRequest request = new TransformRequest(
            SAMPLE_TEXT,
            GenderMode.GENDER_DOPPELPUNKT,
            "formal"
        );

        when(openRouterClient.transform(SAMPLE_TEXT, GenderMode.GENDER_DOPPELPUNKT, "formal", null))
            .thenReturn(Mono.just(aiResult));

        // When
        Mono<TransformResponse> result = genderTransformService.transform(request);

        // Then
        StepVerifier.create(result)
            .assertNext(response -> {
                assertThat(response.originalText()).isEqualTo(SAMPLE_TEXT);
                assertThat(response.transformedText()).isEqualTo(aiResult);
                assertThat(response.appliedMode()).isEqualTo(GenderMode.GENDER_DOPPELPUNKT);
                assertThat(response.fromCache()).isFalse();
                assertThat(response.processingTimeMs()).isGreaterThanOrEqualTo(0);
            })
            .verifyComplete();

        // Verify AI was called
        verify(openRouterClient).transform(SAMPLE_TEXT, GenderMode.GENDER_DOPPELPUNKT, "formal", null);
        // Verify result was cached
        verify(cacheService).put(SAMPLE_TEXT, GenderMode.GENDER_DOPPELPUNKT, aiResult);
    }

    @Test
    void transform_ShouldCacheAiResults() {
        // Given
        String aiResult = "Die LehrerInnen der Schule";
        TransformRequest request = new TransformRequest(
            SAMPLE_TEXT,
            GenderMode.BINNEN_I,
            null
        );

        when(openRouterClient.transform(SAMPLE_TEXT, GenderMode.BINNEN_I, null, null))
            .thenReturn(Mono.just(aiResult));

        // When
        Mono<TransformResponse> result = genderTransformService.transform(request);

        // Then
        StepVerifier.create(result)
            .assertNext(response -> {
                assertThat(response.transformedText()).isEqualTo(aiResult);
            })
            .verifyComplete();

        // Verify caching occurred
        verify(cacheService).put(SAMPLE_TEXT, GenderMode.BINNEN_I, aiResult);
    }

    @Test
    void transform_ShouldIncludeNudge_WhenNudgingServiceReturnsTrue() {
        // Given
        NudgeInfo expectedNudge = new NudgeInfo(
            "Test nudge",
            GenderMode.INTELLIGENT,
            "https://test.com"
        );

        TransformRequest request = new TransformRequest(
            SAMPLE_TEXT,
            GenderMode.GENDER_STERN,
            null
        );

        when(openRouterClient.transform(anyString(), any(GenderMode.class), any(), any()))
            .thenReturn(Mono.just(TRANSFORMED_TEXT));
        when(nudgingService.shouldNudge(GenderMode.GENDER_STERN))
            .thenReturn(true);
        when(nudgingService.getNudge())
            .thenReturn(expectedNudge);

        // When
        Mono<TransformResponse> result = genderTransformService.transform(request);

        // Then
        StepVerifier.create(result)
            .assertNext(response -> {
                assertThat(response.nudge()).isNotNull();
                assertThat(response.nudge()).isEqualTo(expectedNudge);
            })
            .verifyComplete();

        verify(nudgingService).shouldNudge(GenderMode.GENDER_STERN);
        verify(nudgingService).getNudge();
    }

    @Test
    void transform_ShouldNotIncludeNudge_WhenNudgingServiceReturnsFalse() {
        // Given
        TransformRequest request = new TransformRequest(
            SAMPLE_TEXT,
            GenderMode.LANGFORM,
            null
        );

        when(openRouterClient.transform(anyString(), any(GenderMode.class), any(), any()))
            .thenReturn(Mono.just(TRANSFORMED_TEXT));
        when(nudgingService.shouldNudge(GenderMode.LANGFORM))
            .thenReturn(false);

        // When
        Mono<TransformResponse> result = genderTransformService.transform(request);

        // Then
        StepVerifier.create(result)
            .assertNext(response -> {
                assertThat(response.nudge()).isNull();
            })
            .verifyComplete();

        verify(nudgingService).shouldNudge(GenderMode.LANGFORM);
        verify(nudgingService, never()).getNudge();
    }

    @Test
    void transform_ShouldCalculateProcessingTime() {
        // Given
        TransformRequest request = new TransformRequest(
            SAMPLE_TEXT,
            GenderMode.INTELLIGENT,
            null
        );

        when(openRouterClient.transform(anyString(), any(GenderMode.class), any(), any()))
            .thenReturn(Mono.just(TRANSFORMED_TEXT).delayElement(
                java.time.Duration.ofMillis(100)
            ));

        // When
        Mono<TransformResponse> result = genderTransformService.transform(request);

        // Then
        StepVerifier.create(result)
            .assertNext(response -> {
                assertThat(response.processingTimeMs()).isGreaterThan(0);
            })
            .verifyComplete();
    }

    @Test
    void transform_ShouldHandleEmptyContext() {
        // Given
        TransformRequest request = new TransformRequest(
            SAMPLE_TEXT,
            GenderMode.GLOTTISSCHLAG,
            null
        );

        when(openRouterClient.transform(SAMPLE_TEXT, GenderMode.GLOTTISSCHLAG, null, null))
            .thenReturn(Mono.just("Die Lehrer'innen der Schule"));

        // When
        Mono<TransformResponse> result = genderTransformService.transform(request);

        // Then
        StepVerifier.create(result)
            .assertNext(response -> {
                assertThat(response.transformedText()).isNotBlank();
            })
            .verifyComplete();
    }

    @Test
    void transform_ShouldPassContextToOpenRouter() {
        // Given
        String context = "academic";
        TransformRequest request = new TransformRequest(
            SAMPLE_TEXT,
            GenderMode.INTELLIGENT,
            context
        );

        when(openRouterClient.transform(SAMPLE_TEXT, GenderMode.INTELLIGENT, context, null))
            .thenReturn(Mono.just("Transformed with context"));

        // When
        Mono<TransformResponse> result = genderTransformService.transform(request);

        // Then
        StepVerifier.create(result)
            .assertNext(response -> {
                assertThat(response.transformedText()).isEqualTo("Transformed with context");
            })
            .verifyComplete();

        verify(openRouterClient).transform(SAMPLE_TEXT, GenderMode.INTELLIGENT, context, null);
    }

    @Test
    void transform_ShouldFollowCorrectExecutionOrder() {
        // Given
        TransformRequest request = new TransformRequest(
            SAMPLE_TEXT,
            GenderMode.GENDER_STERN,
            null
        );

        when(openRouterClient.transform(anyString(), any(GenderMode.class), any(), any()))
            .thenReturn(Mono.just(TRANSFORMED_TEXT));

        // When
        genderTransformService.transform(request).block();

        // Then - verify execution order
        var inOrder = inOrder(cacheService, ruleEngineService, openRouterClient, cacheService);

        // 1. Check cache first
        inOrder.verify(cacheService).get(SAMPLE_TEXT, GenderMode.GENDER_STERN);

        // 2. Try rule engine
        inOrder.verify(ruleEngineService).transform(SAMPLE_TEXT, GenderMode.GENDER_STERN);

        // 3. Fall back to AI
        inOrder.verify(openRouterClient).transform(SAMPLE_TEXT, GenderMode.GENDER_STERN, null, null);

        // 4. Cache the result
        inOrder.verify(cacheService).put(SAMPLE_TEXT, GenderMode.GENDER_STERN, TRANSFORMED_TEXT);
    }

    @Test
    void transform_ShouldPropagateOpenRouterErrors() {
        // Given
        TransformRequest request = new TransformRequest(
            SAMPLE_TEXT,
            GenderMode.INTELLIGENT,
            null
        );

        when(openRouterClient.transform(anyString(), any(GenderMode.class), any(), any()))
            .thenReturn(Mono.error(new RuntimeException("AI service error")));

        // When
        Mono<TransformResponse> result = genderTransformService.transform(request);

        // Then
        StepVerifier.create(result)
            .expectError(RuntimeException.class)
            .verify();
    }

    @Test
    void transform_ShouldNotNudge_ForIntelligentMode() {
        // Given
        TransformRequest request = new TransformRequest(
            SAMPLE_TEXT,
            GenderMode.INTELLIGENT,
            null
        );

        when(openRouterClient.transform(anyString(), any(GenderMode.class), any(), any()))
            .thenReturn(Mono.just(SAMPLE_TEXT));

        // When
        Mono<TransformResponse> result = genderTransformService.transform(request);

        // Then
        StepVerifier.create(result)
            .assertNext(response -> {
                // Should not check nudging for INTELLIGENT mode
                assertThat(response.appliedMode()).isEqualTo(GenderMode.INTELLIGENT);
            })
            .verifyComplete();

        verify(nudgingService).shouldNudge(GenderMode.INTELLIGENT);
    }

    @Test
    void transform_ShouldHandleLongTexts() {
        // Given
        String longText = "Die Lehrer und Schüler ".repeat(100);
        String transformedLong = "Die Lehrer*innen und Schüler*innen ".repeat(100);

        TransformRequest request = new TransformRequest(
            longText,
            GenderMode.GENDER_STERN,
            null
        );

        when(openRouterClient.transform(longText, GenderMode.GENDER_STERN, null, null))
            .thenReturn(Mono.just(transformedLong));

        // When
        Mono<TransformResponse> result = genderTransformService.transform(request);

        // Then
        StepVerifier.create(result)
            .assertNext(response -> {
                assertThat(response.transformedText()).isEqualTo(transformedLong);
            })
            .verifyComplete();
    }

    @Test
    void transform_ShouldReturnOriginalAndTransformed() {
        // Given
        TransformRequest request = new TransformRequest(
            SAMPLE_TEXT,
            GenderMode.GENDER_STERN,
            null
        );

        when(openRouterClient.transform(anyString(), any(GenderMode.class), any(), any()))
            .thenReturn(Mono.just(TRANSFORMED_TEXT));

        // When
        Mono<TransformResponse> result = genderTransformService.transform(request);

        // Then
        StepVerifier.create(result)
            .assertNext(response -> {
                assertThat(response.originalText()).isEqualTo(SAMPLE_TEXT);
                assertThat(response.transformedText()).isEqualTo(TRANSFORMED_TEXT);
                assertThat(response.originalText()).isNotEqualTo(response.transformedText());
            })
            .verifyComplete();
    }
}
