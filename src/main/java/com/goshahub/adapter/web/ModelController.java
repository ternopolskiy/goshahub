package com.goshahub.adapter.web;

import com.goshahub.application.service.ModelService;
import com.goshahub.domain.model.ModelInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Model controller.
 * 
 * Handles model listing (public endpoint).
 * Requirements: 3.1, 9.1
 */
@RestController
@RequestMapping("/api/models")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class ModelController {

    private final ModelService modelService;

    /**
     * Get all available models.
     * 
     * @return list of enabled models ordered by priority
     */
    @GetMapping
    public ResponseEntity<List<ModelInfo>> getAvailableModels() {
        log.info("Getting available models");
        
        List<ModelInfo> models = modelService.getAvailableModels();
        
        return ResponseEntity.ok(models);
    }
}
