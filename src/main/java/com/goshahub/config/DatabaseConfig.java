package com.goshahub.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Database configuration to ensure database exists before application starts.
 * 
 * This configuration will automatically create the database if it doesn't exist.
 */
@Configuration
@Slf4j
public class DatabaseConfig {

    @Value("${spring.datasource.username}")
    private String username;

    @Value("${spring.datasource.password}")
    private String password;

    /**
     * Create database if it doesn't exist.
     * This runs before Flyway migrations.
     */
    @EventListener(ContextRefreshedEvent.class)
    public void ensureDatabaseExists() {
        String postgresUrl = "jdbc:postgresql://localhost:5432/postgres";
        String databaseName = "goshahub";

        try (Connection conn = DriverManager.getConnection(postgresUrl, username, password);
             Statement stmt = conn.createStatement()) {

            // Check if database exists
            String checkDbSql = String.format(
                "SELECT 1 FROM pg_database WHERE datname = '%s'", databaseName
            );
            
            var rs = stmt.executeQuery(checkDbSql);
            
            if (!rs.next()) {
                // Database doesn't exist, create it
                String createDbSql = String.format("CREATE DATABASE %s", databaseName);
                stmt.executeUpdate(createDbSql);
                log.info("Database '{}' created successfully", databaseName);
            } else {
                log.info("Database '{}' already exists", databaseName);
            }

        } catch (SQLException e) {
            log.warn("Could not auto-create database (this is normal if database already exists): {}", 
                     e.getMessage());
            // Don't throw exception - database might already exist or will be created manually
        }
    }
}
