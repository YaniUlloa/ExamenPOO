-- =====================================================================
-- Resonancia Audio - Base de datos (MySQL 8)
-- Crea la base de datos resonancia_audio, sus tablas y los datos iniciales.
-- =====================================================================

DROP DATABASE IF EXISTS resonancia_audio;
CREATE DATABASE resonancia_audio CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE resonancia_audio;

-- Catálogo de tipos
CREATE TABLE tipo_articulo (
                               id_tipo     INT         NOT NULL,
                               descripcion VARCHAR(30) NOT NULL,
                               CONSTRAINT pk_tipo_articulo PRIMARY KEY (id_tipo),
                               CONSTRAINT uq_tipo_articulo_descripcion UNIQUE (descripcion)
);

-- Registros.
-- cuerdas_o_teclas e incluye_estuche se usan solo para Instrumento;
-- potencia_watts y cantidad_canales se usan solo para Equipo de sonido.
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
                          CONSTRAINT fk_articulo_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_articulo (id_tipo),
                          CONSTRAINT ck_articulo_precio_base CHECK (precio_base BETWEEN 1000 AND 2000000),
                          CONSTRAINT ck_articulo_cuerdas_teclas CHECK (cuerdas_o_teclas BETWEEN 4 AND 88),
                          CONSTRAINT ck_articulo_potencia CHECK (potencia_watts BETWEEN 10 AND 5000),
                          CONSTRAINT ck_articulo_canales CHECK (cantidad_canales BETWEEN 1 AND 16)
);

-- Datos iniciales
INSERT INTO tipo_articulo (id_tipo, descripcion) VALUES (1, 'Instrumento');
INSERT INTO tipo_articulo (id_tipo, descripcion) VALUES (2, 'Equipo de sonido');