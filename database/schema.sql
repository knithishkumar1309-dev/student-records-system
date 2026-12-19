-- Student Records Management System: MySQL schema
-- Run with:  mysql -u root -p < database/schema.sql

CREATE DATABASE IF NOT EXISTS student_records
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE student_records;

CREATE TABLE IF NOT EXISTS students (
    id      INT AUTO_INCREMENT PRIMARY KEY,          -- primary key
    name    VARCHAR(100) NOT NULL,
    email   VARCHAR(150) NOT NULL UNIQUE,
    age     INT          NOT NULL,
    course  VARCHAR(100) NOT NULL,
    CONSTRAINT chk_students_age CHECK (age BETWEEN 15 AND 100)
);

-- Optional sample data (safe to re-run: duplicate emails are ignored)
INSERT IGNORE INTO students (name, email, age, course) VALUES
    ('Arun Kumar',    'arun.kumar@example.com',    20, 'Computer Science'),
    ('Priya Sharma',  'priya.sharma@example.com',  21, 'Information Technology'),
    ('Karthik Raj',   'karthik.raj@example.com',   19, 'Electronics');
