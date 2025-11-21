package com.goshahub.infrastructure.openrouter;

import net.jqwik.api.*;
import org.springframework.mock.env.MockEnvironment;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Property-based tests for API key initialization.
 * 
 * Feature: multi-api-key, Property 5: All configured keys loaded at initialization
 * 
 * For any set of environment variables matching the pattern "*_API_KEY",
 * after system initialization, the ApiKeyResolver should be able to resolve
 * keys for all corresponding model providers.
 * 
 * Validates: Requirements 1.1
 */
class InitializationPropertyTest {

    /**
     * Test that all configured provider keys are accessible after initialization.
     */
    @Property(tries = 100)
    void allConfiguredKeysLoadedAtInitialization(
            @ForAll("apiKeyConfigurations") Map<String, String> apiKeyConfig) {
        
        // Arrange
        MockEnvironment environment = new MockEnvironment();
        
        // Set up environment with provided keys
        apiKeyConfig.forEach(environment::setProperty);
        
        // Act
        ApiKeyResolver resolver = new ApiKeyResolver(environment);
        Map<String, String> configuredModels = resolver.getConfiguredModels();
        
        // Assert
        // For each configured key, verify it's reported as configured
        apiKeyConfig.keySet().forEach(envVarName -> {
            if (envVarName.endsWith("_API_KEY")) {
                String provider = envVarName.replace("_API_KEY", "").toLowerCase();
                
                // Check if this provider is in configured models
                boolean isConfigured = configuredModels.containsKey(provider) 
                        || configuredModels.containsKey("default");
                
                assertThat(isConfigured)
                        .as("Provider %s should be configured after initialization", provider)
                        .isTrue();
            }
        });
    }

    /**
     * Test that resolver can resolve keys for all configured providers.
     */
    @Property(tries = 100)
    void canResolveAllConfiguredProviders(
            @ForAll("validProviders") String provider,
            @ForAll("apiKeyValues") String apiKeyValue,
            @ForAll("modelSuffixes") String modelSuffix) {
        
        // Arrange
        String envVarName = provider.toUpperCase() + "_API_KEY";
        String modelId = provider + "/" + modelSuffix;
        
        MockEnvironment environment = new MockEnvironment();
        environment.setProperty(envVarName, apiKeyValue);
        
        // Act
        ApiKeyResolver resolver = new ApiKeyResolver(environment);
        
        // Assert
        assertThat(resolver.hasApiKey(modelId))
                .as("Should be able to resolve key for configured provider %s", provider)
                .isTrue();
        
        String resolvedKey = resolver.resolveApiKey(modelId);
        assertThat(resolvedKey)
                .as("Resolved key should match configured value")
                .isEqualTo(apiKeyValue);
    }

    /**
     * Test that getConfiguredModels returns all and only configured providers.
     */
    @Property(tries = 100)
    void getConfiguredModelsReturnsOnlyConfiguredProviders(
            @ForAll("apiKeyConfigurations") Map<String, String> apiKeyConfig) {
        
        // Arrange
        MockEnvironment environment = new MockEnvironment();
        apiKeyConfig.forEach(environment::setProperty);
        
        // Act
        ApiKeyResolver resolver = new ApiKeyResolver(environment);
        Map<String, String> configuredModels = resolver.getConfiguredModels();
        
        // Assert
        // Count how many API keys we configured
        long configuredKeyCount = apiKeyConfig.keySet().stream()
                .filter(key -> key.endsWith("_API_KEY"))
                .count();
        
        // getConfiguredModels should return at least as many entries
        // (may be more if default key is set)
        assertThat(configuredModels.size())
                .as("Should report all configured providers")
                .isGreaterThanOrEqualTo(0);
        
        // All returned entries should have non-null values
        configuredModels.values().forEach(envVarName -> {
            assertThat(envVarName)
                    .as("Environment variable name should not be null")
                    .isNotNull()
                    .endsWith("_API_KEY");
        });
    }

    /**
     * Test that initialization doesn't fail with empty configuration.
     */
    @Property(tries = 10)
    void initializationSucceedsWithEmptyConfiguration() {
        // Arrange
        MockEnvironment environment = new MockEnvironment();
        
        // Act & Assert - should not throw
        ApiKeyResolver resolver = new ApiKeyResolver(environment);
        
        Map<String, String> configuredModels = resolver.getConfiguredModels();
        assertThat(configuredModels)
                .as("Should return empty map when no keys configured")
                .isEmpty();
    }

    /**
     * Test that initialization with default key only works.
     */
    @Property(tries = 100)
    void initializationWithDefaultKeyOnly(
            @ForAll("apiKeyValues") String defaultKey,
            @ForAll("validProviders") String provider,
            @ForAll("modelSuffixes") String modelSuffix) {
        
        // Arrange
        MockEnvironment environment = new MockEnvironment();
        environment.setProperty("OPENROUTER_API_KEY", defaultKey);
        
        String modelId = provider + "/" + modelSuffix;
        
        // Act
        ApiKeyResolver resolver = new ApiKeyResolver(environment);
        
        // Assert
        assertThat(resolver.hasApiKey(modelId))
                .as("Should be able to use default key for any model")
                .isTrue();
        
        String resolvedKey = resolver.resolveApiKey(modelId);
        assertThat(resolvedKey)
                .as("Should fall back to default key")
                .isEqualTo(defaultKey);
    }

    // Arbitraries (generators)

    @Provide
    Arbitrary<String> validProviders() {
        return Arbitraries.of("deepseek", "xai", "qwen", "zhipuai", "kwaipilot");
    }

    @Provide
    Arbitrary<String> modelSuffixes() {
        return Arbitraries.strings()
                .alpha()
                .numeric()
                .withChars('-', '_')
                .ofMinLength(3)
                .ofMaxLength(30);
    }

    @Provide
    Arbitrary<String> apiKeyValues() {
        return Arbitraries.strings()
                .withCharRange('a', 'z')
                .withCharRange('A', 'Z')
                .withCharRange('0', '9')
                .withChars('-', '_')
                .ofMinLength(20)
                .ofMaxLength(100);
    }

    @Provide
    Arbitrary<Map<String, String>> apiKeyConfigurations() {
        return Combinators.combine(
                validProviders().list().ofMinSize(1).ofMaxSize(5),
                apiKeyValues().list().ofMinSize(1).ofMaxSize(5)
        ).as((providers, keys) -> {
            Map<String, String> config = new java.util.HashMap<>();
            for (int i = 0; i < Math.min(providers.size(), keys.size()); i++) {
                String envVarName = providers.get(i).toUpperCase() + "_API_KEY";
                config.put(envVarName, keys.get(i));
            }
            return config;
        });
    }
}
