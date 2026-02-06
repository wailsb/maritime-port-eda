package com.maritime.auth.controller;

import com.maritime.auth.dto.request.*;
import com.maritime.auth.dto.response.*;
import com.maritime.auth.model.*;
import com.maritime.auth.service.AdminManagementService;
import com.maritime.auth.service.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Admin Management Controller - Full CRUD operations for all accounts
 * Only accessible by Port Admins
 */
@RestController
@RequestMapping("/api/v1/admin/manage")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('PORT_ADMIN')")
public class AdminManagementController {

    private final AdminManagementService adminManagementService;
    private final JwtService jwtService;

    // ==================== USER (CARRIER) MANAGEMENT ====================

    /**
     * Get all carriers with pagination
     */
    @GetMapping("/users")
    public ResponseEntity<ApiResponse<Page<UserResponse>>> getAllUsers(Pageable pageable) {
        Page<User> users = adminManagementService.getAllUsers(pageable);
        Page<UserResponse> response = users.map(UserResponse::fromEntity);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get all carriers (no pagination)
     */
    @GetMapping("/users/all")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllCarriers() {
        List<User> users = adminManagementService.getAllCarriers();
        List<UserResponse> response = users.stream()
                .map(UserResponse::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get user by ID
     */
    @GetMapping("/users/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long id) {
        User user = adminManagementService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success(UserResponse.fromEntity(user)));
    }

    /**
     * Create a new carrier user
     */
    @PostMapping("/users")
    public ResponseEntity<ApiResponse<UserResponse>> createUser(
            @Valid @RequestBody CreateUserRequest request) {
        log.info("Admin creating new user: {}", request.getUsername());

        AdminManagementService.CreateUserRequest serviceRequest = new AdminManagementService.CreateUserRequest();
        serviceRequest.setUsername(request.getUsername());
        serviceRequest.setEmail(request.getEmail());
        serviceRequest.setPassword(request.getPassword());
        serviceRequest.setFirstName(request.getFirstName());
        serviceRequest.setLastName(request.getLastName());
        serviceRequest.setPhoneNumber(request.getPhoneNumber());
        serviceRequest.setCompanyName(request.getCompanyName());
        serviceRequest.setCompanyRegistrationNumber(request.getCompanyRegistrationNumber());
        serviceRequest.setFleetSize(request.getFleetSize());
        serviceRequest.setEnabled(request.isEnabled());

        User user = adminManagementService.createUser(serviceRequest);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User created successfully", UserResponse.fromEntity(user)));
    }

    /**
     * Update an existing user
     */
    @PutMapping("/users/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request) {
        log.info("Admin updating user: {}", id);

        AdminManagementService.UpdateUserRequest serviceRequest = new AdminManagementService.UpdateUserRequest();
        serviceRequest.setEmail(request.getEmail());
        serviceRequest.setPassword(request.getPassword());
        serviceRequest.setFirstName(request.getFirstName());
        serviceRequest.setLastName(request.getLastName());
        serviceRequest.setPhoneNumber(request.getPhoneNumber());
        serviceRequest.setCompanyName(request.getCompanyName());
        serviceRequest.setCompanyRegistrationNumber(request.getCompanyRegistrationNumber());
        serviceRequest.setFleetSize(request.getFleetSize());
        serviceRequest.setEnabled(request.getEnabled());

        User user = adminManagementService.updateUser(id, serviceRequest);
        return ResponseEntity.ok(ApiResponse.success("User updated successfully", UserResponse.fromEntity(user)));
    }

    /**
     * Delete a user
     */
    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        log.info("Admin deleting user: {}", id);
        adminManagementService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success("User deleted successfully", null));
    }

    /**
     * Enable/Disable user
     */
    @PatchMapping("/users/{id}/status")
    public ResponseEntity<ApiResponse<UserResponse>> toggleUserStatus(
            @PathVariable Long id,
            @RequestParam boolean enabled) {
        User user = adminManagementService.toggleUserStatus(id, enabled);
        String message = enabled ? "User enabled successfully" : "User disabled successfully";
        return ResponseEntity.ok(ApiResponse.success(message, UserResponse.fromEntity(user)));
    }

    // ==================== MANAGER (TERMINAL OPERATOR) MANAGEMENT ====================

