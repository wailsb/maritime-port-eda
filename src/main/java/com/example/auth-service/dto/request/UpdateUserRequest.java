package com.maritime.auth.dto.request;

import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for updating a User (Carrier)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserRequest {

    @Email(message = "Invalid email format")
    private String email;

    private String password;
    private String firstName;
    private String lastName;
    private String phoneNumber;

    // Carrier-specific fields
    private String companyName;
    private String companyRegistrationNumber;
    private Integer fleetSize;
    private Boolean enabled;
}
