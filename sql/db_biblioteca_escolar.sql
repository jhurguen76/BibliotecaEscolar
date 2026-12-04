-- ============================================================================
-- Base de Datos: Sistema de Gestión de Biblioteca Escolar
-- Materia: Programación II - Universidad Católica Boliviana "San Pablo"
-- Integrantes: Chanez Aranibar Jhurguen Carlos | Cortez Peña Jhair Anderson
-- Motor: MySQL / MariaDB (XAMPP)
-- ============================================================================

DROP DATABASE IF EXISTS db_biblioteca_escolar;
CREATE DATABASE db_biblioteca_escolar
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_general_ci;

USE db_biblioteca_escolar;

-- 1. Tabla de Libros (Catálogo)
CREATE TABLE libros (
    id_libro INT AUTO_INCREMENT PRIMARY KEY,
    isbn VARCHAR(30) NOT NULL UNIQUE,
    titulo VARCHAR(150) NOT NULL,
    autor VARCHAR(120) NOT NULL,
    categoria VARCHAR(80) NOT NULL,
    stock_disponible INT NOT NULL DEFAULT 0,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT chk_stock_no_negativo CHECK (stock_disponible >= 0)
) ENGINE=InnoDB;

-- 2. Tabla de Socios (Herencia Tabla Única: Estudiante y Docente)
CREATE TABLE socios (
    id_socio INT AUTO_INCREMENT PRIMARY KEY,
    ci VARCHAR(25) NOT NULL UNIQUE,
    nombre_completo VARCHAR(150) NOT NULL,
    telefono VARCHAR(30) DEFAULT '',
    estado_activo TINYINT(1) NOT NULL DEFAULT 1,
    tipo_socio ENUM('ESTUDIANTE', 'DOCENTE') NOT NULL,
    rude VARCHAR(40) NULL,
    curso VARCHAR(40) NULL,
    paralelo VARCHAR(15) NULL,
    item VARCHAR(40) NULL,
    especialidad VARCHAR(100) NULL
) ENGINE=InnoDB;

