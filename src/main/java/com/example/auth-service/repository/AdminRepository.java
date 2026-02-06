package com.maritime.auth.repository;

import com.maritime.auth.model.Admin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Admin entity (Port Admins)
 * Handles port administrator specific queries
 */
@Repository
public interface AdminRepository extends JpaRepository<Admin, Long> {

    Optional<Admin> findByUsername(String username);

    Optional<Admin> findByEmail(String email);

    Optional<Admin> findByEmployeeId(String employeeId);

    boolean existsByEmployeeId(String employeeId);

    // Find all active admins
    List<Admin> findByEnabledTrue();

    // Find admins by department
    List<Admin> findByDepartment(String department);

    // Find all super admins
    List<Admin> findBySuperAdminTrue();

    // Find admins who can manage users
    List<Admin> findByCanManageUsersTrue();

    // Find admins who can manage terminals
    List<Admin> findByCanManageTerminalsTrue();

    // Find admins who can view audit logs
    List<Admin> findByCanViewAuditLogsTrue();

    // Find admins who can configure system
    List<Admin> findByCanConfigureSystemTrue();

    // Find admins who can manage AI settings
    List<Admin> findByCanManageAiSettingsTrue();

    // Count active admins
    long countByEnabledTrue();

    // Count super admins
    long countBySuperAdminTrue();

    // Search admins by name or employee ID
    @Query("SELECT a FROM Admin a WHERE LOWER(a.firstName) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(a.lastName) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(a.employeeId) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<Admin> searchAdmins(@Param("search") String search);

    // Find admins with specific permissions
    @Query("SELECT a FROM Admin a WHERE a.enabled = true " +
           "AND (:canManageUsers IS NULL OR a.canManageUsers = :canManageUsers) " +
           "AND (:canManageTerminals IS NULL OR a.canManageTerminals = :canManageTerminals)")
    List<Admin> findByPermissions(
            @Param("canManageUsers") Boolean canManageUsers,
            @Param("canManageTerminals") Boolean canManageTerminals
    );
}
