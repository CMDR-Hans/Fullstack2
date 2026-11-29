-- ==============================================================
-- Sonido Vivo - Script de creación y población de la base de datos
-- Base de datos: MySQL
-- Proyecto: tienda de instrumentos musicales
-- ==============================================================

-- Ejecutar primero este script completo desde MySQL Workbench, CLI
-- u otro cliente compatible con MySQL.

CREATE DATABASE IF NOT EXISTS sonidovivo
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE sonidovivo;


-- ==============================================================
-- 1. CREACIÓN DE TABLAS
-- ==============================================================

CREATE TABLE IF NOT EXISTS clientes (
    id BIGINT NOT NULL AUTO_INCREMENT,
    primer_nombre VARCHAR(100) NOT NULL,
    segundo_nombre VARCHAR(100),
    primer_apellido VARCHAR(100) NOT NULL,
    segundo_apellido VARCHAR(100),
    PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS cliente_emails (
    cliente_id BIGINT NOT NULL,
    email VARCHAR(254) NOT NULL,
    CONSTRAINT uk_cliente_emails_email UNIQUE (email),
    INDEX idx_cliente_emails_cliente_id (cliente_id),
    CONSTRAINT fk_cliente_emails_cliente FOREIGN KEY (cliente_id)
        REFERENCES clientes (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS cliente_telefonos (
    cliente_id BIGINT NOT NULL,
    telefono VARCHAR(16) NOT NULL,
    CONSTRAINT uk_cliente_telefonos_cliente_telefono
        UNIQUE (cliente_id, telefono),
    INDEX idx_cliente_telefonos_cliente_id (cliente_id),
    CONSTRAINT fk_cliente_telefonos_cliente FOREIGN KEY (cliente_id)
        REFERENCES clientes (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS productos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(150) NOT NULL,
    descripcion VARCHAR(1000),
    precio BIGINT NOT NULL,
    stock INTEGER NOT NULL,
    imagen VARCHAR(500),
    PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS ventas (
    id BIGINT NOT NULL AUTO_INCREMENT,
    fecha_venta DATETIME(6) NOT NULL,
    total BIGINT NOT NULL,
    cliente_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_ventas_cliente_id (cliente_id),
    CONSTRAINT fk_ventas_cliente FOREIGN KEY (cliente_id)
        REFERENCES clientes (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS detalles_ventas (
    id BIGINT NOT NULL AUTO_INCREMENT,
    venta_id BIGINT NOT NULL,
    producto_id BIGINT NOT NULL,
    cantidad INTEGER NOT NULL,
    precio_unitario BIGINT NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_detalles_ventas_venta_id (venta_id),
    INDEX idx_detalles_ventas_producto_id (producto_id),
    CONSTRAINT fk_detalles_ventas_venta FOREIGN KEY (venta_id)
        REFERENCES ventas (id),
    CONSTRAINT fk_detalles_ventas_producto FOREIGN KEY (producto_id)
        REFERENCES productos (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS usuarios (
    id BIGINT NOT NULL AUTO_INCREMENT,
    email VARCHAR(254) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    rol VARCHAR(20) NOT NULL,
    cliente_id BIGINT,
    PRIMARY KEY (id),
    CONSTRAINT uk_usuarios_email UNIQUE (email),
    CONSTRAINT uk_usuarios_cliente UNIQUE (cliente_id),
    INDEX idx_usuarios_cliente_id (cliente_id),
    CONSTRAINT fk_usuarios_cliente FOREIGN KEY (cliente_id)
        REFERENCES clientes (id)
        ON DELETE CASCADE
) ENGINE=InnoDB;


-- ==============================================================
-- 2. DATOS DE DEMOSTRACIÓN: CLIENTES
-- ==============================================================

INSERT IGNORE INTO clientes
    (id, primer_nombre, segundo_nombre, primer_apellido, segundo_apellido)
VALUES
    (1, 'Carlos', 'Alberto', 'Santana', 'Barragán'),
    (2, 'Laura', NULL, 'Vargas', 'Méndez'),
    (3, 'Diego', 'Andrés', 'Rojas', NULL);

INSERT IGNORE INTO cliente_emails (cliente_id, email)
VALUES
    (1, 'carlos.santana@ejemplo.com'),
    (1, 'csantana.music@ejemplo.com'),
    (2, 'laura.vargas@ejemplo.com'),
    (3, 'diego.rojas@ejemplo.com');

INSERT IGNORE INTO cliente_telefonos (cliente_id, telefono)
VALUES
    (1, '+56912345678'),
    (2, '+56987654321'),
    (2, '+56223456789'),
    (3, '+56955554444');


-- ==============================================================
-- 3. DATOS DE DEMOSTRACIÓN: CATÁLOGO
-- ==============================================================

INSERT IGNORE INTO productos
    (id, nombre, descripcion, precio, stock, imagen)
VALUES
    (1, 'Guitarra Eléctrica Fender Stratocaster Player',
     'Cuerpo de aliso, mástil de arce en C y 3 cápsulas Single-Coil Alnico 5.',
     850000, 10, 'fender'),
    (2, 'Bajo Eléctrico Ibanez GSR200 4 Cuerdas',
     'Cuerpo de álamo con ecualizador activo Phat II EQ para graves profundos.',
     420000, 8, 'bajo'),
    (3, 'Batería Acústica Yamaha Rydeen 5 Piezas',
     'Vasos de álamo de 6 capas, herrajes dobles reforzados y atril de hi-hat.',
     980000, 4, 'bateria'),
    (4, 'Amplificador Marshall MG30GFX 30W',
     'Amplificador versátil para práctica y presentaciones pequeñas.',
     260000, 12, 'marshall'),
    (5, 'Cable Instrumento Ernie Ball 3m + Pack Uñetas',
     'Cable balanceado de 3 metros acompañado de un pack de uñetas.',
     25000, 50, 'accesorios'),
    (6, 'Sintetizador Roland XPS-10',
     '61 teclas con sensibilidad, sonidos profesionales e interfaz intuitiva.',
     490000, 6, 'roland'),
    (7, 'Micrófono Shure SM58 Vocal',
     'Micrófono dinámico cardioide de estándar profesional para voces en vivo.',
     125000, 15, 'microfono');


-- ==============================================================
-- 4. DATOS DE DEMOSTRACIÓN: VENTAS Y DETALLES
-- ==============================================================

INSERT IGNORE INTO ventas (id, fecha_venta, total, cliente_id)
VALUES
    (1, '2026-10-15 14:30:00.000000', 1110000, 1),
    (2, '2026-10-16 18:15:20.000000', 470000, 2),
    (3, '2026-10-17 11:05:45.000000', 980000, 3);

INSERT IGNORE INTO detalles_ventas
    (id, venta_id, producto_id, cantidad, precio_unitario)
VALUES
    (1, 1, 1, 1, 850000),
    (2, 1, 4, 1, 260000),
    (3, 2, 2, 1, 420000),
    (4, 2, 5, 2, 25000),
    (5, 3, 3, 1, 980000);


-- ==============================================================
-- 5. USUARIOS
-- ==============================================================

-- El backend crea los usuarios desde POST /api/v1/auth/register.
-- Para crear un administrador, primero genere un hash BCrypt y luego
-- ejecute una sentencia similar reemplazando el marcador:
--
-- INSERT INTO usuarios (email, password_hash, rol, cliente_id)
-- VALUES (
--     'admin@sonidovivo.cl',
--     '<HASH_BCRYPT_GENERADO>',
--     'ADMIN',
--     NULL
-- );


-- ==============================================================
-- 6. CONSULTAS DE VERIFICACIÓN
-- ==============================================================

SELECT 'Clientes' AS entidad, COUNT(*) AS cantidad FROM clientes
UNION ALL
SELECT 'Productos', COUNT(*) FROM productos
UNION ALL
SELECT 'Ventas', COUNT(*) FROM ventas
UNION ALL
SELECT 'Detalles de ventas', COUNT(*) FROM detalles_ventas
UNION ALL
SELECT 'Usuarios', COUNT(*) FROM usuarios;
