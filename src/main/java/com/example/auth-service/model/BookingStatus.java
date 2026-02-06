package com.maritime.auth.model;

/**
 * Booking lifecycle status tracking
 */
public enum BookingStatus {
    PENDING,    // Booking submitted, awaiting validation
    CONFIRMED,  // Booking validated by terminal operator
    REJECTED,   // Booking rejected (capacity/rules violation)
    CONSUMED,   // Truck has passed through the gate
    CANCELLED   // Booking cancelled by carrier
}
