package com.goshahub.domain.service;

import reactor.core.publisher.Flux;

import java.util.List;

/**
 * LLM client port interface.
 * 
 * Follows Dependency Inversion Principle - domain defines the interface,
 * infrastructure layer provides implementation.
 * 
 * Requirements: 4.1, 4.2, 9.5
 */
public interface LLMClient {

    /**
     * Stream chat completion from LLM.
     * 
     * @param request chat request
     * @return flux of response chunks
     */
    Flux<String> streamCompletion(ChatRequest request);

    /**
     * Chat request DTO.
     */
    record ChatRequest(
            String modelId,
            List<ChatMessage> messages,
            boolean stream
    ) {}

    /**
     * Chat message DTO.
     */
    record ChatMessage(
            String role,
            String content
    ) {}
}
