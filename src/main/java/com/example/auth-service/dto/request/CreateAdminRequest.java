package com.maritime.auth.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for creating a new Admin
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateAdminRequest {

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50)
    private String username;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;

    private String firstName;
    private String lastName;
    private String phoneNumber;

    // Admin-specific fields
    private String employeeId;
    private String department;
    private boolean superAdmin = false;

    // Permissions
    private boolean canManageUsers = true;
    private boolean canManageTerminals = true;
    private boolean canManageOperators = true;
    private boolean canViewAuditLogs = true;
    private boolean canConfigureSystem = true;
    private boolean canManageAiSettings = false;
    private boolean enabled = true;
}
