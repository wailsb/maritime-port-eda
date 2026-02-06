package com.maritime.auth.model;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

/**
 * Manager entity (Terminal Operator) - extends User
 * Responsible for capacity management and booking validation at their assigned terminal
 */
@Entity
@Table(name = "managers")
@DiscriminatorValue("TERMINAL_OPERATOR")
@PrimaryKeyJoinColumn(name = "user_id")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class Manager extends User {

    // Terminal assignment - which terminal this operator manages
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "terminal_id")
    private Terminal assignedTerminal;

    @Column(name = "employee_id", unique = true)
    private String employeeId;

    @Column(name = "department")
    private String department;

    @Column(name = "position_title")
    private String positionTitle; // e.g., "Terminal Supervisor", "Gate Controller"

    @Column(name = "hire_date")
    private LocalDate hireDate;

    // Permissions for terminal operations
    @Column(name = "can_validate_bookings")
    private boolean canValidateBookings = true;

    @Column(name = "can_reject_bookings")
    private boolean canRejectBookings = true;

    @Column(name = "can_modify_capacity")
    private boolean canModifyCapacity = false;

    @Column(name = "can_view_all_terminals")
    private boolean canViewAllTerminals = false;

    // Contact for operational issues
    @Column(name = "emergency_contact")
    private String emergencyContact;

    @Column(name = "shift_schedule")
    private String shiftSchedule; // e.g., "MORNING", "AFTERNOON", "NIGHT"

    @PrePersist
    @Override
    protected void onCreate() {
        super.onCreate();
        setRole(Role.TERMINAL_OPERATOR);
    }

    /**
     * Builder pattern for Manager with User fields
     */
    public static ManagerBuilder managerBuilder() {
        return new ManagerBuilder();
    }

    public static class ManagerBuilder {
        private final Manager manager = new Manager();

        public ManagerBuilder username(String username) {
            manager.setUsername(username);
            return this;
        }

        public ManagerBuilder email(String email) {
            manager.setEmail(email);
            return this;
        }

        public ManagerBuilder password(String password) {
            manager.setPassword(password);
            return this;
        }

        public ManagerBuilder firstName(String firstName) {
            manager.setFirstName(firstName);
            return this;
        }

        public ManagerBuilder lastName(String lastName) {
            manager.setLastName(lastName);
            return this;
        }

        public ManagerBuilder phoneNumber(String phoneNumber) {
            manager.setPhoneNumber(phoneNumber);
            return this;
        }

        public ManagerBuilder assignedTerminal(Terminal terminal) {
            manager.setAssignedTerminal(terminal);
            return this;
        }

        public ManagerBuilder employeeId(String employeeId) {
            manager.setEmployeeId(employeeId);
            return this;
        }

        public ManagerBuilder department(String department) {
            manager.setDepartment(department);
            return this;
        }

        public ManagerBuilder positionTitle(String positionTitle) {
            manager.setPositionTitle(positionTitle);
            return this;
        }

        public ManagerBuilder hireDate(LocalDate hireDate) {
            manager.setHireDate(hireDate);
            return this;
        }

        public ManagerBuilder shiftSchedule(String shiftSchedule) {
            manager.setShiftSchedule(shiftSchedule);
            return this;
        }

        public Manager build() {
            manager.setRole(Role.TERMINAL_OPERATOR);
            return manager;
        }
    }
}
