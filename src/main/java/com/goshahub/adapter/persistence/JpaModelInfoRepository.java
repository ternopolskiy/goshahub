package com.goshahub.adapter.persistence;

import com.goshahub.domain.model.ModelInfo;
import com.goshahub.domain.service.ModelInfoRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * JPA implementation of ModelInfoRepository.
 * 
 * Follows Dependency Inversion Principle - implements domain interface.
 * Spring Data JPA provides implementation automatically.
 * 
 * Requirements: All model-related data access
 */
@Repository
public interface JpaModelInfoRepository extends JpaRepository<ModelInfo, String>, ModelInfoRepository {

    @Override
    List<ModelInfo> findByEnabledTrueOrderByPriorityDesc();

    @Override
    List<ModelInfo> findByProvider(String provider);

    @Override
    boolean existsByIdAndEnabledTrue(String id);

    @Override
    long countByEnabledTrue();
}
