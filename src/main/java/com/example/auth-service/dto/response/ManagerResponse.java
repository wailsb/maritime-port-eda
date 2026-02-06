package com.maritime.auth.dto.response;

import com.maritime.auth.model.Manager;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Response DTO for Manager (Terminal Operator) details
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ManagerResponse {

    private Long id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String employeeId;
    private String department;
    private String positionTitle;
    private Long terminalId;
    private String terminalCode;
    private String terminalName;
    private String shiftSchedule;
    private LocalDate hireDate;
    private String emergencyContact;
    private boolean canValidateBookings;
    private boolean canRejectBookings;
    private boolean canModifyCapacity;
    private boolean canViewAllTerminals;
    private String role;
    private boolean enabled;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime lastLogin;

    public static ManagerResponse fromEntity(Manager manager) {
        return ManagerResponse.builder()
                .id(manager.getId())
                .username(manager.getUsername())
                .email(manager.getEmail())
                .firstName(manager.getFirstName())
                .lastName(manager.getLastName())
                .phoneNumber(manager.getPhoneNumber())
                .employeeId(manager.getEmployeeId())
                .department(manager.getDepartment())
                .positionTitle(manager.getPositionTitle())
                .terminalId(manager.getAssignedTerminal() != null ? manager.getAssignedTerminal().getId() : null)
                .terminalCode(manager.getAssignedTerminal() != null ? manager.getAssignedTerminal().getCode() : null)
                .terminalName(manager.getAssignedTerminal() != null ? manager.getAssignedTerminal().getName() : null)
                .shiftSchedule(manager.getShiftSchedule())
                .hireDate(manager.getHireDate())
                .emergencyContact(manager.getEmergencyContact())
                .canValidateBookings(manager.isCanValidateBookings())
                .canRejectBookings(manager.isCanRejectBookings())
                .canModifyCapacity(manager.isCanModifyCapacity())
                .canViewAllTerminals(manager.isCanViewAllTerminals())
                .role(manager.getRole().name())
                .enabled(manager.isEnabled())
                .createdAt(manager.getCreatedAt())
                .updatedAt(manager.getUpdatedAt())
                .lastLogin(manager.getLastLogin())
                .build();
    }
}
