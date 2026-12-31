DROP DATABASE IF EXISTS library_db;
CREATE DATABASE library_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE library_db;

CREATE TABLE books (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    title        VARCHAR(200) NOT NULL,
    author       VARCHAR(100) NOT NULL,
    isbn         VARCHAR(13)  UNIQUE,
    publisher    VARCHAR(100),
    publish_year INT,
    price        DECIMAL(12,2) NOT NULL DEFAULT 0,
    quantity     INT NOT NULL DEFAULT 0,
    cover_image  VARCHAR(255),
    created_at   DATETIME NOT NULL,
    updated_at   DATETIME NOT NULL,
    CONSTRAINT chk_books_price CHECK (price >= 0),
    CONSTRAINT chk_books_quantity CHECK (quantity >= 0)
);

INSERT INTO books (title, author, isbn, publisher, publish_year, price, quantity, created_at, updated_at) VALUES
('Clean Code', 'Robert C. Martin', '9780132350884', 'Prentice Hall', 2008, 450000, 12, NOW(), NOW()),
('Effective Java (3rd Edition)', 'Joshua Bloch', '9780134685991', 'Addison-Wesley', 2018, 650000, 8, NOW(), NOW()),
('Spring in Action (6th Edition)', 'Craig Walls', '9781617297571', 'Manning', 2022, 720000, 5, NOW(), NOW()),
('Head First Java (2nd Edition)', 'Kathy Sierra', '9780596009205', 'O''Reilly Media', 2005, 500000, 0, NOW(), NOW()),
('Design Patterns', 'Erich Gamma', '9780201633610', 'Addison-Wesley', 1994, 600000, 3, NOW(), NOW()),
('Refactoring', 'Martin Fowler', '9780134757599', 'Addison-Wesley', 2018, 550000, 4, NOW(), NOW()),
('Introduction to Algorithms', 'Thomas H. Cormen', '9780262033848', 'MIT Press', 2009, 1200000, 2, NOW(), NOW()),
('Lập trình Java cơ bản', 'Nguyễn Văn An', NULL, 'NXB Giáo dục', 2020, 120000, 20, NOW(), NOW()),
('Đắc Nhân Tâm', 'Dale Carnegie', NULL, 'NXB Tổng hợp TP.HCM', 2019, 90000, 15, NOW(), NOW()),
('Dế Mèn phiêu lưu ký', 'Tô Hoài', NULL, 'NXB Kim Đồng', 2015, 75000, 30, NOW(), NOW());



-- DELETE FROM books WHERE isbn = '9780132350884';

-- 1. Kiểm tra dữ liệu hiện có
-- SELECT * FROM books ORDER BY id;

