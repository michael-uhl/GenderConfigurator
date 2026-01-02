package de.gendertransform.api.controller;

import de.gendertransform.api.dto.GenderModeInfo;
import de.gendertransform.api.dto.ModelInfo;
import de.gendertransform.api.dto.TransformRequest;
import de.gendertransform.api.dto.TransformResponse;
import de.gendertransform.api.exception.TransformException;
import de.gendertransform.api.mapper.GenderModeMapper;
import de.gendertransform.domain.service.GenderTransformService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

/**
 * REST controller for gender transformation operations.
 * <p>
 * Provides endpoints for:
 * <ul>
 * <li>POST /api/v1/transform - Transform text to specified gender mode</li>
 * <li>GET /api/v1/modes - List all available gender modes</li>
 * <li>GET /api/v1/health - Health check</li>
 * </ul>
 * <p>
 * This controller uses reactive programming with Spring WebFlux for non-blocking operations.
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Slf4j
public class TransformController {

    private final GenderTransformService transformService;
    private final GenderModeMapper genderModeMapper;

    /**
     * Transforms text to the specified gender mode.
     * <p>
     * Validates the request using Jakarta Validation annotations and delegates
     * to the service layer for processing. Returns appropriate HTTP status codes
     * based on the result or error type.
     *
     * @param request the transformation request containing text, mode, and optional context
     * @return Mono emitting ResponseEntity with TransformResponse or error status
     */
    @PostMapping("/transform")
    public Mono<ResponseEntity<TransformResponse>> transform(
            @Valid @RequestBody TransformRequest request) {
        log.info("Transform request: mode={}, textLength={}",
            request.targetMode(), request.text().length());

        return transformService.transform(request)
            .map(ResponseEntity::ok)
            .onErrorResume(TransformException.class, e -> {
                log.error("Transform failed: {}", e.getMessage());
                return Mono.just(ResponseEntity.status(getHttpStatus(e.getErrorCode())).build());
            });
    }

    /**
     * Gets all available active gender modes.
     * <p>
     * Returns metadata for all gender modes except NULLMODUS (which is inactive).
     * Each mode includes name, display name, description, example, and recommendation status.
     *
     * @return ResponseEntity with list of GenderModeInfo DTOs (7 active modes)
     */
    @GetMapping("/modes")
    public ResponseEntity<List<GenderModeInfo>> getModes() {
        var modes = genderModeMapper.getAllActiveAsInfo();
        return ResponseEntity.ok(modes);
    }

    /**
     * Gets available AI models for text transformation.
     * <p>
     * Returns a curated list of recommended models available through OpenRouter.
     * Includes both paid and free model options.
     *
     * @return ResponseEntity with list of ModelInfo DTOs
     */
    @GetMapping("/models")
    public ResponseEntity<List<ModelInfo>> getModels() {
        var models = List.of(
            // Mistral AI Modelle (Standard)
            new ModelInfo("mistral-small-latest", "Mistral Small", "Schnell und kosteneffizient"),
            new ModelInfo("mistral-medium-latest", "Mistral Medium", "Ausgewogen"),
            new ModelInfo("mistral-large-latest", "Mistral Large", "Höchste Qualität"),
            new ModelInfo("open-mistral-7b", "Mistral 7B", "Open Source"),
            new ModelInfo("open-mixtral-8x7b", "Mixtral 8x7B", "Open Source MoE"),
            new ModelInfo("open-mixtral-8x22b", "Mixtral 8x22B", "Großes Open Source MoE"),
            new ModelInfo("mistral-tiny", "Mistral Tiny", "Sehr schnell, kompakt")
        );
        return ResponseEntity.ok(models);
    }

    /**
     * Health check endpoint.
     * <p>
     * Simple endpoint to verify service availability.
     *
     * @return ResponseEntity with status map containing "UP"
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP"));
    }

    /**
     * Maps TransformException error codes to HTTP status codes.
     * <p>
     * Error code mapping:
     * <ul>
     * <li>RATE_LIMIT_EXCEEDED → 429 Too Many Requests</li>
     * <li>TIMEOUT → 504 Gateway Timeout</li>
     * <li>AI_SERVICE_ERROR → 500 Internal Server Error</li>
     * <li>CACHE_ERROR → 500 Internal Server Error</li>
     * <li>INVALID_MODE → 500 Internal Server Error</li>
     * </ul>
     *
     * @param errorCode the TransformException error code
     * @return HTTP status code
     */
    private int getHttpStatus(TransformException.ErrorCode errorCode) {
        return switch (errorCode) {
            case RATE_LIMIT_EXCEEDED -> 429;
            case TIMEOUT -> 504;
            default -> 500;
        };
    }
}
