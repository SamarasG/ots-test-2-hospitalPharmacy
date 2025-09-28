package org.acme.hospitalPharmacy.service;

import jakarta.transaction.Transactional;               // For transactional boundaries
import org.acme.hospitalPharmacy.model.*;             // Model entities
import org.acme.hospitalPharmacy.repo.*;              // Repository interfaces
import org.springframework.stereotype.Service;        // Marks this class as a Spring service component

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * InventoryService contains the business logic for managing medicines,
 * categories, and stock movements.
 *
 * Responsibilities:
 *  - Creating medicines (with validation and optional initial stock).
 *  - Registering inbound (increase) and outbound (decrease) stock movements.
 *  - Listing medicines.
 *  - Querying outbound movements in a date range.
 *
 * It coordinates persistence by calling the repositories and enforces
 * business rules (unique codes, stock validation, etc.).
 */
@Service
public class InventoryService {

    private final MedicineRepository medicines;
    private final DrugCategoryRepository categories;
    private final StockMovementRepository movements;

    /**
     * Constructor injection ensures dependencies are provided
     * by Spring at runtime.
     */
    public InventoryService(MedicineRepository medicines,
                            DrugCategoryRepository categories,
                            StockMovementRepository movements) {
        this.medicines = medicines;
        this.categories = categories;
        this.movements = movements;
    }

    /**
     * Creates a new medicine record in the system.
     *
     * Steps:
     *  1. Validate inputs (code, name, unit price, initial stock).
     *  2. Check if the code already exists (must be unique).
     *  3. Look up category by name (case-insensitive), or create it if not found.
     *  4. Save the medicine with initial stock = 0.
     *  5. If initialStock > 0, call registerInbound to add stock and log a movement.
     *
     * @param code unique medicine code
     * @param name descriptive name
     * @param unitPrice non-negative price
     * @param categoryName category (created if missing)
     * @param initialStock starting stock (≥ 0)
     * @return the created Medicine entity
     */
    @Transactional
    public Medicine createMedicine(String code, String name, BigDecimal unitPrice, String categoryName, int initialStock){
        if (code == null || code.isBlank()) throw new IllegalArgumentException("code required");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name required");
        if (unitPrice == null || unitPrice.signum() < 0) throw new IllegalArgumentException("unitPrice >= 0");
        if (initialStock < 0) throw new IllegalArgumentException("initialStock >= 0");
        if (medicines.existsByCode(code)) throw new IllegalStateException("Duplicate medicine code: " + code);

        // Find or create category
        DrugCategory category = categories.findByNameIgnoreCase(categoryName)
                .orElseGet(() -> categories.save(new DrugCategory(categoryName)));

        // Save the medicine (with stock=0 first)
        Medicine m = medicines.save(new Medicine(code, name, unitPrice, 0, category));

        // If requested, register inbound to set initial stock
        if (initialStock > 0) registerInbound(code, initialStock, LocalDate.now());

        return m;
    }

    /**
     * Lists all medicines currently in the system.
     *
     * @return list of medicines
     */
    public List<Medicine> listAllMedicines() {
        return medicines.findAll();
    }

    /**
     * Registers an inbound movement (increase stock).
     *
     * Steps:
     *  1. Validate quantity and date.
     *  2. Look up medicine by code.
     *  3. Increase stock on the medicine entity.
     *  4. Save the medicine.
     *  5. Save and return the StockMovement.
     *
     * @param medicineCode business code of the medicine
     * @param qty quantity to add (>0)
     * @param date movement date (defaults to today if null)
     * @return the created StockMovement
     */
    @Transactional
    public StockMovement registerInbound(String medicineCode, int qty, LocalDate date){
        if (qty <= 0) throw new IllegalArgumentException("quantity must be > 0");
        if (date == null) date = LocalDate.now();

        Medicine med = medicines.findByCode(medicineCode)
                .orElseThrow(() -> new IllegalArgumentException("Medicine not found: " + medicineCode));

        med.increaseStock(qty);
        medicines.save(med);

        return movements.save(new StockMovement(MovementType.INBOUND, med, qty, date, null));
    }

    /**
     * Registers an outbound movement (decrease stock).
     *
     * Steps:
     *  1. Validate quantity and date.
     *  2. Look up medicine by code.
     *  3. Decrease stock on the medicine entity (throws if insufficient stock).
     *  4. Save the medicine.
     *  5. Save and return the StockMovement.
     *
     * @param medicineCode business code of the medicine
     * @param qty quantity to remove (>0, ≤ current stock)
     * @param date movement date (defaults to today if null)
     * @param recipient optional recipient (ward, patient, department)
     * @return the created StockMovement
     */
    @Transactional
    public StockMovement registerOutbound(String medicineCode, int qty, LocalDate date, String recipient){
        if (qty <= 0) throw new IllegalArgumentException("quantity must be > 0");
        if (date == null) date = LocalDate.now();

        Medicine med = medicines.findByCode(medicineCode)
                .orElseThrow(() -> new IllegalArgumentException("Medicine not found: " + medicineCode));

        med.decreaseStock(qty);
        medicines.save(med);

        return movements.save(new StockMovement(MovementType.OUTBOUND, med, qty, date, recipient));
    }

    /**
     * Lists outbound movements for a given medicine within a date range.
     *
     * Steps:
     *  1. Validate input dates (non-null, to >= from).
     *  2. Look up medicine by code.
     *  3. Query the repository for outbound movements in the date range.
     *
     * @param medicineCode business code of the medicine
     * @param from start date (inclusive)
     * @param to end date (inclusive, must not be before from)
     * @return list of outbound StockMovement entries
     */
    public List<StockMovement> listOutbound(String medicineCode, LocalDate from, LocalDate to){
        if (from == null || to == null) throw new IllegalArgumentException("from/to required");
        if (to.isBefore(from)) throw new IllegalArgumentException("'to' must be >= 'from'");

        Medicine med = medicines.findByCode(medicineCode)
                .orElseThrow(() -> new IllegalArgumentException("Medicine not found: " + medicineCode));

        return movements.findByMedicineAndTypeAndMovementDateBetween(med, MovementType.OUTBOUND, from, to);
    }
}
