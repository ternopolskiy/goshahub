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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Admin service implementation.
 * 
 * Follows Single Responsibility Principle - handles only admin operations.
 * Requirements: 8.1, 8.2, 10.1, 10.2, 10.3
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private final UserRepository userRepository;
    private final ChatRepository chatRepository;
    private final MessageRepository messageRepository;
    private final TokenUsageRepository tokenUsageRepository;
    private final ModelInfoRepository modelInfoRepository;

    /**
     * Get all users.
     * 
     * @return list of all users
     */
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Get user statistics.
     * 
     * @param userId user ID
     * @return user statistics
     */
    @Transactional(readOnly = true)
    public UserStatistics getUserStatistics(Long userId) {
        long chatCount = chatRepository.countByUserId(userId);
        long messageCount = messageRepository.countByChatId(userId);
        Long totalTokens = tokenUsageRepository.sumTokenCountByUserId(userId);

        return new UserStatistics(
                userId,
                chatCount,
                messageCount,
                totalTokens != null ? totalTokens : 0L
        );
    }

    /**
     * Get token usage statistics.
     * 
     * @param period statistics period (daily, weekly, monthly)
     * @return token statistics
     */
    @Transactional(readOnly = true)
    public TokenStatistics getTokenStatistics(String period) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = switch (period.toLowerCase()) {
            case "weekly" -> endDate.minusWeeks(1);
            case "monthly" -> endDate.minusMonths(1);
            default -> endDate; // daily
        };

        Long totalTokens = tokenUsageRepository.sumTokenCountByDateBetween(startDate, endDate);

        return new TokenStatistics(
                totalTokens != null ? totalTokens : 0L,
                startDate,
                endDate,
                period
        );
    }

    /**
     * User statistics DTO.
     */
    public record UserStatistics(
            Long userId,
            long chatCount,
            long messageCount,
            long totalTokens
    ) {}

    /**
     * Token statistics DTO.
     */
    public record TokenStatistics(
            long totalTokens,
            LocalDate startDate,
            LocalDate endDate,
            String period
    ) {}

    /**
     * Get system-wide statistics.
     * 
     * @return system statistics
     */
    @Transactional(readOnly = true)
    public SystemStatistics getSystemStatistics() {
        long totalUsers = userRepository.count();
        long activeUsers = userRepository.findByEnabledTrue().size();
        
        LocalDateTime startOfToday = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        long newUsersToday = userRepository.countByCreatedAtAfter(startOfToday);
        
        long totalChats = chatRepository.count();
        long totalMessages = messageRepository.count();
        
        Long totalTokens = tokenUsageRepository.sumTokenCount();
        long totalTokensUsed = totalTokens != null ? totalTokens : 0L;

        return new SystemStatistics(
                totalUsers,
                activeUsers,
                newUsersToday,
                totalChats,
                totalMessages,
                totalTokensUsed
        );
    }

    /**
     * Get chat statistics with details.
     * 
     * @return list of chat statistics
     */
    @Transactional(readOnly = true)
    public List<ChatStatistics> getChatStatistics() {
        List<Chat> allChats = chatRepository.findAll();
        
        return allChats.stream()
                .map(chat -> {
                    User user = userRepository.findById(chat.getUserId()).orElse(null);
                    String username = user != null ? user.getUsername() : "Unknown";
                    long messageCount = messageRepository.countByChatId(chat.getId());
                    
                    return new ChatStatistics(
                            chat.getId(),
                            chat.getTitle(),
                            username,
                            chat.getModelId(),
                            messageCount,
                            chat.getLastActivityAt()
                    );
                })
                .collect(Collectors.toList());
    }

    /**
     * Get model usage statistics.
     * 
     * @return list of model usage statistics
     */
    @Transactional(readOnly = true)
    public List<ModelUsageStatistics> getModelUsageStatistics() {
        // Get all distinct model IDs from chats
        List<Chat> allChats = chatRepository.findAll();
        Map<String, Long> requestCounts = new HashMap<>();
        
        for (Chat chat : allChats) {
            String modelId = chat.getModelId();
            requestCounts.put(modelId, requestCounts.getOrDefault(modelId, 0L) + 1);
        }
        
        List<ModelUsageStatistics> statistics = new ArrayList<>();
        
        for (Map.Entry<String, Long> entry : requestCounts.entrySet()) {
            String modelId = entry.getKey();
            long requestCount = entry.getValue();
            
            Long totalTokens = tokenUsageRepository.sumTokenCountByModelId(modelId);
            long tokens = totalTokens != null ? totalTokens : 0L;
            
            double averageTokens = requestCount > 0 ? (double) tokens / requestCount : 0.0;
            
            // Get model name from ModelInfo if available
            String modelName = modelInfoRepository.findById(modelId)
                    .map(model -> model.getName())
                    .orElse(modelId);
            
            statistics.add(new ModelUsageStatistics(
                    modelId,
                    modelName,
                    requestCount,
                    tokens,
                    averageTokens
            ));
        }
        
        return statistics;
    }

    /**
     * Delete a user and all associated data.
     * 
     * @param userId user ID to delete
     */
    @Transactional
    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        
        // Delete all chats and their messages (cascade should handle messages)
        List<Chat> userChats = chatRepository.findByUserId(userId);
        for (Chat chat : userChats) {
            messageRepository.deleteByChatId(chat.getId());
            chatRepository.deleteById(chat.getId());
        }
        
        // Delete token usage records
        tokenUsageRepository.deleteByUserId(userId);
        
        // Delete the user
        userRepository.deleteById(userId);
        
        log.info("Deleted user {} and all associated data", userId);
    }

    /**
     * Update a user's role.
     * 
     * @param userId user ID
     * @param role new role
     * @return updated user
     */
    @Transactional
    public User updateUserRole(Long userId, UserRole role) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        
        user.setRole(role);
        User updatedUser = userRepository.save(user);
        
        log.info("Updated user {} role to {}", userId, role);
        return updatedUser;
    }

    /**
     * Search users by username or email.
     * 
     * @param searchTerm search term
     * @return list of matching users
     */
    @Transactional(readOnly = true)
    public List<User> searchUsers(String searchTerm) {
        if (searchTerm == null || searchTerm.isBlank()) {
            return userRepository.findAll();
        }
        
        return userRepository.findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                searchTerm, searchTerm);
    }
}
