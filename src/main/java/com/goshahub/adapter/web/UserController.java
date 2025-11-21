package com.goshahub.adapter.web;

import com.goshahub.adapter.web.dto.UserProfile;
import com.goshahub.config.JwtUtil;
import com.goshahub.domain.exception.AuthenticationException;
import com.goshahub.domain.model.User;
import com.goshahub.domain.service.TokenUsageRepository;
import com.goshahub.domain.service.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * User profile controller.
 * 
 * Handles user profile operations.
 * Requirements: 4.1, 4.3
 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class UserController {

    private final UserRepository userRepository;
    private final TokenUsageRepository tokenUsageRepository;
    private final JwtUtil jwtUtil;

    /**
     * Get current user's profile.
     * 
     * @param authHeader Authorization header with JWT token
     * @return user profile
     */
    @GetMapping("/profile")
    public ResponseEntity<UserProfile> getCurrentUserProfile(
            @RequestHeader("Authorization") String authHeader) {
        
        log.info("Profile request received");
        
        // Extract token from Authorization header
        String token = authHeader.replace("Bearer ", "");
        
        // Extract user ID from token
        Long userId = jwtUtil.extractUserId(token);
        
        // Get user from database
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AuthenticationException("User not found"));
        
        // Calculate total tokens used
        Long tokensUsed = tokenUsageRepository.sumTokenCountByUserId(userId);
        if (tokensUsed == null) {
            tokensUsed = 0L;
        }
        
        // Build profile DTO
        UserProfile profile = new UserProfile(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt(),
                user.getUpdatedAt(), // Using updatedAt as lastLoginAt
                user.getDailyMessageLimit(),
                tokensUsed.intValue()
        );
        
        log.info("Profile retrieved for user: {}", user.getUsername());
        
        return ResponseEntity.ok(profile);
    }
}
