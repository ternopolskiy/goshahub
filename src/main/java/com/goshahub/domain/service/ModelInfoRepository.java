package com.goshahub.domain.service;

import com.goshahub.domain.model.ModelInfo;

import java.util.List;
import java.util.Optional;

/**
 * Repository port interface for ModelInfo entity.
 * 
 * Follows Dependency Inversion Principle - domain defines the interface,
 * adapter layer provides implementation.
 * 
 * Requirements: All model-related data access
 */
public interface ModelInfoRepository {

    /**
     * Save a model.
     * 
     * @param modelInfo model to save
     * @return saved model
     */
    ModelInfo save(ModelInfo modelInfo);

    /**
     * Find model by ID.
     * 
     * @param id model ID
     * @return optional model
     */
    Optional<ModelInfo> findById(String id);

    /**
     * Find all models.
     * 
     * @return list of all models
     */
    List<ModelInfo> findAll();

    /**
     * Find enabled models ordered by priority.
     * 
     * @return list of enabled models ordered by priority (highest first)
     */
    List<ModelInfo> findByEnabledTrueOrderByPriorityDesc();

    /**
     * Find models by provider.
     * 
     * @param provider provider name
     * @return list of models from specified provider
     */
    List<ModelInfo> findByProvider(String provider);

    /**
     * Check if model exists.
     * 
     * @param id model ID
     * @return true if model exists
     */
    boolean existsById(String id);

    /**
     * Check if model is enabled.
     * 
     * @param id model ID
     * @return true if model exists and is enabled
     */
    boolean existsByIdAndEnabledTrue(String id);

    /**
     * Delete model by ID.
     * 
     * @param id model ID
     */
    void deleteById(String id);

    /**
     * Count total models.
     * 
     * @return total number of models
     */
    long count();

    /**
     * Count enabled models.
     * 
     * @return number of enabled models
     */
    long countByEnabledTrue();
}