    /**
     * Get all managers
     */
    @GetMapping("/managers")
    public ResponseEntity<ApiResponse<List<ManagerResponse>>> getAllManagers() {
        List<Manager> managers = adminManagementService.getAllManagers();
        List<ManagerResponse> response = managers.stream()
                .map(ManagerResponse::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get manager by ID
     */
    @GetMapping("/managers/{id}")
    public ResponseEntity<ApiResponse<ManagerResponse>> getManagerById(@PathVariable Long id) {
        Manager manager = adminManagementService.getManagerById(id);
        return ResponseEntity.ok(ApiResponse.success(ManagerResponse.fromEntity(manager)));
    }

    /**
     * Create a new manager
     */
    @PostMapping("/managers")
    public ResponseEntity<ApiResponse<ManagerResponse>> createManager(
            @Valid @RequestBody CreateManagerRequest request) {
        log.info("Admin creating new manager: {}", request.getUsername());

        AdminManagementService.CreateManagerRequest serviceRequest = new AdminManagementService.CreateManagerRequest();
        serviceRequest.setUsername(request.getUsername());
        serviceRequest.setEmail(request.getEmail());
        serviceRequest.setPassword(request.getPassword());
        serviceRequest.setFirstName(request.getFirstName());
        serviceRequest.setLastName(request.getLastName());
        serviceRequest.setPhoneNumber(request.getPhoneNumber());
        serviceRequest.setEmployeeId(request.getEmployeeId());
        serviceRequest.setDepartment(request.getDepartment());
        serviceRequest.setPositionTitle(request.getPositionTitle());
        serviceRequest.setTerminalId(request.getTerminalId());
        serviceRequest.setShiftSchedule(request.getShiftSchedule());
        serviceRequest.setHireDate(request.getHireDate());
        serviceRequest.setCanValidateBookings(request.isCanValidateBookings());
        serviceRequest.setCanRejectBookings(request.isCanRejectBookings());
        serviceRequest.setCanModifyCapacity(request.isCanModifyCapacity());
        serviceRequest.setCanViewAllTerminals(request.isCanViewAllTerminals());
        serviceRequest.setEnabled(request.isEnabled());

        Manager manager = adminManagementService.createManager(serviceRequest);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Manager created successfully", ManagerResponse.fromEntity(manager)));
    }

    /**
     * Update an existing manager
     */
    @PutMapping("/managers/{id}")
    public ResponseEntity<ApiResponse<ManagerResponse>> updateManager(
            @PathVariable Long id,
            @Valid @RequestBody UpdateManagerRequest request) {
        log.info("Admin updating manager: {}", id);

        AdminManagementService.UpdateManagerRequest serviceRequest = new AdminManagementService.UpdateManagerRequest();
        serviceRequest.setEmail(request.getEmail());
        serviceRequest.setPassword(request.getPassword());
        serviceRequest.setFirstName(request.getFirstName());
        serviceRequest.setLastName(request.getLastName());
        serviceRequest.setPhoneNumber(request.getPhoneNumber());
        serviceRequest.setDepartment(request.getDepartment());
        serviceRequest.setPositionTitle(request.getPositionTitle());
        serviceRequest.setTerminalId(request.getTerminalId());
        serviceRequest.setShiftSchedule(request.getShiftSchedule());
        serviceRequest.setEmergencyContact(request.getEmergencyContact());
        serviceRequest.setCanValidateBookings(request.getCanValidateBookings());
        serviceRequest.setCanRejectBookings(request.getCanRejectBookings());
        serviceRequest.setCanModifyCapacity(request.getCanModifyCapacity());
        serviceRequest.setCanViewAllTerminals(request.getCanViewAllTerminals());
        serviceRequest.setEnabled(request.getEnabled());

        Manager manager = adminManagementService.updateManager(id, serviceRequest);
        return ResponseEntity.ok(ApiResponse.success("Manager updated successfully", ManagerResponse.fromEntity(manager)));
    }

    /**
     * Delete a manager
     */
    @DeleteMapping("/managers/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteManager(@PathVariable Long id) {
        log.info("Admin deleting manager: {}", id);
        adminManagementService.deleteManager(id);
        return ResponseEntity.ok(ApiResponse.success("Manager deleted successfully", null));
    }

    /**
     * Assign manager to terminal
     */
    @PatchMapping("/managers/{managerId}/terminal/{terminalId}")
    public ResponseEntity<ApiResponse<ManagerResponse>> assignManagerToTerminal(
            @PathVariable Long managerId,
            @PathVariable Long terminalId) {
        Manager manager = adminManagementService.assignManagerToTerminal(managerId, terminalId);
        return ResponseEntity.ok(ApiResponse.success("Manager assigned to terminal successfully", 
                ManagerResponse.fromEntity(manager)));
    }

    // ==================== ADMIN MANAGEMENT ====================

    /**
     * Get all admins
     */
    @GetMapping("/admins")
    public ResponseEntity<ApiResponse<List<AdminResponse>>> getAllAdmins() {
        List<Admin> admins = adminManagementService.getAllAdmins();
        List<AdminResponse> response = admins.stream()
                .map(AdminResponse::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get admin by ID
     */
    @GetMapping("/admins/{id}")
    public ResponseEntity<ApiResponse<AdminResponse>> getAdminById(@PathVariable Long id) {
        Admin admin = adminManagementService.getAdminById(id);
        return ResponseEntity.ok(ApiResponse.success(AdminResponse.fromEntity(admin)));
    }

    /**
     * Create a new admin (requires super admin)
     */
    @PostMapping("/admins")
    public ResponseEntity<ApiResponse<AdminResponse>> createAdmin(
            @Valid @RequestBody CreateAdminRequest request,
            @RequestHeader("Authorization") String authHeader) {
        log.info("Creating new admin: {}", request.getUsername());

        Long creatorAdminId = extractAdminIdFromToken(authHeader);

        AdminManagementService.CreateAdminRequest serviceRequest = new AdminManagementService.CreateAdminRequest();
        serviceRequest.setUsername(request.getUsername());
        serviceRequest.setEmail(request.getEmail());
        serviceRequest.setPassword(request.getPassword());
        serviceRequest.setFirstName(request.getFirstName());
        serviceRequest.setLastName(request.getLastName());
        serviceRequest.setPhoneNumber(request.getPhoneNumber());
        serviceRequest.setEmployeeId(request.getEmployeeId());
        serviceRequest.setDepartment(request.getDepartment());
        serviceRequest.setSuperAdmin(request.isSuperAdmin());
        serviceRequest.setCanManageUsers(request.isCanManageUsers());
        serviceRequest.setCanManageTerminals(request.isCanManageTerminals());
        serviceRequest.setCanManageOperators(request.isCanManageOperators());
        serviceRequest.setCanViewAuditLogs(request.isCanViewAuditLogs());
        serviceRequest.setCanConfigureSystem(request.isCanConfigureSystem());
        serviceRequest.setCanManageAiSettings(request.isCanManageAiSettings());
        serviceRequest.setEnabled(request.isEnabled());

        Admin admin = adminManagementService.createAdmin(serviceRequest, creatorAdminId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Admin created successfully", AdminResponse.fromEntity(admin)));
    }

    /**
     * Update an existing admin
     */
    @PutMapping("/admins/{id}")
    public ResponseEntity<ApiResponse<AdminResponse>> updateAdmin(
            @PathVariable Long id,
            @Valid @RequestBody UpdateAdminRequest request,
            @RequestHeader("Authorization") String authHeader) {
        log.info("Updating admin: {}", id);

        Long updaterAdminId = extractAdminIdFromToken(authHeader);

        AdminManagementService.UpdateAdminRequest serviceRequest = new AdminManagementService.UpdateAdminRequest();
        serviceRequest.setEmail(request.getEmail());
        serviceRequest.setPassword(request.getPassword());
        serviceRequest.setFirstName(request.getFirstName());
        serviceRequest.setLastName(request.getLastName());
        serviceRequest.setPhoneNumber(request.getPhoneNumber());
        serviceRequest.setDepartment(request.getDepartment());
        serviceRequest.setSuperAdmin(request.getSuperAdmin());
        serviceRequest.setCanManageUsers(request.getCanManageUsers());
        serviceRequest.setCanManageTerminals(request.getCanManageTerminals());
        serviceRequest.setCanManageOperators(request.getCanManageOperators());
        serviceRequest.setCanViewAuditLogs(request.getCanViewAuditLogs());
        serviceRequest.setCanConfigureSystem(request.getCanConfigureSystem());
        serviceRequest.setCanManageAiSettings(request.getCanManageAiSettings());
        serviceRequest.setEnabled(request.getEnabled());

        Admin admin = adminManagementService.updateAdmin(id, serviceRequest, updaterAdminId);
        return ResponseEntity.ok(ApiResponse.success("Admin updated successfully", AdminResponse.fromEntity(admin)));
    }

    /**
     * Delete an admin (requires super admin)
     */
    @DeleteMapping("/admins/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAdmin(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader) {
        log.info("Deleting admin: {}", id);

        Long deleterAdminId = extractAdminIdFromToken(authHeader);
        adminManagementService.deleteAdmin(id, deleterAdminId);
        return ResponseEntity.ok(ApiResponse.success("Admin deleted successfully", null));
    }

    // ==================== TERMINAL MANAGEMENT ====================

    /**
     * Get all terminals
     */
    @GetMapping("/terminals")
    public ResponseEntity<ApiResponse<List<TerminalResponse>>> getAllTerminals() {
        List<Terminal> terminals = adminManagementService.getAllTerminals();
        List<TerminalResponse> response = terminals.stream()
                .map(TerminalResponse::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get terminal by ID
     */
    @GetMapping("/terminals/{id}")
    public ResponseEntity<ApiResponse<TerminalResponse>> getTerminalById(@PathVariable Long id) {
        Terminal terminal = adminManagementService.getTerminalById(id);
        return ResponseEntity.ok(ApiResponse.success(TerminalResponse.fromEntity(terminal)));
    }

    /**
     * Create a new terminal
     */
    @PostMapping("/terminals")
    public ResponseEntity<ApiResponse<TerminalResponse>> createTerminal(
            @Valid @RequestBody CreateTerminalRequest request) {
        log.info("Admin creating new terminal: {}", request.getCode());

        AdminManagementService.CreateTerminalRequest serviceRequest = new AdminManagementService.CreateTerminalRequest();
        serviceRequest.setCode(request.getCode());
        serviceRequest.setName(request.getName());
        serviceRequest.setDescription(request.getDescription());
        serviceRequest.setMaxTrucksPerHour(request.getMaxTrucksPerHour());
        serviceRequest.setMaxTrucksPerDay(request.getMaxTrucksPerDay());
        serviceRequest.setSlotDurationMinutes(request.getSlotDurationMinutes());
        serviceRequest.setOperatingStart(request.getOperatingStart());
        serviceRequest.setOperatingEnd(request.getOperatingEnd());
        serviceRequest.setActive(request.isActive());

        Terminal terminal = adminManagementService.createTerminal(serviceRequest);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Terminal created successfully", TerminalResponse.fromEntity(terminal)));
    }

    /**
     * Update an existing terminal
     */
    @PutMapping("/terminals/{id}")
    public ResponseEntity<ApiResponse<TerminalResponse>> updateTerminal(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTerminalRequest request) {
        log.info("Admin updating terminal: {}", id);

        AdminManagementService.UpdateTerminalRequest serviceRequest = new AdminManagementService.UpdateTerminalRequest();
        serviceRequest.setName(request.getName());
        serviceRequest.setDescription(request.getDescription());
        serviceRequest.setMaxTrucksPerHour(request.getMaxTrucksPerHour());
        serviceRequest.setMaxTrucksPerDay(request.getMaxTrucksPerDay());
        serviceRequest.setSlotDurationMinutes(request.getSlotDurationMinutes());
        serviceRequest.setOperatingStart(request.getOperatingStart());
        serviceRequest.setOperatingEnd(request.getOperatingEnd());
        serviceRequest.setActive(request.getActive());

        Terminal terminal = adminManagementService.updateTerminal(id, serviceRequest);
        return ResponseEntity.ok(ApiResponse.success("Terminal updated successfully", TerminalResponse.fromEntity(terminal)));
    }

    /**
     * Delete a terminal
     */
    @DeleteMapping("/terminals/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTerminal(@PathVariable Long id) {
        log.info("Admin deleting terminal: {}", id);
        adminManagementService.deleteTerminal(id);
        return ResponseEntity.ok(ApiResponse.success("Terminal deleted successfully", null));
    }

    // ==================== HELPER METHODS ====================

    private Long extractAdminIdFromToken(String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            return jwtService.extractUserId(token);
        }
        throw new RuntimeException("Invalid authorization header");
    }
}
