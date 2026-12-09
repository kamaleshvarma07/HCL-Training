-- Expected-failure inserts. Run individually or use Verify-Sql.ps1.

-- EXPECT 1062 customer_pk
INSERT INTO customer (customer_id, customer_name, email) VALUES (1, 'Practice customer', 'practice@example.test');

-- EXPECT 1048 customer_customer_id_required
INSERT INTO customer (customer_id, customer_name, email) VALUES (NULL, 'Practice customer', 'practice@example.test');

-- EXPECT 1048 customer_customer_name_required
INSERT INTO customer (customer_id, customer_name, email) VALUES (990021, NULL, 'practice@example.test');

-- EXPECT 1048 customer_email_required
INSERT INTO customer (customer_id, customer_name, email) VALUES (990021, 'Practice customer', NULL);

-- EXPECT 1062 uq_customer_email
INSERT INTO customer (customer_id, customer_name, email) VALUES (990021, 'Practice customer', 'anika@example.test');

-- EXPECT 1062 product_category_pk
INSERT INTO product_category (category_id, category_name) VALUES (1, 'Practice category');

-- EXPECT 1048 product_category_category_id_required
INSERT INTO product_category (category_id, category_name) VALUES (NULL, 'Practice category');

-- EXPECT 1048 product_category_category_name_required
INSERT INTO product_category (category_id, category_name) VALUES (990021, NULL);

-- EXPECT 1062 supplier_pk
INSERT INTO supplier (supplier_id, supplier_name) VALUES (1, 'Practice supplier');

-- EXPECT 1048 supplier_supplier_id_required
INSERT INTO supplier (supplier_id, supplier_name) VALUES (NULL, 'Practice supplier');

-- EXPECT 1048 supplier_supplier_name_required
INSERT INTO supplier (supplier_id, supplier_name) VALUES (990021, NULL);

-- EXPECT 1062 product_pk
INSERT INTO product (product_id, product_name, category_id, supplier_id) VALUES (1, 'Practice product', 1, 1);

-- EXPECT 1048 product_product_id_required
INSERT INTO product (product_id, product_name, category_id, supplier_id) VALUES (NULL, 'Practice product', 1, 1);

-- EXPECT 1048 product_product_name_required
INSERT INTO product (product_id, product_name, category_id, supplier_id) VALUES (990021, NULL, 1, 1);

-- EXPECT 1048 product_category_id_required
INSERT INTO product (product_id, product_name, category_id, supplier_id) VALUES (990021, 'Practice product', NULL, 1);

-- EXPECT 1452 fk_product_category
INSERT INTO product (product_id, product_name, category_id, supplier_id) VALUES (990021, 'Practice product', 880021, 1);

-- EXPECT 1452 fk_product_supplier
INSERT INTO product (product_id, product_name, category_id, supplier_id) VALUES (990021, 'Practice product', 1, 880021);

-- EXPECT 1062 shop_order_pk
INSERT INTO shop_order (order_id, customer_id, order_date) VALUES (1, 1, '2026-02-01');

-- EXPECT 1048 shop_order_order_id_required
INSERT INTO shop_order (order_id, customer_id, order_date) VALUES (NULL, 1, '2026-02-01');

-- EXPECT 1048 shop_order_customer_id_required
INSERT INTO shop_order (order_id, customer_id, order_date) VALUES (990021, NULL, '2026-02-01');

-- EXPECT 1048 shop_order_order_date_required
INSERT INTO shop_order (order_id, customer_id, order_date) VALUES (990021, 1, NULL);

-- EXPECT 1452 fk_order_customer
INSERT INTO shop_order (order_id, customer_id, order_date) VALUES (990021, 880021, '2026-02-01');

-- EXPECT 1062 order_line_pk
INSERT INTO order_line (order_id, product_id, quantity, unit_price) VALUES (1, 1, 1, 1);

-- EXPECT 1048 order_line_order_id_required
INSERT INTO order_line (order_id, product_id, quantity, unit_price) VALUES (NULL, 1, 1, 1);

-- EXPECT 1048 order_line_product_id_required
INSERT INTO order_line (order_id, product_id, quantity, unit_price) VALUES (2, NULL, 1, 1);

-- EXPECT 1048 order_line_quantity_required
INSERT INTO order_line (order_id, product_id, quantity, unit_price) VALUES (2, 1, NULL, 1);

-- EXPECT 1048 order_line_unit_price_required
INSERT INTO order_line (order_id, product_id, quantity, unit_price) VALUES (2, 1, 1, NULL);

-- EXPECT 1452 fk_line_order
INSERT INTO order_line (order_id, product_id, quantity, unit_price) VALUES (880021, 1, 1, 1);

-- EXPECT 1452 fk_line_product
INSERT INTO order_line (order_id, product_id, quantity, unit_price) VALUES (2, 880021, 1, 1);

-- EXPECT 3819 ck_line_quantity
INSERT INTO order_line (order_id, product_id, quantity, unit_price) VALUES (2, 1, 0, 1);

-- EXPECT 3819 ck_line_price
INSERT INTO order_line (order_id, product_id, quantity, unit_price) VALUES (2, 1, 1, -1);

-- EXPECT 1062 staff_pk
INSERT INTO staff (staff_id, staff_name, manager_id) VALUES (1, 'Practice employee', 1);

-- EXPECT 1048 staff_staff_id_required
INSERT INTO staff (staff_id, staff_name, manager_id) VALUES (NULL, 'Practice employee', 1);

-- EXPECT 1048 staff_staff_name_required
INSERT INTO staff (staff_id, staff_name, manager_id) VALUES (990021, NULL, 1);

-- EXPECT 1452 fk_staff_manager
INSERT INTO staff (staff_id, staff_name, manager_id) VALUES (990021, 'Practice employee', 880021);
