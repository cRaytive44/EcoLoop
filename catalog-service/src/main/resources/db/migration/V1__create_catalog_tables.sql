CREATE TABLE products (
    id UUID PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    category VARCHAR(50) NOT NULL,
    unit VARCHAR(30) NOT NULL,
    minimum_order_quantity NUMERIC(12, 3) NOT NULL,
    order_quantity_increment NUMERIC(12, 3) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT chk_product_minimum_quantity
        CHECK (minimum_order_quantity > 0),

    CONSTRAINT chk_product_quantity_increment
        CHECK (order_quantity_increment > 0)
);

CREATE TABLE product_pricing (
    product_id UUID PRIMARY KEY REFERENCES products(id),
    price_per_unit NUMERIC(12, 4) NOT NULL,
    currency CHAR(3) NOT NULL,

    CONSTRAINT chk_product_price
        CHECK (price_per_unit > 0)
);

CREATE TABLE inventory_items (
    id UUID PRIMARY KEY,
    product_id UUID NOT NULL UNIQUE REFERENCES products(id),
    on_hand_quantity NUMERIC(12, 3) NOT NULL DEFAULT 0,
    reserved_quantity NUMERIC(12, 3) NOT NULL DEFAULT 0,

    CONSTRAINT chk_on_hand_quantity
        CHECK (on_hand_quantity >= 0),

    CONSTRAINT chk_reserved_quantity
        CHECK (reserved_quantity >= 0),

    CONSTRAINT chk_reserved_not_above_on_hand
        CHECK (reserved_quantity <= on_hand_quantity)
);
