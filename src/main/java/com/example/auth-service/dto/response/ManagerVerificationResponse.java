package com.maritime.auth.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Token verification response for Manager
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ManagerVerificationResponse {

    private boolean valid;
    private String message;
    private Long managerId;
    private String username;
    private String email;
    private String employeeId;
    private Long terminalId;
    private String terminalCode;
    private boolean canValidateBookings;
    private boolean canRejectBookings;
    private boolean canModifyCapacity;
    private boolean canViewAllTerminals;

    public static ManagerVerificationResponse invalid(String message) {
        return ManagerVerificationResponse.builder()
                .valid(false)
                .message(message)
                .build();
    }
}
