-- =====================
-- CREACION DE BASE DE DATOS
-- =====================
CREATE DATABASE Wines;
GO
USE Wines;
GO

-- =====================================================
-- 1. TABLAS MAESTRAS 
-- =====================================================



CREATE TABLE [user] (
    id INT IDENTITY(1,1) PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) DEFAULT 'user',
    created_at DATETIME2 DEFAULT GETDATE(),
    deleted_at DATETIME2 NULL,
    is_active BIT DEFAULT 1
);

CREATE TABLE customer (
    id INT IDENTITY(1,1) NOT NULL,
    name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    phone CHAR(9) NULL,
    email VARCHAR(120) NULL,
    address VARCHAR(150) NULL,
    state VARCHAR(10) NOT NULL DEFAULT 'Activo',
    user_id INT NOT NULL,
    CONSTRAINT customer_pk PRIMARY KEY (id),
);

CREATE TABLE product (
    id INT IDENTITY(1,1) NOT NULL,
    code VARCHAR(10) NOT NULL UNIQUE,
    product_name VARCHAR(80) NOT NULL,
    product_size INT NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    product_category VARCHAR(20) NOT NULL CHECK (product_category IN ('Vino','Pisco','Brandy','Crema')),
    product_description VARCHAR(MAX) NOT NULL,
    awards VARCHAR(50) NULL,
    vintage_year INT NOT NULL,
    register_date DATE NOT NULL,    
    series  VARCHAR(50) NULL,
    stock INT NOT NULL,
    state BIT NOT NULL DEFAULT 1,
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME2 NULL,
    deleted_at DATETIME2 NULL,
    restored_at DATETIME2 NULL,
    CONSTRAINT product_pk PRIMARY KEY (id)
);

CREATE TABLE promotion (
    id INT IDENTITY(1,1) NOT NULL,
    name VARCHAR(50) NOT NULL,
    description VARCHAR(MAX) NOT NULL,
    discountPercent INT NOT NULL,
    startDate DATE NOT NULL,
    endDate DATE NOT NULL,
    CONSTRAINT promotion_pk PRIMARY KEY (id)
);

CREATE TABLE tasting_event (
    id INT IDENTITY(1,1) NOT NULL,
    event_name VARCHAR(150) NOT NULL,
    event_description TEXT NOT NULL,
    event_date DATE NOT NULL,
    max_capacity INT NOT NULL CHECK (max_capacity > 0),
    price_per_person DECIMAL(10,2) NOT NULL CHECK (price_per_person > 0),
    state VARCHAR(20) NOT NULL DEFAULT 'Activo',
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME2 NULL,
    deleted_at DATETIME2 NULL,
    restored_at DATETIME2 NULL,
    CONSTRAINT tasting_event_pk PRIMARY KEY (id)
);

CREATE TABLE location (
    id INT IDENTITY(1,1) NOT NULL,
    address VARCHAR(150) NOT NULL,
    ubigeo VARCHAR(6) NOT NULL,
    latitude DECIMAL(10,8) NOT NULL,
    longitude DECIMAL(10,8) NOT NULL,
    additional_details TEXT NOT NULL,
    status BIT NOT NULL,
    tasting_event_id INT NOT NULL,
    CONSTRAINT location_pk PRIMARY KEY (id)
);
GO

-- =====================================================
-- 2. TABLAS TRANSACCIONALES
-- =====================================================
CREATE TABLE productPromotion (
    id INT IDENTITY(1,1) NOT NULL,
    promotion_id INT NOT NULL,
    product_id INT NOT NULL,
    CONSTRAINT productPromotion_pk PRIMARY KEY (id)
);

CREATE TABLE sale (
    id INT IDENTITY(1,1) NOT NULL,
    customer_id INT NOT NULL,
    sale_date DATE NOT NULL,
    delivery_type VARCHAR(20) NOT NULL CHECK (delivery_type IN ('Delivery','En Empresa')),
    payment_method VARCHAR(20) NOT NULL CHECK (payment_method IN ('Monedero Digital','Tarjeta')),
    CONSTRAINT sale_pk PRIMARY KEY (id)
);

CREATE TABLE sale_detail (
    id INT IDENTITY(1,1) NOT NULL,
    product_id INT NOT NULL,
    sale_id INT NOT NULL,
    quantity INT NOT NULL,
    price_sale DECIMAL(10,2) NOT NULL,
    CONSTRAINT sale_detail_pk PRIMARY KEY (id)
);

