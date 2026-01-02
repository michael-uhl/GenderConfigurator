package de.gendertransform.domain.service;

import de.gendertransform.domain.model.GenderMode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;
import java.util.Optional;

/**
 * Service for caching transformed texts using Redis.
 * <p>
 * Uses SHA-256 hashing to generate cache keys from text and gender mode.
 * Provides graceful degradation if Redis is unavailable.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CacheService {

    private final StringRedisTemplate redisTemplate;

    private static final String KEY_PREFIX = "gender:transform:";
    private static final Duration DEFAULT_TTL = Duration.ofHours(24);

    /**
     * Retrieves a cached transformation result.
     *
     * @param text the original text
     * @param mode the gender mode
     * @return Optional containing cached result, or empty if not found or on error
     */
    public Optional<String> get(String text, GenderMode mode) {
        try {
            var key = generateKey(text, mode);
            var value = redisTemplate.opsForValue().get(key);
            if (value != null) {
                log.debug("Cache hit for mode {}", mode);
            }
            return Optional.ofNullable(value);
        } catch (Exception e) {
            log.warn("Cache read failed, continuing without cache: {}", e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Stores a transformation result in cache.
     *
     * @param text the original text
     * @param mode the gender mode
     * @param transformedText the transformed result to cache
     */
    public void put(String text, GenderMode mode, String transformedText) {
        try {
            var key = generateKey(text, mode);
            redisTemplate.opsForValue().set(key, transformedText, DEFAULT_TTL);
            log.debug("Cached result for mode {}", mode);
        } catch (Exception e) {
            log.warn("Cache write failed: {}", e.getMessage());
        }
    }

    /**
     * Generates a unique cache key from text and gender mode.
     * <p>
     * Uses SHA-256 hash to create deterministic keys while avoiding length issues.
     *
     * @param text the original text
     * @param mode the gender mode
     * @return cache key string
     */
    private String generateKey(String text, GenderMode mode) {
        var input = text + "|" + mode.name();
        return KEY_PREFIX + sha256Hex(input);
    }

    /**
     * Computes SHA-256 hash of input string and returns hex representation.
     *
     * @param input the input string to hash
     * @return hex-encoded SHA-256 hash
     */
    private String sha256Hex(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 should always be available
            log.error("SHA-256 algorithm not available", e);
            // Fallback to simple hash
            return String.valueOf(input.hashCode());
        }
    }
}
