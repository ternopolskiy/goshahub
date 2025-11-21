package com.goshahub.application.service;

import com.goshahub.domain.model.Chat;
import com.goshahub.domain.model.Message;
import com.goshahub.domain.model.MessageRole;
import com.goshahub.domain.service.ChatRepository;
import com.goshahub.domain.service.LLMClient;
import com.goshahub.domain.service.MessageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for message flow end-to-end.
 * 
 * Tests:
 * - System prompt is included in LLM requests when present
 * - System prompt is excluded when not present
 * - Messages are saved correctly after streaming
 * - No false errors during async operations
 * 
 * Requirements: 1.1, 1.3, 2.2
 */
@ExtendWith(MockitoExtension.class)
class MessageFlowTest {

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private ChatRepository chatRepository;

    @Mock
    private LLMClient llmClient;

    @Mock
    private ChatService chatService;

    private MessageService messageService;

    @BeforeEach
    void setUp() {
        messageService = new MessageService(
                messageRepository,
                chatRepository,
                llmClient,
                chatService
        );
    }

    @Test
    void shouldIncludeSystemPromptInLLMRequest() {
        // Arrange
        Long chatId = 1L;
        Long userId = 1L;
        String userMessage = "Hello";
        String systemPrompt = "You are a helpful assistant.";

        Chat chat = Chat.builder()
                .id(chatId)
                .userId(userId)
                .modelId("deepseek/deepseek-r1")
                .systemPrompt(systemPrompt)
                .build();

        when(chatService.getChatById(chatId, userId)).thenReturn(chat);
        when(messageRepository.save(any(Message.class))).thenAnswer(i -> i.getArgument(0));
        when(messageRepository.findByChatIdOrderByCreatedAtAsc(chatId)).thenReturn(new ArrayList<>());
        when(llmClient.streamCompletion(any())).thenReturn(Flux.just("Response"));

        // Act
        Flux<String> result = messageService.sendMessage(chatId, userId, userMessage);

        // Assert
        StepVerifier.create(result)
                .expectNext("Response")
                .verifyComplete();

        // Verify LLM request includes system prompt
        ArgumentCaptor<LLMClient.ChatRequest> requestCaptor = ArgumentCaptor.forClass(LLMClient.ChatRequest.class);
        verify(llmClient).streamCompletion(requestCaptor.capture());

        LLMClient.ChatRequest capturedRequest = requestCaptor.getValue();
        assertThat(capturedRequest.messages()).isNotEmpty();
        assertThat(capturedRequest.messages().get(0).role()).isEqualTo("system");
        assertThat(capturedRequest.messages().get(0).content()).isEqualTo(systemPrompt);
    }

    @Test
    void shouldExcludeSystemPromptWhenNotPresent() {
        // Arrange
        Long chatId = 1L;
        Long userId = 1L;
        String userMessage = "Hello";

        Chat chat = Chat.builder()
                .id(chatId)
                .userId(userId)
                .modelId("deepseek/deepseek-r1")
                .systemPrompt(null)
                .build();

        when(chatService.getChatById(chatId, userId)).thenReturn(chat);
        when(messageRepository.save(any(Message.class))).thenAnswer(i -> i.getArgument(0));
        when(messageRepository.findByChatIdOrderByCreatedAtAsc(chatId)).thenReturn(new ArrayList<>());
        when(llmClient.streamCompletion(any())).thenReturn(Flux.just("Response"));

        // Act
        Flux<String> result = messageService.sendMessage(chatId, userId, userMessage);

        // Assert
        StepVerifier.create(result)
                .expectNext("Response")
                .verifyComplete();

        // Verify LLM request does NOT include system prompt
        ArgumentCaptor<LLMClient.ChatRequest> requestCaptor = ArgumentCaptor.forClass(LLMClient.ChatRequest.class);
        verify(llmClient).streamCompletion(requestCaptor.capture());

        LLMClient.ChatRequest capturedRequest = requestCaptor.getValue();
        assertThat(capturedRequest.messages()).isNotEmpty();
        
        // First message should be user message, not system
        assertThat(capturedRequest.messages().get(0).role()).isEqualTo("user");
    }

