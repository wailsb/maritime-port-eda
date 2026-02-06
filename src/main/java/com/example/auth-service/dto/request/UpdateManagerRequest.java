package com.maritime.auth.dto.request;

import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for updating a Manager
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateManagerRequest {

    @Email(message = "Invalid email format")
    private String email;

    private String password;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String department;
    private String positionTitle;
    private Long terminalId;
    private String shiftSchedule;
    private String emergencyContact;

    // Permissions
    private Boolean canValidateBookings;
    private Boolean canRejectBookings;
    private Boolean canModifyCapacity;
    private Boolean canViewAllTerminals;
    private Boolean enabled;
}
