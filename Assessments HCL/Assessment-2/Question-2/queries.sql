USE hcl_assessment2;
SELECT 'Task 2: fixture counts' AS section;
SELECT (SELECT COUNT(*) FROM student) AS students,
       (SELECT COUNT(*) FROM course) AS courses,
       (SELECT COUNT(*) FROM enrollment) AS enrollments,
       (SELECT COUNT(*) FROM payment) AS payments;

SELECT 'Task 3: department filter' AS section;
SELECT student_id, student_name, department
FROM student
WHERE department = 'Computing'
ORDER BY student_id;

SELECT 'Task 4: inclusive fee range' AS section;
SELECT course_id, course_name, course_fee
FROM course
WHERE course_fee BETWEEN 5000.00 AND 20000.00
ORDER BY course_fee, course_id;

SELECT 'Task 5: students taking multiple courses' AS section;
SELECT s.student_id, s.student_name, COUNT(DISTINCT e.course_id) AS course_count
FROM student AS s
INNER JOIN enrollment AS e ON e.student_id = s.student_id
GROUP BY s.student_id, s.student_name
HAVING COUNT(DISTINCT e.course_id) > 1
ORDER BY s.student_id;

SELECT 'Task 6: all students and any enrollments' AS section;
SELECT s.student_id, s.student_name, e.enrollment_id, c.course_name
FROM student AS s
LEFT JOIN enrollment AS e ON e.student_id = s.student_id
LEFT JOIN course AS c ON c.course_id = e.course_id
ORDER BY s.student_id, e.enrollment_id;

SELECT 'Task 7: course-wise enrollment counts' AS section;
SELECT c.course_id, c.course_name, COUNT(e.enrollment_id) AS enrollment_count
FROM course AS c
LEFT JOIN enrollment AS e ON e.course_id = c.course_id
GROUP BY c.course_id, c.course_name
ORDER BY c.course_id;

SELECT 'Task 8: courses with more than three enrollments' AS section;
SELECT c.course_id, c.course_name, COUNT(e.enrollment_id) AS enrollment_count
FROM course AS c
LEFT JOIN enrollment AS e ON e.course_id = c.course_id
GROUP BY c.course_id, c.course_name
HAVING COUNT(e.enrollment_id) > 3
ORDER BY c.course_id;

SELECT 'Task 9: successful payment revenue' AS section;
SELECT COALESCE(SUM(amount), 0.00) AS successful_revenue
FROM payment
WHERE payment_status = 'SUCCESS';

SELECT 'Task 10: student-course payment view' AS section;
SELECT student_name, course_name, enrollment_date, payment_status
FROM v_student_course_payment
ORDER BY student_name, course_name, enrollment_date, payment_status;

SELECT 'Task 11: indexed search and plan' AS section;
SHOW INDEX FROM enrollment WHERE Key_name = 'ix_enrollment_student_date';
EXPLAIN SELECT enrollment_id, enrollment_date
FROM enrollment
WHERE student_id = 1 AND enrollment_date BETWEEN '2026-02-01' AND '2026-02-28'
ORDER BY enrollment_date;

SELECT enrollment_id, enrollment_date
FROM enrollment
WHERE student_id = 1 AND enrollment_date BETWEEN '2026-02-01' AND '2026-02-28'
ORDER BY enrollment_date;

SELECT 'Task 13: enrollments without a successful payment' AS section;
SELECT s.student_id, s.student_name, e.enrollment_id, c.course_name
FROM enrollment AS e
INNER JOIN student AS s ON s.student_id = e.student_id
INNER JOIN course AS c ON c.course_id = e.course_id
WHERE e.status IN ('ENROLLED', 'COMPLETED')
  AND NOT EXISTS (
      SELECT 1
      FROM payment AS p
      WHERE p.enrollment_id = e.enrollment_id AND p.payment_status = 'SUCCESS'
  )
ORDER BY s.student_id, e.enrollment_id;
