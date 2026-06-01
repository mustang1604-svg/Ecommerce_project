CREATE TABLE categories (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(500)
);

CREATE TABLE products (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    description TEXT,
    price       NUMERIC(19, 2) NOT NULL,
    stock       INTEGER NOT NULL DEFAULT 0,
    category_id BIGINT REFERENCES categories (id)
);

CREATE INDEX idx_products_category_id ON products (category_id);
