-- Synthetic fixture. Apply after schema.sql.
USE hcl_assessment2;
INSERT INTO student (student_id, student_name, department, email, admission_date) VALUES
    (1, 'Asha', 'Computing', 'asha@example.com', '2026-01-05'),
    (2, 'Ben', 'Computing', 'ben@example.com', '2026-01-05'),
    (3, 'Charu', 'Electronics', 'charu@example.com', '2026-01-06'),
    (4, 'Dev', 'Electronics', 'dev@example.com', '2026-01-06'),
    (5, 'Esha', 'Mechanical', 'esha@example.com', '2026-01-07'),
    (6, 'Farah', 'Computing', 'farah@example.com', '2026-01-07'),
    (7, 'Gita', 'Mechanical', 'gita@example.com', '2026-01-08'),
    (8, 'Hari', 'Electronics', 'hari@example.com', '2026-01-08'),
    (9, 'Isha', 'Mechanical', 'isha@example.com', '2026-01-09'),
    (10, 'Jai', 'Computing', 'jai@example.com', '2026-01-09');

INSERT INTO course (course_id, course_name, category, course_fee) VALUES
    (101, 'Git Basics', 'Tools', 4999.00),
    (102, 'SQL Essentials', 'Database', 5000.00),
    (103, 'Java Streams', 'Programming', 12000.00),
    (104, 'Analytics with SQL', 'Database', 20000.00),
    (105, 'Advanced Java', 'Programming', 20001.00);

INSERT INTO enrollment (enrollment_id, student_id, course_id, enrollment_date, status) VALUES
    (1, 1, 101, '2026-02-01', 'COMPLETED'),
    (2, 2, 101, '2026-02-01', 'ENROLLED'),
    (3, 3, 101, '2026-02-02', 'COMPLETED'),
    (4, 4, 101, '2026-02-02', 'ENROLLED'),
    (5, 5, 101, '2026-02-02', 'COMPLETED'),
    (6, 1, 102, '2026-02-03', 'COMPLETED'),
    (7, 2, 102, '2026-02-03', 'COMPLETED'),
    (8, 6, 102, '2026-02-04', 'ENROLLED'),
    (9, 7, 102, '2026-02-04', 'COMPLETED'),
    (10, 1, 103, '2026-02-05', 'COMPLETED'),
    (11, 3, 103, '2026-02-05', 'COMPLETED'),
    (12, 8, 103, '2026-02-06', 'ENROLLED'),
    (13, 2, 104, '2026-02-06', 'COMPLETED'),
    (14, 4, 104, '2026-02-07', 'ENROLLED'),
    (15, 9, 104, '2026-02-07', 'COMPLETED');

-- Enrollment 8 has no payment row. Enrollment 10 has a failed attempt and a later success.
INSERT INTO payment (payment_id, enrollment_id, amount, payment_date, payment_status) VALUES
    (1, 1, 4999.00, '2026-02-01', 'SUCCESS'),
    (2, 2, 4999.00, '2026-02-01', 'PENDING'),
    (3, 3, 4999.00, '2026-02-02', 'SUCCESS'),
    (4, 4, 4999.00, '2026-02-02', 'FAILED'),
    (5, 5, 4999.00, '2026-02-02', 'SUCCESS'),
    (6, 6, 5000.00, '2026-02-03', 'SUCCESS'),
    (7, 7, 5000.00, '2026-02-03', 'SUCCESS'),
    (9, 9, 5000.00, '2026-02-04', 'SUCCESS'),
    (10, 10, 12000.00, '2026-02-06', 'SUCCESS'),
    (11, 11, 12000.00, '2026-02-05', 'SUCCESS'),
    (12, 12, 12000.00, '2026-02-06', 'UNPAID'),
    (13, 13, 20000.00, '2026-02-06', 'SUCCESS'),
    (14, 14, 20000.00, '2026-02-07', 'FAILED'),
    (15, 15, 20000.00, '2026-02-07', 'SUCCESS'),
    (16, 10, 12000.00, '2026-02-05', 'FAILED');
