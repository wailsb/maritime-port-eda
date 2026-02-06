package com.maritime.auth.dto.request;

import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for updating an Admin
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateAdminRequest {

    @Email(message = "Invalid email format")
    private String email;

    private String password;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String department;

    // Permissions
    private Boolean superAdmin;
    private Boolean canManageUsers;
    private Boolean canManageTerminals;
    private Boolean canManageOperators;
    private Boolean canViewAuditLogs;
    private Boolean canConfigureSystem;
    private Boolean canManageAiSettings;
    private Boolean enabled;
}
