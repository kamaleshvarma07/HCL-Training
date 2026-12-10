-- Assignment 5: SQL and Database. Run once in a fresh MySQL 8 test schema.
-- This script uses the selected schema and does not drop or reset anything.

CREATE TABLE student (
    student_id INT PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE course (
    course_id INT PRIMARY KEY,
    course_name VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

-- A student can take multiple courses. Each student-course pair occurs once.
CREATE TABLE enrollment (
    student_id INT NOT NULL,
    course_id INT NOT NULL,
    marks DECIMAL(5,2) NOT NULL,
    PRIMARY KEY (student_id, course_id),
    CONSTRAINT fk_enrollment_student FOREIGN KEY (student_id) REFERENCES student (student_id),
    CONSTRAINT fk_enrollment_course FOREIGN KEY (course_id) REFERENCES course (course_id),
    CONSTRAINT ck_enrollment_marks CHECK (marks BETWEEN 0.00 AND 100.00)
) ENGINE=InnoDB;

INSERT INTO student (student_id, student_name) VALUES
    (1, 'Asha'), (2, 'Ben'), (3, 'Charu'), (4, 'Dev'), (5, 'Esha'),
    (6, 'Farah'), (7, 'Gita'), (8, 'Hari'), (9, 'Isha'), (10, 'Arun');

INSERT INTO course (course_id, course_name) VALUES
    (101, 'SQL Basics'), (102, 'Java Fundamentals'), (103, 'Web Basics'),
    (104, 'Git Essentials'), (105, 'Software Testing');

INSERT INTO enrollment (student_id, course_id, marks) VALUES
    (1, 101, 90.00), (2, 101, 70.00), (3, 101, 100.00),
    (1, 102, 82.50), (4, 102, 77.50), (5, 102, 80.00),
    (6, 103, 0.00), (7, 103, 60.00),
    (8, 104, 88.00);

SELECT 'Fixture counts' AS example;
SELECT (SELECT COUNT(*) FROM student) AS students,
       (SELECT COUNT(*) FROM course) AS courses,
       (SELECT COUNT(*) FROM enrollment) AS enrollments;

-- Q3. WHERE filters rows using equality, membership, range, or a pattern.
SELECT 'Q3 WHERE' AS example;
SELECT student_id, student_name FROM student
WHERE student_id = 1 ORDER BY student_id;

SELECT 'Q3 IN' AS example;
SELECT course_id, course_name FROM course
WHERE course_id IN (101, 103, 105) ORDER BY course_id;

SELECT 'Q3 BETWEEN' AS example;
SELECT student_id, course_id, marks FROM enrollment
WHERE marks BETWEEN 70.00 AND 90.00 ORDER BY student_id, course_id;

SELECT 'Q3 LIKE' AS example;
SELECT student_id, student_name FROM student
WHERE student_name LIKE 'A%' ORDER BY student_id;

-- Q4. INNER JOIN shows enrollment rows. LEFT JOIN also keeps students without courses.
SELECT 'Q4 INNER JOIN' AS example;
SELECT s.student_id, s.student_name, c.course_name, e.marks
FROM student AS s
INNER JOIN enrollment AS e ON e.student_id = s.student_id
INNER JOIN course AS c ON c.course_id = e.course_id
ORDER BY s.student_id, c.course_id;

SELECT 'Q4 LEFT JOIN' AS example;
SELECT s.student_id, s.student_name, c.course_name, e.marks
FROM student AS s
LEFT JOIN enrollment AS e ON e.student_id = s.student_id
LEFT JOIN course AS c ON c.course_id = e.course_id
ORDER BY s.student_id, c.course_id;

-- Q5. Show courses with at least two students. COUNT on the enrollment key
-- gives zero for a course with no enrollments. HAVING filters aggregated groups.
SELECT 'Q5 course report' AS example;
SELECT c.course_id, c.course_name, COUNT(e.student_id) AS enrolled_students,
       ROUND(AVG(e.marks), 2) AS average_marks
FROM course AS c
LEFT JOIN enrollment AS e ON e.course_id = c.course_id
GROUP BY c.course_id, c.course_name
HAVING COUNT(e.student_id) >= 2
ORDER BY c.course_id;

-- Q6. Update one mark and add an enrollment, then commit both changes.
START TRANSACTION;
UPDATE enrollment SET marks = 72.00 WHERE student_id = 2 AND course_id = 101;
INSERT INTO enrollment (student_id, course_id, marks) VALUES (9, 104, 84.00);
COMMIT;

SELECT 'Q6 after COMMIT' AS example;
SELECT student_id, course_id, marks FROM enrollment
WHERE (student_id, course_id) IN ((2, 101), (9, 104))
ORDER BY student_id, course_id;

-- Stage a second change and a new enrollment, then discard both.
START TRANSACTION;
UPDATE enrollment SET marks = 99.00 WHERE student_id = 2 AND course_id = 101;
INSERT INTO enrollment (student_id, course_id, marks) VALUES (10, 105, 91.00);

SELECT 'Q6 staged before ROLLBACK' AS example;
SELECT student_id, course_id, marks FROM enrollment
WHERE (student_id, course_id) IN ((2, 101), (10, 105))
ORDER BY student_id, course_id;

ROLLBACK;

SELECT 'Q6 after ROLLBACK' AS example;
SELECT student_id, course_id, marks FROM enrollment
WHERE (student_id, course_id) IN ((2, 101), (9, 104), (10, 105))
ORDER BY student_id, course_id;
