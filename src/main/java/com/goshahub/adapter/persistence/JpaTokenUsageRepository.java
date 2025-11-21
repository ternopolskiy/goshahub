package com.goshahub.adapter.persistence;

import com.goshahub.domain.model.TokenUsage;
import com.goshahub.domain.service.TokenUsageRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * JPA implementation of TokenUsageRepository.
 * 
 * Follows Dependency Inversion Principle - implements domain interface.
 * Spring Data JPA provides implementation automatically.
 * 
 * Requirements: All token usage data access
 */
@Repository
public interface JpaTokenUsageRepository extends JpaRepository<TokenUsage, Long>, TokenUsageRepository {

    @Override
    Optional<TokenUsage> findByUserIdAndModelIdAndDate(Long userId, String modelId, LocalDate date);

    @Override
    List<TokenUsage> findByUserId(Long userId);

    @Override
    List<TokenUsage> findByUserIdAndDateBetween(Long userId, LocalDate startDate, LocalDate endDate);

    @Override
    List<TokenUsage> findByModelId(String modelId);

    @Override
    List<TokenUsage> findByDateBetween(LocalDate startDate, LocalDate endDate);

    @Override
    @Query("SELECT COALESCE(SUM(t.tokenCount), 0) FROM TokenUsage t WHERE t.userId = :userId")
    Long sumTokenCountByUserId(@Param("userId") Long userId);

    @Override
    @Query("SELECT COALESCE(SUM(t.tokenCount), 0) FROM TokenUsage t WHERE t.modelId = :modelId")
    Long sumTokenCountByModelId(@Param("modelId") String modelId);

    @Override
    @Query("SELECT COALESCE(SUM(t.tokenCount), 0) FROM TokenUsage t WHERE t.date BETWEEN :startDate AND :endDate")
    Long sumTokenCountByDateBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Override
    @Query("SELECT COALESCE(SUM(t.tokenCount), 0) FROM TokenUsage t")
    Long sumTokenCount();

    @Override
    long countByModelId(String modelId);

    @Override
    void deleteByUserId(Long userId);
}
