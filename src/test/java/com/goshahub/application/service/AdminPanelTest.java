package com.goshahub.application.service;

import com.goshahub.adapter.web.dto.ChatStatistics;
import com.goshahub.adapter.web.dto.ModelUsageStatistics;
import com.goshahub.adapter.web.dto.SystemStatistics;
import com.goshahub.domain.exception.ResourceNotFoundException;
import com.goshahub.domain.model.Chat;
import com.goshahub.domain.model.User;
import com.goshahub.domain.model.UserRole;
import com.goshahub.domain.service.ChatRepository;
import com.goshahub.domain.service.MessageRepository;
import com.goshahub.domain.service.ModelInfoRepository;
import com.goshahub.domain.service.TokenUsageRepository;
import com.goshahub.domain.service.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for admin panel functionality.
 * 
 * Tests:
 * - Statistics display correctly
 * - User search and filtering
 * - Role change
 * - User deletion with cascade
 * 
 * Requirements: 3.1, 3.2, 3.4, 3.6, 3.7
 */
@ExtendWith(MockitoExtension.class)
class AdminPanelTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private ChatRepository chatRepository;

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private TokenUsageRepository tokenUsageRepository;

    @Mock
    private ModelInfoRepository modelInfoRepository;

    private AdminService adminService;

    @BeforeEach
    void setUp() {
        adminService = new AdminService(
                userRepository,
                chatRepository,
                messageRepository,
                tokenUsageRepository,
                modelInfoRepository
        );
    }

    @Test
    void shouldGetSystemStatisticsCorrectly() {
        // Arrange
        when(userRepository.count()).thenReturn(100L);
        when(userRepository.findByEnabledTrue()).thenReturn(Arrays.asList(new User(), new User()));
        when(userRepository.countByCreatedAtAfter(any())).thenReturn(5L);
        when(chatRepository.count()).thenReturn(250L);
        when(messageRepository.count()).thenReturn(1500L);
        when(tokenUsageRepository.sumTokenCount()).thenReturn(50000L);

        // Act
        SystemStatistics stats = adminService.getSystemStatistics();

        // Assert
        assertThat(stats.totalUsers()).isEqualTo(100L);
        assertThat(stats.activeUsers()).isEqualTo(2L);
        assertThat(stats.newUsersToday()).isEqualTo(5L);
        assertThat(stats.totalChats()).isEqualTo(250L);
        assertThat(stats.totalMessages()).isEqualTo(1500L);
        assertThat(stats.totalTokensUsed()).isEqualTo(50000L);
    }

    @Test
    void shouldHandleNullTokenCountInStatistics() {
        // Arrange
        when(userRepository.count()).thenReturn(10L);
        when(userRepository.findByEnabledTrue()).thenReturn(Arrays.asList(new User()));
        when(userRepository.countByCreatedAtAfter(any())).thenReturn(1L);
        when(chatRepository.count()).thenReturn(5L);
        when(messageRepository.count()).thenReturn(20L);
        when(tokenUsageRepository.sumTokenCount()).thenReturn(null);

        // Act
        SystemStatistics stats = adminService.getSystemStatistics();

        // Assert
        assertThat(stats.totalTokensUsed()).isEqualTo(0L);
    }

    @Test
    void shouldGetChatStatistics() {
        // Arrange
        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");

        Chat chat1 = Chat.builder()
                .id(1L)
                .userId(1L)
                .title("Chat 1")
                .modelId("deepseek/deepseek-r1")
                .lastActivityAt(LocalDateTime.now())
                .build();

        Chat chat2 = Chat.builder()
                .id(2L)
                .userId(1L)
                .title("Chat 2")
                .modelId("xai/grok-2-1212")
                .lastActivityAt(LocalDateTime.now())
                .build();

        when(chatRepository.findAll()).thenReturn(Arrays.asList(chat1, chat2));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(messageRepository.countByChatId(1L)).thenReturn(10L);
        when(messageRepository.countByChatId(2L)).thenReturn(5L);

        // Act
        List<ChatStatistics> stats = adminService.getChatStatistics();

        // Assert
        assertThat(stats).hasSize(2);
        assertThat(stats.get(0).chatId()).isEqualTo(1L);
        assertThat(stats.get(0).title()).isEqualTo("Chat 1");
        assertThat(stats.get(0).username()).isEqualTo("testuser");
        assertThat(stats.get(0).messageCount()).isEqualTo(10L);
    }

    @Test
    void shouldGetModelUsageStatistics() {
        // Arrange
        Chat chat1 = Chat.builder()
                .id(1L)
                .userId(1L)
                .modelId("deepseek/deepseek-r1")
                .build();

        Chat chat2 = Chat.builder()
                .id(2L)
                .userId(1L)
                .modelId("deepseek/deepseek-r1")
                .build();

        Chat chat3 = Chat.builder()
                .id(3L)
                .userId(2L)
                .modelId("xai/grok-2-1212")
                .build();

        when(chatRepository.findAll()).thenReturn(Arrays.asList(chat1, chat2, chat3));
        when(tokenUsageRepository.sumTokenCountByModelId("deepseek/deepseek-r1")).thenReturn(10000L);
        when(tokenUsageRepository.sumTokenCountByModelId("xai/grok-2-1212")).thenReturn(5000L);
        when(modelInfoRepository.findById(anyString())).thenReturn(Optional.empty());

        // Act
        List<ModelUsageStatistics> stats = adminService.getModelUsageStatistics();

        // Assert
        assertThat(stats).hasSize(2);
        
        ModelUsageStatistics deepseekStats = stats.stream()
                .filter(s -> s.modelId().equals("deepseek/deepseek-r1"))
                .findFirst()
                .orElseThrow();
        
        assertThat(deepseekStats.requestCount()).isEqualTo(2L);
        assertThat(deepseekStats.totalTokens()).isEqualTo(10000L);
        assertThat(deepseekStats.averageTokensPerRequest()).isEqualTo(5000.0);
    }

    @Test
    void shouldSearchUsersByUsername() {
        // Arrange
        User user1 = new User();
        user1.setUsername("john_doe");
        user1.setEmail("john@example.com");

        User user2 = new User();
        user2.setUsername("jane_doe");
        user2.setEmail("jane@example.com");

        when(userRepository.findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCase("doe", "doe"))
                .thenReturn(Arrays.asList(user1, user2));

        // Act
        List<User> results = adminService.searchUsers("doe");

        // Assert
        assertThat(results).hasSize(2);
        assertThat(results).extracting(User::getUsername)
                .containsExactlyInAnyOrder("john_doe", "jane_doe");
    }

    @Test
    void shouldSearchUsersByEmail() {
        // Arrange
        User user = new User();
        user.setUsername("testuser");
        user.setEmail("test@example.com");

        when(userRepository.findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCase("example", "example"))
                .thenReturn(Arrays.asList(user));

        // Act
        List<User> results = adminService.searchUsers("example");

        // Assert
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getEmail()).contains("example");
    }

    @Test
    void shouldReturnAllUsersWhenSearchTermIsEmpty() {
        // Arrange
        User user1 = new User();
        User user2 = new User();

        when(userRepository.findAll()).thenReturn(Arrays.asList(user1, user2));

        // Act
        List<User> results = adminService.searchUsers("");

        // Assert
        assertThat(results).hasSize(2);
        verify(userRepository).findAll();
        verify(userRepository, never()).findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCase(anyString(), anyString());
    }

    @Test
    void shouldUpdateUserRole() {
        // Arrange
        Long userId = 1L;
        User user = new User();
        user.setId(userId);
        user.setUsername("testuser");
        user.setRole(UserRole.USER);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        User updatedUser = adminService.updateUserRole(userId, UserRole.ADMIN);

        // Assert
        assertThat(updatedUser.getRole()).isEqualTo(UserRole.ADMIN);
        verify(userRepository).save(user);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingRoleOfNonExistentUser() {
        // Arrange
        Long userId = 999L;
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> adminService.updateUserRole(userId, UserRole.ADMIN))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User not found");
    }

    @Test
    void shouldDeleteUserAndCascadeData() {
        // Arrange
        Long userId = 1L;
        User user = new User();
        user.setId(userId);

        Chat chat1 = Chat.builder().id(1L).userId(userId).build();
        Chat chat2 = Chat.builder().id(2L).userId(userId).build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(chatRepository.findByUserId(userId)).thenReturn(Arrays.asList(chat1, chat2));

        // Act
        adminService.deleteUser(userId);

        // Assert
        verify(messageRepository).deleteByChatId(1L);
        verify(messageRepository).deleteByChatId(2L);
        verify(chatRepository).deleteById(1L);
        verify(chatRepository).deleteById(2L);
        verify(tokenUsageRepository).deleteByUserId(userId);
        verify(userRepository).deleteById(userId);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistentUser() {
        // Arrange
        Long userId = 999L;
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> adminService.deleteUser(userId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User not found");
    }

    @Test
    void shouldHandleUserWithNoChatsWhenDeleting() {
        // Arrange
        Long userId = 1L;
        User user = new User();
        user.setId(userId);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(chatRepository.findByUserId(userId)).thenReturn(Arrays.asList());

        // Act
        adminService.deleteUser(userId);

        // Assert
        verify(messageRepository, never()).deleteByChatId(any());
        verify(chatRepository, never()).deleteById(any());
        verify(tokenUsageRepository).deleteByUserId(userId);
        verify(userRepository).deleteById(userId);
    }
}
