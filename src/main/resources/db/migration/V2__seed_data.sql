INSERT INTO categories (name, description) VALUES
    ('Электроника', 'Электронные устройства и аксессуары'),
    ('Книги', 'Книги'),
    ('Одежда', 'Одежда');

INSERT INTO users (username, email, password, role) VALUES
    ('admin', 'admin@example.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'ADMIN'),
    ('user', 'user@example.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'USER');

INSERT INTO products (name, description, price, stock, category_id) VALUES
    ('Смартфон', 'Смартфон последнего поколения', 699.99, 50, 1),
    ('Наушники беспроводные', 'Беспроводные наушники', 199.99, 100, 1),
    ('Книга по изучению Java', 'Изучение Java', 49.99, 200, 2),
    ('Футболка', 'Футболка из хлопка', 29.99, 10, 3);

INSERT INTO carts (user_id, total_price) VALUES (2, 0);
