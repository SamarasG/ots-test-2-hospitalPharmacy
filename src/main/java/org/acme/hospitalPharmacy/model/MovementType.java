package org.acme.hospitalPharmacy.model;

/**
 * MovementType is an enumeration that defines the two possible types of stock movements
 * in the hospital pharmacy system.
 *
 * It is used in the StockMovement entity to indicate whether a particular transaction
 * increases or decreases the stock of a given Medicine.
 *
 * Values:
 *   - INBOUND  → stock increases (e.g., supplier delivery, restocking)
 *   - OUTBOUND → stock decreases (e.g., dispensing to a ward, patient, or department)
 *
 * Notes:
 * - Stored in the database as a string (via @Enumerated(EnumType.STRING) in StockMovement),
 *   so values are human-readable ("INBOUND", "OUTBOUND").
 * - Using STRING avoids issues if the enum declaration order changes in the future.
 */
public enum MovementType {
    /** Incoming stock (adds to inventory). */
    INBOUND,

    /** Outgoing stock (subtracts from inventory). */
    OUTBOUND
}
