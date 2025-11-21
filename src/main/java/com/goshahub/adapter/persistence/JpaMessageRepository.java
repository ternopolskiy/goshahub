package com.goshahub.adapter.persistence;

import com.goshahub.domain.model.Message;
import com.goshahub.domain.model.MessageRole;
import com.goshahub.domain.service.MessageRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * JPA implementation of MessageRepository.
 * 
 * Follows Dependency Inversion Principle - implements domain interface.
 * Spring Data JPA provides implementation automatically.
 * 
 * Requirements: All message-related data access
 */
@Repository
public interface JpaMessageRepository extends JpaRepository<Message, Long>, MessageRepository {

    @Override
    List<Message> findByChatIdOrderByCreatedAtAsc(Long chatId);

    @Override
    List<Message> findByChatId(Long chatId);

    @Override
    List<Message> findByChatIdAndRole(Long chatId, MessageRole role);

    @Override
    List<Message> findByChatIdAndCreatedAtAfter(Long chatId, LocalDateTime after);

    @Override
    long countByChatId(Long chatId);

    @Override
    long countByChatIdAndRole(Long chatId, MessageRole role);

    @Override
    void deleteByChatId(Long chatId);
}
