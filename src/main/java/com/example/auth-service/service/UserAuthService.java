package com.maritime.auth.service;

import com.maritime.auth.model.Role;
import com.maritime.auth.model.User;
import com.maritime.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Authentication service for Carriers (Users/Clients)
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserAuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    /**
     * Authenticate user and generate tokens
     */
    public AuthResponse login(String username, String password) {
        log.info("User login attempt: {}", username);

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password)
            );
        } catch (Exception e) {
            log.error("User authentication failed for: {}", username);
            throw new BadCredentialsException("Invalid username or password");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BadCredentialsException("User not found"));

        if (!user.getRole().equals(Role.CARRIER)) {
            throw new BadCredentialsException("User is not a carrier");
        }

        // Update last login
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        String accessToken = jwtService.generateToken(user, user.getId(), Role.CARRIER.name(), "USER");
        String refreshToken = jwtService.generateRefreshToken(user, user.getId());

        log.info("User logged in successfully: {}", username);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.getJwtExpiration())
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(Role.CARRIER.name())
                .userType("USER")
                .companyName(user.getCompanyName())
                .build();
    }

    /**
     * Register a new carrier user
     */
    @Transactional
    public AuthResponse register(UserRegistrationRequest request) {
        log.info("Registering new user: {}", request.getUsername());

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .phoneNumber(request.getPhoneNumber())
                .companyName(request.getCompanyName())
                .companyRegistrationNumber(request.getCompanyRegistrationNumber())
                .fleetSize(request.getFleetSize())
                .role(Role.CARRIER)
                .enabled(true)
                .build();

        User savedUser = userRepository.save(user);
        log.info("User registered successfully: {}", savedUser.getUsername());

        String accessToken = jwtService.generateToken(savedUser, savedUser.getId(), Role.CARRIER.name(), "USER");
        String refreshToken = jwtService.generateRefreshToken(savedUser, savedUser.getId());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.getJwtExpiration())
                .userId(savedUser.getId())
                .username(savedUser.getUsername())
                .email(savedUser.getEmail())
                .role(Role.CARRIER.name())
                .userType("USER")
                .companyName(savedUser.getCompanyName())
                .build();
    }

    /**
     * Verify user token and return user details
     */
    public UserVerificationResponse verifyToken(String token) {
        try {
            String username = jwtService.extractUsername(token);
            String userType = jwtService.extractUserType(token);
            Long userId = jwtService.extractUserId(token);

            if (!"USER".equals(userType)) {
                return UserVerificationResponse.invalid("Token is not for carrier user");
            }

            User user = userRepository.findById(userId)
                    .orElse(null);

            if (user == null) {
                return UserVerificationResponse.invalid("User not found");
            }

            if (!jwtService.isTokenValid(token, user)) {
                return UserVerificationResponse.invalid("Token is invalid or expired");
            }

            if (!user.isEnabled()) {
                return UserVerificationResponse.invalid("User account is disabled");
            }

            return UserVerificationResponse.valid(user);

        } catch (Exception e) {
            log.error("Token verification failed: {}", e.getMessage());
            return UserVerificationResponse.invalid("Token verification failed: " + e.getMessage());
        }
    }

    /**
     * Refresh user access token
     */
    public AuthResponse refreshToken(String refreshToken) {
        String username = jwtService.extractUsername(refreshToken);
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!jwtService.isTokenValid(refreshToken, user)) {
            throw new RuntimeException("Invalid refresh token");
        }

        String newAccessToken = jwtService.generateToken(user, user.getId(), Role.CARRIER.name(), "USER");
        String newRefreshToken = jwtService.generateRefreshToken(user, user.getId());

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.getJwtExpiration())
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(Role.CARRIER.name())
                .userType("USER")
                .companyName(user.getCompanyName())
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
        private String companyName;
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class UserVerificationResponse {
        private boolean valid;
        private String message;
        private Long userId;
        private String username;
        private String email;
        private String companyName;
        private Integer fleetSize;

        public static UserVerificationResponse valid(User user) {
            return UserVerificationResponse.builder()
                    .valid(true)
                    .message("Token is valid")
                    .userId(user.getId())
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .companyName(user.getCompanyName())
                    .fleetSize(user.getFleetSize())
                    .build();
        }

        public static UserVerificationResponse invalid(String message) {
            return UserVerificationResponse.builder()
                    .valid(false)
                    .message(message)
                    .build();
        }
    }

    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class UserRegistrationRequest {
        private String username;
        private String email;
        private String password;
        private String firstName;
        private String lastName;
        private String phoneNumber;
        private String companyName;
        private String companyRegistrationNumber;
        private Integer fleetSize;
    }
}
