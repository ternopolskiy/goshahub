package com.goshahub.domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Chat entity representing a conversation session between a user and an LLM model.
 * 
 * Follows Single Responsibility Principle - handles only chat session data.
 * Requirements: 3.2, 3.3, 3.4
 */
@Entity
@Table(name = "chats")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Chat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "User ID is required")
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Size(max = 255, message = "Title must not exceed 255 characters")
    @Column(length = 255)
    private String title;

    @NotBlank(message = "Model ID is required")
    @Size(max = 100, message = "Model ID must not exceed 100 characters")
    @Column(name = "model_id", nullable = false, length = 100)
    private String modelId;

    @Column(name = "system_prompt", columnDefinition = "TEXT")
    private String systemPrompt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "last_activity_at", nullable = false)
    private LocalDateTime lastActivityAt;

    /**
     * Set timestamps before persisting.
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        lastActivityAt = LocalDateTime.now();
    }

    /**
     * Update last activity timestamp.
     * Should be called when a new message is added to the chat.
     */
    public void updateActivity() {
        lastActivityAt = LocalDateTime.now();
    }

    /**
     * Check if chat has a custom system prompt.
     * 
     * @return true if system prompt is set
     */
    public boolean hasSystemPrompt() {
        return systemPrompt != null && !systemPrompt.isBlank();
    }

    /**
     * Validate system prompt length.
     * Maximum length is 2000 characters.
     * 
     * @return true if system prompt is valid
     */
    public boolean isSystemPromptValid() {
        if (systemPrompt == null || systemPrompt.isBlank()) {
            return true; // Empty prompt is valid
        }
        return systemPrompt.length() <= 2000;
    }
}
