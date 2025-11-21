package com.goshahub.domain.service;

import com.goshahub.domain.model.Chat;

import java.util.List;
import java.util.Optional;

/**
 * Repository port interface for Chat entity.
 * 
 * Follows Dependency Inversion Principle - domain defines the interface,
 * adapter layer provides implementation.
 * 
 * Requirements: All chat-related data access
 */
public interface ChatRepository {

    /**
     * Save a chat.
     * 
     * @param chat chat to save
     * @return saved chat
     */
    Chat save(Chat chat);

    /**
     * Find chat by ID.
     * 
     * @param id chat ID
     * @return optional chat
     */
    Optional<Chat> findById(Long id);

    /**
     * Find all chats for a user, ordered by last activity.
     * 
     * @param userId user ID
     * @return list of user's chats ordered by last activity (newest first)
     */
    List<Chat> findByUserIdOrderByLastActivityAtDesc(Long userId);

    /**
     * Find chats by user ID.
     * 
     * @param userId user ID
     * @return list of user's chats
     */
    List<Chat> findByUserId(Long userId);

    /**
     * Find chats by model ID.
     * 
     * @param modelId model ID
     * @return list of chats using specified model
     */
    List<Chat> findByModelId(String modelId);

    /**
     * Count chats for a user.
     * 
     * @param userId user ID
     * @return number of chats for user
     */
    long countByUserId(Long userId);

    /**
     * Delete chat by ID.
     * 
     * @param id chat ID
     */
    void deleteById(Long id);

    /**
     * Check if chat exists.
     * 
     * @param id chat ID
     * @return true if chat exists
     */
    boolean existsById(Long id);

    /**
     * Check if chat belongs to user.
     * 
     * @param chatId chat ID
     * @param userId user ID
     * @return true if chat belongs to user
     */
    boolean existsByIdAndUserId(Long chatId, Long userId);

    /**
     * Count total chats.
     * 
     * @return total number of chats
     */
    long count();

    /**
     * Find all chats.
     * 
     * @return list of all chats
     */
    java.util.List<Chat> findAll();
}
