package com.goshahub.application.service;

import com.goshahub.domain.exception.ResourceNotFoundException;
import com.goshahub.domain.model.User;
import com.goshahub.domain.model.UserRole;
import com.goshahub.domain.service.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * User management service implementation.
 * 
 * Follows Single Responsibility Principle - handles only user management operations.
 * Requirements: 8.3, 8.4, 8.5
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;

    /**
     * Get user by ID.
     * 
     * @param id user ID
     * @return user
     * @throws ResourceNotFoundException if user not found
     */
    @Transactional(readOnly = true)
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    /**
     * Update user's daily message limit.
     * 
     * @param userId user ID
     * @param newLimit new daily message limit
     * @return updated user
     * @throws ResourceNotFoundException if user not found
     */
    @Transactional
    public User updateUserLimit(Long userId, Integer newLimit) {
        log.info("Updating message limit for user {}: {}", userId, newLimit);

        User user = getUserById(userId);
        user.setDailyMessageLimit(newLimit);
        
        return userRepository.save(user);
    }

    /**
     * Disable user account.
     * 
     * @param userId user ID
     * @throws ResourceNotFoundException if user not found
     */
    @Transactional
    public void disableUser(Long userId) {
        log.info("Disabling user: {}", userId);

        User user = getUserById(userId);
        user.setEnabled(false);
        
        userRepository.save(user);
    }

    /**
     * Enable user account.
     * 
     * @param userId user ID
     * @throws ResourceNotFoundException if user not found
     */
    @Transactional
    public void enableUser(Long userId) {
        log.info("Enabling user: {}", userId);

        User user = getUserById(userId);
        user.setEnabled(true);
        
        userRepository.save(user);
    }

    /**
     * Promote user to admin role.
     * 
     * @param userId user ID
     * @return updated user
     * @throws ResourceNotFoundException if user not found
     */
    @Transactional
    public User promoteToAdmin(Long userId) {
        log.info("Promoting user to admin: {}", userId);

        User user = getUserById(userId);
        user.setRole(UserRole.ADMIN);
        
        return userRepository.save(user);
    }

    /**
     * Demote admin to user role.
     * 
     * @param userId user ID
     * @return updated user
     * @throws ResourceNotFoundException if user not found
     */
    @Transactional
    public User demoteToUser(Long userId) {
        log.info("Demoting admin to user: {}", userId);

        User user = getUserById(userId);
        user.setRole(UserRole.USER);
        
        return userRepository.save(user);
    }
}
