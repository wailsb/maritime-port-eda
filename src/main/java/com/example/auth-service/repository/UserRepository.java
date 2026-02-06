package com.maritime.auth.repository;

import com.maritime.auth.model.Role;
import com.maritime.auth.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for User entity (base repository for all user types)
 * Handles Carrier users by default
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    List<User> findByRole(Role role);

    List<User> findByEnabled(boolean enabled);

    // Find all carriers (users with CARRIER role)
    @Query("SELECT u FROM User u WHERE u.role = 'CARRIER'")
    List<User> findAllCarriers();

    // Find carriers by company name
    List<User> findByCompanyNameContainingIgnoreCase(String companyName);

    // Find users created after a certain date
    List<User> findByCreatedAtAfter(LocalDateTime date);

    // Find users by role and enabled status
    List<User> findByRoleAndEnabled(Role role, boolean enabled);

    // Search users by username or email
    @Query("SELECT u FROM User u WHERE LOWER(u.username) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<User> searchByUsernameOrEmail(@Param("search") String search);

    // Count users by role
    long countByRole(Role role);

    // Find active carriers with fleet info
    @Query("SELECT u FROM User u WHERE u.role = 'CARRIER' AND u.enabled = true AND u.fleetSize > 0")
    List<User> findActiveCarriersWithFleet();
}
