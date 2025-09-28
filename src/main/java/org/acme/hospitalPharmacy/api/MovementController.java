package org.acme.hospitalPharmacy.api;

import jakarta.validation.constraints.*;                  // Validation annotations
import org.acme.hospitalPharmacy.model.StockMovement;    // Entity for stock movements
import org.acme.hospitalPharmacy.service.InventoryService; // Business logic service
import org.springframework.web.bind.annotation.*;        // REST annotations

import java.time.LocalDate;
import java.util.List;

/**
 * REST controller for managing stock movements (inbound and outbound).
 *
 * Base path: /api/movements
 *
 * Endpoints:
 *  - POST /api/movements/inbound   → register inbound stock
 *  - POST /api/movements/outbound  → register outbound stock
 *  - GET  /api/movements/outbound  → list outbound stock movements in a date range
 *
 * Delegates business logic to {@link InventoryService}.
 */
@RestController
@RequestMapping("/api/movements")
public class MovementController {

    private final InventoryService service;

    /**
     * Constructor injection of the InventoryService.
     */
    public MovementController(InventoryService service) {
        this.service = service;
    }

    /**
     * DTO for inbound stock movement requests.
     *
     * Validation:
     *  - medicineCode: required (non-blank)
     *  - quantity: must be > 0
     *  - date: required (not null)
     */
    public static record InboundRequest(
            @NotBlank String medicineCode,
            @Positive int quantity,
            @NotNull LocalDate date
    ) {}

    /**
     * DTO for outbound stock movement requests.
     *
     * Validation:
     *  - medicineCode: required (non-blank)
     *  - quantity: must be > 0
     *  - date: required (not null)
     *  - recipient: optional (can be null)
     */
    public static record OutboundRequest(
            @NotBlank String medicineCode,
            @Positive int quantity,
            @NotNull LocalDate date,
            String recipient
    ) {}

    /**
     * POST /api/movements/inbound
     *
     * Registers an inbound stock movement (stock increase).
     *
     * Example request body:
     * {
     *   "medicineCode": "ABX-010",
     *   "quantity": 10,
     *   "date": "2025-09-15"
     * }
     *
     * Example response (200 OK):
     * {
     *   "id": "...",
     *   "type": "INBOUND",
     *   "medicine": { ... },
     *   "quantity": 10,
     *   "movementDate": "2025-09-15",
     *   "recipient": null
     * }
     *
     * @param req inbound request payload
     * @return the created StockMovement
     */
    @PostMapping("/inbound")
    public StockMovement inbound(@RequestBody InboundRequest req) {
        return service.registerInbound(req.medicineCode(), req.quantity(), req.date());
    }

    /**
     * POST /api/movements/outbound
     *
     * Registers an outbound stock movement (stock decrease).
     *
     * Example request body:
     * {
     *   "medicineCode": "ABX-010",
     *   "quantity": 5,
     *   "date": "2025-09-20",
     *   "recipient": "Ward A"
     * }
     *
     * Example response (200 OK):
     * {
     *   "id": "...",
     *   "type": "OUTBOUND",
     *   "medicine": { ... },
     *   "quantity": 5,
     *   "movementDate": "2025-09-20",
     *   "recipient": "Ward A"
     * }
     *
     * @param req outbound request payload
     * @return the created StockMovement
     */
    @PostMapping("/outbound")
    public StockMovement outbound(@RequestBody OutboundRequest req) {
        return service.registerOutbound(req.medicineCode(), req.quantity(), req.date(), req.recipient());
    }

    /**
     * GET /api/movements/outbound
     *
     * Lists outbound movements for a given medicine within a date range.
     *
     * Example request:
     *   GET http://localhost:8080/api/movements/outbound?medicineCode=ABX-010&from=2025-09-01&to=2025-09-30
     *
     * Example response (200 OK):
     * [
     *   {
     *     "id": "...",
     *     "type": "OUTBOUND",
     *     "medicine": { ... },
     *     "quantity": 5,
     *     "movementDate": "2025-09-20",
     *     "recipient": "Ward A"
     *   }
     * ]
     *
     * @param medicineCode business code of the medicine
     * @param from start date (inclusive)
     * @param to end date (inclusive)
     * @return list of outbound StockMovement records
     */
    @GetMapping("/outbound")
    public List<StockMovement> listOutbound(@RequestParam String medicineCode,
                                            @RequestParam LocalDate from,
                                            @RequestParam LocalDate to) {
        return service.listOutbound(medicineCode, from, to);
    }
}
