CREATE DATABASE IF NOT EXISTS codecanon_oj CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE codecanon_oj;

CREATE TABLE IF NOT EXISTS students (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    full_name        VARCHAR(100) NOT NULL,
    email            VARCHAR(150) NOT NULL UNIQUE,
    password_hash    VARCHAR(255) NOT NULL,
    phone            VARCHAR(20),
    institution_type ENUM('school','college') NOT NULL,
    institution_name VARCHAR(150) NOT NULL,
    class_level      VARCHAR(30)  NOT NULL,
    created_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS olympiad_registrations (
    id                 INT AUTO_INCREMENT PRIMARY KEY,
    student_id         INT NOT NULL,
    olympiad_name      VARCHAR(150) NOT NULL,
    fee                DECIMAL(10,2) NOT NULL,
    payment_status     ENUM('pending','paid') DEFAULT 'pending',
    transaction_id     VARCHAR(100),
    paid_at            DATETIME NULL,
    confirmation_sent  TINYINT(1) DEFAULT 0,
    registered_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_student_olympiad (student_id, olympiad_name),
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE
);
