package com.maritime.auth.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Token verification response for User (Carrier)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserVerificationResponse {

    private boolean valid;
    private String message;
    private Long userId;
    private String username;
    private String email;
    private String companyName;
    private Integer fleetSize;

    public static UserVerificationResponse invalid(String message) {
        return UserVerificationResponse.builder()
                .valid(false)
                .message(message)
                .build();
    }
}
