package org.acme.hospitalPharmacy.api;

import jakarta.validation.constraints.*;                  // Bean validation annotations
import org.acme.hospitalPharmacy.model.Medicine;         // Medicine entity
import org.acme.hospitalPharmacy.service.InventoryService; // Business logic service
import org.springframework.http.ResponseEntity;          // For HTTP responses
import org.springframework.web.bind.annotation.*;        // REST controller annotations

import java.math.BigDecimal;
import java.util.List;

/**
 * REST controller for managing medicines.
 *
 * Base path: /api/medicines
 *
 * Exposes two main endpoints:
 *  - GET  /api/medicines  → list all medicines
 *  - POST /api/medicines  → create a new medicine
 *
 * Delegates business logic to {@link InventoryService}.
 */
@RestController
@RequestMapping("/api/medicines")
public class MedicineController {

    private final InventoryService service;

    /**
     * Constructor-based dependency injection.
     *
     * @param service the InventoryService handling business logic
     */
    public MedicineController(InventoryService service) {
        this.service = service;
    }

    /**
     * DTO (Data Transfer Object) for creating a new medicine.
     * Declared as a record for immutability and compact syntax.
     *
     * Validation:
     *  - code: required (non-blank)
     *  - name: required (non-blank)
     *  - unitPrice: must be ≥ 0
     *  - categoryName: required (non-blank)
     *  - initialStock: must be ≥ 0
     */
    public static record CreateMedicineRequest(
            @NotBlank String code,
            @NotBlank String name,
            @PositiveOrZero BigDecimal unitPrice,
            @NotBlank String categoryName,
            @PositiveOrZero int initialStock
    ) {}

    /**
     * GET /api/medicines
     *
     * Returns the full list of medicines.
     * Uses {@link InventoryService#listAllMedicines()} to fetch results.
     *
     * Example request:
     *   GET http://localhost:8080/api/medicines
     *
     * Example response (200 OK):
     * [
     *   {
     *     "id": "10000000-0000-0000-0000-000000000001",
     *     "code": "ABX-001",
     *     "name": "Amoxicillin 500mg",
     *     "unitPrice": 3.40,
     *     "stock": 100,
     *     "category": { "id": "...", "name": "Αντιβιοτικά" }
     *   }
     * ]
     *
     * @return list of medicines
     */
    @GetMapping
    public List<Medicine> list() {
        return service.listAllMedicines();
    }

    /**
     * POST /api/medicines
     *
     * Creates a new medicine entry.
     * Delegates to {@link InventoryService#createMedicine}.
     *
     * Example request body:
     * {
     *   "code": "ABX-010",
     *   "name": "Doxycycline 100mg",
     *   "unitPrice": 3.80,
     *   "categoryName": "Αντιβιοτικά",
     *   "initialStock": 25
     * }
     *
     * Example response (201 Created):
     * {
     *   "id": "...",
     *   "code": "ABX-010",
     *   "name": "Doxycycline 100mg",
     *   "unitPrice": 3.80,
     *   "stock": 25,
     *   "category": { "id": "...", "name": "Αντιβιοτικά" }
     * }
     *
     * @param req the request payload containing medicine details
     * @return ResponseEntity with status 201 and the created Medicine
     */
    @PostMapping
    public ResponseEntity<Medicine> create(@RequestBody CreateMedicineRequest req) {
        Medicine m = service.createMedicine(
                req.code(), req.name(), req.unitPrice(), req.categoryName(), req.initialStock()
        );
        return ResponseEntity.status(201).body(m);
    }
}
