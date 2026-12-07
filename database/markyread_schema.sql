CREATE DATABASE IF NOT EXISTS markyread_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE markyread_db;

DROP TABLE IF EXISTS marcadores;
DROP TABLE IF EXISTS publicaciones;

-- Tabla padre
CREATE TABLE publicaciones (
                               codigo VARCHAR(12) PRIMARY KEY,
                               tipo_publicacion ENUM('TECNICO', 'LITERARIO', 'ACADEMICO') NOT NULL,
                               titulo VARCHAR(120) NOT NULL,
                               autor VARCHAR(80) NOT NULL,
                               total_paginas INT NOT NULL CHECK (total_paginas BETWEEN 1 AND 5000),
                               pagina_actual INT NOT NULL DEFAULT 0 CHECK (pagina_actual >= 0),
                               estado ENUM('PENDIENTE', 'EN_LECTURA', 'PAUSADA', 'FINALIZADA', 'ARCHIVADA') NOT NULL DEFAULT 'PENDIENTE',

    -- Campos exclusivos de LibroTecnico
                               area_tematica VARCHAR(40) NULL,
                               nivel_dificultad VARCHAR(20) NULL,

    -- Campos exclusivos de LibroLiterario
                               genero_literario VARCHAR(40) NULL,
                               idioma_original VARCHAR(30) NULL,

    -- Campos exclusivos de ArticuloAcademico
                               anio_publicacion INT NULL,
                               indexacion VARCHAR(30) NULL
);

-- Tabla hija
CREATE TABLE marcadores (
                            id_marcador VARCHAR(15) PRIMARY KEY,
                            codigo_publicacion VARCHAR(12) NOT NULL,
                            numero_pagina INT NOT NULL CHECK (numero_pagina >= 1),
                            titulo_seccion VARCHAR(80) NOT NULL,
                            cita_destacada VARCHAR(500) NOT NULL,
                            nota_personal VARCHAR(300) NULL,
                            etiqueta ENUM('Importante', 'Definición', 'Cita clave', 'Duda', 'Resumen') NOT NULL,
                            fecha_creacion DATE NOT NULL,

                            CONSTRAINT fk_marcador_publicacion
                                FOREIGN KEY (codigo_publicacion)
                                    REFERENCES publicaciones(codigo)
                                    ON DELETE CASCADE
                                    ON UPDATE CASCADE
);

INSERT INTO publicaciones (
    codigo,
