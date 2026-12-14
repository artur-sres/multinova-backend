ALTER TABLE customer_payments ADD COLUMN sale_id BIGINT REFERENCES sales(id);
CREATE UNIQUE INDEX customer_payments_sale_id_unique ON customer_payments(sale_id) WHERE sale_id IS NOT NULL;
