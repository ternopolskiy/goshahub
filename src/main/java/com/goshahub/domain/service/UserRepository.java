package com.goshahub.domain.service;

import com.goshahub.domain.model.User;
import com.goshahub.domain.model.UserRole;

import java.util.List;
import java.util.Optional;

/**
 * Repository port interface for User entity.
 * 
 * Follows Dependency Inversion Principle - domain defines the interface,
 * adapter layer provides implementation.
 * 
 * Requirements: All user-related data access
 */
public interface UserRepository {

    /**
     * Save a user.
     * 
     * @param user user to save
     * @return saved user
     */
    User save(User user);

    /**
     * Find user by ID.
     * 
     * @param id user ID
     * @return optional user
     */
    Optional<User> findById(Long id);

    /**
     * Find user by email.
     * 
     * @param email user email
     * @return optional user
     */
    Optional<User> findByEmail(String email);

    /**
     * Find user by username.
     * 
     * @param username username
     * @return optional user
     */
    Optional<User> findByUsername(String username);

    /**
     * Check if email exists.
     * 
     * @param email email to check
     * @return true if email exists
     */
    boolean existsByEmail(String email);

    /**
     * Check if username exists.
     * 
     * @param username username to check
     * @return true if username exists
     */
    boolean existsByUsername(String username);

    /**
     * Find all users.
     * 
     * @return list of all users
     */
    List<User> findAll();

    /**
     * Find users by role.
     * 
     * @param role user role
     * @return list of users with specified role
     */
    List<User> findByRole(UserRole role);

    /**
     * Find enabled users.
     * 
     * @return list of enabled users
     */
    List<User> findByEnabledTrue();

    /**
     * Delete user by ID.
     * 
     * @param id user ID
     */
    void deleteById(Long id);

    /**
     * Count total users.
     * 
     * @return total number of users
     */
    long count();

    /**
     * Count users created after a specific date.
     * 
     * @param date date threshold
     * @return number of users created after date
     */
    long countByCreatedAtAfter(java.time.LocalDateTime date);

    /**
     * Search users by username or email containing search term.
     * 
     * @param username username search term
     * @param email email search term
     * @return list of matching users
     */
    List<User> findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCase(String username, String email);
}