CREATE TABLE sale_summary (
    id INT IDENTITY(1,1) NOT NULL,
    sale_id INT NOT NULL,
    total_calculated_sale DECIMAL(10,2) NOT NULL,
    CONSTRAINT sale_summary_pk PRIMARY KEY (id)
);

CREATE TABLE reservation (
    id INT IDENTITY(1,1) NOT NULL,
    status CHAR(1) NOT NULL,
    customer_id INT NOT NULL,
    reservationDate DATE NOT NULL,
    reservationTime DATETIME NOT NULL,
    numberOfPeople INT NOT NULL,
    tasting_event_id INT NOT NULL,
    CONSTRAINT reservation_pk PRIMARY KEY (id)
);

CREATE TABLE reservationGuest (
    id INT IDENTITY(1,1) NOT NULL,
    reservation_id INT NOT NULL,
    customer_id INT NULL,
    first_name VARCHAR(20) NOT NULL,
    last_name VARCHAR(20) NOT NULL,
    email VARCHAR(30) NOT NULL,
    age INT NOT NULL,
    preferences TEXT NOT NULL,
    status BIT NOT NULL,
    CONSTRAINT reservationGuest_pk PRIMARY KEY (id)
);
GO

-- =====================================================
-- 3. FOREIGN KEYS
-- =====================================================
ALTER TABLE productPromotion 
ADD CONSTRAINT FK_productPromotion_product FOREIGN KEY (product_id) REFERENCES product(id);

ALTER TABLE productPromotion 
ADD CONSTRAINT FK_productPromotion_promotion FOREIGN KEY (promotion_id) REFERENCES promotion(id);

ALTER TABLE sale 
ADD CONSTRAINT FK_sale_customer FOREIGN KEY (customer_id) REFERENCES customer(id);

ALTER TABLE sale_detail 
ADD CONSTRAINT FK_sale_detail_product FOREIGN KEY (product_id) REFERENCES product(id);

ALTER TABLE sale_detail 
ADD CONSTRAINT FK_sale_detail_sale FOREIGN KEY (sale_id) REFERENCES sale(id);

ALTER TABLE sale_summary 
ADD CONSTRAINT FK_sale_summary_sale FOREIGN KEY (sale_id) REFERENCES sale(id);

ALTER TABLE reservation 
ADD CONSTRAINT FK_reservation_customer FOREIGN KEY (customer_id) REFERENCES customer(id);

ALTER TABLE reservation 
ADD CONSTRAINT FK_reservation_tasting_event FOREIGN KEY (tasting_event_id) REFERENCES tasting_event(id);

ALTER TABLE reservationGuest 
ADD CONSTRAINT FK_reservationGuest_reservation FOREIGN KEY (reservation_id) REFERENCES reservation(id);

ALTER TABLE location 
ADD CONSTRAINT FK_location_tasting_event FOREIGN KEY (tasting_event_id) REFERENCES tasting_event(id);

ALTER TABLE product 
ADD CONSTRAINT UQ_product_name UNIQUE (product_name);

ALTER TABLE tasting_event
ADD CONSTRAINT UQ_event_name UNIQUE (event_name);
GO

-- =====================================================
-- 4. INSERTS
-- =====================================================
-- [user]
INSERT INTO [user] (full_name, email, password, role, is_active)
VALUES 
('wines', 'admin@wines.com',  'pwd_admin', 'admin', 1),
('laura', 'laura@wines.com',  'pwd_laura', 'user',  1),
('miguel', 'miguel@wines.com', 'pwd_miguel','user',  1),
('sofia', 'sofia@wines.com',  'pwd_sofia', 'user',  1),
('andres', 'andres@wines.com', 'pwd_andres','user',  0),
('vale', 'vale@wines.com',   'pwd_vale',  'user',  1),
('diego', 'diego@wines.com',  'pwd_diego', 'user',  1),
('camila', 'camila@wines.com', 'pwd_camila','user',  1),
('pablo', 'pablo@wines.com',  'pwd_pablo', 'user',  1);

