-- Fix Database Schema - Add Missing user_id Column to Products Table
-- Run this in MySQL Workbench to fix the schema mismatch

USE boutique_inventory;

-- First, let's check the current structure of the products table
DESCRIBE products;

-- Add the missing user_id column to the products table
ALTER TABLE products 
ADD COLUMN user_id INT NOT NULL DEFAULT 1 AFTER category_id;

-- Add foreign key constraint for user_id
ALTER TABLE products 
ADD CONSTRAINT fk_products_user_id 
FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE;

-- Update existing products to have a valid user_id (set to the first user)
UPDATE products 
SET user_id = (SELECT MIN(user_id) FROM users LIMIT 1) 
WHERE user_id IS NULL OR user_id = 0;

-- Verify the changes
DESCRIBE products;

-- Show updated table structure
SELECT 
    COLUMN_NAME,
    DATA_TYPE,
    IS_NULLABLE,
    COLUMN_DEFAULT,
    EXTRA
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_SCHEMA = 'boutique_inventory' 
AND TABLE_NAME = 'products'
ORDER BY ORDINAL_POSITION;

-- Test query to make sure the user_id column works
SELECT COUNT(*) as total_products FROM products;
SELECT COUNT(*) as products_with_user_id FROM products WHERE user_id IS NOT NULL;