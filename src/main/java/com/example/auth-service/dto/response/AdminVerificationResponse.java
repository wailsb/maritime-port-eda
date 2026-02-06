package com.maritime.auth.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Token verification response for Admin
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminVerificationResponse {

    private boolean valid;
    private String message;
    private Long adminId;
    private String username;
    private String email;
    private boolean superAdmin;
    private boolean canManageUsers;
    private boolean canManageTerminals;
    private boolean canManageOperators;
    private boolean canViewAuditLogs;
    private boolean canConfigureSystem;
    private boolean canManageAiSettings;

    public static AdminVerificationResponse invalid(String message) {
        return AdminVerificationResponse.builder()
                .valid(false)
                .message(message)
                .build();
    }
}
