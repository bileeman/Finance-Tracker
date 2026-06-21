CREATE DATABASE IF NOT EXISTS finance_tracker;
USE finance_tracker;

CREATE TABLE IF NOT EXISTS users (
id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100),
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS transactions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    type ENUM('INCOME', 'EXPENSE') NOT NULL,
    category ENUM('FOOD', 'TRANSPORT', 'UTILITIES', 'ENTERTAINMENT', 'SHOPPING', 'RENT','SALARY', 'OTHER') NOT NULL,
    description VARCHAR(255) NOT NULL,
    date DATE DEFAULT (CURRENT_DATE),
    CONSTRAINT fk_username FOREIGN KEY (username) REFERENCES users(username) 
    ON DELETE CASCADE
);
INSERT INTO users (username, email, password)
VALUES ('testuser', 'test@example.com', 'hashed_password_here');

INSERT INTO transactions
(user_id, amount, type, category, description, date)
VALUES
(1, 2500.00, 'INCOME', 'SALARY', 'Monthly Salary', '2023-10-01');

