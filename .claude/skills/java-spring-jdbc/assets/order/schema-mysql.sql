CREATE TABLE IF NOT EXISTS orders (
  id INTEGER NOT NULL AUTO_INCREMENT PRIMARY KEY,
  description VARCHAR(80) NOT NULL,
  total_amount DECIMAL(12, 2) NOT NULL,
  CONSTRAINT orders_description_not_blank CHECK (CHAR_LENGTH(TRIM(description)) > 0),
  CONSTRAINT orders_total_positive CHECK (total_amount > 0)
) ENGINE=InnoDB;
