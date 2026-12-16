CREATE TABLE customers (
                           id          BIGSERIAL PRIMARY KEY,
                           name        VARCHAR(120) NOT NULL,
                           email       VARCHAR(150) NOT NULL UNIQUE,
                           created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE TABLE products (
                          id          BIGSERIAL PRIMARY KEY,
                          sku         VARCHAR(50)  NOT NULL UNIQUE,
                          name        VARCHAR(150) NOT NULL,
                          price       NUMERIC(10, 2) NOT NULL CHECK (price >= 0),
                          stock       INTEGER NOT NULL CHECK (stock >= 0),
                          version     BIGINT NOT NULL DEFAULT 0,
                          created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE TABLE orders (
                        id           BIGSERIAL PRIMARY KEY,
                        customer_id  BIGINT NOT NULL REFERENCES customers(id),
                        status       VARCHAR(20) NOT NULL CHECK (status IN ('PENDING', 'CONFIRMED', 'CANCELLED')),
                        total_amount NUMERIC(10, 2) NOT NULL DEFAULT 0,
                        created_at   TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE TABLE order_items (
                             id          BIGSERIAL PRIMARY KEY,
                             order_id    BIGINT NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
                             product_id  BIGINT NOT NULL REFERENCES products(id),
                             quantity    INTEGER NOT NULL CHECK (quantity > 0),
                             unit_price  NUMERIC(10, 2) NOT NULL CHECK (unit_price >= 0)
);

CREATE INDEX idx_orders_customer_id ON orders(customer_id);
CREATE INDEX idx_order_items_order_id ON order_items(order_id);