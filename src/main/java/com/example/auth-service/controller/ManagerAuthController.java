package com.maritime.auth.controller;

import com.maritime.auth.dto.request.LoginRequest;
import com.maritime.auth.dto.request.RefreshTokenRequest;
import com.maritime.auth.dto.response.ApiResponse;
import com.maritime.auth.dto.response.AuthResponse;
import com.maritime.auth.dto.response.ManagerVerificationResponse;
import com.maritime.auth.service.ManagerAuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication controller for Terminal Operators (Managers)
 */
@RestController
@RequestMapping("/api/v1/auth/manager")
@RequiredArgsConstructor
@Slf4j
public class ManagerAuthController {

    private final ManagerAuthService managerAuthService;

    /**
     * Login for terminal operators
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {
        log.info("Manager login request for: {}", request.getUsername());

        ManagerAuthService.AuthResponse authResponse = managerAuthService.login(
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
                .terminalId(authResponse.getTerminalId())
                .terminalCode(authResponse.getTerminalCode())
                .build();

        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    /**
     * Verify manager token
     */
    @GetMapping("/verify")
    public ResponseEntity<ApiResponse<ManagerVerificationResponse>> verifyToken(
            @RequestHeader("Authorization") String authHeader) {
        String token = extractToken(authHeader);
        
        ManagerAuthService.ManagerVerificationResponse serviceResponse = managerAuthService.verifyToken(token);

        ManagerVerificationResponse response = ManagerVerificationResponse.builder()
                .valid(serviceResponse.isValid())
                .message(serviceResponse.getMessage())
                .managerId(serviceResponse.getManagerId())
                .username(serviceResponse.getUsername())
                .email(serviceResponse.getEmail())
                .employeeId(serviceResponse.getEmployeeId())
                .terminalId(serviceResponse.getTerminalId())
                .terminalCode(serviceResponse.getTerminalCode())
                .canValidateBookings(serviceResponse.isCanValidateBookings())
                .canRejectBookings(serviceResponse.isCanRejectBookings())
                .canModifyCapacity(serviceResponse.isCanModifyCapacity())
                .canViewAllTerminals(serviceResponse.isCanViewAllTerminals())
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
        
        ManagerAuthService.AuthResponse authResponse = managerAuthService.refreshToken(request.getRefreshToken());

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
                .terminalId(authResponse.getTerminalId())
                .terminalCode(authResponse.getTerminalCode())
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