-- customer
INSERT INTO customer (name, last_name, phone, email, address, state, user_id)
VALUES 
('Laura',   'Fernández', '933444555', 'laura.fernandez@gmail.com', 'Calle Los Jazmines 234', 'Activo',   2),
('Miguel',  'Torres',    '944555666', 'miguel.torres@hotmail.com', 'Av. Las Palmeras 567',   'Activo',   3),
('Sofía',   'Díaz',      '955666777', 'sofia.diaz@gmail.com',      'Jr. Los Robles 890',     'Activo',   4),
('Andrés',  'Mendoza',   '966777888', 'andres.mendoza@outlook.com','Calle Las Orquídeas 123','Inactivo', 5),
('Valentina','Rojas',    '977888999', 'valentina.rojas@gmail.com', 'Av. Los Cedros 456',     'Activo',   6),
('Diego',   'Silva',     '988999000', 'diego.silva@hotmail.com',   'Jr. Las Fresias 789',    'Activo',   7),
('Camila',  'Herrera',   '999000111', 'camila.herrera@gmail.com',  'Calle Los Tulipanes 321','Activo',   8),
('Pablo',   'Soto',      '900111222', 'pablo.soto@gmail.com',      'Av. Los Pinos 654',      'Activo',   9),
('Admin',   'System',    '911222333', 'admin.system@wines.com',    'Av. Principal 000',      'Activo',   1);

-- Product
INSERT INTO product (code, product_name, product_size, price, product_category, product_description, awards, vintage_year, register_date, series, stock, state)
VALUES
('P001', 'Vino Tinto Malbec', 750, 45.00, 'Vino', 'Vino tinto suave y afrutado', 'Medalla de Oro 2023', 2022, '2025-01-15', 'LOTE-A1', 50, 1),
('P002', 'Pisco Quebranta', 500, 60.00, 'Pisco', 'Pisco de uva quebranta artesanal', 'Medalla de Plata 2024', 2023, '2025-01-20', 'LOTE-B1', 80, 1),
('P003', 'Brandy Especial', 700, 75.00, 'Brandy', 'Brandy añejado 5 años', NULL, 2021, '2025-02-10', 'LOTE-C1', 40, 1),
('P004', 'Crema de Pisco Café', 500, 35.00, 'Crema', 'Licor crema sabor café', NULL, 2024, '2025-02-18', 'LOTE-D1', 60, 1),
('P005', 'Vino Reserva Cabernet', 750, 85.00, 'Vino', 'Vino reserva de cabernet sauvignon', 'Medalla de Bronce 2022', 2020, '2025-03-05', 'LOTE-E1', 30, 1),
('P006', 'Vino Blanco Chardonnay', 750, 50.00, 'Vino', 'Vino blanco fresco y floral', 'Medalla de Oro 2023', 2022, '2025-04-01', 'LOTE-F1', 45, 1),
('P007', 'Pisco Acholado', 700, 65.00, 'Pisco', 'Pisco blend de uvas aromáticas', 'Medalla de Oro 2024', 2023, '2025-04-10', 'LOTE-G1', 70, 1),
('P008', 'Brandy VSOP', 750, 90.00, 'Brandy', 'Brandy añejado 8 años en roble', 'Medalla de Oro 2022', 2019, '2025-04-15', 'LOTE-H1', 25, 1),
('P009', 'Crema de Pisco Chocolate', 500, 40.00, 'Crema', 'Licor crema sabor chocolate', NULL, 2024, '2025-04-20', 'LOTE-I1', 55, 1),
('P010', 'Vino Espumante Brut', 750, 70.00, 'Vino', 'Espumante con burbuja fina y persistente', 'Medalla de Plata 2024', 2023, '2025-04-25', 'LOTE-J1', 35, 1);

-- Promotion
INSERT INTO promotion (name, description, discountPercent, startDate, endDate)
VALUES
('Promo Verano', 'Descuento especial en vinos tintos', 15, '2025-01-01', '2025-02-15'),
('Día del Pisco', 'Promoción en piscos seleccionados', 20, '2025-02-01', '2025-02-10'),
('Brandy Lovers', 'Descuento en brandy de 5 años', 10, '2025-03-01', '2025-03-31'),
('Semana Santa', 'Ofertas en vinos de reserva', 25, '2025-04-01', '2025-04-15'),
('Fiesta del Sabor', 'Promoción en cremas de pisco', 18, '2025-05-01', '2025-05-10');

