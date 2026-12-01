CREATE DATABASE IF NOT EXISTS mini_shopping;
USE mini_shopping;

CREATE TABLE IF NOT EXISTS products (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    price DECIMAL(10,2) NOT NULL
);

CREATE TABLE IF NOT EXISTS cart_items (
    id INT PRIMARY KEY AUTO_INCREMENT,
    product_id INT NOT NULL UNIQUE,
    quantity INT NOT NULL DEFAULT 1,
    CONSTRAINT fk_cart_product FOREIGN KEY (product_id)
        REFERENCES products(id) ON DELETE CASCADE
);

-- Insert all four sample products only when the table is empty.
INSERT INTO products (name, description, price)
SELECT sample.name, sample.description, sample.price
FROM (
    SELECT 'Wireless Headphones' AS name,
           'Comfortable headphones for everyday use' AS description,
           1499.00 AS price
    UNION ALL
    SELECT 'Smart Watch', 'Simple smartwatch for daily activities', 1999.00
    UNION ALL
    SELECT 'Backpack', 'Lightweight everyday backpack', 899.00
    UNION ALL
    SELECT 'Water Bottle', 'Reusable stainless steel bottle', 499.00
) AS sample
WHERE NOT EXISTS (SELECT 1 FROM products);
