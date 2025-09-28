package org.acme.hospitalPharmacy.model;

// JPA imports
import jakarta.persistence.*;   // Contains JPA annotations like @Entity, @Table, @Id, @Column, etc.
import java.util.UUID;          // UUID is used as the primary key type

/**
 * The DrugCategory class is a JPA entity that represents a category of medicines in the hospital pharmacy system.
 * Examples of categories: Antibiotics, Painkillers, Supplements, etc.
 *
 * Each drug category:
 *  - Has a unique ID (UUID) which is automatically generated before persistence.
 *  - Has a unique, non-null name (max 100 characters).
 */
@Entity
@Table(name = "drug_category") // Maps this entity to the "drug_category" table in the database
public class DrugCategory {

    /**
     * The primary key for this entity.
     *
     * - Type: UUID (Universally Unique Identifier)
     * - Not annotated with @GeneratedValue because we handle the generation manually in the @PrePersist method.
     */
    @Id
    private UUID id;

    /**
     * The name of the drug category.
     *
     * Constraints:
     * - Cannot be null (nullable = false).
     * - Must be unique (unique = true).
     * - Maximum length: 100 characters.
     *
     * Example values: "Αντιβιοτικά", "Παυσίπονα", "Συμπληρώματα".
     */
    @Column(nullable = false, unique = true, length = 100)
    private String name;

    /**
     * Lifecycle callback method executed before the entity is persisted (inserted into the database).
     *
     * If the `id` field is null (not manually set), this method assigns a new random UUID.
     * This ensures every DrugCategory will always have a unique ID.
     */
    @PrePersist
    void pre() {
        if (id == null) {
            id = UUID.randomUUID();
        }
    }

    /**
     * Default no-argument constructor.
     * Required by JPA for entity instantiation via reflection.
     */
    public DrugCategory() {}

    /**
     * Convenience constructor for creating a new DrugCategory with just a name.
     * The ID will be auto-generated during persistence.
     *
     * @param name The category name
     */
    public DrugCategory(String name) {
        this.name = name;
    }

    // --- Getters and Setters ---

    /**
     * @return the unique identifier (UUID) of this drug category
     */
    public UUID getId() {
        return id;
    }

    /**
     * Sets the unique identifier for this category.
     * Normally, this should not be called manually, as IDs are auto-generated.
     *
     * @param id the UUID to assign
     */
    public void setId(UUID id) {
        this.id = id;
    }

    /**
     * @return the name of this drug category
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the category name.
     * This must respect database constraints (unique and ≤ 100 chars).
     *
     * @param name the category name to assign
     */
    public void setName(String name) {
        this.name = name;
    }
}
