package com.goshahub.infrastructure.openrouter;

import com.goshahub.domain.service.LLMClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for OpenRouterClient.
 * 
 * Tests integration with ApiKeyResolver and error handling.
 * Requirements: 1.2, 1.3
 */
@ExtendWith(MockitoExtension.class)
class OpenRouterClientTest {

    @Mock
    private ApiKeyResolver apiKeyResolver;

    @Mock
    private StreamingResponseParser streamingResponseParser;

    private OpenRouterClient client;

    private static final String BASE_URL = "https://api.proxyapi.ru/openrouter/v1";
    private static final int TIMEOUT = 30000;
    private static final int MAX_RETRIES = 3;
    private static final long BACKOFF_BASE = 2000;

    @BeforeEach
    void setUp() {
        client = new OpenRouterClient(
                BASE_URL,
                TIMEOUT,
                MAX_RETRIES,
                BACKOFF_BASE,
                apiKeyResolver,
                streamingResponseParser
        );
    }

    @Test
    void shouldResolveApiKeyForModel() {
        // Arrange
        String modelId = "deepseek/deepseek-r1";
        String apiKey = "test-api-key";
        
        when(apiKeyResolver.resolveApiKey(modelId)).thenReturn(apiKey);
        
        LLMClient.ChatRequest request = new LLMClient.ChatRequest(
                modelId,
                List.of(new LLMClient.ChatMessage("user", "Hello")),
                true
        );

        // Act
        // Note: We can't fully test the HTTP call without a mock server,
        // but we can verify the key resolution is called
        Flux<String> result = client.streamCompletion(request);

        // Assert
        verify(apiKeyResolver, times(1)).resolveApiKey(modelId);
    }

    @Test
    void shouldReturnErrorWhenApiKeyResolutionFails() {
        // Arrange
        String modelId = "unknown/model";
        String errorMessage = "No API key configured for model: " + modelId;
        
        when(apiKeyResolver.resolveApiKey(modelId))
                .thenThrow(new IllegalStateException(errorMessage));
        
        LLMClient.ChatRequest request = new LLMClient.ChatRequest(
                modelId,
                List.of(new LLMClient.ChatMessage("user", "Hello")),
                true
        );

        // Act
        Flux<String> result = client.streamCompletion(request);

        // Assert
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response).contains("error");
                    assertThat(response).contains(errorMessage);
                })
                .verifyComplete();
    }

    @Test
    void shouldIncludeModelIdInErrorMessages() {
        // Arrange
        String modelId = "test/model";
        String errorMessage = "No API key configured for model: " + modelId;
        
        when(apiKeyResolver.resolveApiKey(modelId))
                .thenThrow(new IllegalStateException(errorMessage));
        
        LLMClient.ChatRequest request = new LLMClient.ChatRequest(
                modelId,
                List.of(new LLMClient.ChatMessage("user", "Test")),
                true
        );

        // Act
        Flux<String> result = client.streamCompletion(request);

        // Assert
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response)
                            .as("Error response should include model ID")
                            .contains(modelId);
                })
                .verifyComplete();
    }

    @Test
    void shouldUseDifferentKeysForDifferentModels() {
        // Arrange
        String modelId1 = "deepseek/deepseek-r1";
        String modelId2 = "xai/grok-4.1-fast";
        String apiKey1 = "deepseek-key";
        String apiKey2 = "grok-key";
        
        when(apiKeyResolver.resolveApiKey(modelId1)).thenReturn(apiKey1);
        when(apiKeyResolver.resolveApiKey(modelId2)).thenReturn(apiKey2);
        
        LLMClient.ChatRequest request1 = new LLMClient.ChatRequest(
                modelId1,
                List.of(new LLMClient.ChatMessage("user", "Hello")),
                true
        );
        
        LLMClient.ChatRequest request2 = new LLMClient.ChatRequest(
                modelId2,
                List.of(new LLMClient.ChatMessage("user", "Hello")),
                true
        );

        // Act
        client.streamCompletion(request1);
        client.streamCompletion(request2);

        // Assert
        verify(apiKeyResolver, times(1)).resolveApiKey(modelId1);
        verify(apiKeyResolver, times(1)).resolveApiKey(modelId2);
    }

    @Test
    void shouldHandleNullModelIdGracefully() {
        // Arrange
        when(apiKeyResolver.resolveApiKey(null))
                .thenThrow(new IllegalArgumentException("Model ID cannot be null or empty"));
        
        LLMClient.ChatRequest request = new LLMClient.ChatRequest(
                null,
                List.of(new LLMClient.ChatMessage("user", "Hello")),
                true
        );

        // Act
        Flux<String> result = client.streamCompletion(request);

        // Assert
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response).contains("error");
                })
                .verifyComplete();
    }
}
