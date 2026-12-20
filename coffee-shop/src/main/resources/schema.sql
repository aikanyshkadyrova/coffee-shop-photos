-- ============ Coffee Shop database schema ============

-- Menu categories (Coffee, Tea, Desserts...)
CREATE TABLE IF NOT EXISTS category (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(50)  NOT NULL UNIQUE,
    description VARCHAR(255)
);

-- Menu items. category 1 : N menu_item
CREATE TABLE IF NOT EXISTS menu_item (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100)  NOT NULL,
    description VARCHAR(255),
    price       DECIMAL(10,2) NOT NULL CHECK (price > 0),
    available   BOOLEAN       NOT NULL DEFAULT TRUE,
    category_id BIGINT        NOT NULL,
    image_url   VARCHAR(255),          -- photo of the item (can be empty)
    FOREIGN KEY (category_id) REFERENCES category(id)
);

-- Customer orders
CREATE TABLE IF NOT EXISTS orders (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_name VARCHAR(100) NOT NULL,
    phone         VARCHAR(20)  NOT NULL,
    status        VARCHAR(20)  NOT NULL,
    created_at    TIMESTAMP    NOT NULL
);

-- Order lines. orders N : M menu_item (with quantity and price at the moment of ordering)
CREATE TABLE IF NOT EXISTS order_item (
    order_id     BIGINT        NOT NULL,
    menu_item_id BIGINT        NOT NULL,
    quantity     INT           NOT NULL CHECK (quantity > 0),
    price        DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (order_id, menu_item_id),
    FOREIGN KEY (order_id)     REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (menu_item_id) REFERENCES menu_item(id)
);

-- Employees (they log in to the staff panel or, if Manager, to the admin panel)
CREATE TABLE IF NOT EXISTS employee (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    surname       VARCHAR(100) NOT NULL,
    role          VARCHAR(50)  NOT NULL,
    salary        DOUBLE       NOT NULL,
    username      VARCHAR(30)  NOT NULL UNIQUE,
    password_hash VARCHAR(64)  NOT NULL   -- SHA-256, never the plain password
);
