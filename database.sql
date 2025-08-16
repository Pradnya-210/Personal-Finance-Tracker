CREATE DATABASE finance_tracker;
USE finance_tracker;

CREATE TABLE transactions (
    id INT PRIMARY KEY AUTO_INCREMENT,
    date DATE NOT NULL,
    category VARCHAR(50) NOT NULL,
    description VARCHAR(255),
    amount DECIMAL(10,2) NOT NULL
);

INSERT INTO transactions (date, category, description, amount)
VALUES ('2025-08-09', 'Food', 'Lunch with friends', 250.50);

select * from transactions;

USE finance_tracker;

ALTER TABLE transactions
ADD type ENUM('Income', 'Expense') NOT NULL DEFAULT 'Expense';

select * from transactions;
