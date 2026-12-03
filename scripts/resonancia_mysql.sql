-- Resonancia Audio - script

CREATE DATABASE IF NOT EXISTS resonancia_audio CHARACTER SET utf8mb4;
USE resonancia_audio;

DROP TABLE IF EXISTS articulo;
DROP TABLE IF EXISTS tipo_articulo;

CREATE TABLE tipo_articulo (
                               id_tipo      INT         NOT NULL,
                               descripcion  VARCHAR(30) NOT NULL,
                               CONSTRAINT pk_tipo_articulo PRIMARY KEY (id_tipo),
                               CONSTRAINT uq_tipo_articulo_descripcion UNIQUE (descripcion)
);

CREATE TABLE articulo (
                          id               INT         NOT NULL AUTO_INCREMENT,
                          id_tipo          INT         NOT NULL,
                          codigo           VARCHAR(80) NOT NULL,
                          marca            VARCHAR(80) NOT NULL,
                          precio_base      INT         NOT NULL,
                          estado           VARCHAR(40) NOT NULL,
                          cuerdas_o_teclas INT         NULL,
                          incluye_estuche  BOOLEAN     NULL,
                          potencia_watts   INT         NULL,
                          cantidad_canales INT         NULL,
                          CONSTRAINT pk_articulo PRIMARY KEY (id),
                          CONSTRAINT uq_articulo_codigo UNIQUE (codigo),
                          CONSTRAINT fk_articulo_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_articulo (id_tipo),
                          CONSTRAINT ck_articulo_precio_base CHECK (precio_base BETWEEN 1000 AND 2000000),
                          CONSTRAINT ck_articulo_estado CHECK (estado IN ('Cotizado', 'Pagado', 'Entregado')),
                          CONSTRAINT ck_articulo_cuerdas_teclas CHECK (cuerdas_o_teclas BETWEEN 4 AND 88),
                          CONSTRAINT ck_articulo_potencia CHECK (potencia_watts BETWEEN 10 AND 5000),
                          CONSTRAINT ck_articulo_canales CHECK (cantidad_canales BETWEEN 1 AND 16)
);

INSERT INTO tipo_articulo (id_tipo, descripcion) VALUES (1, 'Instrumento');
INSERT INTO tipo_articulo (id_tipo, descripcion) VALUES (2, 'Equipo de sonido');

INSERT INTO articulo (id_tipo, codigo, marca, precio_base, estado, cuerdas_o_teclas, incluye_estuche, potencia_watts, cantidad_canales)
VALUES
    (1, 'INS-001', 'Yamaha', 280000, 'Cotizado', 6, TRUE, NULL, NULL),
    (2, 'EQ-001', 'Behringer', 450000, 'Pagado', NULL, NULL, 800, 8);