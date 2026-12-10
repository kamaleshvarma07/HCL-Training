-- Session-local synthetic fixtures for the Day 23 Daily Task.
CREATE TEMPORARY TABLE shop_customer (customer_id INT PRIMARY KEY, customer_name VARCHAR(20));
CREATE TEMPORARY TABLE shop_order (
    order_id INT PRIMARY KEY, customer_id INT NOT NULL, status VARCHAR(12), amount DECIMAL(12,2)
);
CREATE TEMPORARY TABLE shop_line (order_id INT, line_no INT, PRIMARY KEY (order_id, line_no));

INSERT INTO shop_customer VALUES (1, 'Ada'), (2, 'Ben'), (3, 'Cy'), (4, 'Drew'), (5, 'Eve');
INSERT INTO shop_order VALUES
    (1, 1, 'PAID', 0.10), (2, 1, 'PAID', 0.20), (3, 1, 'PENDING', 9.00),
    (4, 2, 'PAID', 10.00), (5, 3, 'CANCELLED', 50.00),
    (6, 4, 'PAID', 6.00), (7, 4, 'PAID', 4.01);
INSERT INTO shop_line VALUES (1, 1), (1, 2), (3, 1), (4, 1), (5, 1), (6, 1);

-- D4. Keep customers without matching paid orders.
SELECT c.customer_id, c.customer_name, COALESCE(SUM(o.amount), 0.00) AS paid_total
FROM shop_customer c
LEFT JOIN shop_order o ON o.customer_id = c.customer_id AND o.status = 'PAID'
GROUP BY c.customer_id, c.customer_name
ORDER BY c.customer_id;

-- D5. Apply the threshold to each aggregate total.
SELECT o.customer_id, SUM(o.amount) AS paid_total
FROM shop_order o
WHERE o.status = 'PAID'
GROUP BY o.customer_id
HAVING SUM(o.amount) > 10.00
ORDER BY o.customer_id;

-- D6. Count orders with lines once even when they have multiple lines.
SELECT c.customer_id, COUNT(DISTINCT l.order_id) AS paid_orders_with_lines
FROM shop_customer c
LEFT JOIN shop_order o ON o.customer_id = c.customer_id AND o.status = 'PAID'
LEFT JOIN shop_line l ON l.order_id = o.order_id
GROUP BY c.customer_id
ORDER BY c.customer_id;
