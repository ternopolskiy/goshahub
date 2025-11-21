package com.goshahub.adapter.web.dto;

import com.goshahub.domain.model.UserRole;

import java.time.LocalDateTime;

/**
 * User profile DTO for displaying user information.
 * 
 * Requirements: 4.1, 4.3
 */
public record UserProfile(
    Long id,
    String username,
    String email,
    UserRole role,
    LocalDateTime registeredAt,
    LocalDateTime lastLoginAt,
    Integer tokenLimit,
    Integer tokensUsed
) {}
