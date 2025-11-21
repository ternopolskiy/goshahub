package com.goshahub.adapter.web;

import com.goshahub.adapter.web.dto.LoginRequest;
import com.goshahub.adapter.web.dto.RegisterRequest;
import com.goshahub.application.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication controller.
 * 
 * Handles user registration, login, and token refresh.
 * Requirements: 1.1, 1.2, 1.3, 1.5, 2.1, 2.2
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;

    /**
     * Register a new user.
     * 
     * @param request registration request
     * @return authentication response with JWT token
     */
    @PostMapping("/register")
    public ResponseEntity<AuthService.AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        log.info("Registration request for username: {}", request.username());
        
        AuthService.AuthResponse response = authService.register(
                request.username(),
                request.email(),
                request.password()
        );
        
        return ResponseEntity.ok(response);
    }

    /**
     * Login with credentials.
     * 
     * @param request login request
     * @return authentication response with JWT token
     */
    @PostMapping("/login")
    public ResponseEntity<AuthService.AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        log.info("Login request for username: {}", request.username());
        
        AuthService.AuthResponse response = authService.login(
                request.username(),
                request.password()
        );
        
        return ResponseEntity.ok(response);
    }

    /**
     * Refresh JWT token.
     * 
     * @param refreshToken refresh token
     * @return new authentication response
     */
    @PostMapping("/refresh")
    public ResponseEntity<AuthService.AuthResponse> refresh(@RequestBody String refreshToken) {
        log.info("Token refresh request");
        
        AuthService.AuthResponse response = authService.refreshToken(refreshToken);
        
        return ResponseEntity.ok(response);
    }
}
