-- Run in a fresh training schema. Day 21 adds foreign keys and other rules.
CREATE TABLE customer (
    customer_id INT PRIMARY KEY,
    customer_name VARCHAR(80) NOT NULL,
    email VARCHAR(120) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE product_category (
    category_id INT PRIMARY KEY,
    category_name VARCHAR(60) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE supplier (
    supplier_id INT PRIMARY KEY,
    supplier_name VARCHAR(80) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE product (
    product_id INT PRIMARY KEY,
    product_name VARCHAR(80) NOT NULL,
    category_id INT NOT NULL,
    supplier_id INT NULL
) ENGINE=InnoDB;

CREATE TABLE shop_order (
    order_id INT PRIMARY KEY,
    customer_id INT NOT NULL,
    order_date DATE NOT NULL
) ENGINE=InnoDB;

CREATE TABLE order_line (
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(12,2) NOT NULL,
    PRIMARY KEY (order_id, product_id)
) ENGINE=InnoDB;

CREATE TABLE staff (
    staff_id INT PRIMARY KEY,
    staff_name VARCHAR(80) NOT NULL,
    manager_id INT NULL
) ENGINE=InnoDB;

INSERT INTO customer VALUES
    (1, 'Anika', 'anika@example.test'), (2, 'Ben', 'ben@example.test'),
    (3, 'Chen', 'chen@example.test'), (4, 'Dia', 'dia@example.test');
INSERT INTO product_category VALUES (1, 'Kitchen'), (2, 'Office'), (3, 'Garden');
INSERT INTO supplier VALUES (1, 'North Supply'), (2, 'Bright Trade'), (3, 'Spare Supply');
INSERT INTO product VALUES
    (1, 'Pan', 1, 1), (2, 'Mug', 1, 1), (3, 'Lamp', 2, 2),
    (4, 'Notebook', 2, NULL), (5, 'Gloves', 3, NULL);
INSERT INTO shop_order VALUES
    (1, 1, '2026-02-01'), (2, 1, '2026-02-06'),
    (3, 2, '2026-02-06'), (4, 3, '2026-03-02');
INSERT INTO order_line VALUES
    (1, 1, 2, 30.00), (1, 2, 1, 10.00), (1, 3, 1, 50.00),
    (2, 2, 3, 10.00), (2, 4, 2, 5.00),
    (3, 1, 1, 30.00), (3, 3, 2, 50.00), (4, 4, 4, 5.00);
INSERT INTO staff VALUES (1, 'Eva', NULL), (2, 'Felix', 1), (3, 'Gia', 1), (4, 'Hamid', 2);
