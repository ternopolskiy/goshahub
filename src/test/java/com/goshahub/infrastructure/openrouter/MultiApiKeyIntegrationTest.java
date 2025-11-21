package com.goshahub.infrastructure.openrouter;

import com.goshahub.domain.service.LLMClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import reactor.core.publisher.Flux;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for multi-API-key functionality.
 * 
 * Tests end-to-end flow with Spring context and real configuration.
 * Requirements: 1.2, 1.3, 1.4
 */
@SpringBootTest
@TestPropertySource(properties = {
        "openrouter.base-url=https://api.proxyapi.ru/openrouter/v1",
        "openrouter.timeout=30000",
        "openrouter.retry.max-attempts=3",
        "openrouter.retry.backoff-base=2000",
        "DEEPSEEK_API_KEY=test-deepseek-key",
        "GROK_API_KEY=test-grok-key",
        "XAI_API_KEY=test-xai-key",
        "QWEN_API_KEY=test-qwen-key",
        "ZHIPUAI_API_KEY=test-zhipuai-key",
        "GLM_API_KEY=test-glm-key",
        "KWAIPILOT_API_KEY=test-kwaipilot-key",
        "KAT_API_KEY=test-kat-key",
        "OPENROUTER_API_KEY=test-default-key"
})
class MultiApiKeyIntegrationTest {

    @Autowired
    private ApiKeyResolver apiKeyResolver;

    @Autowired
    private OpenRouterClient openRouterClient;

    @Test
    void contextLoads() {
        assertThat(apiKeyResolver).isNotNull();
        assertThat(openRouterClient).isNotNull();
    }

    @Test
    void apiKeyResolverLoadsAllConfiguredKeys() {
        // Act
        var configuredModels = apiKeyResolver.getConfiguredModels();

        // Assert
        assertThat(configuredModels)
                .as("Should load all configured API keys")
                .isNotEmpty()
                .containsKeys("deepseek", "xai", "qwen", "zhipuai", "kwaipilot", "default");
    }

    @Test
    void resolvesCorrectKeyForDeepSeekModel() {
        // Arrange
        String modelId = "deepseek/deepseek-r1";

        // Act
        String apiKey = apiKeyResolver.resolveApiKey(modelId);

        // Assert
        assertThat(apiKey)
                .as("Should resolve DeepSeek-specific API key")
                .isEqualTo("test-deepseek-key");
    }

    @Test
    void resolvesCorrectKeyForGrokModel() {
        // Arrange
        String modelId = "xai/grok-4.1-fast";

        // Act
        String apiKey = apiKeyResolver.resolveApiKey(modelId);

        // Assert
        assertThat(apiKey)
                .as("Should resolve Grok-specific API key")
                .isIn("test-grok-key", "test-xai-key");
    }

    @Test
    void resolvesCorrectKeyForQwenModel() {
        // Arrange
        String modelId = "qwen/qwen3-coder-480b";

        // Act
        String apiKey = apiKeyResolver.resolveApiKey(modelId);

        // Assert
        assertThat(apiKey)
                .as("Should resolve Qwen-specific API key")
                .isEqualTo("test-qwen-key");
    }

    @Test
    void resolvesCorrectKeyForGLMModel() {
        // Arrange
        String modelId = "zhipuai/glm-4.5-air";

        // Act
        String apiKey = apiKeyResolver.resolveApiKey(modelId);

        // Assert
        assertThat(apiKey)
                .as("Should resolve GLM-specific API key")
                .isIn("test-glm-key", "test-zhipuai-key");
    }

    @Test
    void resolvesCorrectKeyForKATModel() {
        // Arrange
        String modelId = "kwaipilot/kat-coder-pro-v1";

        // Act
        String apiKey = apiKeyResolver.resolveApiKey(modelId);

        // Assert
        assertThat(apiKey)
                .as("Should resolve KAT-specific API key")
                .isIn("test-kat-key", "test-kwaipilot-key");
    }

    @Test
    void fallsBackToDefaultKeyForUnknownProvider() {
        // Arrange
        String modelId = "unknown-provider/some-model";

        // Act
        String apiKey = apiKeyResolver.resolveApiKey(modelId);

        // Assert
        assertThat(apiKey)
                .as("Should fall back to default OPENROUTER_API_KEY")
                .isEqualTo("test-default-key");
    }

    @Test
    void openRouterClientHandlesMissingApiKey() {
        // Arrange
        String modelId = "nonexistent/model";
        
        // Remove all keys to force error
        ApiKeyResolver emptyResolver = new ApiKeyResolver(
                new org.springframework.mock.env.MockEnvironment()
        );
        
        StreamingResponseParser parser = new StreamingResponseParser();
        
        OpenRouterClient clientWithEmptyResolver = new OpenRouterClient(
                "https://api.proxyapi.ru/openrouter/v1",
                30000,
                3,
                2000L,
                emptyResolver,
                parser
        );

        LLMClient.ChatRequest request = new LLMClient.ChatRequest(
                modelId,
                List.of(new LLMClient.ChatMessage("user", "Test")),
                true
        );

        // Act
        Flux<String> result = clientWithEmptyResolver.streamCompletion(request);

        // Assert
        result.collectList().block().forEach(response -> {
            assertThat(response)
                    .as("Error response should contain model ID")
                    .contains(modelId)
                    .contains("error");
        });
    }

    @Test
    void differentModelsUseDifferentKeys() {
        // Arrange
        String deepseekModel = "deepseek/deepseek-r1";
        String grokModel = "xai/grok-4.1-fast";

        // Act
        String deepseekKey = apiKeyResolver.resolveApiKey(deepseekModel);
        String grokKey = apiKeyResolver.resolveApiKey(grokModel);

        // Assert
        assertThat(deepseekKey)
                .as("DeepSeek and Grok should use different API keys")
                .isNotEqualTo(grokKey);
    }

    @Test
    void multipleModelsFromSameProviderShareKey() {
        // Arrange
        String model1 = "deepseek/deepseek-r1";
        String model2 = "deepseek/deepseek-chat";

        // Act
        String key1 = apiKeyResolver.resolveApiKey(model1);
        String key2 = apiKeyResolver.resolveApiKey(model2);

        // Assert
        assertThat(key1)
                .as("Multiple models from same provider should share API key")
                .isEqualTo(key2);
    }

    @Test
    void hasApiKeyReturnsTrueForConfiguredModels() {
        // Arrange
        String[] configuredModels = {
                "deepseek/deepseek-r1",
                "xai/grok-4.1-fast",
                "qwen/qwen3-coder-480b",
                "zhipuai/glm-4.5-air",
                "kwaipilot/kat-coder-pro-v1"
        };

        // Act & Assert
        for (String modelId : configuredModels) {
            assertThat(apiKeyResolver.hasApiKey(modelId))
                    .as("Should have API key for model: %s", modelId)
                    .isTrue();
        }
    }

    @Test
    void hasApiKeyReturnsFalseForUnconfiguredModelsWithoutDefault() {
        // Arrange
        ApiKeyResolver resolverWithoutDefault = new ApiKeyResolver(
                new org.springframework.mock.env.MockEnvironment()
        );
        String unconfiguredModel = "unknown/model";

        // Act
        boolean hasKey = resolverWithoutDefault.hasApiKey(unconfiguredModel);

        // Assert
        assertThat(hasKey)
                .as("Should return false for unconfigured model without default key")
                .isFalse();
    }
}
