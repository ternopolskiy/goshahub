package com.goshahub.adapter.web;

import com.goshahub.adapter.web.dto.CreateChatRequest;
import com.goshahub.application.service.ChatService;
import com.goshahub.domain.model.Chat;
import com.goshahub.domain.model.Message;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Chat controller.
 * 
 * Handles chat creation, retrieval, and deletion.
 * Requirements: 3.1, 3.2, 5.1, 5.2, 5.5
 */
@RestController
@RequestMapping("/api/chats")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class ChatController {

    private final ChatService chatService;

    /**
     * Create a new chat.
     * 
     * @param request create chat request
     * @param httpRequest HTTP request (to get user ID)
     * @return created chat
     */
    @PostMapping
    public ResponseEntity<Chat> createChat(
            @Valid @RequestBody CreateChatRequest request,
            HttpServletRequest httpRequest) {
        
        Long userId = (Long) httpRequest.getAttribute("userId");
        log.info("Creating chat for user {}", userId);
        
        Chat chat = chatService.createChat(
                userId,
                request.modelId(),
                request.title(),
                request.systemPrompt()
        );
        
        return ResponseEntity.ok(chat);
    }

    /**
     * Get all chats for current user.
     * 
     * @param httpRequest HTTP request (to get user ID)
     * @return list of user's chats
     */
    @GetMapping
    public ResponseEntity<List<Chat>> getUserChats(HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        log.info("Getting chats for user {}", userId);
        
        List<Chat> chats = chatService.getChatsByUser(userId);
        
        return ResponseEntity.ok(chats);
    }

    /**
     * Get chat by ID.
     * 
     * @param id chat ID
     * @param httpRequest HTTP request (to get user ID)
     * @return chat
     */
    @GetMapping("/{id}")
    public ResponseEntity<Chat> getChatById(
            @PathVariable Long id,
            HttpServletRequest httpRequest) {
        
        Long userId = (Long) httpRequest.getAttribute("userId");
        log.info("Getting chat {} for user {}", id, userId);
        
        Chat chat = chatService.getChatById(id, userId);
        
        return ResponseEntity.ok(chat);
    }

    /**
     * Get messages in a chat.
     * 
     * @param id chat ID
     * @param httpRequest HTTP request (to get user ID)
     * @return list of messages
     */
    @GetMapping("/{id}/messages")
    public ResponseEntity<List<Message>> getChatMessages(
            @PathVariable Long id,
            HttpServletRequest httpRequest) {
        
        Long userId = (Long) httpRequest.getAttribute("userId");
        log.info("Getting messages for chat {} and user {}", id, userId);
        
        List<Message> messages = chatService.getChatMessages(id, userId);
        
        return ResponseEntity.ok(messages);
    }

    /**
     * Delete a chat.
     * 
     * @param id chat ID
     * @param httpRequest HTTP request (to get user ID)
     * @return no content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteChat(
            @PathVariable Long id,
            HttpServletRequest httpRequest) {
        
        Long userId = (Long) httpRequest.getAttribute("userId");
        log.info("Deleting chat {} for user {}", id, userId);
        
        chatService.deleteChat(id, userId);
        
        return ResponseEntity.noContent().build();
    }
}
