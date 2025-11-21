package com.goshahub.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Password encoder configuration.
 * 
 * Uses BCrypt with work factor 12 for secure password hashing.
 * Requirements: 12.4
 */
@Configuration
public class PasswordEncoderConfig {

    /**
     * Create BCrypt password encoder bean.
     * Work factor 12 provides good balance between security and performance.
     * 
     * @return password encoder
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}
