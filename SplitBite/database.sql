CREATE DATABASE IF NOT EXISTS splitbite;
USE splitbite;

CREATE TABLE IF NOT EXISTS Users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(64) NOT NULL
);

CREATE TABLE IF NOT EXISTS FoodGroups (
    group_id INT PRIMARY KEY AUTO_INCREMENT,
    group_name VARCHAR(120) NOT NULL,
    cuisine VARCHAR(80) NOT NULL,
    location VARCHAR(200) NOT NULL,
    `date` DATE NOT NULL,
    `time` TIME NOT NULL,
    max_members INT NOT NULL,
    estimated_budget DECIMAL(10,2) NOT NULL,
    creator_id INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    description VARCHAR(500),
    FOREIGN KEY (creator_id) REFERENCES Users(user_id)
);

CREATE TABLE IF NOT EXISTS GroupMembers (
    member_id INT PRIMARY KEY AUTO_INCREMENT,
    group_id INT NOT NULL,
    user_id INT NOT NULL,
    joined_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_group_user (group_id, user_id),
    FOREIGN KEY (group_id) REFERENCES FoodGroups(group_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES Users(user_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS Expenses (
    expense_id INT PRIMARY KEY AUTO_INCREMENT,
    group_id INT NOT NULL,
    user_id INT NOT NULL,
    total_bill DECIMAL(10,2) NOT NULL,
    individual_share DECIMAL(10,2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_expense_group_user (group_id, user_id),
    FOREIGN KEY (group_id) REFERENCES FoodGroups(group_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES Users(user_id) ON DELETE CASCADE
);
