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
