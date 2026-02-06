package com.maritime.auth.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Request DTO for creating a new Manager (Terminal Operator)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateManagerRequest {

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

    // Manager-specific fields
    private String employeeId;
    private String department;
    private String positionTitle;
    private Long terminalId;
    private String shiftSchedule;
    private LocalDate hireDate;

    // Permissions
    private boolean canValidateBookings = true;
    private boolean canRejectBookings = true;
    private boolean canModifyCapacity = false;
    private boolean canViewAllTerminals = false;
    private boolean enabled = true;
}
