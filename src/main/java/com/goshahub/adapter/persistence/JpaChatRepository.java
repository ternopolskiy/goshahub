package com.goshahub.adapter.persistence;

import com.goshahub.domain.model.Chat;
import com.goshahub.domain.service.ChatRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * JPA implementation of ChatRepository.
 * 
 * Follows Dependency Inversion Principle - implements domain interface.
 * Spring Data JPA provides implementation automatically.
 * 
 * Requirements: All chat-related data access
 */
@Repository
public interface JpaChatRepository extends JpaRepository<Chat, Long>, ChatRepository {

    @Override
    List<Chat> findByUserIdOrderByLastActivityAtDesc(Long userId);

    @Override
    List<Chat> findByUserId(Long userId);

    @Override
    List<Chat> findByModelId(String modelId);

    @Override
    long countByUserId(Long userId);

    @Override
    boolean existsByIdAndUserId(Long chatId, Long userId);
}
