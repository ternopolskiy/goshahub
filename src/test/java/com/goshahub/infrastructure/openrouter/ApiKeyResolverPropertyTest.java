package com.goshahub.infrastructure.openrouter;

import net.jqwik.api.*;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.core.env.Environment;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Property-based tests for ApiKeyResolver.
 * 
 * Uses jqwik for property-based testing with minimum 100 iterations per test.
 */
class ApiKeyResolverPropertyTest {

    private MockEnvironment environment;
    private ApiKeyResolver resolver;

    @BeforeEach
    void setUp() {
        environment = new MockEnvironment();
    }

    /**
     * Feature: multi-api-key, Property 1: Key derivation follows naming convention
     * 
     * For any model ID with a valid provider prefix, deriving the environment variable name
     * should produce a string in the format "{PROVIDER}_API_KEY" where PROVIDER is the
     * uppercase provider name extracted from the model ID.
     * 
     * Validates: Requirements 2.3
     */
    @Property(tries = 100)
    void keyDerivationFollowsNamingConvention(
            @ForAll("validProviders") String provider,
            @ForAll("modelSuffixes") String modelSuffix) {
        
        // Arrange
        String modelId = provider + "/" + modelSuffix;
        String expectedEnvVar = provider.toUpperCase() + "_API_KEY";
        String apiKeyValue = "test-key-" + provider;
        
        environment.setProperty(expectedEnvVar, apiKeyValue);
        resolver = new ApiKeyResolver(environment);
        
        // Act
        String resolvedKey = resolver.resolveApiKey(modelId);
        
        // Assert
        assertThat(resolvedKey)
                .as("Resolved key should match the value from environment variable %s", expectedEnvVar)
                .isEqualTo(apiKeyValue);
    }

    /**
     * Feature: multi-api-key, Property 2: Correct key resolved for each model
     * 
     * For any model ID that has a configured API key in the environment,
     * resolving the API key should return the exact value stored in the
     * corresponding environment variable.
     * 
     * Validates: Requirements 1.2
     */
    @Property(tries = 100)
    void correctKeyResolvedForEachModel(
            @ForAll("validProviders") String provider,
            @ForAll("modelSuffixes") String modelSuffix,
            @ForAll("apiKeyValues") String apiKeyValue) {
        
        // Arrange
        String modelId = provider + "/" + modelSuffix;
        String envVarName = provider.toUpperCase() + "_API_KEY";
        
        environment.setProperty(envVarName, apiKeyValue);
        resolver = new ApiKeyResolver(environment);
        
        // Act
        String resolvedKey = resolver.resolveApiKey(modelId);
        
        // Assert
        assertThat(resolvedKey)
                .as("Resolved key should exactly match the configured value")
                .isEqualTo(apiKeyValue);
    }

    /**
     * Feature: multi-api-key, Property 3: Fallback to default when no specific key
     * 
     * For any model ID without a provider-specific API key configured,
     * the resolver should return the default OPENROUTER_API_KEY value if it exists,
     * or throw an exception if no default exists.
     * 
     * Validates: Requirements 1.5, 2.4
     */
    @Property(tries = 100)
    void fallbackToDefaultWhenNoSpecificKey(
            @ForAll("validProviders") String provider,
            @ForAll("modelSuffixes") String modelSuffix,
            @ForAll("apiKeyValues") String defaultApiKey) {
        
        // Arrange
        String modelId = provider + "/" + modelSuffix;
        
        // Set only default key, not provider-specific key
        environment.setProperty("OPENROUTER_API_KEY", defaultApiKey);
        resolver = new ApiKeyResolver(environment);
        
        // Act
        String resolvedKey = resolver.resolveApiKey(modelId);
        
        // Assert
        assertThat(resolvedKey)
                .as("Should fall back to default OPENROUTER_API_KEY when provider key not found")
                .isEqualTo(defaultApiKey);
    }

    @Property(tries = 100)
    void throwsExceptionWhenNoKeyAvailable(
            @ForAll("validProviders") String provider,
            @ForAll("modelSuffixes") String modelSuffix) {
        
        // Arrange
        String modelId = provider + "/" + modelSuffix;
        
        // No keys configured
        resolver = new ApiKeyResolver(environment);
        
        // Act & Assert
        assertThatThrownBy(() -> resolver.resolveApiKey(modelId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("No API key configured for model: " + modelId);
    }

    /**
     * Test that multiple models with same provider share the same key.
     * This validates requirement 2.4 about provider-level keys.
     */
    @Property(tries = 100)
    void multipleModelsShareProviderKey(
            @ForAll("validProviders") String provider,
            @ForAll("modelSuffixes") String modelSuffix1,
            @ForAll("modelSuffixes") String modelSuffix2,
            @ForAll("apiKeyValues") String apiKeyValue) {
        
        Assume.that(!modelSuffix1.equals(modelSuffix2));
        
        // Arrange
        String modelId1 = provider + "/" + modelSuffix1;
        String modelId2 = provider + "/" + modelSuffix2;
        String envVarName = provider.toUpperCase() + "_API_KEY";
        
        environment.setProperty(envVarName, apiKeyValue);
        resolver = new ApiKeyResolver(environment);
        
        // Act
        String key1 = resolver.resolveApiKey(modelId1);
        String key2 = resolver.resolveApiKey(modelId2);
        
        // Assert
        assertThat(key1)
                .as("Different models from same provider should use same API key")
                .isEqualTo(key2)
                .isEqualTo(apiKeyValue);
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
}
