package com.goshahub.domain.model;

/**
 * User roles in the GoshaHub system.
 * 
 * GUEST - Unauthenticated user with limited access
 * USER - Registered user with chat functionality
 * ADMIN - Administrator with full system access
 */
public enum UserRole {
    GUEST,
    USER,
    ADMIN
}
