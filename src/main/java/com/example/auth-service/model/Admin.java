package com.maritime.auth.model;

import jakarta.persistence.*;
import lombok.*;

/**
 * Admin entity (Port Admin) - extends User
 * Responsible for global port configuration and system administration
 */
@Entity
@Table(name = "admins")
@DiscriminatorValue("PORT_ADMIN")
@PrimaryKeyJoinColumn(name = "user_id")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class Admin extends User {

    @Column(name = "employee_id", unique = true)
    private String employeeId;

    @Column(name = "department")
    private String department;

    // Admin-level permissions
    @Column(name = "can_manage_users")
    private boolean canManageUsers = true;

    @Column(name = "can_manage_terminals")
    private boolean canManageTerminals = true;

    @Column(name = "can_manage_operators")
    private boolean canManageOperators = true;

    @Column(name = "can_view_audit_logs")
    private boolean canViewAuditLogs = true;

    @Column(name = "can_configure_system")
    private boolean canConfigureSystem = true;

    @Column(name = "can_manage_ai_settings")
    private boolean canManageAiSettings = false;

    // Super admin flag for highest privilege level
    @Column(name = "is_super_admin")
    private boolean superAdmin = false;

    @PrePersist
    @Override
    protected void onCreate() {
        super.onCreate();
        setRole(Role.PORT_ADMIN);
    }

    /**
     * Builder pattern for Admin with User fields
     */
    public static AdminBuilder adminBuilder() {
        return new AdminBuilder();
    }

    public static class AdminBuilder {
        private final Admin admin = new Admin();

        public AdminBuilder username(String username) {
            admin.setUsername(username);
            return this;
        }

        public AdminBuilder email(String email) {
            admin.setEmail(email);
            return this;
        }

        public AdminBuilder password(String password) {
            admin.setPassword(password);
            return this;
        }

        public AdminBuilder firstName(String firstName) {
            admin.setFirstName(firstName);
            return this;
        }

        public AdminBuilder lastName(String lastName) {
            admin.setLastName(lastName);
            return this;
        }

        public AdminBuilder phoneNumber(String phoneNumber) {
            admin.setPhoneNumber(phoneNumber);
            return this;
        }

        public AdminBuilder employeeId(String employeeId) {
            admin.setEmployeeId(employeeId);
            return this;
        }

        public AdminBuilder department(String department) {
            admin.setDepartment(department);
            return this;
        }

        public AdminBuilder superAdmin(boolean superAdmin) {
            admin.setSuperAdmin(superAdmin);
            return this;
        }

        public Admin build() {
            admin.setRole(Role.PORT_ADMIN);
            return admin;
        }
    }
}
