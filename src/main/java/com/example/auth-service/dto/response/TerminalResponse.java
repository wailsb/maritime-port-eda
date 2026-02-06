package com.maritime.auth.dto.response;

import com.maritime.auth.model.Terminal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Response DTO for Terminal details
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TerminalResponse {

    private Long id;
    private String code;
    private String name;
    private String description;
    private Integer maxTrucksPerHour;
    private Integer maxTrucksPerDay;
    private Integer slotDurationMinutes;
    private LocalTime operatingStart;
    private LocalTime operatingEnd;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static TerminalResponse fromEntity(Terminal terminal) {
        return TerminalResponse.builder()
                .id(terminal.getId())
                .code(terminal.getCode())
                .name(terminal.getName())
                .description(terminal.getDescription())
                .maxTrucksPerHour(terminal.getMaxTrucksPerHour())
                .maxTrucksPerDay(terminal.getMaxTrucksPerDay())
                .slotDurationMinutes(terminal.getSlotDurationMinutes())
                .operatingStart(terminal.getOperatingStart())
                .operatingEnd(terminal.getOperatingEnd())
                .active(terminal.isActive())
                .createdAt(terminal.getCreatedAt())
                .updatedAt(terminal.getUpdatedAt())
                .build();
    }
}
