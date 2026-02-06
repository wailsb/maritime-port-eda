package com.maritime.auth.controller;

import com.maritime.auth.dto.request.LoginRequest;
import com.maritime.auth.dto.request.RefreshTokenRequest;
import com.maritime.auth.dto.response.AdminVerificationResponse;
import com.maritime.auth.dto.response.ApiResponse;
import com.maritime.auth.dto.response.AuthResponse;
import com.maritime.auth.service.AdminAuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication controller for Port Admins
 */
@RestController
@RequestMapping("/api/v1/auth/admin")
@RequiredArgsConstructor
@Slf4j
public class AdminAuthController {

    private final AdminAuthService adminAuthService;

    /**
     * Login for port admins
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {
        log.info("Admin login request for: {}", request.getUsername());

        AdminAuthService.AuthResponse authResponse = adminAuthService.login(
                request.getUsername(), request.getPassword());

        AuthResponse response = AuthResponse.builder()
                .accessToken(authResponse.getAccessToken())
                .refreshToken(authResponse.getRefreshToken())
                .tokenType(authResponse.getTokenType())
                .expiresIn(authResponse.getExpiresIn())
                .userId(authResponse.getUserId())
                .username(authResponse.getUsername())
                .email(authResponse.getEmail())
                .role(authResponse.getRole())
                .userType(authResponse.getUserType())
                .build();

        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    /**
     * Verify admin token
     */
    @GetMapping("/verify")
    public ResponseEntity<ApiResponse<AdminVerificationResponse>> verifyToken(
            @RequestHeader("Authorization") String authHeader) {
        String token = extractToken(authHeader);
        
        AdminAuthService.AdminVerificationResponse serviceResponse = adminAuthService.verifyToken(token);

        AdminVerificationResponse response = AdminVerificationResponse.builder()
                .valid(serviceResponse.isValid())
                .message(serviceResponse.getMessage())
                .adminId(serviceResponse.getAdminId())
                .username(serviceResponse.getUsername())
                .email(serviceResponse.getEmail())
                .superAdmin(serviceResponse.isSuperAdmin())
                .canManageUsers(serviceResponse.isCanManageUsers())
                .canManageTerminals(serviceResponse.isCanManageTerminals())
                .canViewAuditLogs(serviceResponse.isCanViewAuditLogs())
                .build();

        if (!response.isValid()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error(response.getMessage()));
        }

        return ResponseEntity.ok(ApiResponse.success("Token is valid", response));
    }

    /**
     * Refresh access token
     */
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(
            @Valid @RequestBody RefreshTokenRequest request) {
        
        AdminAuthService.AuthResponse authResponse = adminAuthService.refreshToken(request.getRefreshToken());

        AuthResponse response = AuthResponse.builder()
                .accessToken(authResponse.getAccessToken())
                .refreshToken(authResponse.getRefreshToken())
                .tokenType(authResponse.getTokenType())
                .expiresIn(authResponse.getExpiresIn())
                .userId(authResponse.getUserId())
                .username(authResponse.getUsername())
                .email(authResponse.getEmail())
                .role(authResponse.getRole())
                .userType(authResponse.getUserType())
                .build();

        return ResponseEntity.ok(ApiResponse.success("Token refreshed successfully", response));
    }

    private String extractToken(String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        throw new RuntimeException("Invalid authorization header");
    }
}
