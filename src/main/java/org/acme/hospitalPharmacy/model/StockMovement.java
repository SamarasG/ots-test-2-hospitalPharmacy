package org.acme.hospitalPharmacy.model;

import jakarta.persistence.*;       // JPA annotations
import java.time.LocalDate;        // Date-only (without time) for movement_date
import java.util.UUID;             // Primary key type

/**
 * The StockMovement entity represents a single transaction that changes the stock
 * of a specific Medicine.
 *
 * Each StockMovement:
 *   - Has a type (INBOUND or OUTBOUND).
 *   - Belongs to exactly one Medicine.
 *   - Has a positive quantity.
 *   - Has a date when the movement occurred.
 *   - May have a recipient (for OUTBOUND only).
 *
 * Example:
 *   INBOUND, 2025-09-15, 10 units of "Amoxicillin 500mg"
 *   OUTBOUND, 2025-09-20, 5 units of "Amoxicillin 500mg" to "Ward A"
 *
 * Database schema (from your project):
 *   CREATE TABLE stock_movement (
 *     id UUID PRIMARY KEY,
 *     type VARCHAR(16) NOT NULL CHECK (type IN ('INBOUND','OUTBOUND')),
 *     medicine_id UUID NOT NULL REFERENCES medicine(id),
 *     quantity INT NOT NULL CHECK (quantity > 0),
 *     movement_date DATE NOT NULL,
 *     recipient VARCHAR(200)
 *   );
 */
@Entity
@Table(name = "stock_movement")
public class StockMovement {

    /**
     * Primary key of this entity.
     *
     * - Type: UUID
     * - Not auto-generated with @GeneratedValue
     * - Assigned in @PrePersist if null
     */
    @Id
    private UUID id;

    /**
     * Type of stock movement.
     *
     * - INBOUND → increases stock
     * - OUTBOUND → decreases stock
     * - Stored in DB as VARCHAR (EnumType.STRING)
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private MovementType type;

    /**
     * The medicine affected by this movement.
     *
     * - Many movements can be associated with one medicine (ManyToOne).
     * - Lazily fetched (only loaded when explicitly accessed).
     * - Foreign key: "medicine_id".
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "medicine_id")
    private Medicine medicine;

    /**
     * Quantity of units moved.
     *
     * - Must be positive (> 0).
     * - Validation is handled both at DB level (CHECK) and business logic.
     */
    @Column(nullable = false)
    private int quantity;

    /**
     * The date of the movement (no time component).
     *
     * - Required (nullable = false).
     * - Stored in DB column "movement_date".
     */
    @Column(name = "movement_date", nullable = false)
    private LocalDate movementDate;

    /**
     * Recipient of the medicine (only relevant for OUTBOUND).
     *
     * - Optional field (nullable).
     * - Example: "Ward A", "ICU", "Patient John Doe".
     */
    private String recipient;

    /**
     * Lifecycle callback before persisting a new entity.
     *
     * If no ID has been set, assign a new UUID automatically.
     */
    @PrePersist
    void pre() {
        if (id == null) id = UUID.randomUUID();
    }

    // --- Constructors ---

    /** Default constructor (required by JPA). */
    public StockMovement() {}

    /**
     * Convenience constructor for creating a StockMovement instance.
     *
     * @param type         Movement type (INBOUND/OUTBOUND)
     * @param medicine     Medicine being moved
     * @param quantity     Quantity moved (must be > 0)
     * @param movementDate Date of the movement
     * @param recipient    Recipient (optional, mainly for OUTBOUND)
     */
    public StockMovement(MovementType type, Medicine medicine, int quantity, LocalDate movementDate, String recipient) {
        this.type = type;
        this.medicine = medicine;
        this.quantity = quantity;
        this.movementDate = movementDate;
        this.recipient = recipient;
    }

    // --- Getters & Setters ---

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public MovementType getType() { return type; }
    public void setType(MovementType type) { this.type = type; }

    public Medicine getMedicine() { return medicine; }
    public void setMedicine(Medicine medicine) { this.medicine = medicine; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public LocalDate getMovementDate() { return movementDate; }
    public void setMovementDate(LocalDate movementDate) { this.movementDate = movementDate; }

    public String getRecipient() { return recipient; }
    public void setRecipient(String recipient) { this.recipient = recipient; }
}
