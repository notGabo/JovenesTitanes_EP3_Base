-- =====================================================================
-- Torre Titán (Jóvenes Titanes) - Base de datos (MySQL 8)
-- Crea la base de datos jovenes_titanes, sus tablas y datos iniciales.
-- Patrón de tabla única (homólogo a PataVerde).
-- =====================================================================

DROP DATABASE IF EXISTS jovenes_titanes;
CREATE DATABASE jovenes_titanes CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE jovenes_titanes;

-- Catálogo de tipos de titán
CREATE TABLE tipo_titan (
                            id_tipo      INT          NOT NULL,
                            descripcion  VARCHAR(20)  NOT NULL,
                            CONSTRAINT pk_tipo_titan PRIMARY KEY (id_tipo),
                            CONSTRAINT uq_tipo_titan_descripcion UNIQUE (descripcion)
);

-- Titanes registrados.
-- origen_poder, control_estable y disponible_patrulla se usan solo para supernaturales;
-- usa_vehiculo_propio se usa solo para tecnológicos.
CREATE TABLE titan (
                       id                   INT          NOT NULL AUTO_INCREMENT,
                       id_tipo              INT          NOT NULL,
                       alias                VARCHAR(60)  NOT NULL,
                       edad                 INT          NOT NULL,
                       nivel_entrenamiento  INT          NOT NULL,
                       origen_poder         VARCHAR(60)  NULL,
                       control_estable      BOOLEAN      NULL,
                       disponible_patrulla  BOOLEAN      NULL,
                       usa_vehiculo_propio  BOOLEAN      NULL,
                       CONSTRAINT pk_titan PRIMARY KEY (id),
                       CONSTRAINT fk_titan_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_titan (id_tipo),
                       CONSTRAINT ck_titan_edad CHECK (edad BETWEEN 13 AND 22),
                       CONSTRAINT ck_titan_entrenamiento CHECK (nivel_entrenamiento BETWEEN 1 AND 100)
);

-- Datos iniciales
INSERT INTO tipo_titan (id_tipo, descripcion) VALUES (1, 'Supernatural');
INSERT INTO tipo_titan (id_tipo, descripcion) VALUES (2, 'Tecnológico');