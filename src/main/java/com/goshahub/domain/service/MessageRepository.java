package com.goshahub.domain.service;

import com.goshahub.domain.model.Message;
import com.goshahub.domain.model.MessageRole;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository port interface for Message entity.
 * 
 * Follows Dependency Inversion Principle - domain defines the interface,
 * adapter layer provides implementation.
 * 
 * Requirements: All message-related data access
 */
public interface MessageRepository {

    /**
     * Save a message.
     * 
     * @param message message to save
     * @return saved message
     */
    Message save(Message message);

    /**
     * Find message by ID.
     * 
     * @param id message ID
     * @return optional message
     */
    Optional<Message> findById(Long id);

    /**
     * Find all messages in a chat, ordered chronologically.
     * 
     * @param chatId chat ID
     * @return list of messages ordered by creation time
     */
    List<Message> findByChatIdOrderByCreatedAtAsc(Long chatId);

    /**
     * Find messages by chat ID.
     * 
     * @param chatId chat ID
     * @return list of messages
     */
    List<Message> findByChatId(Long chatId);

    /**
     * Find messages by chat ID and role.
     * 
     * @param chatId chat ID
     * @param role message role
     * @return list of messages with specified role
     */
    List<Message> findByChatIdAndRole(Long chatId, MessageRole role);

    /**
     * Find recent messages after a specific time.
     * 
     * @param chatId chat ID
     * @param after timestamp
     * @return list of messages created after specified time
     */
    List<Message> findByChatIdAndCreatedAtAfter(Long chatId, LocalDateTime after);

    /**
     * Count messages in a chat.
     * 
     * @param chatId chat ID
     * @return number of messages
     */
    long countByChatId(Long chatId);

    /**
     * Count messages by role in a chat.
     * 
     * @param chatId chat ID
     * @param role message role
     * @return number of messages with specified role
     */
    long countByChatIdAndRole(Long chatId, MessageRole role);

    /**
     * Delete all messages in a chat.
     * 
     * @param chatId chat ID
     */
    void deleteByChatId(Long chatId);

    /**
     * Delete message by ID.
     * 
     * @param id message ID
     */
    void deleteById(Long id);

    /**
     * Count total messages.
     * 
     * @return total number of messages
     */
    long count();
}
