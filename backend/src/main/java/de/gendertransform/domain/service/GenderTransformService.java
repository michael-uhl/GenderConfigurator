package de.gendertransform.domain.service;

import de.gendertransform.api.dto.TransformRequest;
import de.gendertransform.api.dto.TransformResponse;
import de.gendertransform.domain.model.GenderMode;
import de.gendertransform.integration.openrouter.OpenRouterClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

/**
 * Main orchestrator service for gender transformations.
 * <p>
 * Coordinates the transformation workflow:
 * 1. NULLMODUS check - immediate return if inactive
 * 2. Cache lookup - return cached result if available
 * 3. Rule engine - try simple rule-based transformation
 * 4. AI fallback - use OpenRouter API for complex transformations
 * 5. Caching - store successful transformations
 * 6. Nudging - optionally suggest INTELLIGENT mode
 * <p>
 * This service ensures optimal performance through caching while maintaining
 * high quality transformations via AI when needed.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class GenderTransformService {

    private final CacheService cacheService;
    private final RuleEngineService ruleEngineService;
    private final OpenRouterClient openRouterClient;
    private final NudgingService nudgingService;

    /**
     * Transforms text to the specified gender mode.
     * <p>
     * Execution flow:
     * <pre>
     * 1. If NULLMODUS → return unchanged (no further processing)
     * 2. Check cache → return if hit
     * 3. Try rule engine → use if available
     * 4. Fall back to AI → OpenRouter API
     * 5. Cache result
     * 6. Add nudge if appropriate
     * </pre>
     *
     * @param request the transformation request containing text, mode, and context
     * @return Mono emitting the transformation response
     */
    public Mono<TransformResponse> transform(TransformRequest request) {
        var startTime = System.currentTimeMillis();

        // 1. NULLMODUS - return immediately without any processing
        if (request.targetMode() == GenderMode.NULLMODUS) {
            log.debug("NULLMODUS - returning unchanged text");
            return Mono.just(TransformResponse.cached(
                request.text(),
                request.text(),
                GenderMode.NULLMODUS
            ));
        }

        // 2. Check cache
        var cached = cacheService.get(request.text(), request.targetMode());
        if (cached.isPresent()) {
            log.debug("Cache hit for mode {}", request.targetMode());
            return Mono.just(TransformResponse.cached(
                request.text(),
                cached.get(),
                request.targetMode()
            ));
        }

        // 3. Try rule-based transformation
        var ruleResult = ruleEngineService.transform(request.text(), request.targetMode());
        if (ruleResult.isPresent()) {
            log.debug("Rule engine handled transformation");
            var transformedText = ruleResult.get();
            cacheService.put(request.text(), request.targetMode(), transformedText);
            return Mono.just(buildResponse(request, transformedText, startTime, false));
        }

        // 4. AI fallback - OpenRouter
        log.debug("Using AI for transformation to mode {} with model {}", request.targetMode(), request.model());
        return openRouterClient.transform(request.text(), request.targetMode(), request.context(), request.model())
            .doOnNext(result -> cacheService.put(request.text(), request.targetMode(), result))
            .map(result -> buildResponse(request, result, startTime, false));
    }

    /**
     * Builds the transformation response with metadata.
     * <p>
     * Includes processing time calculation and nudging logic.
     *
     * @param request the original request
     * @param transformed the transformed text
     * @param startTime the request start time in milliseconds
     * @param fromCache whether result came from cache
     * @return complete TransformResponse
     */
    private TransformResponse buildResponse(TransformRequest request, String transformed,
                                            long startTime, boolean fromCache) {
        var processingTime = System.currentTimeMillis() - startTime;

        // Check if we should nudge toward INTELLIGENT mode
        var nudge = nudgingService.shouldNudge(request.targetMode())
            ? nudgingService.getNudge()
            : null;

        return TransformResponse.fresh(
            request.text(),
            transformed,
            request.targetMode(),
            processingTime,
            nudge
        );
    }
}
