-- Run once in a new, empty MySQL 8.0.16+ schema.
USE hcl_assessment2;
CREATE TABLE student (
    student_id INT PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    department VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL,
    admission_date DATE NOT NULL,
    CONSTRAINT uq_student_email UNIQUE (email)
) ENGINE=InnoDB;

CREATE TABLE course (
    course_id INT PRIMARY KEY,
    course_name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    course_fee DECIMAL(10,2) NOT NULL,
    CONSTRAINT ck_course_fee CHECK (course_fee >= 0.00)
) ENGINE=InnoDB;

CREATE TABLE enrollment (
    enrollment_id INT PRIMARY KEY,
    student_id INT NOT NULL,
    course_id INT NOT NULL,
    enrollment_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    INDEX ix_enrollment_student_date (student_id, enrollment_date),
    CONSTRAINT fk_enrollment_student FOREIGN KEY (student_id) REFERENCES student (student_id),
    CONSTRAINT fk_enrollment_course FOREIGN KEY (course_id) REFERENCES course (course_id),
    CONSTRAINT ck_enrollment_status CHECK (status IN ('ENROLLED', 'COMPLETED', 'CANCELLED'))
) ENGINE=InnoDB;

CREATE TABLE payment (
    payment_id INT PRIMARY KEY,
    enrollment_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    payment_date DATE NOT NULL,
    payment_status VARCHAR(20) NOT NULL,
    CONSTRAINT fk_payment_enrollment FOREIGN KEY (enrollment_id) REFERENCES enrollment (enrollment_id),
    CONSTRAINT ck_payment_amount CHECK (amount > 0.00),
    CONSTRAINT ck_payment_status CHECK (payment_status IN ('SUCCESS', 'PENDING', 'FAILED', 'UNPAID'))
) ENGINE=InnoDB;

-- Keep one row per enrollment and show the latest attempt, with payment ID
-- breaking same-day ties. An enrollment without an attempt remains visible.
CREATE VIEW v_student_course_payment AS
SELECT s.student_name, c.course_name, e.enrollment_date,
       COALESCE(p.payment_status, 'NO_PAYMENT') AS payment_status
FROM enrollment AS e
INNER JOIN student AS s ON s.student_id = e.student_id
INNER JOIN course AS c ON c.course_id = e.course_id
LEFT JOIN (
    SELECT enrollment_id, payment_status,
           ROW_NUMBER() OVER (
               PARTITION BY enrollment_id ORDER BY payment_date DESC, payment_id DESC
           ) AS attempt_rank
    FROM payment
) AS p ON p.enrollment_id = e.enrollment_id AND p.attempt_rank = 1;
