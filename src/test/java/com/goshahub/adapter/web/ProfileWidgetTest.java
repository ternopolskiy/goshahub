package com.goshahub.adapter.web;

import com.goshahub.adapter.web.dto.UserProfile;
import com.goshahub.config.JwtUtil;
import com.goshahub.domain.exception.AuthenticationException;
import com.goshahub.domain.model.User;
import com.goshahub.domain.model.UserRole;
import com.goshahub.domain.service.TokenUsageRepository;
import com.goshahub.domain.service.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

/**
 * Unit tests for profile widget functionality.
 * 
 * Tests:
 * - Username displays correctly
 * - Role badge shows correct role
 * - Profile data matches JWT token
 * - Token usage is calculated correctly
 * 
 * Requirements: 4.1, 4.2, 4.3, 4.4, 4.5
 */
@ExtendWith(MockitoExtension.class)
class ProfileWidgetTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private TokenUsageRepository tokenUsageRepository;

    @Mock
    private JwtUtil jwtUtil;

    private UserController userController;

    @BeforeEach
    void setUp() {
        userController = new UserController(userRepository, tokenUsageRepository, jwtUtil);
    }

    @Test
    void shouldDisplayUsernameCorrectly() {
        // Arrange
        Long userId = 1L;
        String token = "Bearer test-token";
        String expectedUsername = "john_doe";

        User user = new User();
        user.setId(userId);
        user.setUsername(expectedUsername);
        user.setEmail("john@example.com");
        user.setRole(UserRole.USER);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        user.setDailyMessageLimit(100);

        when(jwtUtil.extractUserId("test-token")).thenReturn(userId);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(tokenUsageRepository.sumTokenCountByUserId(userId)).thenReturn(500L);

        // Act
        ResponseEntity<UserProfile> response = userController.getCurrentUserProfile(token);

        // Assert
        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().username()).isEqualTo(expectedUsername);
    }

    @Test
    void shouldDisplayUserRoleCorrectly() {
        // Arrange
        Long userId = 1L;
        String token = "Bearer test-token";

        User user = new User();
        user.setId(userId);
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setRole(UserRole.USER);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        user.setDailyMessageLimit(100);

        when(jwtUtil.extractUserId("test-token")).thenReturn(userId);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(tokenUsageRepository.sumTokenCountByUserId(userId)).thenReturn(0L);

        // Act
        ResponseEntity<UserProfile> response = userController.getCurrentUserProfile(token);

        // Assert
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().role()).isEqualTo(UserRole.USER);
    }

    @Test
    void shouldDisplayAdminRoleCorrectly() {
        // Arrange
        Long userId = 1L;
        String token = "Bearer test-token";

        User user = new User();
        user.setId(userId);
        user.setUsername("admin");
        user.setEmail("admin@example.com");
        user.setRole(UserRole.ADMIN);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        user.setDailyMessageLimit(1000);

        when(jwtUtil.extractUserId("test-token")).thenReturn(userId);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(tokenUsageRepository.sumTokenCountByUserId(userId)).thenReturn(5000L);

        // Act
        ResponseEntity<UserProfile> response = userController.getCurrentUserProfile(token);

        // Assert
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().role()).isEqualTo(UserRole.ADMIN);
    }

    @Test
    void shouldMatchUserIdFromJWT() {
        // Arrange
        Long expectedUserId = 42L;
        String token = "Bearer test-token";

        User user = new User();
        user.setId(expectedUserId);
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setRole(UserRole.USER);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        user.setDailyMessageLimit(100);

        when(jwtUtil.extractUserId("test-token")).thenReturn(expectedUserId);
        when(userRepository.findById(expectedUserId)).thenReturn(Optional.of(user));
        when(tokenUsageRepository.sumTokenCountByUserId(expectedUserId)).thenReturn(0L);

        // Act
        ResponseEntity<UserProfile> response = userController.getCurrentUserProfile(token);

        // Assert
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().id()).isEqualTo(expectedUserId);
    }

    @Test
    void shouldCalculateTokenUsageCorrectly() {
        // Arrange
        Long userId = 1L;
        String token = "Bearer test-token";
        Long expectedTokens = 12345L;

        User user = new User();
        user.setId(userId);
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setRole(UserRole.USER);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        user.setDailyMessageLimit(100);

        when(jwtUtil.extractUserId("test-token")).thenReturn(userId);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(tokenUsageRepository.sumTokenCountByUserId(userId)).thenReturn(expectedTokens);

        // Act
        ResponseEntity<UserProfile> response = userController.getCurrentUserProfile(token);

        // Assert
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().tokensUsed()).isEqualTo(expectedTokens.intValue());
    }

    @Test
    void shouldHandleZeroTokenUsage() {
        // Arrange
        Long userId = 1L;
        String token = "Bearer test-token";

        User user = new User();
        user.setId(userId);
        user.setUsername("newuser");
        user.setEmail("new@example.com");
        user.setRole(UserRole.USER);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        user.setDailyMessageLimit(100);

        when(jwtUtil.extractUserId("test-token")).thenReturn(userId);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(tokenUsageRepository.sumTokenCountByUserId(userId)).thenReturn(null);

        // Act
        ResponseEntity<UserProfile> response = userController.getCurrentUserProfile(token);

        // Assert
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().tokensUsed()).isEqualTo(0);
    }

    @Test
    void shouldIncludeAllProfileFields() {
        // Arrange
        Long userId = 1L;
        String token = "Bearer test-token";

        User user = new User();
        user.setId(userId);
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setRole(UserRole.USER);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        user.setDailyMessageLimit(100);

        when(jwtUtil.extractUserId("test-token")).thenReturn(userId);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(tokenUsageRepository.sumTokenCountByUserId(userId)).thenReturn(500L);

        // Act
        ResponseEntity<UserProfile> response = userController.getCurrentUserProfile(token);

        // Assert
        UserProfile profile = response.getBody();
        assertThat(profile).isNotNull();
        assertThat(profile.id()).isEqualTo(userId);
        assertThat(profile.username()).isEqualTo("testuser");
        assertThat(profile.email()).isEqualTo("test@example.com");
        assertThat(profile.role()).isEqualTo(UserRole.USER);
        assertThat(profile.registeredAt()).isNotNull();
        assertThat(profile.lastLoginAt()).isNotNull();
        assertThat(profile.tokenLimit()).isEqualTo(100);
        assertThat(profile.tokensUsed()).isEqualTo(500);
    }

    @Test
    void shouldThrowExceptionWhenUserNotFound() {
        // Arrange
        Long userId = 999L;
        String token = "Bearer test-token";

        when(jwtUtil.extractUserId("test-token")).thenReturn(userId);
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> userController.getCurrentUserProfile(token))
                .isInstanceOf(AuthenticationException.class)
                .hasMessageContaining("User not found");
    }

    @Test
    void shouldHandleBearerTokenPrefix() {
        // Arrange
        Long userId = 1L;
        String tokenWithBearer = "Bearer my-jwt-token";

        User user = new User();
        user.setId(userId);
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setRole(UserRole.USER);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        user.setDailyMessageLimit(100);

        when(jwtUtil.extractUserId("my-jwt-token")).thenReturn(userId);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(tokenUsageRepository.sumTokenCountByUserId(userId)).thenReturn(0L);

        // Act
        ResponseEntity<UserProfile> response = userController.getCurrentUserProfile(tokenWithBearer);

        // Assert
        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).isNotNull();
    }
}
