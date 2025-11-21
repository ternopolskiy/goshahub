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
 * ModelInfo entity representing an LLM model available through OpenRouter.
 * 
 * Follows Single Responsibility Principle - handles only model metadata.
 * Requirements: 9.1, 9.3, 9.4
 */
@Entity
@Table(name = "model_info")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModelInfo {

    @Id
    @NotBlank(message = "Model ID is required")
    @Size(max = 100, message = "Model ID must not exceed 100 characters")
    @Column(length = 100)
    private String id;

    @NotBlank(message = "Model name is required")
    @Size(max = 255, message = "Model name must not exceed 255 characters")
    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Size(max = 100, message = "Provider must not exceed 100 characters")
    @Column(length = 100)
    private String provider;

    @NotNull(message = "Priority is required")
    @Column(nullable = false)
    @Builder.Default
    private Integer priority = 0;

    @NotNull(message = "Enabled status is required")
    @Column(nullable = false)
    @Builder.Default
    private Boolean enabled = true;

    @Column(name = "last_synced_at", nullable = false)
    private LocalDateTime lastSyncedAt;

    /**
     * Set last synced timestamp before persisting.
     */
    @PrePersist
    protected void onCreate() {
        if (lastSyncedAt == null) {
            lastSyncedAt = LocalDateTime.now();
        }
    }

    /**
     * Update last synced timestamp.
     * Should be called when model info is refreshed from OpenRouter.
     */
    public void updateSyncTime() {
        lastSyncedAt = LocalDateTime.now();
    }

    /**
     * Check if model is available for use.
     * 
     * @return true if model is enabled
     */
    public boolean isAvailable() {
        return enabled != null && enabled;
    }

    /**
     * Disable the model (prevent new chats).
     */
    public void disable() {
        this.enabled = false;
    }

    /**
     * Enable the model (allow new chats).
     */
    public void enable() {
        this.enabled = true;
    }
}
