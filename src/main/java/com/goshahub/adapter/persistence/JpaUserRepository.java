package com.goshahub.adapter.persistence;

import com.goshahub.domain.model.User;
import com.goshahub.domain.model.UserRole;
import com.goshahub.domain.service.UserRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA implementation of UserRepository.
 * 
 * Follows Dependency Inversion Principle - implements domain interface.
 * Spring Data JPA provides implementation automatically.
 * 
 * Requirements: All user-related data access
 */
@Repository
public interface JpaUserRepository extends JpaRepository<User, Long>, UserRepository {

    @Override
    Optional<User> findByEmail(String email);

    @Override
    Optional<User> findByUsername(String username);

    @Override
    boolean existsByEmail(String email);

    @Override
    boolean existsByUsername(String username);

    @Override
    List<User> findByRole(UserRole role);

    @Override
    List<User> findByEnabledTrue();

    @Override
    long countByCreatedAtAfter(java.time.LocalDateTime date);

    @Override
    List<User> findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCase(String username, String email);
}
