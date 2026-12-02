DROP DATABASE IF EXISTS resonancia_audio;
CREATE DATABASE resonancia_audio CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE resonancia_audio;

CREATE TABLE clientes (
id_cliente INT AUTO_INCREMENT PRIMARY KEY,
rut VARCHAR(12) NOT NULL UNIQUE,
nombre_completo VARCHAR(120) NOT NULL,
telefono CHAR(9) NOT NULL
);

CREATE TABLE articulos (
codigo VARCHAR(7) PRIMARY KEY,
id_cliente INT NOT NULL,
tipo ENUM('INSTRUMENTO', 'EQUIPO_SONIDO') NOT NULL,
marca VARCHAR(80) NOT NULL,
modelo VARCHAR(80) NOT NULL,
precio_base INT NOT NULL,
estado ENUM('COTIZADO', 'PAGADO', 'ENTREGADO') NOT NULL DEFAULT 'COTIZADO',
precio_final INT NOT NULL,
CONSTRAINT fk_articulo_cliente FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente),
CONSTRAINT chk_precio_base CHECK (precio_base BETWEEN 1000 AND 2000000)
);

CREATE TABLE detalle_instrumento (
 codigo_articulo VARCHAR(7) PRIMARY KEY,
 cuerdas_o_teclas INT NOT NULL,
 incluye_estuche BOOLEAN NOT NULL,
 CONSTRAINT fk_inst_articulo FOREIGN KEY (codigo_articulo) REFERENCES articulos(codigo) ON DELETE CASCADE,
 CONSTRAINT chk_cuerdas_teclas CHECK (cuerdas_o_teclas BETWEEN 4 AND 88)
);

CREATE TABLE detalle_equipo_sonido (
codigo_articulo VARCHAR(7) PRIMARY KEY,
potencia_watts INT NOT NULL,
cantidad_canales INT NOT NULL,
CONSTRAINT fk_eq_articulo FOREIGN KEY (codigo_articulo) REFERENCES articulos(codigo) ON DELETE CASCADE,
CONSTRAINT chk_potencia CHECK (potencia_watts BETWEEN 10 AND 5000),
CONSTRAINT chk_canales CHECK (cantidad_canales BETWEEN 1 AND 16)
);

-- Datos ficticios iniciales de prueba
INSERT INTO clientes (rut, nombre_completo, telefono) VALUES
('12345678-5', 'Camila Soto Muñoz', '987654321'),
('15678432-K', 'Matías Rojas Silva', '912345678');

INSERT INTO articulos (codigo, id_cliente, tipo, marca, modelo, precio_base, estado, precio_final) VALUES
('AUD-001', 1, 'INSTRUMENTO', 'Fender', 'Stratocaster Player', 180000, 'COTIZADO', 205000),
('AUD-002', 2, 'EQUIPO_SONIDO', 'Yamaha', 'MG10XU', 350000, 'PAGADO', 390000);

INSERT INTO detalle_instrumento (codigo_articulo, cuerdas_o_teclas, incluye_estuche) VALUES
    ('AUD-001', 6, TRUE);

INSERT INTO detalle_equipo_sonido (codigo_articulo, potencia_watts, cantidad_canales) VALUES
    ('AUD-002', 500, 4);