package com.goshahub.adapter.web;

import com.goshahub.adapter.web.dto.ChatStatistics;
import com.goshahub.adapter.web.dto.ModelUsageStatistics;
import com.goshahub.adapter.web.dto.SystemStatistics;
import com.goshahub.application.service.AdminService;
import com.goshahub.application.service.ModelService;
import com.goshahub.application.service.UserService;
import com.goshahub.domain.model.ModelInfo;
import com.goshahub.domain.model.User;
import com.goshahub.domain.model.UserRole;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Admin controller.
 * 
 * Handles admin operations (user management, model management, statistics).
 * Requirements: 8.1, 8.2, 8.3, 8.4, 8.5, 9.1, 9.3, 9.4, 9.5, 10.1, 10.2, 10.3
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('ADMIN')")
@CrossOrigin(origins = "*")
public class AdminController {

    private final AdminService adminService;
    private final UserService userService;
    private final ModelService modelService;

    // User Management

    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        log.info("Admin: Getting all users");
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    @GetMapping("/users/{id}/statistics")
    public ResponseEntity<AdminService.UserStatistics> getUserStatistics(@PathVariable Long id) {
        log.info("Admin: Getting statistics for user {}", id);
        return ResponseEntity.ok(adminService.getUserStatistics(id));
    }

    @PutMapping("/users/{id}/limit")
    public ResponseEntity<User> updateUserLimit(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> request) {
        
        log.info("Admin: Updating limit for user {}", id);
        User user = userService.updateUserLimit(id, request.get("limit"));
        return ResponseEntity.ok(user);
    }

    @PutMapping("/users/{id}/disable")
    public ResponseEntity<Void> disableUser(@PathVariable Long id) {
        log.info("Admin: Disabling user {}", id);
        userService.disableUser(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/users/{id}/enable")
    public ResponseEntity<Void> enableUser(@PathVariable Long id) {
        log.info("Admin: Enabling user {}", id);
        userService.enableUser(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/users/{id}/promote")
    public ResponseEntity<User> promoteToAdmin(@PathVariable Long id) {
        log.info("Admin: Promoting user {} to admin", id);
        User user = userService.promoteToAdmin(id);
        return ResponseEntity.ok(user);
    }

    // Model Management

    @GetMapping("/models")
    public ResponseEntity<List<ModelInfo>> getAllModels() {
        log.info("Admin: Getting all models");
        return ResponseEntity.ok(modelService.getAllModels());
    }

    @PostMapping("/models/sync")
    public ResponseEntity<Void> syncModels() {
        log.info("Admin: Syncing models from OpenRouter");
        modelService.syncModelsFromOpenRouter();
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/models/{id}/priority")
    public ResponseEntity<ModelInfo> updateModelPriority(
            @PathVariable String id,
            @RequestBody Map<String, Integer> request) {
        
        log.info("Admin: Updating priority for model {}", id);
        ModelInfo model = modelService.updateModelPriority(id, request.get("priority"));
        return ResponseEntity.ok(model);
    }

    @PutMapping("/models/{id}/toggle")
    public ResponseEntity<ModelInfo> toggleModelEnabled(@PathVariable String id) {
        log.info("Admin: Toggling enabled status for model {}", id);
        ModelInfo model = modelService.toggleModelEnabled(id);
        return ResponseEntity.ok(model);
    }

    // Statistics

    @GetMapping("/statistics/tokens")
    public ResponseEntity<AdminService.TokenStatistics> getTokenStatistics(
            @RequestParam(defaultValue = "daily") String period) {
        
        log.info("Admin: Getting token statistics for period: {}", period);
        return ResponseEntity.ok(adminService.getTokenStatistics(period));
    }

    @GetMapping("/statistics/system")
    public ResponseEntity<SystemStatistics> getSystemStatistics() {
        log.info("Admin: Getting system statistics");
        return ResponseEntity.ok(adminService.getSystemStatistics());
    }

    @GetMapping("/statistics/chats")
    public ResponseEntity<List<ChatStatistics>> getChatStatistics() {
        log.info("Admin: Getting chat statistics");
        return ResponseEntity.ok(adminService.getChatStatistics());
    }

    @GetMapping("/statistics/models")
    public ResponseEntity<List<ModelUsageStatistics>> getModelUsageStatistics() {
        log.info("Admin: Getting model usage statistics");
        return ResponseEntity.ok(adminService.getModelUsageStatistics());
    }

    // Enhanced User Management

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        log.info("Admin: Deleting user {}", id);
        adminService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/users/{id}/role")
    public ResponseEntity<User> updateUserRole(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        
        log.info("Admin: Updating role for user {}", id);
        UserRole role = UserRole.valueOf(request.get("role"));
        User user = adminService.updateUserRole(id, role);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/users/search")
    public ResponseEntity<List<User>> searchUsers(
            @RequestParam(required = false) String query) {
        
        log.info("Admin: Searching users with query: {}", query);
        return ResponseEntity.ok(adminService.searchUsers(query));
    }
}
