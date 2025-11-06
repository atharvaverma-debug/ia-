-- =====================================================
-- SQL Queries to Check Added Products
-- Run these in MySQL Workbench to verify your data
-- =====================================================

-- 1. Basic check - Show all products
SELECT 'All Products:' as Query_Type;
SELECT 
    product_id,
    product_name,
    category_id,
    cost_price,
    retail_price,
    quantity,
    status,
    date_added
FROM products 
ORDER BY date_added DESC;

-- 2. Count total products
SELECT 'Product Count:' as Query_Type;
SELECT COUNT(*) as total_products FROM products;

-- 3. Products with category names (JOIN query)
SELECT 'Products with Categories:' as Query_Type;
SELECT 
    p.product_id,
    p.product_name,
    c.category_name,
    p.cost_price,
    p.retail_price,
    p.quantity,
    p.status,
    p.barcode,
    p.date_added
FROM products p
LEFT JOIN categories c ON p.category_id = c.category_id
ORDER BY p.date_added DESC;

-- 4. Recent products (last 24 hours)
SELECT 'Recent Products (Last 24 Hours):' as Query_Type;
SELECT 
    product_id,
    product_name,
    cost_price,
    retail_price,
    quantity,
    status,
    date_added
FROM products 
WHERE date_added >= DATE_SUB(NOW(), INTERVAL 24 HOUR)
ORDER BY date_added DESC;

-- 5. Products by status
SELECT 'Products by Status:' as Query_Type;
SELECT 
    status,
    COUNT(*) as count,
    GROUP_CONCAT(product_name SEPARATOR ', ') as products
FROM products 
GROUP BY status;

-- 6. Products with images
SELECT 'Products with Images:' as Query_Type;
SELECT 
    product_id,
    product_name,
    image_path,
    CASE 
        WHEN image_path IS NOT NULL AND image_path != '' THEN 'Has Image'
        ELSE 'No Image'
    END as image_status
FROM products
ORDER BY date_added DESC;

-- 7. Most expensive products
SELECT 'Most Expensive Products:' as Query_Type;
SELECT 
    product_name,
    retail_price,
    cost_price,
    (retail_price - cost_price) as profit_margin
FROM products 
ORDER BY retail_price DESC
LIMIT 10;

-- 8. Low stock products
SELECT 'Low Stock Products:' as Query_Type;
SELECT 
    product_name,
    quantity,
    status
FROM products 
WHERE quantity < 10 OR status = 'low-stock'
ORDER BY quantity ASC;

-- 9. Check if specific tables exist and have data
SELECT 'Table Status:' as Query_Type;
SELECT 
    'users' as table_name,
    COUNT(*) as record_count
FROM users
UNION ALL
SELECT 
    'categories' as table_name,
    COUNT(*) as record_count
FROM categories
UNION ALL
SELECT 
    'products' as table_name,
    COUNT(*) as record_count
FROM products
UNION ALL
SELECT 
    'sales' as table_name,
    COUNT(*) as record_count
FROM sales;

-- 10. Latest database activity
SELECT 'Latest Activity:' as Query_Type;
SELECT 
    'Product' as type,
    product_name as name,
    date_added as created_at
FROM products
UNION ALL
SELECT 
    'User' as type,
    username as name,
    created_at
FROM users
ORDER BY created_at DESC
LIMIT 10;