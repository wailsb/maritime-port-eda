package com.maritime.auth.service;

import com.maritime.auth.model.*;
import com.maritime.auth.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Admin Management Service - Full CRUD operations for all accounts
 * Only accessible by Port Admins
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AdminManagementService {

    private final UserRepository userRepository;
    private final ManagerRepository managerRepository;
    private final AdminRepository adminRepository;
    private final TerminalRepository terminalRepository;
    private final PasswordEncoder passwordEncoder;

    // ==================== USER (CARRIER) MANAGEMENT ====================

    /**
     * Get all carriers with pagination
     */
    public Page<User> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    /**
     * Get all carriers (no pagination)
     */
    public List<User> getAllCarriers() {
        return userRepository.findAllCarriers();
    }

    /**
     * Get user by ID
     */
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
    }

    /**
     * Create a new carrier user
     */
    @Transactional
    public User createUser(CreateUserRequest request) {
        log.info("Admin creating new user: {}", request.getUsername());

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
                .enabled(request.isEnabled())
                .build();

        User savedUser = userRepository.save(user);
        log.info("User created successfully: {}", savedUser.getUsername());
        return savedUser;
    }

    /**
     * Update an existing carrier user
     */
    @Transactional
    public User updateUser(Long id, UpdateUserRequest request) {
        log.info("Admin updating user: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new RuntimeException("Email already exists");
            }
            user.setEmail(request.getEmail());
        }

        if (request.getFirstName() != null) user.setFirstName(request.getFirstName());
        if (request.getLastName() != null) user.setLastName(request.getLastName());
        if (request.getPhoneNumber() != null) user.setPhoneNumber(request.getPhoneNumber());
        if (request.getCompanyName() != null) user.setCompanyName(request.getCompanyName());
        if (request.getCompanyRegistrationNumber() != null) user.setCompanyRegistrationNumber(request.getCompanyRegistrationNumber());
        if (request.getFleetSize() != null) user.setFleetSize(request.getFleetSize());
        if (request.getEnabled() != null) user.setEnabled(request.getEnabled());

        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        User updatedUser = userRepository.save(user);
        log.info("User updated successfully: {}", updatedUser.getUsername());
        return updatedUser;
    }

    /**
     * Delete a carrier user
     */
    @Transactional
    public void deleteUser(Long id) {
        log.info("Admin deleting user: {}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        userRepository.delete(user);
        log.info("User deleted successfully: {}", id);
    }

    /**
     * Enable/Disable user
     */
    @Transactional
    public User toggleUserStatus(Long id, boolean enabled) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setEnabled(enabled);
        return userRepository.save(user);
    }

    // ==================== MANAGER (TERMINAL OPERATOR) MANAGEMENT ====================

    /**
     * Get all managers
     */
    public List<Manager> getAllManagers() {
        return managerRepository.findAllWithTerminals();
    }

    /**
     * Get manager by ID
     */
    public Manager getManagerById(Long id) {
        return managerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Manager not found with id: " + id));
    }

    /**
     * Create a new manager (terminal operator)
     */
    @Transactional
    public Manager createManager(CreateManagerRequest request) {
        log.info("Admin creating new manager: {}", request.getUsername());

        if (managerRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new RuntimeException("Username already exists");
        }
        if (managerRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }
        if (request.getEmployeeId() != null && managerRepository.existsByEmployeeId(request.getEmployeeId())) {
            throw new RuntimeException("Employee ID already exists");
        }

        Terminal terminal = null;
        if (request.getTerminalId() != null) {
            terminal = terminalRepository.findById(request.getTerminalId())
                    .orElseThrow(() -> new RuntimeException("Terminal not found"));
        }

        Manager manager = Manager.managerBuilder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .phoneNumber(request.getPhoneNumber())
                .employeeId(request.getEmployeeId())
                .department(request.getDepartment())
                .positionTitle(request.getPositionTitle())
                .assignedTerminal(terminal)
                .shiftSchedule(request.getShiftSchedule())
                .hireDate(request.getHireDate())
                .build();

        manager.setCanValidateBookings(request.isCanValidateBookings());
        manager.setCanRejectBookings(request.isCanRejectBookings());
        manager.setCanModifyCapacity(request.isCanModifyCapacity());
        manager.setCanViewAllTerminals(request.isCanViewAllTerminals());
        manager.setEnabled(request.isEnabled());

        Manager savedManager = managerRepository.save(manager);
        log.info("Manager created successfully: {}", savedManager.getUsername());
        return savedManager;
    }

    /**
     * Update an existing manager
     */
    @Transactional
    public Manager updateManager(Long id, UpdateManagerRequest request) {
        log.info("Admin updating manager: {}", id);

        Manager manager = managerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Manager not found"));

        if (request.getEmail() != null && !request.getEmail().equals(manager.getEmail())) {
            if (managerRepository.findByEmail(request.getEmail()).isPresent()) {
                throw new RuntimeException("Email already exists");
            }
            manager.setEmail(request.getEmail());
        }

        if (request.getFirstName() != null) manager.setFirstName(request.getFirstName());
        if (request.getLastName() != null) manager.setLastName(request.getLastName());
        if (request.getPhoneNumber() != null) manager.setPhoneNumber(request.getPhoneNumber());
        if (request.getDepartment() != null) manager.setDepartment(request.getDepartment());
        if (request.getPositionTitle() != null) manager.setPositionTitle(request.getPositionTitle());
        if (request.getShiftSchedule() != null) manager.setShiftSchedule(request.getShiftSchedule());
        if (request.getEmergencyContact() != null) manager.setEmergencyContact(request.getEmergencyContact());

        if (request.getTerminalId() != null) {
            Terminal terminal = terminalRepository.findById(request.getTerminalId())
                    .orElseThrow(() -> new RuntimeException("Terminal not found"));
            manager.setAssignedTerminal(terminal);
        }

        if (request.getCanValidateBookings() != null) manager.setCanValidateBookings(request.getCanValidateBookings());
        if (request.getCanRejectBookings() != null) manager.setCanRejectBookings(request.getCanRejectBookings());
        if (request.getCanModifyCapacity() != null) manager.setCanModifyCapacity(request.getCanModifyCapacity());
        if (request.getCanViewAllTerminals() != null) manager.setCanViewAllTerminals(request.getCanViewAllTerminals());
        if (request.getEnabled() != null) manager.setEnabled(request.getEnabled());

        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            manager.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        Manager updatedManager = managerRepository.save(manager);
        log.info("Manager updated successfully: {}", updatedManager.getUsername());
        return updatedManager;
    }

    /**
     * Delete a manager
     */
    @Transactional
    public void deleteManager(Long id) {
        log.info("Admin deleting manager: {}", id);
        Manager manager = managerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Manager not found"));
        managerRepository.delete(manager);
        log.info("Manager deleted successfully: {}", id);
    }

    /**
     * Assign manager to terminal
     */
    @Transactional
    public Manager assignManagerToTerminal(Long managerId, Long terminalId) {
        Manager manager = managerRepository.findById(managerId)
                .orElseThrow(() -> new RuntimeException("Manager not found"));
        Terminal terminal = terminalRepository.findById(terminalId)
                .orElseThrow(() -> new RuntimeException("Terminal not found"));

        manager.setAssignedTerminal(terminal);
        return managerRepository.save(manager);
    }

    // ==================== ADMIN MANAGEMENT ====================

    /**
     * Get all admins
     */
    public List<Admin> getAllAdmins() {
        return adminRepository.findAll();
    }

    /**
     * Get admin by ID
     */
    public Admin getAdminById(Long id) {
        return adminRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Admin not found with id: " + id));
    }

    /**
     * Create a new admin (requires super admin privileges)
     */
    @Transactional
    public Admin createAdmin(CreateAdminRequest request, Long creatorAdminId) {
        log.info("Creating new admin: {}", request.getUsername());

        // Verify creator is super admin
        Admin creator = adminRepository.findById(creatorAdminId)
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

        admin.setCanManageUsers(request.isCanManageUsers());
        admin.setCanManageTerminals(request.isCanManageTerminals());
        admin.setCanManageOperators(request.isCanManageOperators());
        admin.setCanViewAuditLogs(request.isCanViewAuditLogs());
        admin.setCanConfigureSystem(request.isCanConfigureSystem());
        admin.setCanManageAiSettings(request.isCanManageAiSettings());
        admin.setEnabled(request.isEnabled());

        Admin savedAdmin = adminRepository.save(admin);
        log.info("Admin created successfully: {}", savedAdmin.getUsername());
        return savedAdmin;
    }

    /**
     * Update an existing admin
     */
    @Transactional
    public Admin updateAdmin(Long id, UpdateAdminRequest request, Long updaterAdminId) {
        log.info("Updating admin: {}", id);

        Admin updater = adminRepository.findById(updaterAdminId)
                .orElseThrow(() -> new RuntimeException("Updater admin not found"));

        Admin admin = adminRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        // Only super admins can modify other admins' super admin status
        if (request.getSuperAdmin() != null && request.getSuperAdmin() != admin.isSuperAdmin()) {
            if (!updater.isSuperAdmin()) {
                throw new RuntimeException("Only super admins can modify super admin status");
            }
        }

        if (request.getEmail() != null && !request.getEmail().equals(admin.getEmail())) {
            if (adminRepository.findByEmail(request.getEmail()).isPresent()) {
                throw new RuntimeException("Email already exists");
            }
            admin.setEmail(request.getEmail());
        }

        if (request.getFirstName() != null) admin.setFirstName(request.getFirstName());
        if (request.getLastName() != null) admin.setLastName(request.getLastName());
        if (request.getPhoneNumber() != null) admin.setPhoneNumber(request.getPhoneNumber());
        if (request.getDepartment() != null) admin.setDepartment(request.getDepartment());

        if (request.getCanManageUsers() != null) admin.setCanManageUsers(request.getCanManageUsers());
        if (request.getCanManageTerminals() != null) admin.setCanManageTerminals(request.getCanManageTerminals());
        if (request.getCanManageOperators() != null) admin.setCanManageOperators(request.getCanManageOperators());
        if (request.getCanViewAuditLogs() != null) admin.setCanViewAuditLogs(request.getCanViewAuditLogs());
        if (request.getCanConfigureSystem() != null) admin.setCanConfigureSystem(request.getCanConfigureSystem());
        if (request.getCanManageAiSettings() != null) admin.setCanManageAiSettings(request.getCanManageAiSettings());
        if (request.getSuperAdmin() != null) admin.setSuperAdmin(request.getSuperAdmin());
        if (request.getEnabled() != null) admin.setEnabled(request.getEnabled());

        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            admin.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        Admin updatedAdmin = adminRepository.save(admin);
        log.info("Admin updated successfully: {}", updatedAdmin.getUsername());
        return updatedAdmin;
    }

    /**
     * Delete an admin (requires super admin, cannot delete self)
     */
    @Transactional
    public void deleteAdmin(Long id, Long deleterAdminId) {
        log.info("Deleting admin: {}", id);

        if (id.equals(deleterAdminId)) {
            throw new RuntimeException("Cannot delete yourself");
        }

        Admin deleter = adminRepository.findById(deleterAdminId)
                .orElseThrow(() -> new RuntimeException("Deleter admin not found"));

        if (!deleter.isSuperAdmin()) {
            throw new RuntimeException("Only super admins can delete admins");
        }

        Admin admin = adminRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        adminRepository.delete(admin);
        log.info("Admin deleted successfully: {}", id);
    }

    // ==================== TERMINAL MANAGEMENT ====================

    /**
     * Get all terminals
     */
    public List<Terminal> getAllTerminals() {
        return terminalRepository.findAll();
    }

    /**
     * Get terminal by ID
     */
    public Terminal getTerminalById(Long id) {
        return terminalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Terminal not found with id: " + id));
    }

    /**
     * Create a new terminal
     */
    @Transactional
    public Terminal createTerminal(CreateTerminalRequest request) {
        log.info("Creating new terminal: {}", request.getCode());

        if (terminalRepository.existsByCode(request.getCode())) {
            throw new RuntimeException("Terminal code already exists");
        }

        Terminal terminal = Terminal.builder()
                .code(request.getCode())
                .name(request.getName())
                .description(request.getDescription())
                .maxTrucksPerHour(request.getMaxTrucksPerHour())
                .maxTrucksPerDay(request.getMaxTrucksPerDay())
                .slotDurationMinutes(request.getSlotDurationMinutes())
                .operatingStart(request.getOperatingStart())
                .operatingEnd(request.getOperatingEnd())
                .active(request.isActive())
                .build();

        Terminal savedTerminal = terminalRepository.save(terminal);
        log.info("Terminal created successfully: {}", savedTerminal.getCode());
        return savedTerminal;
    }

    /**
     * Update an existing terminal
     */
    @Transactional
    public Terminal updateTerminal(Long id, UpdateTerminalRequest request) {
        log.info("Updating terminal: {}", id);

        Terminal terminal = terminalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Terminal not found"));

        if (request.getName() != null) terminal.setName(request.getName());
        if (request.getDescription() != null) terminal.setDescription(request.getDescription());
        if (request.getMaxTrucksPerHour() != null) terminal.setMaxTrucksPerHour(request.getMaxTrucksPerHour());
        if (request.getMaxTrucksPerDay() != null) terminal.setMaxTrucksPerDay(request.getMaxTrucksPerDay());
        if (request.getSlotDurationMinutes() != null) terminal.setSlotDurationMinutes(request.getSlotDurationMinutes());
        if (request.getOperatingStart() != null) terminal.setOperatingStart(request.getOperatingStart());
        if (request.getOperatingEnd() != null) terminal.setOperatingEnd(request.getOperatingEnd());
        if (request.getActive() != null) terminal.setActive(request.getActive());

        Terminal updatedTerminal = terminalRepository.save(terminal);
        log.info("Terminal updated successfully: {}", updatedTerminal.getCode());
        return updatedTerminal;
    }

    /**
     * Delete a terminal
     */
    @Transactional
    public void deleteTerminal(Long id) {
        log.info("Deleting terminal: {}", id);
        Terminal terminal = terminalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Terminal not found"));

        // Check if any managers are assigned to this terminal
        List<Manager> assignedManagers = managerRepository.findByAssignedTerminalId(id);
        if (!assignedManagers.isEmpty()) {
            throw new RuntimeException("Cannot delete terminal with assigned managers. Reassign managers first.");
        }

        terminalRepository.delete(terminal);
        log.info("Terminal deleted successfully: {}", id);
    }

    // ==================== REQUEST DTOs ====================

    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class CreateUserRequest {
        private String username;
        private String email;
        private String password;
        private String firstName;
        private String lastName;
        private String phoneNumber;
        private String companyName;
        private String companyRegistrationNumber;
        private Integer fleetSize;
        private boolean enabled = true;
    }

    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class UpdateUserRequest {
        private String email;
        private String password;
        private String firstName;
        private String lastName;
        private String phoneNumber;
        private String companyName;
        private String companyRegistrationNumber;
        private Integer fleetSize;
        private Boolean enabled;
    }

    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class CreateManagerRequest {
        private String username;
        private String email;
        private String password;
        private String firstName;
        private String lastName;
        private String phoneNumber;
        private String employeeId;
        private String department;
        private String positionTitle;
        private Long terminalId;
        private String shiftSchedule;
        private LocalDate hireDate;
        private boolean canValidateBookings = true;
        private boolean canRejectBookings = true;
        private boolean canModifyCapacity = false;
        private boolean canViewAllTerminals = false;
        private boolean enabled = true;
    }

    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class UpdateManagerRequest {
        private String email;
        private String password;
        private String firstName;
        private String lastName;
        private String phoneNumber;
        private String department;
        private String positionTitle;
        private Long terminalId;
        private String shiftSchedule;
        private String emergencyContact;
        private Boolean canValidateBookings;
        private Boolean canRejectBookings;
        private Boolean canModifyCapacity;
        private Boolean canViewAllTerminals;
        private Boolean enabled;
    }

    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class CreateAdminRequest {
        private String username;
        private String email;
        private String password;
        private String firstName;
        private String lastName;
        private String phoneNumber;
        private String employeeId;
        private String department;
        private boolean superAdmin = false;
        private boolean canManageUsers = true;
        private boolean canManageTerminals = true;
        private boolean canManageOperators = true;
        private boolean canViewAuditLogs = true;
        private boolean canConfigureSystem = true;
        private boolean canManageAiSettings = false;
        private boolean enabled = true;
    }

    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class UpdateAdminRequest {
        private String email;
        private String password;
        private String firstName;
        private String lastName;
        private String phoneNumber;
        private String department;
        private Boolean superAdmin;
        private Boolean canManageUsers;
        private Boolean canManageTerminals;
        private Boolean canManageOperators;
        private Boolean canViewAuditLogs;
        private Boolean canConfigureSystem;
        private Boolean canManageAiSettings;
        private Boolean enabled;
    }

    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class CreateTerminalRequest {
        private String code;
        private String name;
        private String description;
        private Integer maxTrucksPerHour;
        private Integer maxTrucksPerDay;
        private Integer slotDurationMinutes = 30;
        private java.time.LocalTime operatingStart;
        private java.time.LocalTime operatingEnd;
        private boolean active = true;
    }

    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class UpdateTerminalRequest {
        private String name;
        private String description;
        private Integer maxTrucksPerHour;
        private Integer maxTrucksPerDay;
        private Integer slotDurationMinutes;
        private java.time.LocalTime operatingStart;
        private java.time.LocalTime operatingEnd;
        private Boolean active;
    }
}
