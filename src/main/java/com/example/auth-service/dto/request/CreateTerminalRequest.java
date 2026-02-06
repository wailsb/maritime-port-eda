package com.maritime.auth.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

/**
 * Request DTO for creating a new Terminal
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateTerminalRequest {

    @NotBlank(message = "Terminal code is required")
    private String code;

    @NotBlank(message = "Terminal name is required")
    private String name;

    private String description;

    @Positive(message = "Max trucks per hour must be positive")
    private Integer maxTrucksPerHour;

    @Positive(message = "Max trucks per day must be positive")
    private Integer maxTrucksPerDay;

    private Integer slotDurationMinutes = 30;

    private LocalTime operatingStart;
    private LocalTime operatingEnd;

    private boolean active = true;
}
