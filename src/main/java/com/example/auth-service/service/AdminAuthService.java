package com.maritime.auth.service;

import com.maritime.auth.model.Admin;
import com.maritime.auth.model.Role;
import com.maritime.auth.repository.AdminRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Authentication service for Port Admins
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AdminAuthService {

    private final AdminRepository adminRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    /**
     * Authenticate admin and generate tokens
     */
    public AuthResponse login(String username, String password) {
        log.info("Admin login attempt: {}", username);

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password)
            );
        } catch (Exception e) {
            log.error("Admin authentication failed for: {}", username);
            throw new BadCredentialsException("Invalid username or password");
        }

        Admin admin = adminRepository.findByUsername(username)
                .orElseThrow(() -> new BadCredentialsException("Admin not found"));

        if (!admin.getRole().equals(Role.PORT_ADMIN)) {
            throw new BadCredentialsException("User is not an admin");
        }

        // Update last login
        admin.setLastLogin(LocalDateTime.now());
        adminRepository.save(admin);

        String accessToken = jwtService.generateToken(admin, admin.getId(), Role.PORT_ADMIN.name(), "ADMIN");
        String refreshToken = jwtService.generateRefreshToken(admin, admin.getId());

        log.info("Admin logged in successfully: {}", username);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.getJwtExpiration())
                .userId(admin.getId())
                .username(admin.getUsername())
                .email(admin.getEmail())
                .role(Role.PORT_ADMIN.name())
                .userType("ADMIN")
                .build();
    }

    /**
     * Verify admin token and return admin details
     */
    public AdminVerificationResponse verifyToken(String token) {
        try {
            String username = jwtService.extractUsername(token);
            String userType = jwtService.extractUserType(token);
            Long userId = jwtService.extractUserId(token);

            if (!"ADMIN".equals(userType)) {
                return AdminVerificationResponse.invalid("Token is not for admin user");
            }

            Admin admin = adminRepository.findById(userId)
                    .orElse(null);

            if (admin == null) {
                return AdminVerificationResponse.invalid("Admin not found");
            }

            if (!jwtService.isTokenValid(token, admin)) {
                return AdminVerificationResponse.invalid("Token is invalid or expired");
            }

            if (!admin.isEnabled()) {
                return AdminVerificationResponse.invalid("Admin account is disabled");
            }

            return AdminVerificationResponse.valid(admin);

        } catch (Exception e) {
            log.error("Token verification failed: {}", e.getMessage());
            return AdminVerificationResponse.invalid("Token verification failed: " + e.getMessage());
        }
    }

    /**
     * Refresh admin access token
     */
    public AuthResponse refreshToken(String refreshToken) {
        String username = jwtService.extractUsername(refreshToken);
        
        Admin admin = adminRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        if (!jwtService.isTokenValid(refreshToken, admin)) {
            throw new RuntimeException("Invalid refresh token");
        }

        String newAccessToken = jwtService.generateToken(admin, admin.getId(), Role.PORT_ADMIN.name(), "ADMIN");
        String newRefreshToken = jwtService.generateRefreshToken(admin, admin.getId());

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.getJwtExpiration())
                .userId(admin.getId())
                .username(admin.getUsername())
                .email(admin.getEmail())
                .role(Role.PORT_ADMIN.name())
                .userType("ADMIN")
                .build();
    }

    /**
     * Register a new admin (only super admins can do this)
     */
    @Transactional
    public Admin registerAdmin(AdminRegistrationRequest request, Long createdByAdminId) {
        log.info("Creating new admin: {}", request.getUsername());

        // Verify creator is a super admin
        Admin creator = adminRepository.findById(createdByAdminId)
                .orElseThrow(() -> new RuntimeException("Creator admin not found"));

        if (!creator.isSuperAdmin()) {
            throw new RuntimeException("Only super admins can create new admins");
        }

        if (adminRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new RuntimeException("Username already exists");
        }

        if (adminRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        Admin admin = Admin.adminBuilder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .phoneNumber(request.getPhoneNumber())
                .employeeId(request.getEmployeeId())
                .department(request.getDepartment())
                .superAdmin(request.isSuperAdmin())
                .build();

        Admin savedAdmin = adminRepository.save(admin);
        log.info("Admin created successfully: {}", savedAdmin.getUsername());

        return savedAdmin;
    }

    // Inner classes for request/response
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class AuthResponse {
        private String accessToken;
        private String refreshToken;
        private String tokenType;
        private Long expiresIn;
        private Long userId;
        private String username;
        private String email;
        private String role;
        private String userType;
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class AdminVerificationResponse {
        private boolean valid;
        private String message;
        private Long adminId;
        private String username;
        private String email;
        private boolean superAdmin;
        private boolean canManageUsers;
        private boolean canManageTerminals;
        private boolean canViewAuditLogs;

        public static AdminVerificationResponse valid(Admin admin) {
            return AdminVerificationResponse.builder()
                    .valid(true)
                    .message("Token is valid")
                    .adminId(admin.getId())
                    .username(admin.getUsername())
                    .email(admin.getEmail())
                    .superAdmin(admin.isSuperAdmin())
                    .canManageUsers(admin.isCanManageUsers())
                    .canManageTerminals(admin.isCanManageTerminals())
                    .canViewAuditLogs(admin.isCanViewAuditLogs())
                    .build();
        }

        public static AdminVerificationResponse invalid(String message) {
            return AdminVerificationResponse.builder()
                    .valid(false)
                    .message(message)
                    .build();
        }
    }

    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class AdminRegistrationRequest {
        private String username;
        private String email;
        private String password;
        private String firstName;
        private String lastName;
        private String phoneNumber;
        private String employeeId;
        private String department;
        private boolean superAdmin;
    }
}
