package com.maritime.auth.repository;

import com.maritime.auth.model.Terminal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Terminal entity
 * Handles terminal and capacity management queries
 */
@Repository
public interface TerminalRepository extends JpaRepository<Terminal, Long> {

    Optional<Terminal> findByCode(String code);

    Optional<Terminal> findByName(String name);

    boolean existsByCode(String code);

    // Find all active terminals
    List<Terminal> findByActiveTrue();

    // Find terminals by capacity threshold
    List<Terminal> findByMaxTrucksPerHourGreaterThanEqual(Integer minCapacity);

    List<Terminal> findByMaxTrucksPerHourLessThanEqual(Integer maxCapacity);

    // Find terminals operating at a specific time
    @Query("SELECT t FROM Terminal t WHERE t.active = true " +
           "AND t.operatingStart <= :time AND t.operatingEnd >= :time")
    List<Terminal> findOperatingTerminalsAtTime(@Param("time") LocalTime time);

    // Find terminals with specific slot duration
    List<Terminal> findBySlotDurationMinutes(Integer slotDuration);

    // Search terminals by name or code
    @Query("SELECT t FROM Terminal t WHERE LOWER(t.code) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(t.name) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<Terminal> searchTerminals(@Param("search") String search);

    // Count active terminals
    long countByActiveTrue();

    // Find terminals with available capacity (for slot engine)
    @Query("SELECT t FROM Terminal t WHERE t.active = true AND t.maxTrucksPerHour >= :requiredCapacity")
    List<Terminal> findTerminalsWithAvailableCapacity(@Param("requiredCapacity") Integer requiredCapacity);

    // Get total capacity across all active terminals
    @Query("SELECT COALESCE(SUM(t.maxTrucksPerHour), 0) FROM Terminal t WHERE t.active = true")
    Integer getTotalHourlyCapacity();

    // Get total daily capacity across all active terminals
    @Query("SELECT COALESCE(SUM(t.maxTrucksPerDay), 0) FROM Terminal t WHERE t.active = true")
    Integer getTotalDailyCapacity();

    // Find terminals ordered by capacity (descending)
    List<Terminal> findByActiveTrueOrderByMaxTrucksPerHourDesc();

    // Find terminals by operating hours range
    @Query("SELECT t FROM Terminal t WHERE t.active = true " +
           "AND t.operatingStart <= :startTime AND t.operatingEnd >= :endTime")
    List<Terminal> findTerminalsOperatingBetween(
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime
    );
}
