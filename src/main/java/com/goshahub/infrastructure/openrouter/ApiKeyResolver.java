package com.goshahub.infrastructure.openrouter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Resolves API keys for LLM models based on model identifiers.
 * 
 * Follows Single Responsibility Principle - handles only API key resolution.
 * Requirements: 1.1, 1.2, 1.5, 2.3, 2.4
 */
@Component
@Slf4j
public class ApiKeyResolver {

    /**
     * Mapping of model provider prefixes to configuration keys.
     * Supports multiple provider name variations for the same API key.
     */
    private static final Map<String, String> PROVIDER_KEY_MAPPING = Map.ofEntries(
        // DeepSeek variations (tngtech hosts deepseek models)
        Map.entry("deepseek", "api-keys.deepseek"),
        Map.entry("deepseek-ai", "api-keys.deepseek-ai"),
        Map.entry("tngtech", "api-keys.deepseek"),  // tngtech/deepseek-r1t2-chimera:free
        
        // xAI/Grok variations
        Map.entry("xai", "api-keys.xai"),
        Map.entry("x-ai", "api-keys.x-ai"),
        Map.entry("grok", "api-keys.grok"),
        
        // Qwen variations
        Map.entry("qwen", "api-keys.qwen"),
        Map.entry("qwen3", "api-keys.qwen3"),
        Map.entry("alibaba", "api-keys.alibaba"),
        
        // ZhipuAI/GLM variations
        Map.entry("zhipuai", "api-keys.zhipuai"),
        Map.entry("glm", "api-keys.glm"),
        Map.entry("z-ai", "api-keys.z-ai"),
        Map.entry("z.ai", "api-keys.z.ai"),
        
        // Kwaipilot/KAT variations
        Map.entry("kwaipilot", "api-keys.kwaipilot"),
        Map.entry("kat", "api-keys.kat"),
        Map.entry("kwai", "api-keys.kwai")
    );

    private final Environment environment;
    private final Map<String, String> keyCache;

    public ApiKeyResolver(Environment environment) {
        this.environment = environment;
        this.keyCache = new HashMap<>();
        logConfiguredKeys();
    }

    /**
     * Resolve API key for a given model ID.
     * 
     * Resolution strategy:
     * 1. Extract provider from model ID (e.g., "deepseek/deepseek-r1" → "deepseek")
     * 2. Look up provider-specific key (e.g., DEEPSEEK_API_KEY)
     * 3. If not found, fall back to default OPENROUTER_API_KEY
     * 4. If still not found, throw exception
     * 
     * @param modelId the model identifier (e.g., "deepseek/deepseek-r1")
     * @return the API key for this model
     * @throws IllegalStateException if no key is found
     */
    public String resolveApiKey(String modelId) {
        if (modelId == null || modelId.isBlank()) {
            throw new IllegalArgumentException("Model ID cannot be null or empty");
        }

        // Check cache first
        if (keyCache.containsKey(modelId)) {
            return keyCache.get(modelId);
        }

        // Extract provider from model ID
        String provider = extractProvider(modelId).toLowerCase();
        
        // Try provider-specific key from mapping
        String configKey = PROVIDER_KEY_MAPPING.get(provider);
        String apiKey = null;
        
        if (configKey != null) {
            apiKey = environment.getProperty(configKey);
            if (apiKey != null && !apiKey.isBlank()) {
                log.info("✅ Resolved API key for model '{}' using {} (key starts with: {}...)", 
                        modelId, configKey, apiKey.substring(0, Math.min(15, apiKey.length())));
                keyCache.put(modelId, apiKey);
                return apiKey;
            } else {
                log.warn("⚠️ Config key '{}' found for provider '{}' but value is null or empty", configKey, provider);
            }
        } else {
            log.warn("⚠️ No config key mapping found for provider '{}'", provider);
        }
        
        // Try generic pattern: api-keys.{provider}
        String genericKey = "api-keys." + provider;
        apiKey = environment.getProperty(genericKey);
        if (apiKey != null && !apiKey.isBlank()) {
            log.info("✅ Resolved API key for model '{}' using generic pattern {} (key starts with: {}...)", 
                    modelId, genericKey, apiKey.substring(0, Math.min(15, apiKey.length())));
            keyCache.put(modelId, apiKey);
            return apiKey;
        } else {
            log.warn("⚠️ Generic key '{}' not found or empty", genericKey);
        }

        // Fall back to default key
        apiKey = environment.getProperty("api-keys.default");
        
        if (apiKey != null && !apiKey.isBlank()) {
            log.info("✅ Using default API key for model '{}' (key starts with: {}...)", 
                    modelId, apiKey.substring(0, Math.min(15, apiKey.length())));
            keyCache.put(modelId, apiKey);
            return apiKey;
        } else {
            log.error("❌ Default key 'api-keys.default' not found or empty");
        }

        // No key found
        String errorMsg = String.format(
            "No API key configured for model: %s. Please configure api-keys.%s or api-keys.default in application.yml",
            modelId, provider
        );
        log.error(errorMsg);
        throw new IllegalStateException(errorMsg);
    }

    /**
     * Check if API key exists for a model.
     * 
     * @param modelId the model identifier
     * @return true if key exists (either specific or default)
     */
    public boolean hasApiKey(String modelId) {
        try {
            resolveApiKey(modelId);
            return true;
        } catch (IllegalStateException | IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Get all configured model-to-key mappings.
     * Returns configuration keys, not actual keys for security.
     * 
     * @return map of provider names to configuration keys
     */
    public Map<String, String> getConfiguredModels() {
        Map<String, String> configured = new HashMap<>();
        
        for (Map.Entry<String, String> entry : PROVIDER_KEY_MAPPING.entrySet()) {
            String provider = entry.getKey();
            String configKey = entry.getValue();
            String apiKey = environment.getProperty(configKey);
            
            if (apiKey != null && !apiKey.isBlank()) {
                configured.put(provider, configKey);
            }
        }
        
        // Check default key
        String defaultKey = environment.getProperty("api-keys.default");
        if (defaultKey != null && !defaultKey.isBlank()) {
            configured.put("default", "api-keys.default");
        }
        
        return configured;
    }

    /**
     * Extract provider name from model ID.
     * 
     * @param modelId full model identifier (e.g., "deepseek/deepseek-r1")
     * @return provider name (e.g., "deepseek")
     */
    private String extractProvider(String modelId) {
        if (modelId.contains("/")) {
            return modelId.substring(0, modelId.indexOf("/")).toLowerCase();
        }
        return modelId.toLowerCase();
    }

    /**
     * Log configured API keys at startup (configuration keys only, not values).
     */
    private void logConfiguredKeys() {
        Map<String, String> configured = getConfiguredModels();
        
        if (configured.isEmpty()) {
            log.error("❌ No API keys configured! Please configure api-keys in application.yml");
        } else {
            log.info("=".repeat(80));
            log.info("📋 Configured API Keys:");
            configured.forEach((provider, configKey) -> {
                String value = environment.getProperty(configKey);
                if (value != null && !value.isBlank()) {
                    log.info("  ✅ {} → {} (starts with: {}...)", 
                            provider, configKey, value.substring(0, Math.min(15, value.length())));
                } else {
                    log.warn("  ⚠️ {} → {} (VALUE IS NULL OR EMPTY!)", provider, configKey);
                }
            });
            log.info("=".repeat(80));
        }
    }
}
