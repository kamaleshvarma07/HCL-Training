-- Apply once to the Day 20 e-commerce schema.
ALTER TABLE customer
    ADD CONSTRAINT uq_customer_email UNIQUE (email);

ALTER TABLE product
    ADD CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES product_category (category_id) ON DELETE RESTRICT,
    ADD CONSTRAINT fk_product_supplier FOREIGN KEY (supplier_id) REFERENCES supplier (supplier_id) ON DELETE SET NULL;

ALTER TABLE shop_order
    ALTER COLUMN order_date SET DEFAULT (CURRENT_DATE),
    ADD CONSTRAINT fk_order_customer FOREIGN KEY (customer_id) REFERENCES customer (customer_id) ON DELETE RESTRICT;

ALTER TABLE order_line
    ADD CONSTRAINT fk_line_order FOREIGN KEY (order_id) REFERENCES shop_order (order_id) ON DELETE CASCADE,
    ADD CONSTRAINT fk_line_product FOREIGN KEY (product_id) REFERENCES product (product_id) ON DELETE RESTRICT,
    ADD CONSTRAINT ck_line_quantity CHECK (quantity > 0),
    ADD CONSTRAINT ck_line_price CHECK (unit_price >= 0);

ALTER TABLE staff
    ADD CONSTRAINT fk_staff_manager FOREIGN KEY (manager_id) REFERENCES staff (staff_id) ON DELETE RESTRICT;

-- Compare the same query while the customer FK index is the only option,
-- then after adding the customer/date composite index.
SELECT 'SHOP BEFORE COMPOSITE INDEX' AS phase;
EXPLAIN SELECT order_id, order_date
FROM shop_order
WHERE customer_id = 1 AND order_date >= '2026-02-01' AND order_date < '2026-03-01'
ORDER BY order_date, order_id;

CREATE INDEX ix_order_customer_date ON shop_order (customer_id, order_date);

SELECT 'SHOP AFTER COMPOSITE INDEX' AS phase;
EXPLAIN SELECT order_id, order_date
FROM shop_order
WHERE customer_id = 1 AND order_date >= '2026-02-01' AND order_date < '2026-03-01'
ORDER BY order_date, order_id;

CREATE VIEW v_shop_order_totals AS
SELECT o.order_id, o.customer_id, o.order_date,
       COALESCE(SUM(l.quantity * l.unit_price), 0.00) AS order_total
FROM shop_order o LEFT JOIN order_line l ON l.order_id = o.order_id
GROUP BY o.order_id, o.customer_id, o.order_date;

SELECT * FROM v_shop_order_totals ORDER BY order_id;
