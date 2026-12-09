-- Select a new, empty training schema before running.
CREATE TABLE departments (
    department_id INT PRIMARY KEY,
    department_name VARCHAR(60) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE employees (
    employee_id INT PRIMARY KEY,
    employee_name VARCHAR(100) NOT NULL,
    department_id INT NOT NULL,
    salary DECIMAL(12,2) NOT NULL,
    hire_date DATE NOT NULL,
    bonus DECIMAL(12,2),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    recorded_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (department_id) REFERENCES departments (department_id)
) ENGINE=InnoDB;

INSERT INTO departments VALUES
    (1, 'Engineering'), (2, 'Finance'), (3, 'Sales'), (4, 'Operations'), (5, 'Support');

INSERT INTO employees (employee_id, employee_name, department_id, salary, hire_date, bonus, is_active) VALUES
    (1, 'Aarav Mehta', 1, 37500, '2024-01-15', 540, TRUE),
    (2, 'Aditi Rao', 2, 40000, '2025-02-15', 580, TRUE),
    (3, 'Akash Patel', 3, 42500, '2026-03-15', 620, TRUE),
    (4, 'Ananya Sen', 4, 45000, '2023-04-15', NULL, TRUE),
    (5, 'Arjun Nair', 5, 47500, '2024-05-15', 700, TRUE),
    (6, 'Asha Iyer', 1, 50000, '2025-06-15', 740, TRUE),
    (7, 'Bina Das', 2, 52500, '2026-07-15', 780, FALSE),
    (8, 'Chirag Shah', 3, 55000, '2023-08-15', NULL, TRUE),
    (9, 'Devika Joshi', 4, 57500, '2024-09-15', 860, TRUE),
    (10, 'Farah Khan', 5, 60000, '2025-10-15', 900, TRUE),
    (11, 'Gauri Menon', 1, 62500, '2026-11-15', 940, TRUE),
    (12, 'Hari Gupta', 2, 65000, '2023-12-15', NULL, TRUE),
    (13, 'Ina Roy', 3, 67500, '2024-01-15', 1020, TRUE),
    (14, 'Jai Kapoor', 4, 70000, '2025-02-15', 1060, FALSE),
    (15, 'Kavya Pillai', 5, 72500, '2026-03-15', 1100, TRUE),
    (16, 'Leena Bose', 1, 75000, '2023-04-15', NULL, TRUE),
    (17, 'Manav Sethi', 2, 77500, '2024-05-15', 1180, TRUE),
    (18, 'Neha Reddy', 3, 80000, '2025-06-15', 1220, TRUE),
    (19, 'Om Desai', 4, 82500, '2026-07-15', 1260, TRUE),
    (20, 'Priya Bhat', 5, 85000, '2023-08-15', NULL, TRUE),
    (21, 'Ravi Sinha', 1, 87500, '2024-09-15', 1340, FALSE),
    (22, 'Sara Ali', 2, 90000, '2025-10-15', 1380, TRUE),
    (23, 'Tara Gill', 3, 92500, '2026-11-15', 1420, TRUE),
    (24, 'Uma Jain', 4, 95000, '2023-12-15', NULL, TRUE),
    (25, 'Varun Dutt', 5, 97500, '2024-01-15', 1500, TRUE),
    (26, 'Yash Sood', 1, 100000, '2025-02-15', 1540, TRUE),
    (27, 'Zoya Sheikh', 2, 102500, '2026-03-15', 1580, TRUE),
    (28, 'Ishaan Malik', 3, 105000, '2023-04-15', NULL, FALSE),
    (29, 'Rhea Verma', 4, 107500, '2024-05-15', 1660, TRUE),
    (30, 'Mira Thomas', 5, 110000, '2025-06-15', 1700, TRUE);

-- Q01. Who earns between 60000 and 75000 inclusive? Expected IDs: 10-16.
SELECT employee_id, employee_name, department_id, salary, hire_date, bonus, is_active
FROM employees
WHERE salary BETWEEN 60000 AND 75000
ORDER BY employee_id;

-- Q02. Whose name starts with A? Expected IDs: 1-6.
SELECT employee_id, employee_name, department_id, salary, hire_date, bonus, is_active
FROM employees
WHERE employee_name LIKE 'A%'
ORDER BY employee_id;

-- Q03. Who works in Engineering or Finance? Expected IDs: 1,2,6,7,11,12,16,17,21,22,26,27.
SELECT employee_id, employee_name, department_id, salary, hire_date, bonus, is_active
FROM employees
WHERE department_id IN (1, 2)
ORDER BY employee_id;

-- Q04. Who has no recorded bonus? Expected IDs: 4,8,12,16,20,24,28.
SELECT employee_id, employee_name, department_id, salary, hire_date, bonus, is_active
FROM employees
WHERE bonus IS NULL
ORDER BY employee_id;

-- Q05. Who has a recorded bonus in Sales? Expected IDs: 3,13,18,23.
SELECT employee_id, employee_name, department_id, salary, hire_date, bonus, is_active
FROM employees
WHERE bonus IS NOT NULL AND department_id = 3
ORDER BY employee_id;

-- Q06. Who are the three highest paid employees? Expected IDs: 30,29,28.
SELECT employee_id, employee_name, department_id, salary, hire_date, bonus, is_active
FROM employees
ORDER BY salary DESC, employee_id
LIMIT 3;

-- Q07. Who joined in 2025? Expected IDs: 2,14,26,6,18,30,10,22.
SELECT employee_id, employee_name, department_id, salary, hire_date, bonus, is_active
FROM employees
WHERE hire_date >= '2025-01-01' AND hire_date < '2026-01-01'
ORDER BY hire_date, employee_id;

-- Q08. Which employees are inactive? Expected IDs: 7,14,21,28.
SELECT employee_id, employee_name, department_id, salary, hire_date, bonus, is_active
FROM employees
WHERE is_active = FALSE
ORDER BY employee_id;

-- Q09. Who earns less than 45000? Expected IDs: 1-3.
SELECT employee_id, employee_name, department_id, salary, hire_date, bonus, is_active
FROM employees
WHERE salary < 45000
ORDER BY salary, employee_id;

-- Q10. What are the first four employee names alphabetically? Expected IDs: 1,2,3,4.
SELECT employee_id, employee_name, department_id, salary, hire_date, bonus, is_active
FROM employees
ORDER BY employee_name, employee_id
LIMIT 4;

-- Q11. Who earns at least 90000 and is active? Expected IDs: 30,29,27,26,25,24,23,22.
SELECT employee_id, employee_name, department_id, salary, hire_date, bonus, is_active
FROM employees
WHERE salary >= 90000 AND is_active = TRUE
ORDER BY salary DESC, employee_id;

-- Q12. Whose last name is Shah? Expected IDs: 8.
SELECT employee_id, employee_name, department_id, salary, hire_date, bonus, is_active
FROM employees
WHERE employee_name LIKE '% Shah'
ORDER BY employee_id;

-- Scope each write to a primary key. Rollback restores both affected rows.
START TRANSACTION;
UPDATE employees SET salary = salary + 500 WHERE employee_id = 1;
DELETE FROM employees WHERE employee_id = 30;
SELECT employee_id, salary FROM employees WHERE employee_id IN (1, 30);
-- Expected before rollback: only employee 1 at 38000.00.
ROLLBACK;
SELECT employee_id, salary FROM employees WHERE employee_id IN (1, 30) ORDER BY employee_id;
-- Expected after rollback: employee 1 at 37500.00 and employee 30 at 110000.00.
