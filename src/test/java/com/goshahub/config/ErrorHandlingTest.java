package com.goshahub.config;

import com.goshahub.domain.exception.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for error handling.
 * 
 * Tests:
 * - Network error handling
 * - Auth expiration redirect
 * - API error message display
 * - Rate limit error message
 * 
 * Requirements: 5.1, 5.2, 5.3, 5.5
 */
class ErrorHandlingTest {

    private GlobalExceptionHandler exceptionHandler;

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
    }

    @Test
    void shouldHandleValidationException() {
        // Arrange
        ValidationException exception = new ValidationException("Invalid input data");

        // Act
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = 
                exceptionHandler.handleValidationException(exception);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(400);
        assertThat(response.getBody().error()).isEqualTo("Validation Error");
        assertThat(response.getBody().message()).isEqualTo("Invalid input data");
    }

    @Test
    void shouldHandleAuthenticationException() {
        // Arrange
        AuthenticationException exception = new AuthenticationException("Invalid credentials");

        // Act
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = 
                exceptionHandler.handleAuthenticationException(exception);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(401);
        assertThat(response.getBody().error()).isEqualTo("Authentication Error");
        assertThat(response.getBody().message()).isEqualTo("Invalid credentials");
    }

    @Test
    void shouldHandleAuthorizationException() {
        // Arrange
        AuthorizationException exception = new AuthorizationException("Access denied");

        // Act
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = 
                exceptionHandler.handleAuthorizationException(exception);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(403);
        assertThat(response.getBody().error()).isEqualTo("Authorization Error");
        assertThat(response.getBody().message()).isEqualTo("Access denied");
    }

    @Test
    void shouldHandleResourceNotFoundException() {
        // Arrange
        ResourceNotFoundException exception = new ResourceNotFoundException("User not found");

        // Act
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = 
                exceptionHandler.handleResourceNotFoundException(exception);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(404);
        assertThat(response.getBody().error()).isEqualTo("Not Found");
        assertThat(response.getBody().message()).isEqualTo("User not found");
    }

    @Test
    void shouldHandleRateLimitExceededException() {
        // Arrange
        RateLimitExceededException exception = new RateLimitExceededException(
                "Rate limit exceeded. Try again in 60 seconds");

        // Act
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = 
                exceptionHandler.handleRateLimitExceededException(exception);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(429);
        assertThat(response.getBody().error()).isEqualTo("Rate Limit Exceeded");
        assertThat(response.getBody().message()).contains("Rate limit exceeded");
        assertThat(response.getBody().message()).contains("60 seconds");
    }

    @Test
    void shouldHandleGenericException() {
        // Arrange
        Exception exception = new RuntimeException("Unexpected error");

        // Act
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = 
                exceptionHandler.handleGenericException(exception);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(500);
        assertThat(response.getBody().error()).isEqualTo("Internal Server Error");
        assertThat(response.getBody().message()).isEqualTo("An unexpected error occurred");
    }

    @Test
    void shouldHandleMethodArgumentNotValidException() {
        // Arrange
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError = new FieldError("user", "email", "Email is required");
        when(bindingResult.getAllErrors()).thenReturn(List.of(fieldError));
        
        MethodArgumentNotValidException exception = new MethodArgumentNotValidException(
                null, bindingResult);

        // Act
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = 
                exceptionHandler.handleMethodArgumentNotValid(exception);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(400);
        assertThat(response.getBody().error()).isEqualTo("Validation Error");
        assertThat(response.getBody().details()).isNotNull();
        assertThat(response.getBody().details()).containsKey("email");
        assertThat(response.getBody().details().get("email")).isEqualTo("Email is required");
    }

    @Test
    void shouldIncludeTimestampInErrorResponse() {
        // Arrange
        ValidationException exception = new ValidationException("Test error");

        // Act
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = 
                exceptionHandler.handleValidationException(exception);

        // Assert
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().timestamp()).isNotNull();
    }

    @Test
    void shouldPropagateSpecificErrorMessages() {
        // Arrange
        String specificMessage = "Model not found or disabled: deepseek/deepseek-r1";
        ValidationException exception = new ValidationException(specificMessage);

        // Act
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = 
                exceptionHandler.handleValidationException(exception);

        // Assert
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().message()).isEqualTo(specificMessage);
    }

    @Test
    void shouldHandleAuthenticationWithSessionExpiredMessage() {
        // Arrange
        AuthenticationException exception = new AuthenticationException("Session expired");

        // Act
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = 
                exceptionHandler.handleAuthenticationException(exception);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().message()).isEqualTo("Session expired");
    }

    @Test
    void shouldHandleNetworkErrorScenario() {
        // Arrange - Simulate a network error
        Exception exception = new RuntimeException("Connection refused");

        // Act
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = 
                exceptionHandler.handleGenericException(exception);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        // Generic message is returned for security reasons
        assertThat(response.getBody().message()).isEqualTo("An unexpected error occurred");
    }

    @Test
    void shouldHandleLLMServiceUnavailable() {
        // Arrange
        Exception exception = new RuntimeException("AI service temporarily unavailable");

        // Act
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = 
                exceptionHandler.handleGenericException(exception);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(500);
    }

    @Test
    void shouldIncludeResetTimeInRateLimitError() {
        // Arrange
        String messageWithTime = "Rate limit exceeded. Try again in 120 seconds";
        RateLimitExceededException exception = new RateLimitExceededException(messageWithTime);

        // Act
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = 
                exceptionHandler.handleRateLimitExceededException(exception);

        // Assert
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().message()).contains("120 seconds");
    }

    @Test
    void shouldReturnCorrectStatusCodesForDifferentErrors() {
        // Test all status codes
        assertThat(exceptionHandler.handleValidationException(
                new ValidationException("test")).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);

        assertThat(exceptionHandler.handleAuthenticationException(
                new AuthenticationException("test")).getStatusCode())
                .isEqualTo(HttpStatus.UNAUTHORIZED);

        assertThat(exceptionHandler.handleAuthorizationException(
                new AuthorizationException("test")).getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);

        assertThat(exceptionHandler.handleResourceNotFoundException(
                new ResourceNotFoundException("test")).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);

        assertThat(exceptionHandler.handleRateLimitExceededException(
                new RateLimitExceededException("test")).getStatusCode())
                .isEqualTo(HttpStatus.TOO_MANY_REQUESTS);

        assertThat(exceptionHandler.handleGenericException(
                new Exception("test")).getStatusCode())
                .isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
