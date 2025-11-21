package com.goshahub.infrastructure.openrouter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Parser for Server-Sent Events (SSE) streaming responses from LLM providers.
 * 
 * Extracts clean text content from various provider formats (OpenRouter, Z.AI, Novita, Grok, etc.)
 * by navigating JSON structure and filtering out reasoning tokens and metadata.
 * 
 * Requirements: 1.1, 1.2, 1.3, 1.4, 1.5, 4.1, 4.3
 */
@Component
@Slf4j
public class StreamingResponseParser {

    private final ObjectMapper objectMapper;

    public StreamingResponseParser() {
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Parse SSE chunk and extract clean content.
     * 
     * Handles multiple JSON objects in a single chunk by splitting on newlines.
     * Filters out reasoning tokens and metadata, returning only actual response content.
     * 
     * Example input:
     * {"id":"gen-123","choices":[{"delta":{"content":"Hello","reasoning":"..."}}]}
     * 
     * Example output:
     * "Hello"
     * 
     * @param sseChunk raw SSE chunk from provider
     * @return extracted content or empty string if no content found
     */
    public String parseChunk(String sseChunk) {
        if (sseChunk == null || sseChunk.trim().isEmpty()) {
            return "";
        }

        // Handle multiple JSON objects in one chunk (separated by newlines)
        String[] lines = sseChunk.split("\n");
        StringBuilder content = new StringBuilder();

        for (String line : lines) {
            String trimmedLine = line.trim();
            
            // Skip empty lines
            if (trimmedLine.isEmpty()) {
                continue;
            }

            // Remove "data: " prefix from SSE format
            if (trimmedLine.startsWith("data: ")) {
                trimmedLine = trimmedLine.substring(6).trim();
            }

            // Skip [DONE] marker (handled by isDoneMarker)
            if (trimmedLine.equals("[DONE]")) {
                continue;
            }

            // Try to parse as JSON and extract content
            String extracted = extractContentFromJson(trimmedLine);
            if (!extracted.isEmpty()) {
                content.append(extracted);
            }
        }

        return content.toString();
    }

    /**
     * Check if chunk indicates stream completion.
     * 
     * Detects:
     * - [DONE] marker
     * - finish_reason: "stop"
     * 
     * @param sseChunk raw SSE chunk
     * @return true if stream should terminate
     */
    public boolean isDoneMarker(String sseChunk) {
        if (sseChunk == null) {
            return false;
        }

        String trimmed = sseChunk.trim();

        // Check for [DONE] marker
        if (trimmed.contains("[DONE]")) {
            log.debug("Stream completion detected: [DONE] marker");
            return true;
        }

        // Check for finish_reason: "stop"
        if (trimmed.contains("\"finish_reason\"") && trimmed.contains("\"stop\"")) {
            log.debug("Stream completion detected: finish_reason=stop");
            return true;
        }

        return false;
    }

    /**
     * Extract content from JSON string.
     * 
     * Navigates to choices[0].delta.content and ignores reasoning fields.
     * Uses fallback extraction if standard path not found.
     * 
     * @param jsonString JSON string to parse
     * @return extracted content or empty string
     */
    private String extractContentFromJson(String jsonString) {
        try {
            JsonNode root = objectMapper.readTree(jsonString);
            return extractContent(root);
        } catch (JsonProcessingException e) {
            // Not valid JSON, might be plain text or malformed
            log.debug("Failed to parse JSON chunk (might be plain text): {}", 
                    jsonString.length() > 100 ? jsonString.substring(0, 100) + "..." : jsonString);
            return "";
        }
    }

    /**
     * Extract content from parsed JSON node.
     * 
     * Extraction strategy:
     * 1. Try choices[0].delta.content (standard OpenRouter format)
     * 2. Try choices[0].message.content (alternative format)
     * 3. Try delta.content (simplified format)
     * 4. Try content field directly
     * 
     * Always ignores:
     * - reasoning field
     * - reasoning_details field
     * - metadata fields (id, provider, model, etc.)
     * 
     * @param root parsed JSON node
     * @return extracted content or empty string
     */
    private String extractContent(JsonNode root) {
        // Strategy 1: choices[0].delta.content (most common)
        if (root.has("choices") && root.get("choices").isArray() && root.get("choices").size() > 0) {
            JsonNode choice = root.get("choices").get(0);
            
            // Try delta.content
            if (choice.has("delta")) {
                JsonNode delta = choice.get("delta");
                if (delta.has("content") && !delta.get("content").isNull()) {
                    String content = delta.get("content").asText();
                    if (!content.isEmpty()) {
                        return content;
                    }
                }
            }
            
            // Try message.content (alternative format)
            if (choice.has("message")) {
                JsonNode message = choice.get("message");
                if (message.has("content") && !message.get("content").isNull()) {
                    String content = message.get("content").asText();
                    if (!content.isEmpty()) {
                        return content;
                    }
                }
            }
        }

        // Strategy 2: delta.content (simplified format)
        if (root.has("delta")) {
            JsonNode delta = root.get("delta");
            if (delta.has("content") && !delta.get("content").isNull()) {
                String content = delta.get("content").asText();
                if (!content.isEmpty()) {
                    return content;
                }
            }
        }

        // Strategy 3: content field directly
        if (root.has("content") && !root.get("content").isNull()) {
            String content = root.get("content").asText();
            if (!content.isEmpty()) {
                return content;
            }
        }

        // No content found
        return "";
    }
}
