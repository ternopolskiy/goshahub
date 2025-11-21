package com.goshahub.application.service;

import com.goshahub.domain.exception.AuthorizationException;
import com.goshahub.domain.exception.ResourceNotFoundException;
import com.goshahub.domain.exception.ValidationException;
import com.goshahub.domain.model.Chat;
import com.goshahub.domain.model.Message;
import com.goshahub.domain.service.ChatRepository;
import com.goshahub.domain.service.MessageRepository;
import com.goshahub.domain.service.ModelInfoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Chat service implementation.
 * 
 * Follows Single Responsibility Principle - handles only chat operations.
 * Requirements: 3.1, 3.2, 3.3, 3.4, 5.1, 5.2, 5.4, 5.5
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ChatService {

    private final ChatRepository chatRepository;
    private final MessageRepository messageRepository;
    private final ModelInfoRepository modelInfoRepository;

    /**
     * Create a new chat.
     * 
     * @param userId user ID
     * @param modelId model ID
     * @param title chat title (optional)
     * @param systemPrompt system prompt (optional)
     * @return created chat
     * @throws ValidationException if validation fails
     */
    @Transactional
    public Chat createChat(Long userId, String modelId, String title, String systemPrompt) {
        log.info("Creating chat for user {} with model {}", userId, modelId);

        // Validate model exists and is enabled
        if (!modelInfoRepository.existsByIdAndEnabledTrue(modelId)) {
            throw new ValidationException("Model not found or disabled: " + modelId);
        }

        // Validate system prompt length
        if (systemPrompt != null && systemPrompt.length() > 2000) {
            throw new ValidationException("System prompt exceeds maximum length of 2000 characters");
        }

        Chat chat = Chat.builder()
                .userId(userId)
                .modelId(modelId)
                .title(title != null ? title : "New Chat")
                .systemPrompt(systemPrompt)
                .build();

        return chatRepository.save(chat);
    }

    /**
     * Get all chats for a user, ordered by last activity.
     * 
     * @param userId user ID
     * @return list of user's chats
     */
    @Transactional(readOnly = true)
    public List<Chat> getChatsByUser(Long userId) {
        return chatRepository.findByUserIdOrderByLastActivityAtDesc(userId);
    }

    /**
     * Get chat by ID.
     * 
     * @param chatId chat ID
     * @param userId user ID (for authorization)
     * @return chat
     * @throws ResourceNotFoundException if chat not found
     * @throws AuthorizationException if user doesn't own the chat
     */
    @Transactional(readOnly = true)
    public Chat getChatById(Long chatId, Long userId) {
        Chat chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new ResourceNotFoundException("Chat not found with id: " + chatId));

        if (!chat.getUserId().equals(userId)) {
            throw new AuthorizationException("You don't have permission to access this chat");
        }

        return chat;
    }

    /**
     * Get all messages in a chat.
     * 
     * @param chatId chat ID
     * @param userId user ID (for authorization)
     * @return list of messages ordered chronologically
     * @throws ResourceNotFoundException if chat not found
     * @throws AuthorizationException if user doesn't own the chat
     */
    @Transactional(readOnly = true)
    public List<Message> getChatMessages(Long chatId, Long userId) {
        // Verify chat exists and user owns it
        getChatById(chatId, userId);

        return messageRepository.findByChatIdOrderByCreatedAtAsc(chatId);
    }

    /**
     * Delete a chat and all its messages.
     * 
     * @param chatId chat ID
     * @param userId user ID (for authorization)
     * @throws ResourceNotFoundException if chat not found
     * @throws AuthorizationException if user doesn't own the chat
     */
    @Transactional
    public void deleteChat(Long chatId, Long userId) {
        log.info("Deleting chat {} for user {}", chatId, userId);

        // Verify chat exists and user owns it
        getChatById(chatId, userId);

        // Delete all messages first (cascade should handle this, but being explicit)
        messageRepository.deleteByChatId(chatId);

        // Delete chat
        chatRepository.deleteById(chatId);

        log.info("Chat {} deleted successfully", chatId);
    }

    /**
     * Update chat activity timestamp.
     * 
     * @param chatId chat ID
     */
    @Transactional
    public void updateChatActivity(Long chatId) {
        Chat chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new ResourceNotFoundException("Chat not found with id: " + chatId));

        chat.updateActivity();
        chatRepository.save(chat);
    }

    /**
     * Update chat title.
     * 
     * @param chatId chat ID
     * @param userId user ID (for authorization)
     * @param newTitle new title
     * @return updated chat
     */
    @Transactional
    public Chat updateChatTitle(Long chatId, Long userId, String newTitle) {
        Chat chat = getChatById(chatId, userId);
        chat.setTitle(newTitle);
        return chatRepository.save(chat);
    }
}
