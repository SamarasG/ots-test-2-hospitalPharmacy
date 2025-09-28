package org.acme.hospitalPharmacy.repo;

import org.acme.hospitalPharmacy.model.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Repository interface for accessing and managing {@link StockMovement} entities.
 *
 * Extends Spring Data JPA’s {@link JpaRepository}, which provides:
 *  - save(StockMovement entity)
 *  - findById(UUID id)
 *  - findAll()
 *  - deleteById(UUID id)
 *  - count()
 *
 * Entity: {@link StockMovement}
 * Primary key type: {@link UUID}
 */
public interface StockMovementRepository extends JpaRepository<StockMovement, UUID> {

    /**
     * Finds stock movements for a specific medicine, filtered by type and date range.
     *
     * This query method is automatically implemented by Spring Data JPA
     * based on the method naming convention.
     *
     * Parameters:
     *  - medicine: the {@link Medicine} to filter by
     *  - type: {@link MovementType} (INBOUND or OUTBOUND)
     *  - from: start of the date range (inclusive)
     *  - to: end of the date range (inclusive)
     *
     * Example usage:
     * <pre>
     *   List<StockMovement> results = repo.findByMedicineAndTypeAndMovementDateBetween(
     *       medicine, MovementType.OUTBOUND,
     *       LocalDate.of(2025, 9, 1),
     *       LocalDate.of(2025, 9, 30)
     *   );
     * </pre>
     *
     * This would return all outbound movements for the given medicine
     * within September 2025.
     *
     * @param medicine the medicine to filter movements for
     * @param type the type of movement (INBOUND or OUTBOUND)
     * @param from start date (inclusive)
     * @param to end date (inclusive)
     * @return a list of matching stock movements
     */
    List<StockMovement> findByMedicineAndTypeAndMovementDateBetween(
            Medicine medicine, MovementType type, LocalDate from, LocalDate to
    );
}
