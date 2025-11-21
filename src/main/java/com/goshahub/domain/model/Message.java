package com.goshahub.domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Message entity representing a single message in a chat conversation.
 * 
 * Follows Single Responsibility Principle - handles only message data.
 * Requirements: 4.3, 4.4, 5.3
 */
@Entity
@Table(name = "messages")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Chat ID is required")
    @Column(name = "chat_id", nullable = false)
    private Long chatId;

    @NotNull(message = "Role is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MessageRole role;

    @NotBlank(message = "Content is required")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "token_count")
    private Integer tokenCount;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Set timestamp before persisting.
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    /**
     * Check if message is from user.
     * 
     * @return true if message role is USER
     */
    public boolean isUserMessage() {
        return role == MessageRole.USER;
    }

    /**
     * Check if message is from assistant (LLM).
     * 
     * @return true if message role is ASSISTANT
     */
    public boolean isAssistantMessage() {
        return role == MessageRole.ASSISTANT;
    }

    /**
     * Check if message has token count recorded.
     * 
     * @return true if token count is set
     */
    public boolean hasTokenCount() {
        return tokenCount != null && tokenCount > 0;
    }
}
