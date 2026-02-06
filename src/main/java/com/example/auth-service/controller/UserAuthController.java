package com.maritime.auth.controller;

import com.maritime.auth.dto.request.LoginRequest;
import com.maritime.auth.dto.request.RefreshTokenRequest;
import com.maritime.auth.dto.request.UserRegistrationRequest;
import com.maritime.auth.dto.response.ApiResponse;
import com.maritime.auth.dto.response.AuthResponse;
import com.maritime.auth.dto.response.UserVerificationResponse;
import com.maritime.auth.service.UserAuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication controller for Carriers (Users/Clients)
 * Public endpoints for carrier registration and login
 */
@RestController
@RequestMapping("/api/v1/auth/user")
@RequiredArgsConstructor
@Slf4j
public class UserAuthController {

    private final UserAuthService userAuthService;

    /**
     * Register a new carrier user
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody UserRegistrationRequest request) {
        log.info("User registration request for: {}", request.getUsername());

        UserAuthService.UserRegistrationRequest serviceRequest = new UserAuthService.UserRegistrationRequest();
        serviceRequest.setUsername(request.getUsername());
        serviceRequest.setEmail(request.getEmail());
        serviceRequest.setPassword(request.getPassword());
        serviceRequest.setFirstName(request.getFirstName());
        serviceRequest.setLastName(request.getLastName());
        serviceRequest.setPhoneNumber(request.getPhoneNumber());
        serviceRequest.setCompanyName(request.getCompanyName());
        serviceRequest.setCompanyRegistrationNumber(request.getCompanyRegistrationNumber());
        serviceRequest.setFleetSize(request.getFleetSize());

        UserAuthService.AuthResponse authResponse = userAuthService.register(serviceRequest);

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
                .companyName(authResponse.getCompanyName())
                .build();

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User registered successfully", response));
    }

    /**
     * Login for carrier users
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {
        log.info("User login request for: {}", request.getUsername());

        UserAuthService.AuthResponse authResponse = userAuthService.login(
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
                .companyName(authResponse.getCompanyName())
                .build();

        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    /**
     * Verify user token
     */
    @GetMapping("/verify")
    public ResponseEntity<ApiResponse<UserVerificationResponse>> verifyToken(
            @RequestHeader("Authorization") String authHeader) {
        String token = extractToken(authHeader);
        
        UserAuthService.UserVerificationResponse serviceResponse = userAuthService.verifyToken(token);

        UserVerificationResponse response = UserVerificationResponse.builder()
                .valid(serviceResponse.isValid())
                .message(serviceResponse.getMessage())
                .userId(serviceResponse.getUserId())
                .username(serviceResponse.getUsername())
                .email(serviceResponse.getEmail())
                .companyName(serviceResponse.getCompanyName())
                .fleetSize(serviceResponse.getFleetSize())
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
        
        UserAuthService.AuthResponse authResponse = userAuthService.refreshToken(request.getRefreshToken());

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
                .companyName(authResponse.getCompanyName())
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
