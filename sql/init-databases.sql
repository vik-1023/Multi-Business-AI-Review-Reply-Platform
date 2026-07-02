-- Multi-Business AI Review Reply Platform - Database Initialization Script
-- Run this script against MySQL 8.0+

CREATE DATABASE IF NOT EXISTS auth_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS business_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS review_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS ai_reply_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS notification_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE auth_db;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    role VARCHAR(30) NOT NULL,
    business_id BIGINT,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME,
    INDEX idx_users_business_id (business_id)
);

CREATE TABLE IF NOT EXISTS refresh_tokens (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    token VARCHAR(500) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    expiry_date DATETIME NOT NULL,
    revoked BOOLEAN NOT NULL DEFAULT FALSE,
    INDEX idx_refresh_user_id (user_id)
);

CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    username VARCHAR(100),
    action VARCHAR(30) NOT NULL,
    entity_type VARCHAR(50),
    entity_id BIGINT,
    details TEXT,
    ip_address VARCHAR(45),
    created_at DATETIME NOT NULL,
    INDEX idx_audit_user_id (user_id),
    INDEX idx_audit_created_at (created_at)
);

USE business_db;

CREATE TABLE IF NOT EXISTS businesses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    business_name VARCHAR(200) NOT NULL,
    industry_type VARCHAR(30) NOT NULL,
    website VARCHAR(255),
    email VARCHAR(150),
    phone_number VARCHAR(30),
    address TEXT,
    country VARCHAR(100),
    language VARCHAR(10) DEFAULT 'en',
    brand_tone VARCHAR(30) NOT NULL,
    ai_instructions TEXT,
    auto_reply_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    owner_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME,
    INDEX idx_business_owner_id (owner_id)
);

USE review_db;

CREATE TABLE IF NOT EXISTS reviews (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    business_id BIGINT NOT NULL,
    customer_name VARCHAR(150) NOT NULL,
    customer_email VARCHAR(150),
    rating INT NOT NULL,
    review_text TEXT NOT NULL,
    source VARCHAR(30) NOT NULL,
    review_date DATE NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME,
    INDEX idx_review_business_id (business_id),
    INDEX idx_review_rating (rating),
    INDEX idx_review_date (review_date)
);

USE ai_reply_db;

CREATE TABLE IF NOT EXISTS replies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    review_id BIGINT NOT NULL,
    business_id BIGINT NOT NULL,
    reply_text TEXT NOT NULL,
    status VARCHAR(20) NOT NULL,
    tone VARCHAR(30),
    language VARCHAR(10) DEFAULT 'en',
    is_auto_reply BOOLEAN NOT NULL DEFAULT FALSE,
    generated_by BIGINT,
    approved_by BIGINT,
    created_at DATETIME NOT NULL,
    updated_at DATETIME,
    INDEX idx_reply_review_id (review_id),
    INDEX idx_reply_business_id (business_id),
    INDEX idx_reply_status (status)
);

USE notification_db;

CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    business_id BIGINT,
    type VARCHAR(30) NOT NULL,
    subject VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    recipient_email VARCHAR(150) NOT NULL,
    sent BOOLEAN NOT NULL DEFAULT FALSE,
    sent_at DATETIME,
    created_at DATETIME NOT NULL,
    INDEX idx_notification_user_id (user_id),
    INDEX idx_notification_business_id (business_id)
);
