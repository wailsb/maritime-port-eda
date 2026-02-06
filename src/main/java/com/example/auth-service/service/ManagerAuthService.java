package com.maritime.auth.service;

import com.maritime.auth.model.Manager;
import com.maritime.auth.model.Role;
import com.maritime.auth.model.Terminal;
import com.maritime.auth.repository.ManagerRepository;
import com.maritime.auth.repository.TerminalRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Authentication service for Terminal Operators (Managers)
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ManagerAuthService {

    private final ManagerRepository managerRepository;
    private final TerminalRepository terminalRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    /**
     * Authenticate manager and generate tokens
     */
    public AuthResponse login(String username, String password) {
        log.info("Manager login attempt: {}", username);

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password)
            );
        } catch (Exception e) {
            log.error("Manager authentication failed for: {}", username);
            throw new BadCredentialsException("Invalid username or password");
        }

        Manager manager = managerRepository.findByUsername(username)
                .orElseThrow(() -> new BadCredentialsException("Manager not found"));

        if (!manager.getRole().equals(Role.TERMINAL_OPERATOR)) {
            throw new BadCredentialsException("User is not a terminal operator");
        }

        // Update last login
        manager.setLastLogin(LocalDateTime.now());
        managerRepository.save(manager);

        String accessToken = jwtService.generateToken(manager, manager.getId(), Role.TERMINAL_OPERATOR.name(), "MANAGER");
        String refreshToken = jwtService.generateRefreshToken(manager, manager.getId());

        log.info("Manager logged in successfully: {}", username);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.getJwtExpiration())
                .userId(manager.getId())
                .username(manager.getUsername())
                .email(manager.getEmail())
                .role(Role.TERMINAL_OPERATOR.name())
                .userType("MANAGER")
                .terminalId(manager.getAssignedTerminal() != null ? manager.getAssignedTerminal().getId() : null)
                .terminalCode(manager.getAssignedTerminal() != null ? manager.getAssignedTerminal().getCode() : null)
                .build();
    }

    /**
     * Verify manager token and return manager details
     */
    public ManagerVerificationResponse verifyToken(String token) {
        try {
            String username = jwtService.extractUsername(token);
            String userType = jwtService.extractUserType(token);
            Long userId = jwtService.extractUserId(token);

            if (!"MANAGER".equals(userType)) {
                return ManagerVerificationResponse.invalid("Token is not for manager user");
            }

            Manager manager = managerRepository.findById(userId)
                    .orElse(null);

            if (manager == null) {
                return ManagerVerificationResponse.invalid("Manager not found");
            }

            if (!jwtService.isTokenValid(token, manager)) {
                return ManagerVerificationResponse.invalid("Token is invalid or expired");
            }

            if (!manager.isEnabled()) {
                return ManagerVerificationResponse.invalid("Manager account is disabled");
            }

            return ManagerVerificationResponse.valid(manager);

        } catch (Exception e) {
            log.error("Token verification failed: {}", e.getMessage());
            return ManagerVerificationResponse.invalid("Token verification failed: " + e.getMessage());
        }
    }

    /**
     * Refresh manager access token
     */
    public AuthResponse refreshToken(String refreshToken) {
        String username = jwtService.extractUsername(refreshToken);
        
        Manager manager = managerRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Manager not found"));

        if (!jwtService.isTokenValid(refreshToken, manager)) {
            throw new RuntimeException("Invalid refresh token");
        }

        String newAccessToken = jwtService.generateToken(manager, manager.getId(), Role.TERMINAL_OPERATOR.name(), "MANAGER");
        String newRefreshToken = jwtService.generateRefreshToken(manager, manager.getId());

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.getJwtExpiration())
                .userId(manager.getId())
                .username(manager.getUsername())
                .email(manager.getEmail())
                .role(Role.TERMINAL_OPERATOR.name())
                .userType("MANAGER")
                .terminalId(manager.getAssignedTerminal() != null ? manager.getAssignedTerminal().getId() : null)
                .terminalCode(manager.getAssignedTerminal() != null ? manager.getAssignedTerminal().getCode() : null)
                .build();
    }

    // Inner classes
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
        private Long terminalId;
        private String terminalCode;
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class ManagerVerificationResponse {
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

        public static ManagerVerificationResponse valid(Manager manager) {
            return ManagerVerificationResponse.builder()
                    .valid(true)
                    .message("Token is valid")
                    .managerId(manager.getId())
                    .username(manager.getUsername())
                    .email(manager.getEmail())
                    .employeeId(manager.getEmployeeId())
                    .terminalId(manager.getAssignedTerminal() != null ? manager.getAssignedTerminal().getId() : null)
                    .terminalCode(manager.getAssignedTerminal() != null ? manager.getAssignedTerminal().getCode() : null)
                    .canValidateBookings(manager.isCanValidateBookings())
                    .canRejectBookings(manager.isCanRejectBookings())
                    .canModifyCapacity(manager.isCanModifyCapacity())
                    .canViewAllTerminals(manager.isCanViewAllTerminals())
                    .build();
        }

        public static ManagerVerificationResponse invalid(String message) {
            return ManagerVerificationResponse.builder()
                    .valid(false)
                    .message(message)
                    .build();
        }
    }
}
