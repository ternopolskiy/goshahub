package com.goshahub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main application class for GoshaHub.
 * 
 * GoshaHub is a modern web service for working with multiple free LLM through OpenRouter API.
 * Built with Clean Architecture (Hexagonal) and SOLID principles.
 */
@SpringBootApplication
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
