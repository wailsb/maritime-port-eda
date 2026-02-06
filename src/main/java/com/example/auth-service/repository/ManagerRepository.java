package com.maritime.auth.repository;

import com.maritime.auth.model.Manager;
import com.maritime.auth.model.Terminal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Manager entity (Terminal Operators)
 * Handles terminal operator specific queries
 */
@Repository
public interface ManagerRepository extends JpaRepository<Manager, Long> {

    Optional<Manager> findByUsername(String username);

    Optional<Manager> findByEmail(String email);

    Optional<Manager> findByEmployeeId(String employeeId);

    boolean existsByEmployeeId(String employeeId);

    // Find managers by assigned terminal
    List<Manager> findByAssignedTerminal(Terminal terminal);

    List<Manager> findByAssignedTerminalId(Long terminalId);

    // Find managers by department
    List<Manager> findByDepartment(String department);

    // Find managers by shift schedule
    List<Manager> findByShiftSchedule(String shiftSchedule);

    // Find all active managers
    List<Manager> findByEnabledTrue();

    // Find managers who can validate bookings
    List<Manager> findByCanValidateBookingsTrue();

    // Find managers who can modify capacity
    List<Manager> findByCanModifyCapacityTrue();

    // Find managers by terminal code
    @Query("SELECT m FROM Manager m WHERE m.assignedTerminal.code = :terminalCode")
    List<Manager> findByTerminalCode(@Param("terminalCode") String terminalCode);

    // Find all managers with their terminals (fetch join to avoid N+1)
    @Query("SELECT m FROM Manager m LEFT JOIN FETCH m.assignedTerminal")
    List<Manager> findAllWithTerminals();

    // Count managers by terminal
    @Query("SELECT COUNT(m) FROM Manager m WHERE m.assignedTerminal.id = :terminalId")
    long countByTerminalId(@Param("terminalId") Long terminalId);

    // Find available managers for a specific shift at a terminal
    @Query("SELECT m FROM Manager m WHERE m.assignedTerminal.id = :terminalId " +
           "AND m.shiftSchedule = :shift AND m.enabled = true")
    List<Manager> findAvailableManagersForShift(
            @Param("terminalId") Long terminalId,
            @Param("shift") String shift
    );

    // Search managers by name or employee ID
    @Query("SELECT m FROM Manager m WHERE LOWER(m.firstName) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(m.lastName) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(m.employeeId) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<Manager> searchManagers(@Param("search") String search);
}
