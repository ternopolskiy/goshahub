package com.goshahub.application.service;

import com.goshahub.config.JwtUtil;
import com.goshahub.domain.exception.AuthenticationException;
import com.goshahub.domain.exception.ValidationException;
import com.goshahub.domain.model.User;
import com.goshahub.domain.model.UserRole;
import com.goshahub.domain.service.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Authentication service implementation.
 * 
 * Follows Single Responsibility Principle - handles only authentication operations.
 * Requirements: 1.1, 1.2, 1.3, 1.5, 2.1, 2.2, 12.1
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    /**
     * Register a new user.
     * 
     * @param username username
     * @param email email
     * @param password plain text password
     * @return authentication response with JWT token
     * @throws ValidationException if validation fails
     */
    @Transactional
    public AuthResponse register(String username, String email, String password) {
        log.info("Registering new user: {}", username);

        // Validate input
        validateRegistrationInput(username, email, password);

        // Check if email already exists
        if (userRepository.existsByEmail(email)) {
            throw new ValidationException("Email already exists");
        }

        // Check if username already exists
        if (userRepository.existsByUsername(username)) {
            throw new ValidationException("Username already exists");
        }

        // Create new user
        User user = User.builder()
                .username(sanitizeInput(username))
                .email(sanitizeInput(email))
                .passwordHash(passwordEncoder.encode(password))
                .role(UserRole.USER)
                .dailyMessageLimit(100)
                .enabled(true)
                .build();

        user = userRepository.save(user);

        log.info("User registered successfully: {}", username);

        // Generate JWT token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId(), user.getUsername(), user.getRole());

        return new AuthResponse(token, refreshToken, user.getId(), user.getUsername(), user.getRole());
    }

    /**
     * Authenticate user with credentials.
     * 
     * @param username username or email
     * @param password plain text password
     * @return authentication response with JWT token
     * @throws AuthenticationException if authentication fails
     */
    @Transactional(readOnly = true)
    public AuthResponse login(String username, String password) {
        log.info("Login attempt for user: {}", username);

        // Find user by username or email
        User user = userRepository.findByUsername(username)
                .or(() -> userRepository.findByEmail(username))
                .orElseThrow(() -> new AuthenticationException("Invalid credentials"));

        // Check if user is enabled
        if (!user.isActive()) {
            throw new AuthenticationException("Account is disabled");
        }

        // Verify password
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new AuthenticationException("Invalid credentials");
        }

        log.info("User logged in successfully: {}", username);

        // Generate JWT token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId(), user.getUsername(), user.getRole());

        return new AuthResponse(token, refreshToken, user.getId(), user.getUsername(), user.getRole());
    }

    /**
     * Refresh JWT token.
     * 
     * @param refreshToken refresh token
     * @return new authentication response
     * @throws AuthenticationException if token is invalid
     */
    @Transactional(readOnly = true)
    public AuthResponse refreshToken(String refreshToken) {
        log.info("Refreshing token");

        if (!jwtUtil.validateToken(refreshToken)) {
            throw new AuthenticationException("Invalid refresh token");
        }

        Long userId = jwtUtil.extractUserId(refreshToken);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AuthenticationException("User not found"));

        if (!user.isActive()) {
            throw new AuthenticationException("Account is disabled");
        }

        String newToken = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        String newRefreshToken = jwtUtil.generateRefreshToken(user.getId(), user.getUsername(), user.getRole());

        return new AuthResponse(newToken, newRefreshToken, user.getId(), user.getUsername(), user.getRole());
    }

    /**
     * Validate registration input.
     * 
     * @param username username
     * @param email email
     * @param password password
     * @throws ValidationException if validation fails
     */
    private void validateRegistrationInput(String username, String email, String password) {
        if (username == null || username.trim().isEmpty()) {
            throw new ValidationException("Username is required");
        }

        if (username.length() < 3 || username.length() > 50) {
            throw new ValidationException("Username must be between 3 and 50 characters");
        }

        if (!username.matches("^[a-zA-Z0-9_]+$")) {
            throw new ValidationException("Username can only contain letters, numbers, and underscores");
        }

        if (email == null || email.trim().isEmpty()) {
            throw new ValidationException("Email is required");
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new ValidationException("Invalid email format");
        }

        if (password == null || password.isEmpty()) {
            throw new ValidationException("Password is required");
        }

        if (password.length() < 8) {
            throw new ValidationException("Password must be at least 8 characters");
        }

        if (!password.matches(".*[A-Z].*")) {
            throw new ValidationException("Password must contain at least one uppercase letter");
        }

        if (!password.matches(".*[a-z].*")) {
            throw new ValidationException("Password must contain at least one lowercase letter");
        }

        if (!password.matches(".*\\d.*")) {
            throw new ValidationException("Password must contain at least one digit");
        }
    }

    /**
     * Sanitize input to prevent XSS attacks.
     * 
     * @param input input string
     * @return sanitized string
     */
    private String sanitizeInput(String input) {
        if (input == null) {
            return null;
        }
        // Remove HTML tags and special characters
        return input.replaceAll("<[^>]*>", "")
                .replaceAll("[<>\"']", "")
                .trim();
    }

    /**
     * Authentication response DTO.
     */
    public record AuthResponse(
            String token,
            String refreshToken,
            Long userId,
            String username,
            UserRole role
    ) {}
}
