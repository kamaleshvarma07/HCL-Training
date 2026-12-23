-- Keep author IDs stable even when an author has no remaining books.
CREATE TABLE authors (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) COLLATE utf8mb4_0900_bin NOT NULL UNIQUE
) DEFAULT CHARSET=utf8mb4;

CREATE TABLE books (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    author_id BIGINT NOT NULL,
    isbn VARCHAR(25),
    CONSTRAINT fk_books_author FOREIGN KEY (author_id) REFERENCES authors(id)
) DEFAULT CHARSET=utf8mb4;
