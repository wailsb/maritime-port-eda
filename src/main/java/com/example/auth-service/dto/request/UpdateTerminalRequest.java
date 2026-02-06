package com.maritime.auth.dto.request;

import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

/**
 * Request DTO for updating a Terminal
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateTerminalRequest {

    private String name;
    private String description;

    @Positive(message = "Max trucks per hour must be positive")
    private Integer maxTrucksPerHour;

    @Positive(message = "Max trucks per day must be positive")
    private Integer maxTrucksPerDay;

    private Integer slotDurationMinutes;

    private LocalTime operatingStart;
    private LocalTime operatingEnd;

    private Boolean active;
}
