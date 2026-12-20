-- ============ Seed data (loaded at every start) ============

-- Categories: id 1, 2, 3
INSERT INTO category (name, description) VALUES ('Coffee', 'Hot and iced coffee drinks');
INSERT INTO category (name, description) VALUES ('Tea', 'Black, green and herbal tea');
INSERT INTO category (name, description) VALUES ('Desserts', 'Cakes and sweet snacks');

-- Menu items: id 1..9
INSERT INTO menu_item (name, description, price, available, category_id, image_url) VALUES ('Espresso', 'Strong single shot', 3.50, TRUE, 1, '/images/espresso.png');
INSERT INTO menu_item (name, description, price, available, category_id, image_url) VALUES ('Cappuccino', 'Espresso with milk foam', 4.50, TRUE, 1, '/images/cappuccino.png');
INSERT INTO menu_item (name, description, price, available, category_id, image_url) VALUES ('Latte', 'Espresso with a lot of milk', 5.00, TRUE, 1, '/images/latte.png');
INSERT INTO menu_item (name, description, price, available, category_id, image_url) VALUES ('Iced Americano', 'Espresso with cold water and ice', 4.00, TRUE, 1, '/images/iced-americano.png');
INSERT INTO menu_item (name, description, price, available, category_id, image_url) VALUES ('Green Tea', 'Classic green tea', 2.50, TRUE, 2, '/images/green-tea.png');
INSERT INTO menu_item (name, description, price, available, category_id, image_url) VALUES ('Masala Chai', 'Spiced black tea with milk', 3.50, TRUE, 2, '/images/masala-chai.png');
INSERT INTO menu_item (name, description, price, available, category_id, image_url) VALUES ('Cheesecake', 'New York cheesecake', 6.00, TRUE, 3, '/images/cheesecake.png');
INSERT INTO menu_item (name, description, price, available, category_id, image_url) VALUES ('Croissant', 'Butter croissant', 3.00, TRUE, 3, '/images/croissant.png');
INSERT INTO menu_item (name, description, price, available, category_id, image_url) VALUES ('Tiramisu', 'Italian coffee dessert', 6.50, FALSE, 3, '/images/tiramisu.png');

-- Orders: id 1, 2, 3
INSERT INTO orders (customer_name, phone, status, created_at) VALUES ('Aigerim', '+996700111222', 'COMPLETED', TIMESTAMP '2026-12-14 09:15:00');
INSERT INTO orders (customer_name, phone, status, created_at) VALUES ('Daniyar', '+996555333444', 'PREPARING', TIMESTAMP '2026-12-15 10:30:00');
INSERT INTO orders (customer_name, phone, status, created_at) VALUES ('Mira', '+996777555666', 'NEW', TIMESTAMP '2026-12-15 11:05:00');

-- Order lines (N:M between orders and menu_item)
INSERT INTO order_item (order_id, menu_item_id, quantity, price) VALUES (1, 2, 2, 4.50);
INSERT INTO order_item (order_id, menu_item_id, quantity, price) VALUES (1, 7, 1, 6.00);
INSERT INTO order_item (order_id, menu_item_id, quantity, price) VALUES (2, 3, 1, 5.00);
INSERT INTO order_item (order_id, menu_item_id, quantity, price) VALUES (2, 8, 2, 3.00);
INSERT INTO order_item (order_id, menu_item_id, quantity, price) VALUES (3, 1, 1, 3.50);
INSERT INTO order_item (order_id, menu_item_id, quantity, price) VALUES (3, 6, 1, 3.50);

-- Employees. Passwords: Manager bob -> admin123, all others -> staff123 (stored as SHA-256 hash)
INSERT INTO employee (name, surname, role, salary, username, password_hash) VALUES ('Alice', 'Smith', 'Barista', 2500, 'alice', '10176e7b7b24d317acfcf8d2064cfd2f24e154f7b5a96603077d5ef813d6a6b6');
INSERT INTO employee (name, surname, role, salary, username, password_hash) VALUES ('Bob', 'Johnson', 'Manager', 4000, 'bob', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9');
INSERT INTO employee (name, surname, role, salary, username, password_hash) VALUES ('Aigerim', 'Tokonova', 'Cashier', 2200, 'aigerim', '10176e7b7b24d317acfcf8d2064cfd2f24e154f7b5a96603077d5ef813d6a6b6');
INSERT INTO employee (name, surname, role, salary, username, password_hash) VALUES ('Daniyar', 'Asanov', 'Barista', 2600, 'daniyar', '10176e7b7b24d317acfcf8d2064cfd2f24e154f7b5a96603077d5ef813d6a6b6');
INSERT INTO employee (name, surname, role, salary, username, password_hash) VALUES ('Mira', 'Lee', 'Cashier', 2300, 'mira', '10176e7b7b24d317acfcf8d2064cfd2f24e154f7b5a96603077d5ef813d6a6b6');
