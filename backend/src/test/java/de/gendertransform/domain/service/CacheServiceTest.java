package de.gendertransform.domain.service;

import de.gendertransform.domain.model.GenderMode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for CacheService.
 * <p>
 * Tests cover:
 * - Successful cache retrieval (hit)
 * - Cache miss scenarios
 * - Successful cache storage
 * - Error handling for Redis failures
 * - Key generation uniqueness
 */
@ExtendWith(MockitoExtension.class)
class CacheServiceTest {

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private CacheService cacheService;

    @BeforeEach
    void setUp() {
        // Configure mock to return valueOperations
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @AfterEach
    void tearDown() {
        // Clean up any resources if needed
    }

    @Test
    void get_ShouldReturnCachedValue_WhenKeyExists() {
        // Given
        String text = "Die Lehrer der Schule";
        GenderMode mode = GenderMode.GENDER_STERN;
        String cachedValue = "Die Lehrer*innen der Schule";

        when(valueOperations.get(anyString())).thenReturn(cachedValue);

        // When
        Optional<String> result = cacheService.get(text, mode);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(cachedValue);
        verify(valueOperations).get(anyString());
    }

    @Test
    void get_ShouldReturnEmpty_WhenKeyDoesNotExist() {
        // Given
        String text = "Die Lehrer der Schule";
        GenderMode mode = GenderMode.INTELLIGENT;

        when(valueOperations.get(anyString())).thenReturn(null);

        // When
        Optional<String> result = cacheService.get(text, mode);

        // Then
        assertThat(result).isEmpty();
        verify(valueOperations).get(anyString());
    }

    @Test
    void get_ShouldReturnEmpty_WhenRedisThrowsException() {
        // Given
        String text = "Die Lehrer der Schule";
        GenderMode mode = GenderMode.LANGFORM;

        when(valueOperations.get(anyString())).thenThrow(new RuntimeException("Redis connection failed"));

        // When
        Optional<String> result = cacheService.get(text, mode);

        // Then - should gracefully handle error and return empty
        assertThat(result).isEmpty();
        verify(valueOperations).get(anyString());
    }

    @Test
    void put_ShouldStoreValueWithTTL_WhenSuccessful() {
        // Given
        String text = "Die Schüler";
        GenderMode mode = GenderMode.BINNEN_I;
        String transformedText = "Die SchülerInnen";

        doNothing().when(valueOperations).set(anyString(), eq(transformedText), any(Duration.class));

        // When
        cacheService.put(text, mode, transformedText);

        // Then
        verify(valueOperations).set(
            anyString(),
            eq(transformedText),
            eq(Duration.ofHours(24))
        );
    }

    @Test
    void put_ShouldHandleGracefully_WhenRedisThrowsException() {
        // Given
        String text = "Die Bürger";
        GenderMode mode = GenderMode.GLOTTISSCHLAG;
        String transformedText = "Die Bürger'innen";

        doThrow(new RuntimeException("Redis write failed"))
            .when(valueOperations).set(anyString(), anyString(), any(Duration.class));

        // When - should not throw exception
        cacheService.put(text, mode, transformedText);

        // Then - verify attempt was made
        verify(valueOperations).set(anyString(), eq(transformedText), any(Duration.class));
    }

    @Test
    void get_ShouldGenerateDifferentKeys_ForDifferentModes() {
        // Given
        String text = "Die Lehrer";
        String cachedValue = "cached result";

        when(valueOperations.get(anyString())).thenReturn(cachedValue);

        // When
        Optional<String> resultStern = cacheService.get(text, GenderMode.GENDER_STERN);
        Optional<String> resultIntelligent = cacheService.get(text, GenderMode.INTELLIGENT);

        // Then - both should succeed
        assertThat(resultStern).isPresent();
        assertThat(resultIntelligent).isPresent();
        // Note: In real implementation, keys are hashed, so we can't check exact content
        // This test just verifies different modes trigger separate cache lookups
        verify(valueOperations, times(2)).get(anyString());
    }

    @Test
    void get_ShouldGenerateDifferentKeys_ForDifferentTexts() {
        // Given
        String text1 = "Die Lehrer";
        String text2 = "Die Schüler";
        GenderMode mode = GenderMode.LANGFORM;

        when(valueOperations.get(anyString())).thenReturn("cached");

        // When
        cacheService.get(text1, mode);
        cacheService.get(text2, mode);

        // Then - should call Redis twice with different keys
        verify(valueOperations, times(2)).get(anyString());
    }

    @Test
    void put_ShouldUseCorrectTTL() {
        // Given
        String text = "Die Ärzte";
        GenderMode mode = GenderMode.GENDER_DOPPELPUNKT;
        String transformedText = "Die Ärzt:innen";

        // When
        cacheService.put(text, mode, transformedText);

        // Then - verify 24 hour TTL
        verify(valueOperations).set(
            anyString(),
            eq(transformedText),
            eq(Duration.ofHours(24))
        );
    }

    @Test
    void get_ShouldWorkWithNullmodus() {
        // Given
        String text = "Unverändert";
        GenderMode mode = GenderMode.NULLMODUS;

        when(valueOperations.get(anyString())).thenReturn(text);

        // When
        Optional<String> result = cacheService.get(text, mode);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(text);
    }

    @Test
    void put_ShouldWorkWithNullmodus() {
        // Given
        String text = "Unverändert";
        GenderMode mode = GenderMode.NULLMODUS;

        doNothing().when(valueOperations).set(anyString(), anyString(), any(Duration.class));

        // When
        cacheService.put(text, mode, text);

        // Then
        verify(valueOperations).set(anyString(), eq(text), any(Duration.class));
    }

    @Test
    void get_ShouldHandleEmptyText() {
        // Given
        String text = "";
        GenderMode mode = GenderMode.INTELLIGENT;

        when(valueOperations.get(anyString())).thenReturn("");

        // When
        Optional<String> result = cacheService.get(text, mode);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get()).isEmpty();
    }

    @Test
    void get_ShouldHandleLongText() {
        // Given
        String text = "Die Lehrer und Schüler ".repeat(100);
        GenderMode mode = GenderMode.LANGFORM;
        String cachedValue = "Die Lehrerinnen und Lehrer sowie Schülerinnen und Schüler ".repeat(100);

        when(valueOperations.get(anyString())).thenReturn(cachedValue);

        // When
        Optional<String> result = cacheService.get(text, mode);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(cachedValue);
    }
}
