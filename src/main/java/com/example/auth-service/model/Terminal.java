package com.maritime.auth.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Terminal entity representing a port terminal/gate
 * Used for capacity management and slot allocation
 */
@Entity
@Table(name = "terminals")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Terminal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Terminal code is required")
    @Column(unique = true, nullable = false)
    private String code; // e.g., "TERMINAL-A", "GATE-1"

    @NotBlank(message = "Terminal name is required")
    @Column(nullable = false)
    private String name;

    private String description;

    @Positive(message = "Capacity must be positive")
    @Column(name = "max_trucks_per_hour", nullable = false)
    private Integer maxTrucksPerHour; // Capacity limit: max N trucks per hour

    @Positive(message = "Daily capacity must be positive")
    @Column(name = "max_trucks_per_day")
    private Integer maxTrucksPerDay;

    @Column(name = "slot_duration_minutes")
    private Integer slotDurationMinutes = 30; // Default 30-minute slots

    @Column(name = "operating_start")
    private LocalTime operatingStart; // e.g., 06:00

    @Column(name = "operating_end")
    private LocalTime operatingEnd; // e.g., 22:00

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
