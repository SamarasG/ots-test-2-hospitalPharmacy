package org.acme.hospitalPharmacy.repo;

import org.acme.hospitalPharmacy.model.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for accessing and managing {@link Medicine} entities.
 *
 * This interface extends Spring Data JPA’s {@link JpaRepository}, which provides
 * standard CRUD operations and pagination support for the Medicine entity.
 *
 * Inherited examples:
 *  - save(Medicine entity)
 *  - findById(UUID id)
 *  - findAll()
 *  - deleteById(UUID id)
 *  - count()
 *
 * Entity: {@link Medicine}
 * Primary key type: {@link UUID}
 */
public interface MedicineRepository extends JpaRepository<Medicine, UUID> {

    /**
     * Finds a medicine by its unique business code.
     *
     * This uses Spring Data JPA's derived query method naming convention
     * to automatically generate the implementation.
     *
     * Example usage:
     *   findByCode("ABX-001") → Optional<Medicine>
     *
     * @param code the unique medicine code
     * @return an Optional containing the matching Medicine, or empty if not found
     */
    Optional<Medicine> findByCode(String code);

    /**
     * Checks whether a medicine exists with the given code.
     *
     * This is useful for validation (e.g., ensuring codes remain unique
     * before creating a new Medicine).
     *
     * Example usage:
     *   existsByCode("ABX-001") → true if a medicine already uses that code
     *
     * @param code the unique medicine code
     * @return true if a medicine with that code exists, false otherwise
     */
    boolean existsByCode(String code);
}
