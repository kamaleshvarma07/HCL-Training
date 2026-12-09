-- Q01. Which customer has never ordered? Expected: Dia.
SELECT c.customer_id, c.customer_name
FROM customer c LEFT JOIN shop_order o ON o.customer_id = c.customer_id
WHERE o.order_id IS NULL
ORDER BY c.customer_id;

-- Q02. What is revenue per category? Expected: Kitchen 130, Office 180, Garden 0.
SELECT c.category_id, c.category_name, COALESCE(SUM(l.quantity * l.unit_price), 0.00) AS revenue
FROM product_category c
LEFT JOIN product p ON p.category_id = c.category_id
LEFT JOIN order_line l ON l.product_id = p.product_id
GROUP BY c.category_id, c.category_name
ORDER BY c.category_id;

-- Q03. Which categories average more than 44 per contributing order?
-- Sum each order's category lines first. Expected: Office 45.00.
SELECT c.category_name, ROUND(AVG(t.category_order_total), 2) AS average_order_value
FROM (
    SELECT p.category_id, l.order_id, SUM(l.quantity * l.unit_price) AS category_order_total
    FROM order_line l INNER JOIN product p ON p.product_id = l.product_id
    GROUP BY p.category_id, l.order_id
) t INNER JOIN product_category c ON c.category_id = t.category_id
GROUP BY c.category_id, c.category_name
HAVING AVG(t.category_order_total) > 44
ORDER BY c.category_id;

-- Q04. Who reports to whom? Expected: Felix/Eva, Gia/Eva, Hamid/Felix.
SELECT e.staff_name AS employee, m.staff_name AS manager
FROM staff e INNER JOIN staff m ON m.staff_id = e.manager_id
ORDER BY e.staff_id;

-- Q05. Which products and suppliers exist, including unmatched rows on both sides?
-- Expected pairs (product, supplier): NULL/3, 1/1, 2/1, 3/2, 4/NULL, 5/NULL.
SELECT p.product_id, p.product_name, s.supplier_id, s.supplier_name
FROM product p LEFT JOIN supplier s ON s.supplier_id = p.supplier_id
UNION ALL
SELECT p.product_id, p.product_name, s.supplier_id, s.supplier_name
FROM product p RIGHT JOIN supplier s ON s.supplier_id = p.supplier_id
WHERE p.product_id IS NULL
ORDER BY product_id, supplier_id;

-- Q06. How many orders did each customer place? Expected: 2, 1, 1, 0.
-- COUNT(*) includes the placeholder from the outer join. COUNT(o.order_id) skips it.
SELECT c.customer_name, COUNT(o.order_id) AS order_count, COUNT(*) AS joined_rows
FROM shop_order o RIGHT JOIN customer c ON c.customer_id = o.customer_id
GROUP BY c.customer_id, c.customer_name
ORDER BY c.customer_id;

-- Q07. What is the value of each February order? Expected totals: 120, 40, 130.
SELECT o.order_id, SUM(l.quantity * l.unit_price) AS order_total
FROM shop_order o INNER JOIN order_line l ON l.order_id = o.order_id
WHERE o.order_date >= '2026-02-01' AND o.order_date < '2026-03-01'
GROUP BY o.order_id
ORDER BY o.order_id;

-- Q08. Which products sold more than three units? Expected: Mug 4, Notebook 6.
SELECT p.product_name, SUM(l.quantity) AS units_sold
FROM product p INNER JOIN order_line l ON l.product_id = p.product_id
GROUP BY p.product_id, p.product_name
HAVING SUM(l.quantity) > 3
ORDER BY p.product_id;

-- Q09. How many products does each supplier carry? Expected counts: 2, 1, 0.
SELECT s.supplier_name, COUNT(p.product_id) AS product_count
FROM product p RIGHT JOIN supplier s ON s.supplier_id = p.supplier_id
GROUP BY s.supplier_id, s.supplier_name
ORDER BY s.supplier_id;

-- Q10. What is the overall average order value? Expected: 77.50.
SELECT ROUND(AVG(t.order_total), 2) AS average_order_value
FROM (
    SELECT order_id, SUM(quantity * unit_price) AS order_total
    FROM order_line
    GROUP BY order_id
) t;
