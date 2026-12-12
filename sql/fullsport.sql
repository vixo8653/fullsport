-- =========================================================
-- FullSport - Script de base de datos (MySQL 8+)
-- ATENCIÓN: borra y vuelve a crear la base "fullsport".
-- =========================================================
DROP DATABASE IF EXISTS fullsport;
CREATE DATABASE fullsport CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE fullsport;

-- ---------------------------------------------------------
-- Tabla cliente
-- ---------------------------------------------------------
CREATE TABLE cliente (
    id              BIGINT       PRIMARY KEY AUTO_INCREMENT,
    rut             VARCHAR(12)  NOT NULL UNIQUE,
    nombre_completo VARCHAR(120) NOT NULL,
    telefono        CHAR(9)      NOT NULL,
    tipo            ENUM('PARTICULAR', 'CLUB', 'INSTITUCION') NOT NULL DEFAULT 'PARTICULAR'
);

-- ---------------------------------------------------------
-- Tabla reserva
-- Una sola tabla para TiempoLibre y Clases (herencia "single table"):
--   - Tiempo Libre usa cantidad_jugadores y arrienda_implementos.
--   - Clases usa entrenador y nivel.
-- costo_total se guarda para conservar el precio cobrado al momento de reservar.
-- El abono (30% del costo) NO se guarda porque se calcula desde costo_total
-- (guardarlo sería una dependencia transitiva y rompería la 3FN).
-- ---------------------------------------------------------
CREATE TABLE reserva (
    id                   BIGINT     PRIMARY KEY AUTO_INCREMENT,
    codigo               VARCHAR(8) NOT NULL UNIQUE,
    cliente_id           BIGINT     NOT NULL,
    tipo_reserva         ENUM('TIEMPO_LIBRE', 'CLASES') NOT NULL,
    deporte              ENUM('BASQUETBOL', 'VOLEIBOL', 'FUTBOL') NOT NULL,
    duracion_horas       TINYINT    NOT NULL,
    horario              ENUM('DIURNO', 'NOCTURNO') NOT NULL,
    estado               ENUM('RESERVADA', 'CONFIRMADA', 'EN_USO', 'FINALIZADA') NOT NULL DEFAULT 'RESERVADA',
    cantidad_jugadores   TINYINT      NULL,
    arrienda_implementos BOOLEAN      NULL,
    entrenador           VARCHAR(100) NULL,
    nivel                ENUM('BASICO', 'INTERMEDIO', 'AVANZADO') NULL,
    costo_total          INT        NOT NULL,
    fecha_creacion       TIMESTAMP  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_reserva_cliente FOREIGN KEY (cliente_id) REFERENCES cliente(id),
    CONSTRAINT chk_duracion  CHECK (duracion_horas BETWEEN 1 AND 4),
    CONSTRAINT chk_jugadores CHECK (cantidad_jugadores IS NULL OR cantidad_jugadores BETWEEN 4 AND 14)
);

CREATE INDEX idx_reserva_cliente     ON reserva(cliente_id);
CREATE INDEX idx_reserva_estado_tipo ON reserva(tipo_reserva, estado);

-- ---------------------------------------------------------
-- Datos de prueba
-- ---------------------------------------------------------
INSERT INTO cliente (rut, nombre_completo, telefono, tipo) VALUES
    ('12345678-5', 'Camila Torres Muñoz',     '912345678', 'PARTICULAR'),
    ('76543210-3', 'Club Deportivo Los Andes', '987654321', 'CLUB'),
    ('65123456-5', 'Colegio San Martín',       '955512345', 'INSTITUCION'),
    ('15678901-1', 'Diego Fuentes Rojas',      '944433322', 'PARTICULAR');

INSERT INTO reserva (codigo, cliente_id, tipo_reserva, deporte, duracion_horas, horario, estado,
                     cantidad_jugadores, arrienda_implementos, entrenador, nivel, costo_total) VALUES
    ('RES-0001', 1, 'TIEMPO_LIBRE', 'FUTBOL',     2, 'NOCTURNO', 'RESERVADA',  10, TRUE,  NULL,          NULL,       38000),
    ('RES-0002', 2, 'CLASES',       'BASQUETBOL', 2, 'NOCTURNO', 'RESERVADA',  NULL, NULL, 'Pedro Soto',  'AVANZADO', 49000),
    ('RES-0003', 3, 'TIEMPO_LIBRE', 'VOLEIBOL',   1, 'DIURNO',   'CONFIRMADA', 6,  FALSE, NULL,          NULL,       15000),
    ('RES-0004', 1, 'CLASES',       'FUTBOL',     1, 'DIURNO',   'FINALIZADA', NULL, NULL, 'Ana Rojas',   'BASICO',   20000);
