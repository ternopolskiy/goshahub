package com.goshahub.application.service;

import com.goshahub.domain.model.Chat;
import com.goshahub.domain.model.Message;
import com.goshahub.domain.model.MessageRole;
import com.goshahub.domain.service.ChatRepository;
import com.goshahub.domain.service.LLMClient;
import com.goshahub.domain.service.MessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;

/**
 * Message service implementation.
 * 
 * Follows Single Responsibility Principle - handles only message operations.
 * Requirements: 4.1, 4.2, 4.3, 4.4, 10.4
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MessageService {

    private final MessageRepository messageRepository;
    private final ChatRepository chatRepository;
    private final LLMClient llmClient;
    private final ChatService chatService;

    /**
     * Send a message and get streaming response from LLM.
     * 
     * @param chatId chat ID
     * @param userId user ID (for authorization)
     * @param content message content
     * @return flux of response chunks
     */
    public Flux<String> sendMessage(Long chatId, Long userId, String content) {
        log.info("Sending message to chat {}", chatId);

        // Return Flux immediately - all blocking operations happen in callbacks
        return Flux.defer(() -> {
            try {
                // Verify chat exists and user owns it
                Chat chat = chatService.getChatById(chatId, userId);

                // Save user message
                Message userMessage = Message.builder()
                        .chatId(chatId)
                        .role(MessageRole.USER)
                        .content(content)
                        .build();
                messageRepository.save(userMessage);

                // Update chat activity
                chatService.updateChatActivity(chatId);

                // Prepare messages for LLM
                List<LLMClient.ChatMessage> messages = new ArrayList<>();

                // Add system prompt if exists
                if (chat.hasSystemPrompt()) {
                    messages.add(new LLMClient.ChatMessage("system", chat.getSystemPrompt()));
                }

                // Add conversation history (last 10 messages for context)
                List<Message> history = messageRepository.findByChatIdOrderByCreatedAtAsc(chatId);
                int startIndex = Math.max(0, history.size() - 10);
                for (int i = startIndex; i < history.size(); i++) {
                    Message msg = history.get(i);
                    messages.add(new LLMClient.ChatMessage(
                            msg.getRole() == MessageRole.USER ? "user" : "assistant",
                            msg.getContent()
                    ));
                }

                // Create LLM request
                LLMClient.ChatRequest request = new LLMClient.ChatRequest(
                        chat.getModelId(),
                        messages,
                        true
                );

                // Stream response and save when complete
                StringBuilder fullResponse = new StringBuilder();

                return llmClient.streamCompletion(request)
                        .doOnNext(chunk -> {
                            // Accumulate response
                            fullResponse.append(chunk);
                        })
                        .doOnComplete(() -> {
                            // Save assistant message when streaming completes
                            try {
                                saveAssistantMessage(chatId, fullResponse.toString());
                                log.info("Assistant message saved successfully for chat {}", chatId);
                            } catch (Exception e) {
                                log.error("Error saving assistant message for chat {}: {}", chatId, e.getMessage(), e);
                            }
                        })
                        .doOnError(error -> {
                            log.error("Error streaming message for chat {}: {}", chatId, error.getMessage(), error);
                            // Save error message
                            try {
                                saveAssistantMessage(chatId, "Error: Failed to get response from LLM");
                            } catch (Exception e) {
                                log.error("Error saving error message for chat {}: {}", chatId, e.getMessage(), e);
                            }
                        });
            } catch (Exception e) {
                log.error("Error preparing message stream for chat {}: {}", chatId, e.getMessage(), e);
                return Flux.error(e);
            }
        });
    }

    /**
     * Save assistant message.
     * 
     * @param chatId chat ID
     * @param content message content
     */
    @Transactional
    public void saveAssistantMessage(Long chatId, String content) {
        Message assistantMessage = Message.builder()
                .chatId(chatId)
                .role(MessageRole.ASSISTANT)
                .content(content)
                .tokenCount(estimateTokenCount(content))
                .build();

        messageRepository.save(assistantMessage);
        log.info("Assistant message saved for chat {}", chatId);
    }

    /**
     * Estimate token count from content.
     * Simple estimation: ~4 characters per token.
     * 
     * @param content message content
     * @return estimated token count
     */
    private Integer estimateTokenCount(String content) {
        if (content == null || content.isEmpty()) {
            return 0;
        }
        return content.length() / 4;
    }
}