    @Test
    void shouldExcludeEmptySystemPrompt() {
        // Arrange
        Long chatId = 1L;
        Long userId = 1L;
        String userMessage = "Hello";

        Chat chat = Chat.builder()
                .id(chatId)
                .userId(userId)
                .modelId("deepseek/deepseek-r1")
                .systemPrompt("")
                .build();

        when(chatService.getChatById(chatId, userId)).thenReturn(chat);
        when(messageRepository.save(any(Message.class))).thenAnswer(i -> i.getArgument(0));
        when(messageRepository.findByChatIdOrderByCreatedAtAsc(chatId)).thenReturn(new ArrayList<>());
        when(llmClient.streamCompletion(any())).thenReturn(Flux.just("Response"));

        // Act
        Flux<String> result = messageService.sendMessage(chatId, userId, userMessage);

        // Assert
        StepVerifier.create(result)
                .expectNext("Response")
                .verifyComplete();

        // Verify LLM request does NOT include system prompt
        ArgumentCaptor<LLMClient.ChatRequest> requestCaptor = ArgumentCaptor.forClass(LLMClient.ChatRequest.class);
        verify(llmClient).streamCompletion(requestCaptor.capture());

        LLMClient.ChatRequest capturedRequest = requestCaptor.getValue();
        
        // No system message should be present
        boolean hasSystemMessage = capturedRequest.messages().stream()
                .anyMatch(msg -> "system".equals(msg.role()));
        assertThat(hasSystemMessage).isFalse();
    }

    @Test
    void shouldSaveUserMessageImmediately() {
        // Arrange
        Long chatId = 1L;
        Long userId = 1L;
        String userMessage = "Hello";

        Chat chat = Chat.builder()
                .id(chatId)
                .userId(userId)
                .modelId("deepseek/deepseek-r1")
                .build();

        when(chatService.getChatById(chatId, userId)).thenReturn(chat);
        when(messageRepository.save(any(Message.class))).thenAnswer(i -> i.getArgument(0));
        when(messageRepository.findByChatIdOrderByCreatedAtAsc(chatId)).thenReturn(new ArrayList<>());
        when(llmClient.streamCompletion(any())).thenReturn(Flux.just("Response"));

        // Act
        Flux<String> result = messageService.sendMessage(chatId, userId, userMessage);

        // Assert
        StepVerifier.create(result)
                .expectNext("Response")
                .verifyComplete();

        // Verify user message was saved
        ArgumentCaptor<Message> messageCaptor = ArgumentCaptor.forClass(Message.class);
        verify(messageRepository, atLeastOnce()).save(messageCaptor.capture());

        List<Message> savedMessages = messageCaptor.getAllValues();
        Message userMsg = savedMessages.stream()
                .filter(m -> m.getRole() == MessageRole.USER)
                .findFirst()
                .orElseThrow();

        assertThat(userMsg.getContent()).isEqualTo(userMessage);
        assertThat(userMsg.getChatId()).isEqualTo(chatId);
    }

    @Test
    void shouldSaveAssistantMessageAfterStreamCompletes() {
        // Arrange
        Long chatId = 1L;
        Long userId = 1L;
        String userMessage = "Hello";
        String assistantResponse = "Hi there!";

        Chat chat = Chat.builder()
                .id(chatId)
                .userId(userId)
                .modelId("deepseek/deepseek-r1")
                .build();

        when(chatService.getChatById(chatId, userId)).thenReturn(chat);
        when(messageRepository.save(any(Message.class))).thenAnswer(i -> i.getArgument(0));
        when(messageRepository.findByChatIdOrderByCreatedAtAsc(chatId)).thenReturn(new ArrayList<>());
        when(llmClient.streamCompletion(any())).thenReturn(Flux.just(assistantResponse));

        // Act
        Flux<String> result = messageService.sendMessage(chatId, userId, userMessage);

        // Assert
        StepVerifier.create(result)
                .expectNext(assistantResponse)
                .verifyComplete();

        // Verify assistant message was saved
        ArgumentCaptor<Message> messageCaptor = ArgumentCaptor.forClass(Message.class);
        verify(messageRepository, atLeast(2)).save(messageCaptor.capture());

        List<Message> savedMessages = messageCaptor.getAllValues();
        
        // Should have both user and assistant messages
        assertThat(savedMessages).hasSizeGreaterThanOrEqualTo(2);
        
        Message assistantMsg = savedMessages.stream()
                .filter(m -> m.getRole() == MessageRole.ASSISTANT)
                .findFirst()
                .orElseThrow();

        assertThat(assistantMsg.getContent()).isEqualTo(assistantResponse);
        assertThat(assistantMsg.getChatId()).isEqualTo(chatId);
    }

