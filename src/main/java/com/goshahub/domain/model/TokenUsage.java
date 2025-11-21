package com.goshahub.domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * TokenUsage entity representing aggregated token consumption statistics.
 * 
 * Follows Single Responsibility Principle - handles only token usage tracking.
 * Requirements: 10.1, 10.2, 10.4
 */
@Entity
@Table(name = "token_usage", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "model_id", "date"})
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TokenUsage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "User ID is required")
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "model_id", length = 100)
    private String modelId;

    @NotNull(message = "Token count is required")
    @Column(name = "token_count", nullable = false)
    private Integer tokenCount;

    @NotNull(message = "Date is required")
    @Column(nullable = false)
    private LocalDate date;

    /**
     * Add tokens to the current count.
     * 
     * @param tokens number of tokens to add
     */
    public void addTokens(int tokens) {
        if (this.tokenCount == null) {
            this.tokenCount = 0;
        }
        this.tokenCount += tokens;
    }

    /**
     * Check if usage is for today.
     * 
     * @return true if date is today
     */
    public boolean isToday() {
        return date != null && date.equals(LocalDate.now());
    }

    /**
     * Check if usage is for a specific model.
     * 
     * @param modelId model identifier to check
     * @return true if usage is for the specified model
     */
    public boolean isForModel(String modelId) {
        return this.modelId != null && this.modelId.equals(modelId);
    }
}
