-- Sample data for local development
-- Password for both demo users is: password
-- BCrypt ($2a$10$...) verified with Spring BCryptPasswordEncoder

USE ecommerce_db;

-- Admin and customer (password = "password")
INSERT INTO users (id, email, password_hash, first_name, last_name, phone, role, status, created_by, updated_by)
VALUES
  (1, 'admin@ecommerce.com',
   '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
   'Admin', 'User', NULL, 'ADMIN', 'ACTIVE', NULL, NULL),
  (2, 'customer@ecommerce.com',
   '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
   'Demo', 'Customer', '555-0100', 'CUSTOMER', 'ACTIVE', NULL, NULL);

INSERT INTO categories (id, name, slug, description, status, created_by, updated_by)
VALUES
  (1, 'Electronics', 'electronics', 'Devices and accessories', 'ACTIVE', 1, 1),
  (2, 'Books', 'books', 'Physical and technical books', 'ACTIVE', 1, 1),
  (3, 'Home & Kitchen', 'home-kitchen', 'Cookware and decor', 'ACTIVE', 1, 1);

INSERT INTO products (id, category_id, name, slug, description, price, stock_quantity, sku, image_url, status, created_by, updated_by)
VALUES
  (1, 1, 'Wireless Headphones', 'wireless-headphones', 'Noise-cancelling over-ear headphones', 199.99, 50, 'ELEC-WH-001', 'https://placehold.co/400x400?text=Headphones', 'ACTIVE', 1, 1),
  (2, 1, 'USB-C Hub', 'usb-c-hub', '7-in-1 USB-C hub with HDMI', 49.50, 120, 'ELEC-HUB-002', 'https://placehold.co/400x400?text=Hub', 'ACTIVE', 1, 1),
  (3, 2, 'Clean Code', 'clean-code', 'Book by Robert C. Martin', 42.00, 200, 'BOOK-CC-001', 'https://placehold.co/400x400?text=Clean+Code', 'ACTIVE', 1, 1),
  (4, 3, 'Stainless Steel Kettle', 'steel-kettle', '1.7L electric kettle', 35.99, 30, 'HOME-KTL-001', 'https://placehold.co/400x400?text=Kettle', 'ACTIVE', 1, 1),
  (5, 1, '4K Monitor', '4k-monitor', '27-inch IPS 4K display', 399.00, 15, 'ELEC-MON-003', 'https://placehold.co/400x400?text=Monitor', 'OUT_OF_STOCK', 1, 1);

-- Cart for demo customer (app also creates cart on demand)
INSERT INTO carts (user_id, status) VALUES (2, 'ACTIVE');

ALTER TABLE users AUTO_INCREMENT = 100;
ALTER TABLE categories AUTO_INCREMENT = 100;
ALTER TABLE products AUTO_INCREMENT = 100;
ALTER TABLE carts AUTO_INCREMENT = 100;
