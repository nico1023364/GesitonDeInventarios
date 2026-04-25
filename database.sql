-- =====================================================================
-- Script de creacion de la base de datos del parcial PWBE
-- Sistema de Gestion de Inventarios para Emprendimientos Locales
-- =====================================================================
-- Ejecutar en MySQL Workbench, DBeaver o cliente MySQL:
--   mysql -u root -p < database.sql
-- =====================================================================

DROP DATABASE IF EXISTS inventario_db;
CREATE DATABASE inventario_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE inventario_db;

-- ----------------------------
-- Tabla: proveedores
-- ----------------------------
CREATE TABLE proveedores (
    id_proveedor BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre       VARCHAR(100) NOT NULL,
    contacto     VARCHAR(100),
    telefono     VARCHAR(30),
    email        VARCHAR(100)
) ENGINE=InnoDB;

-- ----------------------------
-- Tabla: productos
-- ----------------------------
CREATE TABLE productos (
    id_producto  BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre       VARCHAR(150)   NOT NULL,
    descripcion  VARCHAR(500),
    precio       DECIMAL(12,2)  NOT NULL,
    stock        INT            NOT NULL DEFAULT 0,
    id_proveedor BIGINT         NOT NULL,
    CONSTRAINT fk_producto_proveedor
        FOREIGN KEY (id_proveedor) REFERENCES proveedores(id_proveedor)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ----------------------------
-- Tabla: clientes
-- ----------------------------
CREATE TABLE clientes (
    id_cliente BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre     VARCHAR(150) NOT NULL,
    direccion  VARCHAR(250),
    telefono   VARCHAR(30),
    email      VARCHAR(150)
) ENGINE=InnoDB;

-- ----------------------------
-- Tabla: pedidos
-- ----------------------------
CREATE TABLE pedidos (
    id_pedido    BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_cliente   BIGINT       NOT NULL,
    fecha_pedido DATETIME     NOT NULL,
    estado       VARCHAR(30)  NOT NULL DEFAULT 'pendiente',
    CONSTRAINT fk_pedido_cliente
        FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ----------------------------
-- Tabla: detalles_pedido
-- ----------------------------
CREATE TABLE detalles_pedido (
    id_detalle      BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_pedido       BIGINT        NOT NULL,
    id_producto     BIGINT        NOT NULL,
    cantidad        INT           NOT NULL,
    precio_unitario DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_detalle_pedido
        FOREIGN KEY (id_pedido) REFERENCES pedidos(id_pedido)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_detalle_producto
        FOREIGN KEY (id_producto) REFERENCES productos(id_producto)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ----------------------------
-- Tabla: historial_entregas
-- ----------------------------
CREATE TABLE historial_entregas (
    id_entrega     BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_pedido      BIGINT      NOT NULL,
    fecha_entrega  DATE        NOT NULL,
    estado_entrega VARCHAR(30) NOT NULL,
    CONSTRAINT fk_entrega_pedido
        FOREIGN KEY (id_pedido) REFERENCES pedidos(id_pedido)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- Datos de ejemplo (sembrado inicial)
-- ============================================================

INSERT INTO proveedores (nombre, contacto, telefono, email) VALUES
('Distribuidora La Bodega', 'Carlos Perez',  '3001112233', 'ventas@labodega.com'),
('Importadora Andina',     'Maria Gomez',   '3002223344', 'contacto@andina.com'),
('Tecno Mayorista',        'Juan Rodriguez','3003334455', 'info@tecnomay.com');

INSERT INTO productos (nombre, descripcion, precio, stock, id_proveedor) VALUES
('Cuaderno 100 hojas',  'Cuaderno cuadriculado tapa dura', 8500.00,  120, 1),
('Boligrafo Negro',     'Boligrafo punta media',           1500.00,  500, 1),
('Mouse Inalambrico',   'Mouse 2.4GHz USB receiver',      45000.00,   30, 3),
('Teclado USB',         'Teclado en espanol',             65000.00,   25, 3),
('Cafe 500g',           'Cafe molido tostado',            22000.00,   80, 2);

INSERT INTO clientes (nombre, direccion, telefono, email) VALUES
('Tienda Don Jose',  'Calle 10 # 15-20',  '3101234567', 'donjose@tienda.com'),
('Papeleria Lola',   'Cra 30 # 45-12',    '3119876543', 'lola@papeleria.com'),
('Cafeteria Aroma',  'Av. Siempre Viva 9','3155557777', 'aroma@cafe.com');

-- ============================================================
-- Verificacion
-- ============================================================
SELECT 'Proveedores creados:' AS info, COUNT(*) AS total FROM proveedores;
SELECT 'Productos creados:'   AS info, COUNT(*) AS total FROM productos;
SELECT 'Clientes creados:'    AS info, COUNT(*) AS total FROM clientes;
