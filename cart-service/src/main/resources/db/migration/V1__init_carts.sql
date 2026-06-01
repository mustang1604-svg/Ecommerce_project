CREATE TABLE carts (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT NOT NULL UNIQUE,
    total_price NUMERIC(19, 2) NOT NULL DEFAULT 0
);

CREATE TABLE cart_items (
    id            BIGSERIAL PRIMARY KEY,
    cart_id       BIGINT NOT NULL REFERENCES carts (id) ON DELETE CASCADE,
    product_id    BIGINT NOT NULL,
    product_name  VARCHAR(255) NOT NULL,
    product_price NUMERIC(19, 2) NOT NULL,
    quantity      INTEGER NOT NULL,
    UNIQUE (cart_id, product_id)
);

CREATE INDEX idx_cart_items_cart_id ON cart_items (cart_id);
