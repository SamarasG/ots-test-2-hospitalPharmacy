package org.acme.hospitalPharmacy.model;

import jakarta.persistence.*;       // JPA annotations
import java.math.BigDecimal;       // For money-safe decimal values
import java.util.UUID;             // Primary key type

/**
 * The Medicine entity represents a single pharmaceutical product
 * that the hospital pharmacy manages.
 *
 * Key points:
 * - Each medicine belongs to a {@link DrugCategory}.
 * - Business key is the "code", which must be unique.
 * - Contains stock management logic (increase/decrease).
 * - Price is stored as BigDecimal for financial precision.
 */
@Entity
@Table(name = "medicine") // Maps this entity to the "medicine" table
public class Medicine {

    /**
     * Primary key for the medicine.
     * Uses a UUID (universally unique identifier).
     * Generated manually in @PrePersist if not set.
     */
    @Id
    private UUID id;

    /**
     * Unique business identifier for the medicine.
     * - Required (nullable = false).
     * - Must be unique across all medicines.
     * - Max length = 50 characters.
     *
     * Example: "ABX-001"
     */
    @Column(nullable = false, unique = true, length = 50)
    private String code;

    /**
     * Human-readable name of the medicine.
     * - Required.
     * - Max length = 200 characters.
     *
     * Example: "Amoxicillin 500mg"
     */
    @Column(nullable = false, length = 200)
    private String name;

    /**
     * Unit price for one unit of the medicine.
     * - Stored with precision 12 and scale 2 (e.g., up to 999999999999.99).
     * - BigDecimal is used instead of double to avoid rounding errors.
     *
     * Example: 3.80 (represents €3.80)
     */
    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    /**
     * Current stock (quantity available).
     * - Required (nullable = false).
     * - Business logic ensures it never goes below 0.
     */
    @Column(nullable = false)
    private int stock;

    /**
     * Category this medicine belongs to.
     * - Many medicines can belong to one category.
     * - Required (optional = false).
     * - Lazy fetching to improve performance (category is loaded only when accessed).
     * - Foreign key: category_id
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id")
    private DrugCategory category;

    /**
     * Lifecycle callback executed before the entity is persisted.
     * Ensures that every new medicine has a UUID if not already assigned.
     */
    @PrePersist
    void pre() { if (id == null) id = UUID.randomUUID(); }

    /**
     * Default constructor (required by JPA).
     */
    public Medicine() {}

    /**
     * Convenience constructor for creating a new Medicine object.
     * The ID is auto-generated at persistence time.
     *
     * @param code unique business code
     * @param name descriptive name
     * @param unitPrice cost per unit
     * @param stock initial stock level
     * @param category category this medicine belongs to
     */
    public Medicine(String code, String name, BigDecimal unitPrice, int stock, DrugCategory category) {
        this.code = code;
        this.name = name;
        this.unitPrice = unitPrice;
        this.stock = stock;
        this.category = category;
    }

    // --- Business logic methods ---

    /**
     * Increases stock by the specified quantity.
     *
     * @param qty amount to add (> 0)
     * @throws IllegalArgumentException if qty <= 0
     */
    public void increaseStock(int qty) {
        if (qty <= 0) throw new IllegalArgumentException("qty must be > 0");
        stock += qty;
    }

    /**
     * Decreases stock by the specified quantity.
     *
     * @param qty amount to remove (> 0)
     * @throws IllegalArgumentException if qty <= 0
     * @throws IllegalStateException if there isn’t enough stock
     */
    public void decreaseStock(int qty) {
        if (qty <= 0) throw new IllegalArgumentException("qty must be > 0");
        if (stock < qty) throw new IllegalStateException("Insufficient stock");
        stock -= qty;
    }

    // --- Getters and Setters ---

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public DrugCategory getCategory() { return category; }
    public void setCategory(DrugCategory category) { this.category = category; }
}
