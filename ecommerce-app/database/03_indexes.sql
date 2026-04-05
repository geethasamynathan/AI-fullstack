-- Additional indexes for search, filters, and admin queries
USE ecommerce_db;

-- Products: browse by category, filter by status, text search helper
CREATE INDEX idx_products_category_status ON products (category_id, status);
CREATE INDEX idx_products_name ON products (name);
CREATE INDEX idx_products_price ON products (price);

-- Orders: user history and admin by status/date
CREATE INDEX idx_orders_user_created ON orders (user_id, created_at DESC);
CREATE INDEX idx_orders_status ON orders (status);

-- Cart items join performance
CREATE INDEX idx_cart_items_cart ON cart_items (cart_id);

-- Users: admin lists
CREATE INDEX idx_users_role_status ON users (role, status);
