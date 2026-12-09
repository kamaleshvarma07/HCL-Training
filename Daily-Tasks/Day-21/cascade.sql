-- Disposable rows only. Expected counts: 1/1, followed by 0/0 after DELETE.
START TRANSACTION;
INSERT INTO supplier VALUES (990021, 'Disposable supplier');
INSERT INTO product VALUES (990021, 'Disposable product', 1, 990021);
INSERT INTO customer VALUES (990021, 'Disposable customer', 'day21@example.test');
INSERT INTO shop_order (order_id, customer_id) VALUES (990021, 990021);
SELECT order_date = CURRENT_DATE AS default_date_applied FROM shop_order WHERE order_id = 990021;
INSERT INTO order_line VALUES (990021, 990021, 2, 4.50);

SELECT (SELECT COUNT(*) FROM shop_order WHERE order_id = 990021) AS orders,
       (SELECT COUNT(*) FROM order_line WHERE order_id = 990021) AS line_count;
DELETE FROM shop_order WHERE order_id = 990021;
SELECT (SELECT COUNT(*) FROM shop_order WHERE order_id = 990021) AS orders,
       (SELECT COUNT(*) FROM order_line WHERE order_id = 990021) AS line_count;

-- SET NULL preserves the product and removes only its supplier reference.
DELETE FROM supplier WHERE supplier_id = 990021;
SELECT product_id, supplier_id FROM product WHERE product_id = 990021;
ROLLBACK;
SELECT COUNT(*) AS disposable_customers FROM customer WHERE customer_id = 990021;