    @Test
    void shouldHandleStreamingChunks() {
        // Arrange
        Long chatId = 1L;
        Long userId = 1L;
        String userMessage = "Hello";

        Chat chat = Chat.builder()
                .id(chatId)
                .userId(userId)
                .modelId("deepseek/deepseek-r1")
                .build();

        when(chatService.getChatById(chatId, userId)).thenReturn(chat);
        when(messageRepository.save(any(Message.class))).thenAnswer(i -> i.getArgument(0));
        when(messageRepository.findByChatIdOrderByCreatedAtAsc(chatId)).thenReturn(new ArrayList<>());
        when(llmClient.streamCompletion(any())).thenReturn(Flux.just("Hello", " ", "World", "!"));

        // Act
        Flux<String> result = messageService.sendMessage(chatId, userId, userMessage);

        // Assert
        StepVerifier.create(result)
                .expectNext("Hello")
                .expectNext(" ")
                .expectNext("World")
                .expectNext("!")
                .verifyComplete();

        // Verify full response was saved
        ArgumentCaptor<Message> messageCaptor = ArgumentCaptor.forClass(Message.class);
        verify(messageRepository, atLeast(2)).save(messageCaptor.capture());

        List<Message> savedMessages = messageCaptor.getAllValues();
        Message assistantMsg = savedMessages.stream()
                .filter(m -> m.getRole() == MessageRole.ASSISTANT)
                .findFirst()
                .orElseThrow();

        assertThat(assistantMsg.getContent()).isEqualTo("Hello World!");
    }

    @Test
    void shouldSaveErrorMessageOnStreamFailure() {
        // Arrange
        Long chatId = 1L;
        Long userId = 1L;
        String userMessage = "Hello";

        Chat chat = Chat.builder()
                .id(chatId)
                .userId(userId)
                .modelId("deepseek/deepseek-r1")
                .build();

        when(chatService.getChatById(chatId, userId)).thenReturn(chat);
        when(messageRepository.save(any(Message.class))).thenAnswer(i -> i.getArgument(0));
        when(messageRepository.findByChatIdOrderByCreatedAtAsc(chatId)).thenReturn(new ArrayList<>());
        when(llmClient.streamCompletion(any())).thenReturn(
                Flux.error(new RuntimeException("LLM service unavailable"))
        );

        // Act
        Flux<String> result = messageService.sendMessage(chatId, userId, userMessage);

        // Assert
        StepVerifier.create(result)
                .expectError(RuntimeException.class)
                .verify();

        // Verify error message was saved
        ArgumentCaptor<Message> messageCaptor = ArgumentCaptor.forClass(Message.class);
        verify(messageRepository, atLeast(2)).save(messageCaptor.capture());

        List<Message> savedMessages = messageCaptor.getAllValues();
        Message errorMsg = savedMessages.stream()
                .filter(m -> m.getRole() == MessageRole.ASSISTANT)
                .findFirst()
                .orElseThrow();

        assertThat(errorMsg.getContent()).contains("Error");
    }

    @Test
    void shouldUpdateChatActivity() {
        // Arrange
        Long chatId = 1L;
        Long userId = 1L;
        String userMessage = "Hello";

        Chat chat = Chat.builder()
                .id(chatId)
                .userId(userId)
                .modelId("deepseek/deepseek-r1")
                .build();

        when(chatService.getChatById(chatId, userId)).thenReturn(chat);
        when(messageRepository.save(any(Message.class))).thenAnswer(i -> i.getArgument(0));
        when(messageRepository.findByChatIdOrderByCreatedAtAsc(chatId)).thenReturn(new ArrayList<>());
        when(llmClient.streamCompletion(any())).thenReturn(Flux.just("Response"));

        // Act
        Flux<String> result = messageService.sendMessage(chatId, userId, userMessage);

        // Assert
        StepVerifier.create(result)
                .expectNext("Response")
                .verifyComplete();

        // Verify chat activity was updated
        verify(chatService).updateChatActivity(chatId);
    }
}