-- 3. Tabla de Préstamos (Cabecera)
CREATE TABLE prestamos (
    id_prestamo INT AUTO_INCREMENT PRIMARY KEY,
    id_socio INT NOT NULL,
    fecha_prestamo DATE NOT NULL,
    fecha_devolucion_prevista DATE NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVO',
    CONSTRAINT fk_prestamo_socio FOREIGN KEY (id_socio)
        REFERENCES socios(id_socio) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 4. Tabla de Detalle de Préstamo
CREATE TABLE detalle_prestamo (
    id_detalle INT AUTO_INCREMENT PRIMARY KEY,
    id_prestamo INT NOT NULL,
    id_libro INT NOT NULL,
    cantidad INT NOT NULL,
    CONSTRAINT chk_cantidad_positiva CHECK (cantidad > 0),
    CONSTRAINT fk_detalle_prestamo FOREIGN KEY (id_prestamo)
        REFERENCES prestamos(id_prestamo) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_detalle_libro FOREIGN KEY (id_libro)
        REFERENCES libros(id_libro) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 5. Tabla de Devoluciones
CREATE TABLE devoluciones (
    id_devolucion INT AUTO_INCREMENT PRIMARY KEY,
    id_prestamo INT NOT NULL UNIQUE,
    fecha_entrega_real DATE NOT NULL,
    observaciones VARCHAR(255) DEFAULT '',
    CONSTRAINT fk_devolucion_prestamo FOREIGN KEY (id_prestamo)
        REFERENCES prestamos(id_prestamo) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 6. Tabla de Multas
CREATE TABLE multas (
    id_multa INT AUTO_INCREMENT PRIMARY KEY,
    id_devolucion INT NOT NULL UNIQUE,
    dias_retraso INT NOT NULL DEFAULT 0,
    monto_total DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    pagada TINYINT(1) NOT NULL DEFAULT 0,
    tipo_calculo VARCHAR(20) NOT NULL DEFAULT 'ESTANDAR',
    detalle_calculo VARCHAR(150) NULL,
    CONSTRAINT fk_multa_devolucion FOREIGN KEY (id_devolucion)
        REFERENCES devoluciones(id_devolucion) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ============================================================================
-- DATOS DE PRUEBA INICIALES
-- ============================================================================

INSERT INTO libros (isbn, titulo, autor, categoria, stock_disponible, activo) VALUES
('978-84-376-0494-7', 'Cien años de soledad', 'Gabriel García Márquez', 'Literatura', 5, 1),
('978-99905-1-120-3', 'Raza de bronce', 'Alcides Arguedas', 'Literatura Boliviana', 4, 1),
('978-99905-2-450-0', 'Juan de la Rosa', 'Nataniel Aguirre', 'Literatura Boliviana', 6, 1),
('978-84-206-7420-9', 'El Principito', 'Antoine de Saint-Exupéry', 'Infantil y Juvenil', 8, 1),
('978-607-15-0912-3', 'Álgebra de Baldor', 'Aurelio Baldor', 'Matemáticas', 7, 1),
('978-607-32-2190-0', 'Física Universitaria Vol. 1', 'Sears Zemansky', 'Ciencias Exactas', 3, 1),
('978-84-481-9845-9', 'Biología Celular y Molecular', 'Gerald Karp', 'Ciencias Naturales', 4, 1),
('978-99954-0-310-2', 'Historia de Bolivia', 'Carlos Mesa Gisbert', 'Historia', 5, 1),
('978-84-9838-708-7', 'Don Quijote de la Mancha', 'Miguel de Cervantes', 'Literatura', 4, 1),
('978-0-13-468599-1', 'Introducción a la Programación en Java', 'Paul Deitel', 'Informática', 6, 1);

INSERT INTO socios (ci, nombre_completo, telefono, estado_activo, tipo_socio, rude, curso, paralelo, item, especialidad) VALUES
('8421590 LP', 'Mateo Quispe Mamani', '71234567', 1, 'ESTUDIANTE', '80730012026001', '6to Secundaria', 'A', NULL, NULL),
('9134821 LP', 'Valentina Flores Rojas', '76543210', 1, 'ESTUDIANTE', '80730012026002', '5to Secundaria', 'B', NULL, NULL),
('7854123 LP', 'Sebastián Condori Vargas', '68123456', 1, 'ESTUDIANTE', '80730012026003', '4to Secundaria', 'A', NULL, NULL),
('8910234 LP', 'Camila Paredes Salazar', '72098765', 1, 'ESTUDIANTE', '80730012026004', '6to Secundaria', 'B', NULL, NULL),
('4829103 LP', 'Prof. Ricardo Mendoza Torrez', '70112233', 1, 'DOCENTE', NULL, NULL, NULL, 'DOC-1042', 'Literatura y Lenguaje'),
('5120984 LP', 'Prof. Elena Gutiérrez Tapia', '71998877', 1, 'DOCENTE', NULL, NULL, NULL, 'DOC-1089', 'Matemáticas y Física');

-- Préstamo 1: Devuelto a tiempo
INSERT INTO prestamos (id_socio, fecha_prestamo, fecha_devolucion_prevista, estado) VALUES
(1, '2026-11-02', '2026-11-09', 'DEVUELTO');
INSERT INTO detalle_prestamo (id_prestamo, id_libro, cantidad) VALUES
(1, 2, 1),
(1, 5, 1);
INSERT INTO devoluciones (id_prestamo, fecha_entrega_real, observaciones) VALUES
(1, '2026-11-08', 'Ejemplares entregados en buen estado.');

-- Préstamo 2: Devuelto con retraso (generó multa pendiente)
INSERT INTO prestamos (id_socio, fecha_prestamo, fecha_devolucion_prevista, estado) VALUES
(2, '2026-11-05', '2026-11-12', 'DEVUELTO');
INSERT INTO detalle_prestamo (id_prestamo, id_libro, cantidad) VALUES
(2, 1, 1);
INSERT INTO devoluciones (id_prestamo, fecha_entrega_real, observaciones) VALUES
(2, '2026-11-16', 'Entrega con 4 días de retraso.');
INSERT INTO multas (id_devolucion, dias_retraso, monto_total, pagada, tipo_calculo, detalle_calculo) VALUES
(2, 4, 8.00, 0, 'ESTANDAR', 'Tarifa: Bs. 2.00/día');

-- Préstamo 3: Activo y vencido (para probar devolución con multa)
INSERT INTO prestamos (id_socio, fecha_prestamo, fecha_devolucion_prevista, estado) VALUES
(3, '2026-11-15', '2026-11-22', 'ACTIVO');
INSERT INTO detalle_prestamo (id_prestamo, id_libro, cantidad) VALUES
(3, 2, 1),
(3, 8, 1);

-- Préstamo 4: Activo y vigente
INSERT INTO prestamos (id_socio, fecha_prestamo, fecha_devolucion_prevista, estado) VALUES
(5, '2026-11-28', '2026-12-10', 'ACTIVO');
INSERT INTO detalle_prestamo (id_prestamo, id_libro, cantidad) VALUES
(4, 1, 1),
(4, 9, 1);
