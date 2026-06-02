create database cinema_db;
use cinema_db;

drop database cinema_db;

-- Roles del sistema
CREATE TABLE roles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

-- Usuarios con password cifrado
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    enabled BOOLEAN DEFAULT TRUE,
    role_id INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (role_id) REFERENCES roles(id)
);

-- Datos iniciales de roles
INSERT INTO roles (name) VALUES ('ROLE_ADMIN');
INSERT INTO roles (name) VALUES ('ROLE_CASHIER');
INSERT INTO roles (name) VALUES ('ROLE_DOORMAN');

INSERT INTO roles (name) VALUES ('ROLE_CLIENT');

-- Password 'admin123' cifrado con BCrypt
INSERT INTO users (username, password, email, enabled, role_id) 
VALUES (
    'admin',
    '$2a$12$UavfPd4m14yiumYv01aXJ.nXNLW6iTdbrJKEqP0.SrjDRLA1UAFFW',
    'admin@cinema.com',
    1,
    1
);
-- ------------------------------------------------------------------------
-- Peliculas
CREATE TABLE movies (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    genre VARCHAR(50) NOT NULL,
    duration INT NOT NULL COMMENT 'duracion en minutos',
    description TEXT,
    status ENUM('ACTIVE', 'INACTIVE') DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

SET SQL_SAFE_UPDATES = 0;

ALTER TABLE movies ADD COLUMN image_url VARCHAR(500);

UPDATE movies SET image_url = 'https://image.tmdb.org/t/p/w500/or06FN3Dka5tukK1e9sl16pB3iy.jpg'
WHERE title = 'Avengers Endgame';

UPDATE movies SET image_url = 'https://image.tmdb.org/t/p/w500/2bXbqYdUdNVa8VIWXVfclP2ICtT.jpg'
WHERE title = 'The Lion King';

UPDATE movies SET image_url = 'https://image.tmdb.org/t/p/w500/oYuLEt3zVCKq57qu2F8dT7NIa6f.jpg'
WHERE title = 'Inception';

SET SQL_SAFE_UPDATES = 1;



-- Funciones o proyecciones
CREATE TABLE showings (
    id INT AUTO_INCREMENT PRIMARY KEY,
    movie_id INT NOT NULL,
    room VARCHAR(20) NOT NULL,
    show_date DATE NOT NULL,
    show_time TIME NOT NULL,
    capacity INT NOT NULL,
    available_seats INT NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    status ENUM('SCHEDULED', 'CANCELLED', 'FINISHED') DEFAULT 'SCHEDULED',
    FOREIGN KEY (movie_id) REFERENCES movies(id)
);

-- Boletos
CREATE TABLE tickets (
    id INT AUTO_INCREMENT PRIMARY KEY,
    showing_id INT NOT NULL,
    user_id INT NOT NULL,
    seat VARCHAR(10) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    status ENUM('ACTIVE', 'CANCELLED') DEFAULT 'ACTIVE',
    purchased_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (showing_id) REFERENCES showings(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Datos de prueba
INSERT INTO movies (title, genre, duration, description) VALUES
('Avengers Endgame', 'Accion', 181, 'Los Avengers se unen para revertir el chasquido de Thanos'),
('The Lion King', 'Animacion', 118, 'El rey leon regresa en una epica aventura'),
('Inception', 'Ciencia Ficcion', 148, 'Un ladron que roba secretos a traves de los suenos');

INSERT INTO showings (movie_id, room, show_date, show_time, capacity, available_seats, price) VALUES
(1, 'Sala 1', '2026-05-20', '14:00:00', 100, 100, 15.00),
(1, 'Sala 2', '2026-05-20', '18:00:00', 80, 80, 15.00),
(2, 'Sala 3', '2026-05-21', '16:00:00', 60, 60, 12.00);

-- ------------------------------------------------------------------------

-- Productos de dulceria
CREATE TABLE snack_products (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    price DECIMAL(10,2) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    category ENUM('BEBIDA', 'COMIDA', 'DULCE', 'COMBO') NOT NULL,
    status ENUM('ACTIVE', 'INACTIVE') DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Ordenes de dulceria
CREATE TABLE snack_orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    total DECIMAL(10,2) NOT NULL,
    status ENUM('PENDING', 'COMPLETED', 'CANCELLED') DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Detalle de ordenes
CREATE TABLE snack_order_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES snack_orders(id),
    FOREIGN KEY (product_id) REFERENCES snack_products(id)
);

-- Datos de prueba
INSERT INTO snack_products (name, description, price, stock, category) VALUES
('Coca Cola', 'Bebida gaseosa 500ml', 5.00, 100, 'BEBIDA'),
('Agua San Luis', 'Agua mineral 600ml', 3.50, 100, 'BEBIDA'),
('Canchita Grande', 'Canchita con mantequilla', 8.00, 50, 'COMIDA'),
('Canchita Pequeña', 'Canchita con mantequilla', 5.00, 50, 'COMIDA'),
('Nachos', 'Nachos con queso', 10.00, 30, 'COMIDA'),
('Combo 1', 'Canchita grande + Coca Cola', 12.00, 30, 'COMBO'),
('Combo 2', 'Nachos + Agua + Dulce', 15.00, 20, 'COMBO'),
('Chocolate', 'Barra de chocolate', 4.00, 80, 'DULCE');

-- ------------------------------------------------------------------------

CREATE TABLE access_logs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ticket_id INT NOT NULL,
    validated_by INT NOT NULL COMMENT 'usuario que valida el acceso',
    validated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status ENUM('GRANTED', 'DENIED') NOT NULL,
    denial_reason VARCHAR(255),
    FOREIGN KEY (ticket_id) REFERENCES tickets(id),
    FOREIGN KEY (validated_by) REFERENCES users(id)
);

INSERT INTO users (username, password, email, enabled, role_id)
VALUES (
    'portero1',
    '$2a$12$RSjejkPEH6MpkAqW0UgMXeYYNMZO2SR8qlRQiNt/WDe4qrUxGgMqi',
    'portero@cinema.com',
    1,
    3
);

SELECT * FROM roles;
select *from users;
DELETE FROM users WHERE username = 'portero1';


-- Boleto activo de prueba
INSERT INTO tickets (showing_id, user_id, seat, price, status)
VALUES (1, 2, 'B1', 15.00, 'ACTIVE');


-- Tabla principal de ventas
CREATE TABLE sales (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    cashier_id INT NOT NULL COMMENT 'usuario que procesó la venta',
    sale_type ENUM('TICKET', 'SNACK', 'MIXED') NOT NULL,
    total DECIMAL(10,2) NOT NULL,
    status ENUM('COMPLETED', 'CANCELLED') DEFAULT 'COMPLETED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (cashier_id) REFERENCES users(id)
);

-- Detalle de venta — boletos
CREATE TABLE sale_tickets (
    id INT AUTO_INCREMENT PRIMARY KEY,
    sale_id INT NOT NULL,
    ticket_id INT NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (sale_id) REFERENCES sales(id),
    FOREIGN KEY (ticket_id) REFERENCES tickets(id)
);

-- Detalle de venta — productos dulcería
CREATE TABLE sale_snacks (
    id INT AUTO_INCREMENT PRIMARY KEY,
    sale_id INT NOT NULL,
    snack_order_id INT NOT NULL,
    total DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (sale_id) REFERENCES sales(id),
    FOREIGN KEY (snack_order_id) REFERENCES snack_orders(id)
);




