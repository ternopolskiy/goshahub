package com.goshahub.infrastructure.openrouter;

import com.goshahub.domain.service.LLMClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.Map;

/**
 * OpenRouter API client implementation.
 * 
 * Follows Dependency Inversion Principle - implements domain interface.
 * Requirements: 4.1, 4.2, 1.2, 1.3, 3.1, 3.3
 */
@Component
@Slf4j
public class OpenRouterClient implements LLMClient {

    private final String baseUrl;
    private final ApiKeyResolver apiKeyResolver;
    private final StreamingResponseParser streamingResponseParser;
    private final int maxRetries;
    private final long backoffBase;

    public OpenRouterClient(
            @Value("${openrouter.base-url}") String baseUrl,
            @Value("${openrouter.timeout}") int timeout,
            @Value("${openrouter.retry.max-attempts}") int maxRetries,
            @Value("${openrouter.retry.backoff-base}") long backoffBase,
            ApiKeyResolver apiKeyResolver,
            StreamingResponseParser streamingResponseParser) {
        
        this.baseUrl = baseUrl;
        this.apiKeyResolver = apiKeyResolver;
        this.streamingResponseParser = streamingResponseParser;
        this.maxRetries = maxRetries;
        this.backoffBase = backoffBase;
        
        log.info("OpenRouter client initialized with base URL: {}", baseUrl);
    }

    @Override
    public Flux<String> streamCompletion(ChatRequest request) {
        String modelId = request.modelId();
        log.info("Streaming completion for model: {}", modelId);

        // Resolve API key for this specific model
        String apiKey;
        try {
            apiKey = apiKeyResolver.resolveApiKey(modelId);
        } catch (IllegalStateException e) {
            log.error("Failed to resolve API key for model {}: {}", modelId, e.getMessage());
            String errorMsg = String.format("Failed to get response from LLM. %s", e.getMessage());
            return Flux.just("data: {\"error\": \"" + errorMsg + "\"}\n\n");
        }

        // Create WebClient with model-specific API key
        WebClient webClient = createWebClient(apiKey);

        Map<String, Object> requestBody = Map.of(
                "model", modelId,
                "messages", request.messages(),
                "stream", true
        );
        
        log.info("📤 Sending request to OpenRouter:");
        log.info("   Model: {}", modelId);
        log.info("   Messages count: {}", request.messages().size());
        log.info("   Stream: true");

        return webClient.post()
                .uri("/chat/completions")
                .accept(MediaType.TEXT_EVENT_STREAM)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToFlux(String.class)
                .map(chunk -> streamingResponseParser.parseChunk(chunk))
                .filter(content -> !content.isEmpty())
                .takeWhile(chunk -> !streamingResponseParser.isDoneMarker(chunk))
                .retryWhen(Retry.backoff(maxRetries, Duration.ofMillis(backoffBase))
                        .filter(throwable -> {
                            // Retry on 429 (rate limit) and 5xx (server errors)
                            if (throwable instanceof org.springframework.web.reactive.function.client.WebClientResponseException ex) {
                                int status = ex.getStatusCode().value();
                                log.error("OpenRouter API error for model {}: Status={}, Body={}", 
                                        modelId, status, ex.getResponseBodyAsString());
                                return status == 429 || status >= 500;
                            }
                            return false;
                        })
                        .doBeforeRetry(retrySignal -> 
                            log.warn("Retrying request for model {}, attempt: {}", 
                                    modelId, retrySignal.totalRetries() + 1))
                )
                .doOnError(error -> {
                    if (error instanceof org.springframework.web.reactive.function.client.WebClientResponseException ex) {
                        log.error("Error streaming completion for model {}: Status={}, Body={}", 
                                modelId, ex.getStatusCode(), ex.getResponseBodyAsString());
                    } else {
                        log.error("Error streaming completion for model {}: {}", modelId, error.getMessage());
                    }
                })
                .onErrorResume(error -> {
                    String errorMsg = String.format("Failed to get response from LLM for model %s. ", modelId);
                    if (error instanceof org.springframework.web.reactive.function.client.WebClientResponseException ex) {
                        if (ex.getStatusCode().value() == 401) {
                            String provider = extractProvider(modelId);
                            String envVarName = provider.toUpperCase() + "_API_KEY";
                            errorMsg += String.format("Authentication failed. Please verify %s or OPENROUTER_API_KEY environment variable.", envVarName);
                        } else if (ex.getStatusCode().value() == 400) {
                            errorMsg += "Bad request: " + ex.getResponseBodyAsString();
                        } else if (ex.getStatusCode().value() == 403) {
                            errorMsg += "Access forbidden. Check your API key permissions.";
                        }
                    }
                    log.error("Failed to stream completion after retries: {}", errorMsg);
                    return Flux.just("data: {\"error\": \"" + errorMsg + "\"}\n\n");
                });
    }

    /**
     * Create WebClient with model-specific API key.
     * 
     * @param apiKey the API key to use for authentication
     * @return configured WebClient instance
     */
    private WebClient createWebClient(String apiKey) {
        log.info("🔑 Creating WebClient with API key: {}...", apiKey.substring(0, Math.min(20, apiKey.length())));
        log.info("🌐 Base URL: {}", baseUrl);
        log.info("📋 Authorization header: Bearer {}...", apiKey.substring(0, Math.min(20, apiKey.length())));
        
        return WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader("HTTP-Referer", "https://goshahub.com")
                .defaultHeader("X-Title", "GoshaHub")
                .build();
    }

    /**
     * Extract provider name from model ID.
     * 
     * @param modelId full model identifier (e.g., "deepseek/deepseek-r1")
     * @return provider name (e.g., "deepseek")
     */
    private String extractProvider(String modelId) {
        if (modelId.contains("/")) {
            return modelId.substring(0, modelId.indexOf("/"));
        }
        return modelId;
    }
}
