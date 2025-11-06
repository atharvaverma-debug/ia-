-- Quick Product Check - Run this first
USE boutique_inventory;

-- Simple check for products
SELECT COUNT(*) as total_products FROM products;

-- Show all products if any exist
SELECT * FROM products ORDER BY date_added DESC LIMIT 10;

-- If no products, check if tables exist
SHOW TABLES LIKE '%product%';

-- Check table structure
DESCRIBE products;