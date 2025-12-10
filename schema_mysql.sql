-- ==========================================
--  ESQUEMA PARA MySQL - SISTEMA DE VOTACIONES
-- ==========================================

-- 1) Crear base de datos (puedes cambiar el nombre si quieres)
CREATE DATABASE IF NOT EXISTS votaciones
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE votaciones;

-- 2) Borrar tablas si ya existen (para no tener conflictos)
DROP TABLE IF EXISTS ciudadano;
DROP TABLE IF EXISTS corredor;
DROP TABLE IF EXISTS proyectos;
DROP TABLE IF EXISTS distrito;

-- 3) Tabla: distrito
CREATE TABLE distrito (
  id BIGINT NOT NULL AUTO_INCREMENT,
  name VARCHAR(255) NOT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB;

-- 4) Tabla: corredor
CREATE TABLE corredor (
  id BIGINT NOT NULL AUTO_INCREMENT,
  name VARCHAR(255) NOT NULL,
  ubicacion VARCHAR(500),
  distrito_id BIGINT,
  PRIMARY KEY (id),
  CONSTRAINT fk_corredor_distrito
    FOREIGN KEY (distrito_id)
    REFERENCES distrito(id)
    ON DELETE SET NULL
    ON UPDATE CASCADE
) ENGINE=InnoDB;

-- 5) Tabla: proyectos
CREATE TABLE proyectos (
  id BIGINT NOT NULL AUTO_INCREMENT,
  ubicacion VARCHAR(500),
  name VARCHAR(255) NOT NULL,
  tipo VARCHAR(50) NOT NULL,
  distrito_id BIGINT,
  PRIMARY KEY (id),
  CONSTRAINT fk_proyectos_distrito
    FOREIGN KEY (distrito_id)
    REFERENCES distrito(id)
    ON DELETE SET NULL
    ON UPDATE CASCADE
) ENGINE=InnoDB;

-- 6) Tabla: ciudadano
CREATE TABLE ciudadano (
  id BIGINT NOT NULL AUTO_INCREMENT,
  apellido VARCHAR(255) NOT NULL,
  birthDate DATE,
  curp VARCHAR(18) NOT NULL,
  curp_padre VARCHAR(18),
  nombre VARCHAR(255) NOT NULL,
  type VARCHAR(20) NOT NULL,
  ubicacion VARCHAR(500),
  distrito_id BIGINT,
  padre_id BIGINT,
  voto_corredor_id BIGINT,
  voto_proyecto_id BIGINT,
  PRIMARY KEY (id),
  UNIQUE KEY uk_ciudadano_curp (curp),
  CONSTRAINT fk_ciudadano_distrito
    FOREIGN KEY (distrito_id)
    REFERENCES distrito(id)
    ON DELETE SET NULL
    ON UPDATE CASCADE,
  CONSTRAINT fk_ciudadano_padre
    FOREIGN KEY (padre_id)
    REFERENCES ciudadano(id)
    ON DELETE SET NULL
    ON UPDATE CASCADE,
  CONSTRAINT fk_ciudadano_voto_corredor
    FOREIGN KEY (voto_corredor_id)
    REFERENCES corredor(id)
    ON DELETE SET NULL
    ON UPDATE CASCADE,
  CONSTRAINT fk_ciudadano_voto_proyecto
    FOREIGN KEY (voto_proyecto_id)
    REFERENCES proyectos(id)
    ON DELETE SET NULL
    ON UPDATE CASCADE
) ENGINE=InnoDB;

-- 7) Datos iniciales (mismos que tu import.sql, adaptados a MySQL)

-- ===========================
--  DISTRITOS
-- ===========================
INSERT INTO distrito (id, name) VALUES (1, 'Norte');
INSERT INTO distrito (id, name) VALUES (2, 'Centro');

-- ===========================
--  CORREDORES
-- ===========================
INSERT INTO corredor (id, name, ubicacion, distrito_id)
VALUES (1, 'Corredor Norte', 'Zona Norte', 1);

