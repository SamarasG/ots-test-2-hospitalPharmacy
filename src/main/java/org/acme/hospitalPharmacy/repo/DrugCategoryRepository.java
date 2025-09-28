package org.acme.hospitalPharmacy.repo;

import org.acme.hospitalPharmacy.model.DrugCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for accessing and managing {@link DrugCategory} entities.
 *
 * This interface extends Spring Data JPA’s {@link JpaRepository}, which provides
 * standard CRUD operations and query support for the DrugCategory entity.
 *
 * Inherits methods such as:
 *  - save(DrugCategory entity)
 *  - findById(UUID id)
 *  - findAll()
 *  - deleteById(UUID id)
 *  - count()
 *
 * Additionally, it defines a custom query method to search categories by name.
 *
 * Entity: {@link DrugCategory}
 * Primary key type: {@link UUID}
 */
public interface DrugCategoryRepository extends JpaRepository<DrugCategory, UUID> {

    /**
     * Custom finder method for locating a drug category by its name, case-insensitive.
     *
     * Spring Data JPA automatically generates the implementation at runtime
     * based on the method name convention.
     *
     * Example:
     *   findByNameIgnoreCase("αντιβιοτικά") → Optional<DrugCategory>
     *
     * @param name the category name to search for
     * @return an Optional containing the matching DrugCategory, or empty if not found
     */
    Optional<DrugCategory> findByNameIgnoreCase(String name);
}