-- Tasting Event
INSERT INTO tasting_event (event_name, event_description, event_date, max_capacity, price_per_person, state)
VALUES
('Cata de Vinos Tintos', 'Degustación de vinos tintos nacionales', '2025-10-10', 50, 120.50, 'Activo'),
('Cata de Vinos Blancos', 'Degustación de vinos blancos premium', '2025-10-15', 40, 150.00, 'Activo'),
('Maridaje de Quesos y Vinos', 'Experiencia de quesos con vinos', '2025-10-20', 60, 180.00, 'Activo'),
('Cata Internacional', 'Vinos de regiones del mundo', '2025-10-25', 70, 200.00, 'Activo'),
('Cata Especial Premium', 'Degustación exclusiva de vinos premiados', '2025-11-01', 30, 250.00, 'Activo'),
('Cata de Piscos Artesanales', 'Degustación de piscos de pequeños productores', '2025-11-05', 45, 160.00, 'Activo'),
('Cata de Brandy y Cigarro', 'Maridaje de brandy con puros premium', '2025-11-10', 25, 300.00, 'Activo'),
('Cata de Cremas de Pisco', 'Degustación de cremas de pisco artesanales', '2025-11-15', 55, 140.00, 'Activo'),
('Cata de Vinos de Desayuno', 'Vinos ligeros para acompañar desayunos', '2025-11-20', 35, 110.00, 'Activo'),
('Cata de Vinos Postre', 'Vinos dulces y espumantes para postres', '2025-11-25', 40, 170.00, 'Activo');

-- Location
INSERT INTO location (address, ubigeo, latitude, longitude, additional_details, status, tasting_event_id)
VALUES
('Av. Primavera 100', '150101', -12.046374, -77.042793, 'Salón Principal', 1, 1),
('Jr. Los Cedros 200', '150102', -12.056374, -77.052793, 'Terraza con vista', 1, 2),
('Av. Arequipa 300', '150103', -12.066374, -77.062793, 'Sala de catas', 1, 3),
('Calle Limoneros 400', '150104', -12.076374, -77.072793, 'Espacio VIP', 1, 4),
('Jr. Olivos 500', '150105', -12.086374, -77.082793, 'Patio al aire libre', 1, 5);

-- ProductPromotion
INSERT INTO productPromotion (promotion_id, product_id)
VALUES
(1, 1), (2, 2), (3, 3), (4, 5), (5, 4);

-- Sale
INSERT INTO sale (customer_id, sale_date, delivery_type, payment_method)
VALUES
(1, '2025-03-10', 'Delivery', 'Tarjeta'),
(2, '2025-03-12', 'En Empresa', 'Monedero Digital'),
(3, '2025-03-15', 'Delivery', 'Tarjeta');

-- SaleDetail
INSERT INTO sale_detail (product_id, sale_id, quantity, price_sale)
VALUES
(1, 1, 2, 90.00),
(2, 2, 1, 60.00),
(3, 3, 1, 75.00);

-- SaleSummary
INSERT INTO sale_summary (sale_id, total_calculated_sale)
VALUES
(1, 90.00),
(2, 60.00),
(3, 75.00);

-- Reservation
INSERT INTO reservation (status, customer_id, reservationDate, reservationTime, numberOfPeople, tasting_event_id)
VALUES
('A', 1, '2025-10-05', '2025-10-05 18:00:00', 2, 1),
('A', 2, '2025-10-06', '2025-10-06 19:00:00', 3, 2),
('C', 3, '2025-10-07', '2025-10-07 17:30:00', 4, 3);

-- ReservationGuest
INSERT INTO reservationGuest (reservation_id, customer_id, first_name, last_name, email, age, preferences, status)
VALUES
(1, 1, 'Pedro', 'Gomez', 'pedro.gomez@email.com', 28, 'Prefiere vino seco', 1),
(2, 2, 'Lucia', 'Martinez', 'lucia.martinez@email.com', 30, 'Sin gluten', 1),
(3, NULL, 'Jose', 'Diaz', 'jose.diaz@email.com', 35, 'Vegano', 1);
GO

-- === LISTADOS ===
SELECT * FROM customer;
SELECT * FROM product;
SELECT * FROM promotion;
SELECT * FROM tasting_event;
SELECT * FROM sale;
SELECT * FROM sale_detail;
SELECT * FROM sale_summary;
SELECT * FROM reservation;
SELECT * FROM reservationGuest;
GO

-- === ACTUALIZACIONES ===
UPDATE customer SET state = 'Inactivo' WHERE id = 1;
UPDATE product SET stock = 45 WHERE id = 1;
UPDATE tasting_event SET event_date = '2025-10-12' WHERE id = 1;
GO

-- =====================================================
-- 4. ACTUALIZACIÓN DE DATOS
-- =====================================================

-- === MAESTRAS ===
-- 1. Cambiar estado de un cliente
UPDATE customer
SET state = 'Activo'
WHERE id = 2;

-- 2. Actualizar stock de un producto
UPDATE product
SET stock = stock - 5
WHERE id = 1;

-- 3. Modificar fecha de fin de una promoción
UPDATE promotion
SET endDate = '2025-06-30'
WHERE id = 1;

-- 4. Cambiar precio de un evento
UPDATE tasting_event
SET price_per_person = 135.00
WHERE id = 2;

