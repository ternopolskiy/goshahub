package com.goshahub.domain.service;

import com.goshahub.domain.model.TokenUsage;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository port interface for TokenUsage entity.
 * 
 * Follows Dependency Inversion Principle - domain defines the interface,
 * adapter layer provides implementation.
 * 
 * Requirements: All token usage data access
 */
public interface TokenUsageRepository {

    /**
     * Save token usage.
     * 
     * @param tokenUsage token usage to save
     * @return saved token usage
     */
    TokenUsage save(TokenUsage tokenUsage);

    /**
     * Find token usage by ID.
     * 
     * @param id token usage ID
     * @return optional token usage
     */
    Optional<TokenUsage> findById(Long id);

    /**
     * Find token usage for user, model, and date.
     * 
     * @param userId user ID
     * @param modelId model ID
     * @param date date
     * @return optional token usage
     */
    Optional<TokenUsage> findByUserIdAndModelIdAndDate(Long userId, String modelId, LocalDate date);

    /**
     * Find all token usage for a user.
     * 
     * @param userId user ID
     * @return list of token usage records
     */
    List<TokenUsage> findByUserId(Long userId);

    /**
     * Find token usage for a user within date range.
     * 
     * @param userId user ID
     * @param startDate start date (inclusive)
     * @param endDate end date (inclusive)
     * @return list of token usage records
     */
    List<TokenUsage> findByUserIdAndDateBetween(Long userId, LocalDate startDate, LocalDate endDate);

    /**
     * Find token usage for a model.
     * 
     * @param modelId model ID
     * @return list of token usage records
     */
    List<TokenUsage> findByModelId(String modelId);

    /**
     * Find token usage within date range.
     * 
     * @param startDate start date (inclusive)
     * @param endDate end date (inclusive)
     * @return list of token usage records
     */
    List<TokenUsage> findByDateBetween(LocalDate startDate, LocalDate endDate);

    /**
     * Sum total tokens for a user.
     * 
     * @param userId user ID
     * @return total tokens consumed by user
     */
    Long sumTokenCountByUserId(Long userId);

    /**
     * Sum total tokens for a model.
     * 
     * @param modelId model ID
     * @return total tokens consumed for model
     */
    Long sumTokenCountByModelId(String modelId);

    /**
     * Sum total tokens within date range.
     * 
     * @param startDate start date (inclusive)
     * @param endDate end date (inclusive)
     * @return total tokens consumed in date range
     */
    Long sumTokenCountByDateBetween(LocalDate startDate, LocalDate endDate);

    /**
     * Delete token usage by ID.
     * 
     * @param id token usage ID
     */
    void deleteById(Long id);

    /**
     * Sum total tokens across all users and models.
     * 
     * @return total tokens consumed
     */
    Long sumTokenCount();

    /**
     * Count requests by model ID.
     * 
     * @param modelId model ID
     * @return number of requests for model
     */
    long countByModelId(String modelId);

    /**
     * Delete all token usage for a user.
     * 
     * @param userId user ID
     */
    void deleteByUserId(Long userId);
}
