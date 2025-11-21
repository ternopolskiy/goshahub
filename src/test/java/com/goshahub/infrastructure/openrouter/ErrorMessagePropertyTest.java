package com.goshahub.infrastructure.openrouter;

import net.jqwik.api.*;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Property-based tests for error message formatting.
 * 
 * Feature: multi-api-key, Property 4: Error messages include model identification
 * 
 * For any error condition (missing key, invalid key, authentication failure),
 * the error message or exception should contain the model ID that caused the error.
 * 
 * Validates: Requirements 1.3, 3.1, 3.3
 */
class ErrorMessagePropertyTest {

    /**
     * Test that missing API key errors include model ID.
     */
    @Property(tries = 100)
    void missingKeyErrorIncludesModelId(
            @ForAll("validProviders") String provider,
            @ForAll("modelSuffixes") String modelSuffix) {
        
        // Arrange
        String modelId = provider + "/" + modelSuffix;
        MockEnvironment environment = new MockEnvironment();
        ApiKeyResolver resolver = new ApiKeyResolver(environment);
        
        // Act & Assert
        assertThatThrownBy(() -> resolver.resolveApiKey(modelId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining(modelId)
                .hasMessageContaining("No API key configured for model");
    }

    /**
     * Test that missing key errors include expected environment variable name.
     */
    @Property(tries = 100)
    void missingKeyErrorIncludesEnvironmentVariableName(
            @ForAll("validProviders") String provider,
            @ForAll("modelSuffixes") String modelSuffix) {
        
        // Arrange
        String modelId = provider + "/" + modelSuffix;
        String expectedEnvVar = provider.toUpperCase() + "_API_KEY";
        MockEnvironment environment = new MockEnvironment();
        ApiKeyResolver resolver = new ApiKeyResolver(environment);
        
        // Act & Assert
        assertThatThrownBy(() -> resolver.resolveApiKey(modelId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining(expectedEnvVar)
                .hasMessageContaining("OPENROUTER_API_KEY");
    }

    /**
     * Test that error messages are descriptive and actionable.
     */
    @Property(tries = 100)
    void errorMessagesAreDescriptiveAndActionable(
            @ForAll("validProviders") String provider,
            @ForAll("modelSuffixes") String modelSuffix) {
        
        // Arrange
        String modelId = provider + "/" + modelSuffix;
        MockEnvironment environment = new MockEnvironment();
        ApiKeyResolver resolver = new ApiKeyResolver(environment);
        
        // Act & Assert
        assertThatThrownBy(() -> resolver.resolveApiKey(modelId))
                .isInstanceOf(IllegalStateException.class)
                .satisfies(exception -> {
                    String message = exception.getMessage();
                    
                    // Message should contain model ID
                    assertThat(message).contains(modelId);
                    
                    // Message should mention what to do (set environment variable)
                    assertThat(message.toLowerCase()).containsAnyOf("set", "please");
                    
                    // Message should mention environment variable
                    assertThat(message).containsAnyOf("_API_KEY", "environment variable");
                });
    }

    /**
     * Test that hasApiKey returns false for models without keys,
     * and the check doesn't throw exceptions.
     */
    @Property(tries = 100)
    void hasApiKeyReturnsFalseWithoutThrowing(
            @ForAll("validProviders") String provider,
            @ForAll("modelSuffixes") String modelSuffix) {
        
        // Arrange
        String modelId = provider + "/" + modelSuffix;
        MockEnvironment environment = new MockEnvironment();
        ApiKeyResolver resolver = new ApiKeyResolver(environment);
        
        // Act
        boolean hasKey = resolver.hasApiKey(modelId);
        
        // Assert
        assertThat(hasKey)
                .as("hasApiKey should return false for unconfigured models without throwing")
                .isFalse();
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
}
