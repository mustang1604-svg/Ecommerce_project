INSERT INTO categories (name, description) VALUES
    ('Electronics', 'Electronic devices and accessories'),
    ('Books', 'Books and literature'),
    ('Clothing', 'Apparel and fashion');

INSERT INTO products (name, description, price, stock, category_id) VALUES
    ('Smartphone X', 'Latest generation smartphone', 699.99, 50, 1),
    ('Wireless Headphones', 'Noise cancelling headphones', 199.99, 100, 1),
    ('Java Programming Book', 'Complete guide to Java', 49.99, 200, 2),
    ('T-Shirt', 'Cotton casual t-shirt', 29.99, 150, 3);
