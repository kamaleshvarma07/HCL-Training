-- Task 12 and rubric CRUD demonstration. Run once after the baseline queries.
-- Create a linked enrollment and payment for the fixture student Jai.
START TRANSACTION;
INSERT INTO enrollment (enrollment_id, student_id, course_id, enrollment_date, status)
VALUES (1001, 10, 105, '2026-03-01', 'ENROLLED');
INSERT INTO payment (payment_id, enrollment_id, amount, payment_date, payment_status)
VALUES (1001, 1001, 20001.00, '2026-03-01', 'SUCCESS');
COMMIT;

SELECT 'Task 12: committed enrollment and payment' AS section;
SELECT e.enrollment_id, e.status, p.payment_id, p.payment_status
FROM enrollment AS e
INNER JOIN payment AS p ON p.enrollment_id = e.enrollment_id
WHERE e.enrollment_id = 1001;

-- Read the staged update and deletion, then restore both by rolling back.
START TRANSACTION;
UPDATE enrollment SET status = 'CANCELLED' WHERE enrollment_id = 1001;
DELETE FROM payment WHERE payment_id = 1001 AND enrollment_id = 1001;

SELECT 'Task 12: staged update and deletion' AS section;
SELECT e.enrollment_id, e.status, p.payment_id, p.payment_status
FROM enrollment AS e
LEFT JOIN payment AS p ON p.enrollment_id = e.enrollment_id
WHERE e.enrollment_id = 1001;

ROLLBACK;

SELECT 'Task 12: restored after rollback' AS section;
SELECT e.enrollment_id, e.status, p.payment_id, p.payment_status
FROM enrollment AS e
INNER JOIN payment AS p ON p.enrollment_id = e.enrollment_id
WHERE e.enrollment_id = 1001;
