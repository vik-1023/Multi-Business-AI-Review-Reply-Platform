-- Sample data for development and testing
-- Password for all users: Admin@123 (BCrypt hash below)

USE auth_db;

INSERT INTO users (username, email, password, first_name, last_name, role, business_id, enabled, created_at, updated_at)
VALUES
('superadmin', 'admin@reviewreply.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Super', 'Admin', 'SUPER_ADMIN', NULL, TRUE, NOW(), NOW()),
('bizadmin', 'bizadmin@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Business', 'Admin', 'BUSINESS_ADMIN', 1, TRUE, NOW(), NOW()),
('employee1', 'employee@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'John', 'Employee', 'EMPLOYEE', 1, TRUE, NOW(), NOW())
ON DUPLICATE KEY UPDATE updated_at = NOW();

USE business_db;

INSERT INTO businesses (business_name, industry_type, website, email, phone_number, address, country, language, brand_tone, ai_instructions, auto_reply_enabled, owner_id, created_at, updated_at)
VALUES
('Sunrise Bistro', 'RESTAURANT', 'https://sunrisebistro.com', 'info@sunrisebistro.com', '+1-555-0101', '123 Main St, New York', 'USA', 'en', 'FRIENDLY', 'Always thank guests and invite them back. Mention our weekend brunch specials for positive reviews.', TRUE, 2, NOW(), NOW()),
('Grand Plaza Hotel', 'HOTEL', 'https://grandplazahotel.com', 'contact@grandplazahotel.com', '+1-555-0202', '456 Park Ave, Chicago', 'USA', 'en', 'LUXURY', 'Maintain an elegant tone. Address concerns promptly and offer to connect with management for negative feedback.', FALSE, 2, NOW(), NOW())
ON DUPLICATE KEY UPDATE updated_at = NOW();

USE review_db;

INSERT INTO reviews (business_id, customer_name, customer_email, rating, review_text, source, review_date, created_at, updated_at)
VALUES
(1, 'Alice Johnson', 'alice@email.com', 5, 'Amazing food and wonderful service! The pasta was incredible.', 'GOOGLE_REVIEWS', '2026-03-15', NOW(), NOW()),
(1, 'Bob Smith', 'bob@email.com', 2, 'Food was cold and service was slow. Very disappointed.', 'FACEBOOK', '2026-03-10', NOW(), NOW()),
(1, 'Carol White', 'carol@email.com', 4, 'Great ambiance and tasty appetizers. Will visit again.', 'WEBSITE', '2026-03-01', NOW(), NOW()),
(2, 'David Lee', 'david@email.com', 5, 'Luxurious stay with impeccable room service.', 'TRUSTPILOT', '2026-03-12', NOW(), NOW()),
(2, 'Emma Davis', 'emma@email.com', 3, 'Room was clean but check-in took too long.', 'MANUAL_ENTRY', '2026-03-05', NOW(), NOW())
ON DUPLICATE KEY UPDATE updated_at = NOW();

USE ai_reply_db;

INSERT INTO replies (review_id, business_id, reply_text, status, tone, language, is_auto_reply, generated_by, approved_by, created_at, updated_at)
VALUES
(1, 1, 'Thank you so much, Alice! We are thrilled you enjoyed our pasta. We look forward to welcoming you back for brunch!', 'APPROVED', 'FRIENDLY', 'en', FALSE, 2, 2, NOW(), NOW()),
(2, 1, 'Dear Bob, we sincerely apologize for your experience. Please contact us directly so we can make this right.', 'GENERATED', 'FRIENDLY', 'en', FALSE, 2, NULL, NOW(), NOW())
ON DUPLICATE KEY UPDATE updated_at = NOW();
