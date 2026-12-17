CREATE INDEX idx_products_user_name_active ON products (user_id, lower(name), id) WHERE deleted_at IS NULL;
CREATE INDEX idx_customers_user_name ON customers (user_id, lower(name), id);
CREATE INDEX idx_sales_user_date ON sales (user_id, sale_date DESC, id DESC);
CREATE INDEX idx_bills_user_due_date ON bills (user_id, due_date, id DESC);
CREATE INDEX idx_prices_product_latest ON prices (product_id, created_at DESC, id DESC);
