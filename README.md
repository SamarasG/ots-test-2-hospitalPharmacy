# 💊 pharmacy-root

This project uses **Quarkus**, the *Supersonic Subatomic Java Framework*.

👉 Learn more: [https://quarkus.io/](https://quarkus.io/)

---

## 🚀 Running the application in dev mode

You can run your application in **dev mode** (with live coding) using:

```bash
./mvnw quarkus:dev
```

🔗 Dev UI available at: [http://localhost:8080/q/dev/](http://localhost:8080/q/dev/)

---

## 📦 Packaging and running

Build the application:

```bash
./mvnw package
```

This produces **`quarkus-run.jar`** in `target/quarkus-app/`.

Run it:

```bash
java -jar target/quarkus-app/quarkus-run.jar
```

Build an über-jar:

```bash
./mvnw package -Dquarkus.package.jar.type=uber-jar
```

Run the über-jar:

```bash
java -jar target/*-runner.jar
```

---

## ⚡ Native executable

Build natively:

```bash
./mvnw package -Dnative
```

Build with container (if no GraalVM installed):

```bash
./mvnw package -Dnative -Dquarkus.native.container-build=true
```

Run:

```bash
./target/pharmacy-root-1.0.0-SNAPSHOT-runner
```

More info: [Quarkus Maven tooling guide](https://quarkus.io/guides/maven-tooling)

---

## 📦 Requirements

- Java 17+
- Maven 3.8+

---

## 📚 Architecture

- `api/MedicineController` — REST for listing/creating medicines
- `api/MovementController` — REST for inbound/outbound movements + queries
- `service/InventoryService` — business rules & stock updates
- `model/*` — JPA entities (`DrugCategory`, `Medicine`, `StockMovement`, `MovementType`)
- `repository/*` — JPA repositories

---

## 🔐 Key rules

- `Medicine.code` is unique
- `categoryName` must exist to create a medicine
- Inbound quantities: positive
- Outbound quantities: positive and ≤ current stock
- Dates required for all movements

---

## ▶️ Quick start

Start dev mode:

```bash
./mvnw quarkus:dev
```

Base URL: [http://localhost:8080](http://localhost:8080)

---

## 🛣 Endpoints

| Method | Path                                                                 | Purpose                                         |
|--------|----------------------------------------------------------------------|-------------------------------------------------|
| GET    | `/api/medicines`                                                     | List all medicines                              |
| POST   | `/api/medicines`                                                     | Create a new medicine                           |
| POST   | `/api/movements/inbound`                                             | Register inbound stock (increase)               |
| POST   | `/api/movements/outbound`                                            | Register outbound stock (decrease)              |
| GET    | `/api/movements/outbound?medicineCode=...&from=YYYY-MM-DD&to=YYYY-MM-DD` | List outbound movements for a medicine in range |

---

## 📦 Payload shapes (JSON)

```jsonc
// POST /api/medicines
{
  "code": "ABX-010",
  "name": "Doxycycline 100mg",
  "unitPrice": 3.80,
  "categoryName": "Αντιβιοτικά",
  "initialStock": 25
}
```

```jsonc
// POST /api/movements/inbound
{
  "medicineCode": "ABX-010",
  "quantity": 10,
  "date": "2025-09-15"
}
```

```jsonc
// POST /api/movements/outbound
{
  "medicineCode": "ABX-010",
  "quantity": 5,
  "date": "2025-09-20",
  "recipient": "Ward A"
}
```

---

## 🧪 Examples

### cURL

✅ Success:

```bash
curl -X POST http://localhost:8080/api/medicines   -H "Content-Type: application/json"   -d '{
    "code": "ABX-010",
    "name": "Doxycycline 100mg",
    "unitPrice": 3.80,
    "categoryName": "Αντιβιοτικά",
    "initialStock": 25
  }'
```

❌ Fail (duplicate code):

```bash
curl -X POST http://localhost:8080/api/medicines   -H "Content-Type: application/json"   -d '{
    "code": "ABX-002",
    "name": "Duplicate",
    "unitPrice": 1.00,
    "categoryName": "Αντιβιοτικά",
    "initialStock": 1
  }'
```

❌ Fail (category not found):

```bash
curl -X POST http://localhost:8080/api/medicines   -H "Content-Type: application/json"   -d '{
    "code": "NEW-001",
    "name": "Imaginary 5mg",
    "unitPrice": 2.50,
    "categoryName": "ΔενΥπάρχει",
    "initialStock": 10
  }'
```

---

### PowerShell equivalents

✅ Success:

```powershell
iwr http://localhost:8080/api/medicines `
  -Method Post `
  -ContentType 'application/json' `
  -Body '{"code":"ABX-011","name":"Levofloxacin 500mg","unitPrice":4.20,"categoryName":"Αντιβιοτικά","initialStock":30}' `
  -Proxy $null
```

❌ Fail (duplicate code):

```powershell
iwr http://localhost:8080/api/medicines `
  -Method Post `
  -ContentType 'application/json' `
  -Body '{"code":"ABX-002","name":"Duplicate","unitPrice":1.00,"categoryName":"Αντιβιοτικά","initialStock":1}' `
  -Proxy $null
```

---

## 🧱 Stock consistency rules

- Initial stock comes from seed or medicine creation
- Inbound increases stock
- Outbound decreases stock
- `InventoryService` ensures:
    - Medicine exists
    - Quantities > 0
    - Outbound never makes stock negative

---

## 🗂 Project layout

```
org.acme.hospitalPharmacy
├─ api
│  ├─ MedicineController.java
│  └─ MovementController.java
├─ service
│  └─ InventoryService.java
├─ model
│  ├─ DrugCategory.java
│  ├─ Medicine.java
│  ├─ StockMovement.java
│  └─ MovementType.java
└─ repository
   ├─ DrugCategoryRepository.java
   ├─ MedicineRepository.java
   └─ StockMovementRepository.java
```

---

## 🗄️ Database schema & seed

```sql
-- schema
CREATE TABLE drug_category (
  id UUID PRIMARY KEY,
  name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE medicine (
  id UUID PRIMARY KEY,
  code VARCHAR(50) NOT NULL UNIQUE,
  name VARCHAR(200) NOT NULL,
  unit_price NUMERIC(12,2) NOT NULL CHECK (unit_price >= 0),
  stock INT NOT NULL CHECK (stock >= 0),
  category_id UUID NOT NULL REFERENCES drug_category(id)
);

CREATE TABLE stock_movement (
  id UUID PRIMARY KEY,
  type VARCHAR(16) NOT NULL CHECK (type IN ('INBOUND','OUTBOUND')),
  medicine_id UUID NOT NULL REFERENCES medicine(id),
  quantity INT NOT NULL CHECK (quantity > 0),
  movement_date DATE NOT NULL,
  recipient VARCHAR(200)
);

-- seed
INSERT INTO drug_category (id, name) VALUES
  ('00000000-0000-0000-0000-000000000001','Αντιβιοτικά'),
  ('00000000-0000-0000-0000-000000000002','Παυσίπονα'),
  ('00000000-0000-0000-0000-000000000003','Συμπληρώματα');
```

(… full seed values omitted here for brevity …)

---

## 🧭 Diagrams (PlantUML)

### Entity-Relationship Diagram

```plantuml
@startuml
top to bottom direction
skinparam linetype ortho
skinparam rectangle {
  BackgroundColor White
  BorderColor Black
}

entity "drug_category" as DrugCategory {
  * id : UUID <<PK>>
  --
  name : VARCHAR(100) <<UNIQUE, NOT NULL>>
}

entity "medicine" as Medicine {
  * id : UUID <<PK>>
  --
  code : VARCHAR(50) <<UNIQUE, NOT NULL>>
  name : VARCHAR(200) <<NOT NULL>>
  unit_price : NUMERIC(12,2) <<CHECK >= 0>>
  stock : INT <<CHECK >= 0>>
  category_id : UUID <<FK -> drug_category.id>>
}

entity "stock_movement" as StockMovement {
  * id : UUID <<PK>>
  --
  type : VARCHAR(16) <<IN ('INBOUND','OUTBOUND')>>
  medicine_id : UUID <<FK -> medicine.id>>
  quantity : INT <<CHECK > 0>>
  movement_date : DATE <<NOT NULL>>
  recipient : VARCHAR(200)
}

DrugCategory ||--o{ Medicine : "1..*"
Medicine ||--o{ StockMovement : "1..*"
@enduml
```

### Class diagram

```plantuml
@startuml
top to bottom direction
skinparam linetype ortho

package "api" {
  class MedicineController {
    +list() : List<Medicine>
    +create(req: CreateMedicineRequest) : ResponseEntity<Medicine>
  }

  class MovementController {
    +inbound(req: InboundRequest) : StockMovement
    +outbound(req: OutboundRequest) : StockMovement
    +listOutbound(medicineCode: String, from: LocalDate, to: LocalDate) : List<StockMovement>
  }
}

package "service" {
  class InventoryService {
    +listAllMedicines() : List<Medicine>
    +createMedicine(code: String, name: String, unitPrice: BigDecimal, categoryName: String, initialStock: int) : Medicine
    +registerInbound(medicineCode: String, quantity: int, date: LocalDate) : StockMovement
    +registerOutbound(medicineCode: String, quantity: int, date: LocalDate, recipient: String) : StockMovement
    +listOutbound(medicineCode: String, from: LocalDate, to: LocalDate) : List<StockMovement>
  }
}

package "model" {
  class DrugCategory
  class Medicine
  class StockMovement
  enum MovementType { INBOUND; OUTBOUND }
}

MedicineController --> InventoryService
MovementController --> InventoryService
InventoryService --> Medicine
InventoryService --> DrugCategory
InventoryService --> StockMovement
@enduml
```

---

## ⚠️ Error handling

- Validation errors → HTTP 4xx
- Duplicate code → HTTP 4xx (conflict)
- Unknown category/medicine → HTTP 4xx (not found)
- Outbound exceeding stock → HTTP 4xx
- Success create → HTTP 201 + JSON

---

## ✅ Health check

- `GET /api/medicines` → returns seeded list
- Inbound/outbound adjust stock accordingly  
