package com.maritime.auth.dto.response;

import com.maritime.auth.model.Admin;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO for Admin details
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminResponse {

    private Long id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String employeeId;
    private String department;
    private boolean superAdmin;
    private boolean canManageUsers;
    private boolean canManageTerminals;
    private boolean canManageOperators;
    private boolean canViewAuditLogs;
    private boolean canConfigureSystem;
    private boolean canManageAiSettings;
    private String role;
    private boolean enabled;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime lastLogin;

    public static AdminResponse fromEntity(Admin admin) {
        return AdminResponse.builder()
                .id(admin.getId())
                .username(admin.getUsername())
                .email(admin.getEmail())
                .firstName(admin.getFirstName())
                .lastName(admin.getLastName())
                .phoneNumber(admin.getPhoneNumber())
                .employeeId(admin.getEmployeeId())
                .department(admin.getDepartment())
                .superAdmin(admin.isSuperAdmin())
                .canManageUsers(admin.isCanManageUsers())
                .canManageTerminals(admin.isCanManageTerminals())
                .canManageOperators(admin.isCanManageOperators())
                .canViewAuditLogs(admin.isCanViewAuditLogs())
                .canConfigureSystem(admin.isCanConfigureSystem())
                .canManageAiSettings(admin.isCanManageAiSettings())
                .role(admin.getRole().name())
                .enabled(admin.isEnabled())
                .createdAt(admin.getCreatedAt())
                .updatedAt(admin.getUpdatedAt())
                .lastLogin(admin.getLastLogin())
                .build();
    }
}
