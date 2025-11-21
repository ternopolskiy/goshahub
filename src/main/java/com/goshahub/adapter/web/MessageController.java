package com.goshahub.adapter.web;

import com.goshahub.adapter.web.dto.SendMessageRequest;
import com.goshahub.application.service.MessageService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

/**
 * Message controller.
 * 
 * Handles message sending with SSE streaming.
 * Requirements: 4.1, 4.2
 */
@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class MessageController {

    private final MessageService messageService;

    /**
     * Send a message and stream response.
     * 
     * @param chatId chat ID
     * @param request send message request
     * @param httpRequest HTTP request (to get user ID)
     * @return flux of SSE events
     */
    @PostMapping(value = "/chats/{chatId}/messages", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> sendMessage(
            @PathVariable Long chatId,
            @Valid @RequestBody SendMessageRequest request,
            HttpServletRequest httpRequest) {
        
        Long userId = (Long) httpRequest.getAttribute("userId");
        log.info("Sending message to chat {} for user {}", chatId, userId);
        
        return messageService.sendMessage(chatId, userId, request.content())
                .map(chunk -> "data: " + chunk + "\n\n");
    }
}