INSERT INTO corredor (id, name, ubicacion, distrito_id)
VALUES (2, 'Corredor Centro', 'Zona Centro', 2);

-- ===========================
--  PROYECTOS
-- ===========================
INSERT INTO proyectos (id, ubicacion, name, tipo, distrito_id)
VALUES (1, 'Col. Norte', 'Parque Lineal Norte', 'PARQUE', 1);

INSERT INTO proyectos (id, ubicacion, name, tipo, distrito_id)
VALUES (2, 'Centro Histórico', 'Parque Central', 'PARQUE', 2);

INSERT INTO proyectos (id, ubicacion, name, tipo, distrito_id)
VALUES (3, 'Zona Centro', 'Rehabilitación de plaza', 'ESPACIO_PUBLICO', 2);

-- ===========================
--  CIUDADANOS INDEPENDIENTES
-- ===========================
INSERT INTO ciudadano (
    id, apellido, birthDate, curp, curp_padre,
    nombre, type, ubicacion,
    distrito_id, padre_id, voto_corredor_id, voto_proyecto_id
) VALUES (
    1, 'Martinez', '1985-06-15', 'MAMC850615HYNRRL09', NULL,
    'Carlos', 'INDEPENDIENTE', 'Centro',
    2, NULL, 2, 2
);

INSERT INTO ciudadano (
    id, apellido, birthDate, curp, curp_padre,
    nombre, type, ubicacion,
    distrito_id, padre_id, voto_corredor_id, voto_proyecto_id
) VALUES (
    2, 'Rodriguez', '1990-03-20', 'RODA900320MYNDZN05', NULL,
    'Ana', 'INDEPENDIENTE', 'Centro',
    2, NULL, 2, 3
);

INSERT INTO ciudadano (
    id, apellido, birthDate, curp, curp_padre,
    nombre, type, ubicacion,
    distrito_id, padre_id, voto_corredor_id, voto_proyecto_id
) VALUES (
    3, 'Hernandez', '1978-05-10', 'HEHL780510HYNRRR01', NULL,
    'Luis', 'INDEPENDIENTE', 'Norte',
    1, NULL, 1, 1
);

-- ===========================
--  CIUDADANOS DEPENDIENTES
-- ===========================
INSERT INTO ciudadano (
    id, apellido, birthDate, curp, curp_padre,
    nombre, type, ubicacion,
    distrito_id, padre_id, voto_corredor_id, voto_proyecto_id
) VALUES (
    4, 'Martinez', '2015-08-23', 'MARM150823MYNRTRO8', 'MAMC850615HYNRRL09',
    'Maria', 'DEPENDIENTE', 'Centro',
    2, 1, NULL, NULL
);

INSERT INTO ciudadano (
    id, apellido, birthDate, curp, curp_padre,
    nombre, type, ubicacion,
    distrito_id, padre_id, voto_corredor_id, voto_proyecto_id
) VALUES (
    5, 'Martinez', '2012-04-10', 'MAMJ120410HYNRTSO2', 'MAMC850615HYNRRL09',
    'Jose', 'DEPENDIENTE', 'Centro',
    2, 1, NULL, NULL
);

INSERT INTO ciudadano (
    id, apellido, birthDate, curp, curp_padre,
    nombre, type, ubicacion,
    distrito_id, padre_id, voto_corredor_id, voto_proyecto_id
) VALUES (
    6, 'Rodriguez', '2018-09-15', 'ROSS180915MYNDZFO4', 'RODA900320MYNDZN05',
    'Sofia', 'DEPENDIENTE', 'Centro',
    2, 2, NULL, NULL
);

-- Ajustar el AUTO_INCREMENT para que siga después del último id usado
ALTER TABLE distrito AUTO_INCREMENT = 3;
ALTER TABLE corredor AUTO_INCREMENT = 3;
ALTER TABLE proyectos AUTO_INCREMENT = 4;
ALTER TABLE ciudadano AUTO_INCREMENT = 7;