-- 5. Cambiar código de producto (maestra)
UPDATE product
SET code = 'P014'
WHERE id = 5;

-- 6. Actualizar serie de producto (maestra)
UPDATE product
SET series = 'LOTE-2025-X'
WHERE id = 1;

-- === TRANSACCIONALES ===
-- 7. Cambiar método de pago en una venta
UPDATE sale
SET payment_method = 'Monedero Digital'
WHERE id = 1;

-- 8. Aumentar cantidad en un detalle de venta
UPDATE sale_detail
SET quantity = 3
WHERE id = 1;

-- 9. Cancelar una reserva (cambiar estado)
UPDATE reservation
SET status = 'C'
WHERE id = 1;

-- 10. Actualizar preferencias de un invitado
UPDATE reservationGuest
SET preferences = 'Prefiere vinos secos y sin azúcar'
WHERE id = 1;







INSERT INTO product (code, product_name, product_size, price, product_category, product_description, awards, vintage_year, register_date, series, stock, state)
VALUES
('P017', 'Vino Pinot Noir', 750, 78.00, 'Vino', 'Vino tinto ligero y afrutado, muy versátil', 'NULL', 2022, '2025-08-01', 'LOTE-Q1', 40, 1),
('P018', 'Brandy Solera', 700, 68.00, 'Brandy', 'Brandy joven, sistema de añejamiento dinámico (solera)', 'NULL', 2020, '2025-08-10', 'LOTE-R1', 55, 1),
('P019', 'Crema de Pisco Vainilla', 500, 35.00, 'Crema', 'Licor crema suave con esencia natural de vainilla', 'NULL', 2024, '2025-09-01', 'LOTE-S1', 65, 1),
('P020', 'Vino Espumante Demi Sec', 750, 72.00, 'Vino', 'Espumante semiseco, más dulce que el brut', 'Medalla de Plata 2024', 2023, '2025-09-15', 'LOTE-T1', 38, 1),
('P021', 'Pisco Acholado Premium', 750, 80.00, 'Pisco', 'Pisco Acholado de reserva, blend complejo y balanceado', 'Medalla de Oro 2024', 2023, '2025-09-25', 'LOTE-U1', 40, 1),
('P022', 'Vino Tinto Blend Reserva', 750, 105.00, 'Vino', 'Corte de Malbec y Cabernet, añejado 18 meses', 'Medalla de Platino 2023', 2020, '2025-10-05', 'LOTE-V1', 25, 1),
('P023', 'Brandy VSOP Edición Limitada', 750, 150.00, 'Brandy', 'Brandy añejado en barricas de roble francés, suave y complejo', 'Medalla de Oro 2024', 2017, '2025-10-15', 'LOTE-W1', 15, 1),
('P024', 'Crema de Pisco Algarrobina', 500, 41.00, 'Crema', 'Licor crema con el dulzor y aroma de la algarrobina', 'NULL', 2024, '2025-10-25', 'LOTE-X1', 50, 1),
('P025', 'Vino Blanco Late Harvest', 375, 45.00, 'Vino', 'Vino de postre, dulce y concentrado, en botella pequeña', 'Medalla de Plata 2023', 2023, '2025-11-05', 'LOTE-Y1', 30, 1),
('P026', 'Pisco Torontel', 500, 68.00, 'Pisco', 'Pisco Puro de uva Torontel, muy aromático y floral', 'NULL', 2024, '2025-11-15', 'LOTE-Z1', 60, 1),
('P027', 'Brandy Solera Gran Reserva', 700, 95.00, 'Brandy', 'Brandy de alta calidad, añejamiento extendido por solera', 'Medalla de Oro 2022', 2018, '2025-11-25', 'LOTE-AA1', 20, 1),
('P028', 'Vino Espumante Extra Brut', 750, 65.00, 'Vino', 'Espumante muy seco con acidez marcada y refrescante', 'Medalla de Bronce 2024', 2024, '2025-12-05', 'LOTE-BB1', 45, 1),
('P029', 'Crema de Pisco Cacao', 500, 39.00, 'Crema', 'Licor crema con cacao puro, sabor intenso y cremoso', 'NULL', 2024, '2025-12-15', 'LOTE-CC1', 75, 1),
('P030', 'Vino Carménère', 750, 82.00, 'Vino', 'Vino tinto de cuerpo medio, notas a pimiento rojo y frutos negros', 'Medalla de Plata 2024', 2022, '2025-12-25', 'LOTE-DD1', 35, 1);


select * from [user]

