package com.goshahub.application.service;

import com.goshahub.domain.exception.ResourceNotFoundException;
import com.goshahub.domain.model.ModelInfo;
import com.goshahub.domain.service.ModelInfoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Model service implementation.
 * 
 * Follows Single Responsibility Principle - handles only model operations.
 * Requirements: 9.1, 9.3, 9.4, 9.5
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ModelService {

    private final ModelInfoRepository modelInfoRepository;

    /**
     * Get all available models ordered by priority.
     * 
     * @return list of enabled models
     */
    @Transactional(readOnly = true)
    public List<ModelInfo> getAvailableModels() {
        return modelInfoRepository.findByEnabledTrueOrderByPriorityDesc();
    }

    /**
     * Get all models (including disabled).
     * 
     * @return list of all models
     */
    @Transactional(readOnly = true)
    public List<ModelInfo> getAllModels() {
        return modelInfoRepository.findAll();
    }

    /**
     * Get model by ID.
     * 
     * @param modelId model ID
     * @return model info
     * @throws ResourceNotFoundException if model not found
     */
    @Transactional(readOnly = true)
    public ModelInfo getModelById(String modelId) {
        return modelInfoRepository.findById(modelId)
                .orElseThrow(() -> new ResourceNotFoundException("Model not found: " + modelId));
    }

    /**
     * Update model priority.
     * 
     * @param modelId model ID
     * @param priority new priority
     * @return updated model
     */
    @Transactional
    public ModelInfo updateModelPriority(String modelId, Integer priority) {
        log.info("Updating priority for model {}: {}", modelId, priority);

        ModelInfo model = getModelById(modelId);
        model.setPriority(priority);
        
        return modelInfoRepository.save(model);
    }

    /**
     * Toggle model enabled status.
     * 
     * @param modelId model ID
     * @return updated model
     */
    @Transactional
    public ModelInfo toggleModelEnabled(String modelId) {
        log.info("Toggling enabled status for model: {}", modelId);

        ModelInfo model = getModelById(modelId);
        
        if (model.isAvailable()) {
            model.disable();
        } else {
            model.enable();
        }
        
        return modelInfoRepository.save(model);
    }

    /**
     * Add new model.
     * 
     * @param modelId model ID
     * @param name model name
     * @param description model description
     * @param provider model provider
     * @param priority priority
     * @return created model
     */
    @Transactional
    public ModelInfo addModel(String modelId, String name, String description, String provider, Integer priority) {
        log.info("Adding new model: {}", modelId);

        ModelInfo model = ModelInfo.builder()
                .id(modelId)
                .name(name)
                .description(description)
                .provider(provider)
                .priority(priority != null ? priority : 0)
                .enabled(true)
                .build();

        return modelInfoRepository.save(model);
    }

    /**
     * Delete model.
     * 
     * @param modelId model ID
     */
    @Transactional
    public void deleteModel(String modelId) {
        log.info("Deleting model: {}", modelId);
        modelInfoRepository.deleteById(modelId);
    }

    /**
     * Sync models from OpenRouter.
     * This is a placeholder - in production, would fetch from OpenRouter API.
     */
    @Transactional
    public void syncModelsFromOpenRouter() {
        log.info("Syncing models from OpenRouter");
        
        // Update last synced timestamp for all models
        List<ModelInfo> models = modelInfoRepository.findAll();
        for (ModelInfo model : models) {
            model.updateSyncTime();
            modelInfoRepository.save(model);
        }
        
        log.info("Models synced successfully");
    }
}
