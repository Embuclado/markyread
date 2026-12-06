CREATE DATABASE IF NOT EXISTS markyread_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE markyread_db;

DROP TABLE IF EXISTS marcadores;
DROP TABLE IF EXISTS publicaciones;

-- Tabla padre: modela la superclase Publicacion y los datos propios de sus 3 subtipos
CREATE TABLE publicaciones (
                               codigo VARCHAR(12) PRIMARY KEY,
                               tipo_publicacion ENUM('TECNICO', 'LITERARIO', 'ACADEMICO') NOT NULL,
                               titulo VARCHAR(120) NOT NULL,
                               autor VARCHAR(80) NOT NULL,
                               total_paginas INT NOT NULL CHECK (total_paginas BETWEEN 1 AND 5000),
                               pagina_actual INT NOT NULL DEFAULT 0 CHECK (pagina_actual >= 0),
                               ruta_archivo VARCHAR(255) NOT NULL,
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

-- Tabla hija: modela la entidad relacionada Marcador (Relación 1 a N)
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

-- Registros iniciales de prueba (uno por cada subtipo)
INSERT INTO publicaciones (
    codigo, tipo_publicacion, titulo, autor, total_paginas, pagina_actual, ruta_archivo, estado,
    area_tematica, nivel_dificultad
) VALUES (
             'PUB-TEC-0001', 'TECNICO', 'Clean Code en Java', 'Robert C. Martin', 464, 120,
             'docs/clean_code.pdf', 'EN_LECTURA', 'Programación', 'Intermedio'
         );

INSERT INTO publicaciones (
    codigo, tipo_publicacion, titulo, autor, total_paginas, pagina_actual, ruta_archivo, estado,
    genero_literario, idioma_original
) VALUES (
             'PUB-LIT-0002', 'LITERARIO', 'Ficciones', 'Jorge Luis Borges', 224, 0,
             'docs/ficciones.txt', 'PENDIENTE', 'Cuento', 'Español'
         );

INSERT INTO publicaciones (
    codigo, tipo_publicacion, titulo, autor, total_paginas, pagina_actual, ruta_archivo, estado,
    anio_publicacion, indexacion
) VALUES (
             'PUB-ART-0003', 'ACADEMICO', 'Attention Is All You Need', 'Ashish Vaswani et al.', 15, 15,
             'docs/transformers.pdf', 'FINALIZADA', 2017, 'WoS'
         );

INSERT INTO marcadores (
    id_marcador, codigo_publicacion, numero_pagina, titulo_seccion, cita_destacada, nota_personal, etiqueta, fecha_creacion
) VALUES (
             'MK-0001', 'PUB-TEC-0001', 42, 'Nombres significativos',
             'El nombre de una variable, función o clase debe responder por qué existe, qué hace y cómo se usa.',
             'Aplicar este principio en las clases DAO y Repository de MarkyRead.', 'Importante', '2026-12-05'
         );