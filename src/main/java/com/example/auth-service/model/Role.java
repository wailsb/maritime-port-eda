package com.maritime.auth.model;

/**
 * Role enumeration for RBAC (Role-Based Access Control)
 * - CARRIER: Truck carriers who book time slots and manage their fleet
 * - TERMINAL_OPERATOR: Terminal managers who validate bookings and manage capacity
 * - PORT_ADMIN: Global port administrators for system configuration
 */
public enum Role {
    CARRIER,           // Carriers: booking requests and fleet management
    TERMINAL_OPERATOR, // Terminal Operators: capacity management and booking validation
    PORT_ADMIN         // Port Admins: global configuration
}
