-- Seed Data for BuyNest E-commerce Platform
-- This script populates initial data for testing and development

-- Insert sample users
INSERT INTO users (user_id, email, password, first_name, last_name, phone_number, is_active, created_at, updated_at)
VALUES 
    ('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'john.doe@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'John', 'Doe', '+1-555-0101', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('b1ffcd99-9c0b-4ef8-bb6d-6bb9bd380a22', 'jane.smith@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Jane', 'Smith', '+1-555-0102', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('c2ggde99-9c0b-4ef8-bb6d-6bb9bd380a33', 'admin@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Admin', 'User', '+1-555-0103', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (user_id) DO NOTHING;

-- Insert sample addresses
INSERT INTO addresses (address_id, user_id, address_line1, address_line2, city, state, postal_code, country, address_type, is_default, created_at, updated_at)
VALUES 
    (gen_random_uuid(), 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', '123 Main Street', 'Apt 4B', 'New York', 'NY', '10001', 'USA', 'SHIPPING', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', '456 Business Ave', 'Suite 100', 'New York', 'NY', '10002', 'USA', 'BILLING', false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'b1ffcd99-9c0b-4ef8-bb6d-6bb9bd380a22', '789 Oak Lane', NULL, 'Los Angeles', 'CA', '90001', 'USA', 'SHIPPING', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT DO NOTHING;

-- Insert sample categories
INSERT INTO categories (category_id, name, description, parent_category_id, created_at, updated_at)
VALUES 
    (gen_random_uuid(), 'Electronics', 'Electronic devices and accessories', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'Laptops', 'Portable computers', (SELECT category_id FROM categories WHERE name = 'Electronics' LIMIT 1), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'Smartphones', 'Mobile phones', (SELECT category_id FROM categories WHERE name = 'Electronics' LIMIT 1), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'Accessories', 'Electronic accessories', (SELECT category_id FROM categories WHERE name = 'Electronics' LIMIT 1), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'Clothing', 'Fashion and apparel', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'Men', 'Men clothing', (SELECT category_id FROM categories WHERE name = 'Clothing' LIMIT 1), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'Women', 'Women clothing', (SELECT category_id FROM categories WHERE name = 'Clothing' LIMIT 1), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'Home & Garden', 'Home improvement and garden', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'Books', 'Books and publications', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT DO NOTHING;

-- Insert sample products
INSERT INTO products (product_id, category_id, name, description, price, stock_quantity, sku, image_url, is_active, created_at, updated_at)
VALUES 
    -- Electronics - Laptops
    (gen_random_uuid(), (SELECT category_id FROM categories WHERE name = 'Laptops' LIMIT 1), 
     'ProBook 15 Laptop', '15.6 inch, 16GB RAM, 512GB SSD, Intel Core i7', 1299.99, 50, 'LAP-001', 'https://example.com/images/laptop-1.jpg', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), (SELECT category_id FROM categories WHERE name = 'Laptops' LIMIT 1), 
     'UltraBook Air 13', '13.3 inch, 8GB RAM, 256GB SSD, Apple M1', 999.99, 30, 'LAP-002', 'https://example.com/images/laptop-2.jpg', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), (SELECT category_id FROM categories WHERE name = 'Laptops' LIMIT 1), 
     'Gaming Laptop X1', '17.3 inch, 32GB RAM, 1TB SSD, RTX 3080', 2499.99, 20, 'LAP-003', 'https://example.com/images/laptop-3.jpg', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    
    -- Electronics - Smartphones
    (gen_random_uuid(), (SELECT category_id FROM categories WHERE name = 'Smartphones' LIMIT 1), 
     'SmartPhone Pro', '6.5 inch display, 128GB storage, 5G capable', 899.99, 100, 'PHN-001', 'https://example.com/images/phone-1.jpg', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), (SELECT category_id FROM categories WHERE name = 'Smartphones' LIMIT 1), 
     'Budget Phone X', '6.1 inch display, 64GB storage, 4G LTE', 299.99, 150, 'PHN-002', 'https://example.com/images/phone-2.jpg', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), (SELECT category_id FROM categories WHERE name = 'Smartphones' LIMIT 1), 
     'Fold Phone Z', 'Foldable display, 256GB storage, 5G', 1499.99, 25, 'PHN-003', 'https://example.com/images/phone-3.jpg', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    
    -- Electronics - Accessories
    (gen_random_uuid(), (SELECT category_id FROM categories WHERE name = 'Accessories' LIMIT 1), 
     'Wireless Earbuds Pro', 'Active noise cancellation, 24hr battery', 199.99, 200, 'ACC-001', 'https://example.com/images/earbuds-1.jpg', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), (SELECT category_id FROM categories WHERE name = 'Accessories' LIMIT 1), 
     'USB-C Hub 7-in-1', 'HDMI, USB 3.0, SD card reader', 49.99, 300, 'ACC-002', 'https://example.com/images/hub-1.jpg', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), (SELECT category_id FROM categories WHERE name = 'Accessories' LIMIT 1), 
     'Portable Charger 20000mAh', 'Fast charging, LED indicator', 39.99, 250, 'ACC-003', 'https://example.com/images/charger-1.jpg', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    
    -- Clothing - Men
    (gen_random_uuid(), (SELECT category_id FROM categories WHERE name = 'Men' LIMIT 1), 
     'Classic Cotton T-Shirt', '100% cotton, multiple colors', 24.99, 500, 'MEN-001', 'https://example.com/images/tshirt-1.jpg', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), (SELECT category_id FROM categories WHERE name = 'Men' LIMIT 1), 
     'Slim Fit Jeans', 'Denim, stretchable', 59.99, 200, 'MEN-002', 'https://example.com/images/jeans-1.jpg', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    
    -- Clothing - Women
    (gen_random_uuid(), (SELECT category_id FROM categories WHERE name = 'Women' LIMIT 1), 
     'Summer Dress', 'Floral pattern, lightweight', 79.99, 150, 'WOM-001', 'https://example.com/images/dress-1.jpg', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), (SELECT category_id FROM categories WHERE name = 'Women' LIMIT 1), 
     'Designer Handbag', 'Leather, multiple compartments', 199.99, 75, 'WOM-002', 'https://example.com/images/handbag-1.jpg', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    
    -- Home & Garden
    (gen_random_uuid(), (SELECT category_id FROM categories WHERE name = 'Home & Garden' LIMIT 1), 
     'Smart LED Bulbs Pack', 'WiFi enabled, color changing, 4 pack', 49.99, 180, 'HOME-001', 'https://example.com/images/bulbs-1.jpg', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), (SELECT category_id FROM categories WHERE name = 'Home & Garden' LIMIT 1), 
     'Indoor Plant Set', 'Artificial plants with pots, 3 pieces', 34.99, 100, 'HOME-002', 'https://example.com/images/plants-1.jpg', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    
    -- Books
    (gen_random_uuid(), (SELECT category_id FROM categories WHERE name = 'Books' LIMIT 1), 
     'The Art of Programming', 'Comprehensive guide to software development', 49.99, 80, 'BOOK-001', 'https://example.com/images/book-1.jpg', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), (SELECT category_id FROM categories WHERE name = 'Books' LIMIT 1), 
     'Cloud Architecture Guide', 'Design patterns for modern applications', 39.99, 120, 'BOOK-002', 'https://example.com/images/book-2.jpg', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT DO NOTHING;

-- Insert sample reviews
INSERT INTO reviews (review_id, product_id, user_id, rating, comment, created_at, updated_at)
VALUES 
    (gen_random_uuid(), (SELECT product_id FROM products WHERE sku = 'LAP-001' LIMIT 1), 
     'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 5, 'Excellent laptop! Very fast and reliable.', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), (SELECT product_id FROM products WHERE sku = 'LAP-001' LIMIT 1), 
     'b1ffcd99-9c0b-4ef8-bb6d-6bb9bd380a22', 4, 'Good performance but a bit pricey.', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), (SELECT product_id FROM products WHERE sku = 'PHN-001' LIMIT 1), 
     'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 5, 'Best phone I have ever owned!', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), (SELECT product_id FROM products WHERE sku = 'ACC-001' LIMIT 1), 
     'b1ffcd99-9c0b-4ef8-bb6d-6bb9bd380a22', 4, 'Great sound quality but battery could be better.', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT DO NOTHING;

-- Insert sample carts (one per user)
INSERT INTO carts (cart_id, user_id, created_at, updated_at)
VALUES 
    (gen_random_uuid(), 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (gen_random_uuid(), 'b1ffcd99-9c0b-4ef8-bb6d-6bb9bd380a22', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT DO NOTHING;

-- Insert sample cart items
INSERT INTO cart_items (cart_item_id, cart_id, product_id, quantity, created_at, updated_at)
SELECT gen_random_uuid(), 
       (SELECT cart_id FROM carts WHERE user_id = 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11' LIMIT 1),
       (SELECT product_id FROM products WHERE sku = 'LAP-001' LIMIT 1),
       1,
       CURRENT_TIMESTAMP,
       CURRENT_TIMESTAMP
WHERE EXISTS (SELECT 1 FROM carts WHERE user_id = 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11')
  AND EXISTS (SELECT 1 FROM products WHERE sku = 'LAP-001');

INSERT INTO cart_items (cart_item_id, cart_id, product_id, quantity, created_at, updated_at)
SELECT gen_random_uuid(), 
       (SELECT cart_id FROM carts WHERE user_id = 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11' LIMIT 1),
       (SELECT product_id FROM products WHERE sku = 'ACC-001' LIMIT 1),
       2,
       CURRENT_TIMESTAMP,
       CURRENT_TIMESTAMP
WHERE EXISTS (SELECT 1 FROM carts WHERE user_id = 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11')
  AND EXISTS (SELECT 1 FROM products WHERE sku = 'ACC-001');

-- Insert sample orders
INSERT INTO orders (order_id, user_id, order_number, status, total_amount, shipping_address, billing_address, payment_method, payment_status, created_at, updated_at)
VALUES 
    (gen_random_uuid(), 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'ORD-2024-001', 'DELIVERED', 1499.97, 
     '{"addressLine1":"123 Main Street","city":"New York","state":"NY","postalCode":"10001","country":"USA"}',
     '{"addressLine1":"456 Business Ave","city":"New York","state":"NY","postalCode":"10002","country":"USA"}',
     'CREDIT_CARD', 'COMPLETED', CURRENT_TIMESTAMP - INTERVAL '7 days', CURRENT_TIMESTAMP - INTERVAL '5 days'),
    (gen_random_uuid(), 'b1ffcd99-9c0b-4ef8-bb6d-6bb9bd380a22', 'ORD-2024-002', 'PROCESSING', 299.99, 
     '{"addressLine1":"789 Oak Lane","city":"Los Angeles","state":"CA","postalCode":"90001","country":"USA"}',
     '{"addressLine1":"789 Oak Lane","city":"Los Angeles","state":"CA","postalCode":"90001","country":"USA"}',
     'PAYPAL', 'PENDING', CURRENT_TIMESTAMP - INTERVAL '2 days', CURRENT_TIMESTAMP - INTERVAL '2 days')
ON CONFLICT DO NOTHING;

-- Insert sample order items
INSERT INTO order_items (order_item_id, order_id, product_id, product_name, product_price, quantity, created_at)
SELECT gen_random_uuid(),
       (SELECT order_id FROM orders WHERE order_number = 'ORD-2024-001' LIMIT 1),
       (SELECT product_id FROM products WHERE sku = 'LAP-001' LIMIT 1),
       'ProBook 15 Laptop',
       1299.99,
       1,
       CURRENT_TIMESTAMP - INTERVAL '7 days'
WHERE EXISTS (SELECT 1 FROM orders WHERE order_number = 'ORD-2024-001');

INSERT INTO order_items (order_item_id, order_id, product_id, product_name, product_price, quantity, created_at)
SELECT gen_random_uuid(),
       (SELECT order_id FROM orders WHERE order_number = 'ORD-2024-001' LIMIT 1),
       (SELECT product_id FROM products WHERE sku = 'ACC-001' LIMIT 1),
       'Wireless Earbuds Pro',
       199.99,
       1,
       CURRENT_TIMESTAMP - INTERVAL '7 days'
WHERE EXISTS (SELECT 1 FROM orders WHERE order_number = 'ORD-2024-001');

-- Insert sample payments
INSERT INTO payments (payment_id, order_id, transaction_id, amount, payment_method, payment_status, transaction_date, created_at, updated_at)
VALUES 
    (gen_random_uuid(), (SELECT order_id FROM orders WHERE order_number = 'ORD-2024-001' LIMIT 1), 
     'TXN-001-ABC123', 1499.97, 'CREDIT_CARD', 'COMPLETED', CURRENT_TIMESTAMP - INTERVAL '7 days', CURRENT_TIMESTAMP - INTERVAL '7 days', CURRENT_TIMESTAMP - INTERVAL '5 days'),
    (gen_random_uuid(), (SELECT order_id FROM orders WHERE order_number = 'ORD-2024-002' LIMIT 1), 
     'TXN-002-DEF456', 299.99, 'PAYPAL', 'PENDING', CURRENT_TIMESTAMP - INTERVAL '2 days', CURRENT_TIMESTAMP - INTERVAL '2 days', CURRENT_TIMESTAMP - INTERVAL '2 days')
ON CONFLICT DO NOTHING;

-- Set sequence values (for PostgreSQL serial/identity columns if needed)
-- This is handled automatically by PostgreSQL 10+ identity columns

-- Display summary
SELECT 'Seed data inserted successfully!' AS message;
SELECT COUNT(*) AS user_count FROM users;
SELECT COUNT(*) AS product_count FROM products;
SELECT COUNT(*) AS category_count FROM categories;
SELECT COUNT(*) AS order_count FROM orders;
