-- ========================================
-- BASE DE DATOS: GESTION_ASISTENCIA (CORREGIDA)
-- ========================================

DROP DATABASE IF EXISTS gestion_asistencia;
CREATE DATABASE IF NOT EXISTS gestion_asistencia;
USE gestion_asistencia;

-- ========================================
-- TABLAS
-- ========================================

-- -------- USUARIOS --------
CREATE TABLE IF NOT EXISTS Usuario (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    usuario VARCHAR(255) NOT NULL,
    contrasena VARCHAR(255) NOT NULL,
    tipo_usua ENUM('admin','profesor') NOT NULL,
    estado ENUM('Activo','Inactivo') DEFAULT 'Activo'
);
-- -------- PROFESORES --------
CREATE TABLE IF NOT EXISTS Profesor (
    id_profesor INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    id_usuario INT,
    estado ENUM('Activo','Inactivo') DEFAULT 'Activo',
    FOREIGN KEY (id_usuario) REFERENCES Usuario(id_usuario)
);

-- -------- MATERIAS --------
CREATE TABLE IF NOT EXISTS Materias (
    id_materia INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    id_profesor INT,
    estado ENUM('Activa','Inactiva') DEFAULT 'Activa',
    FOREIGN KEY (id_profesor) REFERENCES Profesor(id_profesor)
);

-- -------- CURSOS --------
CREATE TABLE IF NOT EXISTS Curso (
    id_curso INT AUTO_INCREMENT PRIMARY KEY,
    grado INT NOT NULL,
    grupo VARCHAR(10),
    salon VARCHAR(100),
    cupos INT,
    estado ENUM('Activo','Inactivo') DEFAULT 'Activo'
);

-- -------- ESTUDIANTES --------
CREATE TABLE IF NOT EXISTS Estudiantes (
    documento INT PRIMARY KEY,
    nombre VARCHAR(255),
    apellido VARCHAR(255),
    estado ENUM('Activo','Inactivo') DEFAULT 'Activo'
);

-- -------- CURSO - ESTUDIANTE --------
CREATE TABLE IF NOT EXISTS Curso_estudiante (
    id_cur_estud INT AUTO_INCREMENT PRIMARY KEY,
    documento INT,
    id_curso INT,
    estado ENUM('Activo','Inactivo') DEFAULT 'Activo',
    FOREIGN KEY (documento) REFERENCES Estudiantes(documento),
    FOREIGN KEY (id_curso) REFERENCES Curso(id_curso)
);

-- -------- CURSO - MATERIA --------
CREATE TABLE IF NOT EXISTS Curso_materia (
    id_cur_materia INT AUTO_INCREMENT PRIMARY KEY,
    id_curso INT,
    id_profesor INT,
    id_materia INT,
    FOREIGN KEY (id_curso) REFERENCES Curso(id_curso),
    FOREIGN KEY (id_profesor) REFERENCES Profesor(id_profesor),
    FOREIGN KEY (id_materia) REFERENCES Materias(id_materia)
);

-- -------- ASISTENCIA --------
CREATE TABLE IF NOT EXISTS Asistencia (
    id_asistencia INT AUTO_INCREMENT PRIMARY KEY,
    documento INT,
    id_materia INT,
    fecha DATE,
    estado VARCHAR(50),
    FOREIGN KEY (documento) REFERENCES Estudiantes(documento),
    FOREIGN KEY (id_materia) REFERENCES Materias(id_materia)
);
ALTER TABLE Asistencia
ADD CONSTRAINT uq_asistencia UNIQUE (documento, id_materia, fecha);

-- ========================================
-- PROCEDIMIENTOS
-- ========================================

DELIMITER $$

-- -------- USUARIOS --------
CREATE PROCEDURE sp_registrar_usuario(
    IN p_usuario VARCHAR(255),
    IN p_contrasena VARCHAR(255),
    IN p_tipo ENUM('admin','profesor')
)
BEGIN
    INSERT INTO Usuario (usuario, contrasena, tipo_usua, estado)
    VALUES (p_usuario, p_contrasena, p_tipo, 'Activo');
END $$

CREATE PROCEDURE sp_actualizar_usuario(
    IN p_id_usuario INT,
    IN p_usuario VARCHAR(255),
    IN p_contrasena VARCHAR(255)
)
BEGIN
    UPDATE Usuario 
    SET usuario = p_usuario, contrasena = p_contrasena
    WHERE id_usuario = p_id_usuario;
END $$

CREATE PROCEDURE sp_inactivar_usuario(IN p_id_usuario INT)
BEGIN
    UPDATE Usuario SET estado = 'Inactivo' WHERE id_usuario = p_id_usuario;
END $$

-- -------- PROFESORES --------
CREATE PROCEDURE sp_registrar_profesor(
    IN p_nombre VARCHAR(255),
    IN p_usuario VARCHAR(255),
    IN p_contrasena VARCHAR(255)
)
BEGIN
    DECLARE nuevo_id_usuario INT;
    INSERT INTO Usuario (usuario, contrasena, tipo_usua, estado)
    VALUES (p_usuario, p_contrasena, 'profesor', 'Activo');
    SET nuevo_id_usuario = LAST_INSERT_ID();
    INSERT INTO Profesor (nombre, id_usuario, estado)
    VALUES (p_nombre, nuevo_id_usuario, 'Activo');
END $$

CREATE PROCEDURE sp_actualizar_profesor(
    IN p_id INT,
    IN p_nombre VARCHAR(100),
    IN p_usuario VARCHAR(100),
    IN p_contrasena VARCHAR(100)
)
BEGIN
    UPDATE Usuario u
    JOIN Profesor p ON u.id_usuario = p.id_usuario
    SET 
        p.nombre = CASE WHEN p_nombre <> '' THEN p_nombre ELSE p.nombre END,
        u.usuario = CASE WHEN p_usuario <> '' THEN p_usuario ELSE u.usuario END,
        u.contrasena = CASE WHEN p_contrasena <> '' THEN p_contrasena ELSE u.contrasena END
    WHERE p.id_profesor = p_id;
END $$

CREATE PROCEDURE sp_inactivar_profesor(IN p_id_profesor INT)
BEGIN
    DECLARE v_id_usuario INT;
    SELECT id_usuario INTO v_id_usuario FROM Profesor WHERE id_profesor = p_id_profesor;
    UPDATE Profesor SET estado = 'Inactivo' WHERE id_profesor = p_id_profesor;
    UPDATE Usuario SET estado = 'Inactivo' WHERE id_usuario = v_id_usuario;
END $$

-- -------- MATERIAS --------
CREATE PROCEDURE sp_registrar_materia(IN p_nombre VARCHAR(255), IN p_id_profesor INT)
BEGIN
    INSERT INTO Materias (nombre, id_profesor, estado)
    VALUES (p_nombre, p_id_profesor, 'Activa');
END $$

CREATE PROCEDURE sp_actualizar_materia(IN p_id_materia INT, IN p_nombre VARCHAR(255), IN p_id_profesor INT)
BEGIN
    UPDATE Materias 
    SET nombre = p_nombre, id_profesor = p_id_profesor
    WHERE id_materia = p_id_materia;
END $$

CREATE PROCEDURE sp_asignar_materia_a_curso(
    IN p_id_curso INT,
    IN p_id_profesor INT,
    IN p_id_materia INT
)
BEGIN
    INSERT INTO Curso_materia (id_curso, id_profesor, id_materia)
    VALUES (p_id_curso, p_id_profesor, p_id_materia);
END $$

CREATE PROCEDURE sp_inactivar_materia(IN p_id_materia INT)
BEGIN
    UPDATE Materias SET estado = 'Inactiva' WHERE id_materia = p_id_materia;
END $$

-- -------- CURSOS --------
CREATE PROCEDURE sp_registrar_curso(
    IN p_grado INT,
    IN p_grupo VARCHAR(50),
    IN p_salon VARCHAR(50),
    IN p_cupos INT
)
BEGIN
    INSERT INTO Curso (grado, grupo, salon, cupos, estado)
    VALUES (p_grado, p_grupo, p_salon, p_cupos, 'Activo');
END $$

CREATE PROCEDURE sp_actualizar_curso(
    IN p_id_curso INT,
    IN p_grado INT,
    IN p_grupo VARCHAR(50),
    IN p_salon VARCHAR(50),
    IN p_cupos INT
)
BEGIN
    UPDATE Curso
    SET grado = p_grado, grupo = p_grupo, salon = p_salon, cupos = p_cupos
    WHERE id_curso = p_id_curso;
END $$

CREATE PROCEDURE sp_inactivar_curso(IN p_id_curso INT)
BEGIN
    UPDATE Curso SET estado = 'Inactivo' WHERE id_curso = p_id_curso;
END $$

-- -------- ESTUDIANTES --------
CREATE PROCEDURE sp_registrar_estudiante(
    IN p_documento INT,
    IN p_nombre VARCHAR(255),
    IN p_apellido VARCHAR(255),
    IN p_id_curso INT
)
BEGIN
    INSERT INTO Estudiantes (documento, nombre, apellido, estado)
    VALUES (p_documento, p_nombre, p_apellido, 'Activo');
    INSERT INTO Curso_estudiante (documento, id_curso, estado)
    VALUES (p_documento, p_id_curso, 'Activo');
END $$

CREATE PROCEDURE sp_actualizar_estudiante(
    IN p_documento INT,
    IN p_nombre VARCHAR(100),
    IN p_apellido VARCHAR(100),
    IN p_id_curso INT,
    IN p_id_materia INT
)
BEGIN
    UPDATE Estudiantes
    SET 
        nombre = CASE WHEN p_nombre IS NOT NULL AND p_nombre <> '' THEN p_nombre ELSE nombre END,
        apellido = CASE WHEN p_apellido IS NOT NULL AND p_apellido <> '' THEN p_apellido ELSE apellido END
    WHERE documento = p_documento;

    IF p_id_curso IS NOT NULL THEN
        IF EXISTS (SELECT 1 FROM Curso_estudiante WHERE documento = p_documento) THEN
            UPDATE Curso_estudiante SET id_curso = p_id_curso WHERE documento = p_documento;
        ELSE
            INSERT INTO Curso_estudiante (documento, id_curso) VALUES (p_documento, p_id_curso);
        END IF;
    END IF;

    IF p_id_materia IS NOT NULL THEN
        IF NOT EXISTS (SELECT 1 FROM Curso_materia WHERE id_curso = p_id_curso AND id_materia = p_id_materia) THEN
            INSERT INTO Curso_materia (id_curso, id_materia) VALUES (p_id_curso, p_id_materia);
        END IF;
    END IF;
END $$

CREATE PROCEDURE sp_inactivar_estudiante(IN p_documento INT)
BEGIN
    UPDATE Estudiantes SET estado = 'Inactivo' WHERE documento = p_documento;
    UPDATE Curso_estudiante SET estado = 'Inactivo' WHERE documento = p_documento;
END $$

-- -------- ASISTENCIA --------
DROP PROCEDURE IF EXISTS sp_registrar_asistencia;
DELIMITER $$
CREATE PROCEDURE sp_registrar_asistencia(
    IN p_documento INT,
    IN p_id_materia INT,
    IN p_fecha DATE,
    IN p_estado VARCHAR(255)
)
BEGIN
    INSERT INTO Asistencia (documento, id_materia, fecha, estado)
    VALUES (p_documento, p_id_materia, p_fecha, p_estado);
END $$
DELIMITER ;, 
-- ========================================
-- VISTAS
-- ========================================

CREATE OR REPLACE VIEW vw_profesores_activos AS
SELECT 
    p.id_profesor,
    p.nombre,
    u.usuario,
    GROUP_CONCAT(m.nombre SEPARATOR ', ') AS materias_asignadas,
    p.estado
FROM Profesor p
JOIN Usuario u ON p.id_usuario = u.id_usuario
LEFT JOIN Materias m 
       ON m.id_profesor = p.id_profesor
      AND m.estado = 'Activa'   
WHERE p.estado = 'Activo'
GROUP BY p.id_profesor, p.nombre, u.usuario, p.estado;

CREATE OR REPLACE VIEW vw_materias_activas AS
SELECT 
    m.id_materia, 
    m.nombre AS nombre_materia, 
    p.nombre AS profesor, 
    m.estado
FROM Materias m
JOIN Profesor p ON m.id_profesor = p.id_profesor
WHERE m.estado = 'Activa'
  AND p.estado = 'Activo';

CREATE OR REPLACE VIEW vw_estudiantes_activos AS
SELECT e.documento, e.nombre, e.apellido,
       c.grado, c.grupo, e.estado
FROM Estudiantes e
JOIN Curso_estudiante ce ON e.documento = ce.documento
JOIN Curso c ON ce.id_curso = c.id_curso
WHERE e.estado = 'Activo';

CREATE OR REPLACE VIEW vw_cursos_activos AS
SELECT id_curso, grado, grupo, salon, cupos, estado
FROM Curso
WHERE estado = 'Activo';

CREATE OR REPLACE VIEW vw_asistencia AS
SELECT a.id_asistencia, e.nombre AS estudiante, m.nombre AS materia, a.fecha, a.estado
FROM Asistencia a
JOIN Estudiantes e ON a.documento = e.documento
JOIN Materias m ON a.id_materia = m.id_materia;

-- ========================================
-- TRIGGERS
-- ========================================

DELIMITER $$

CREATE TRIGGER tr_profesor_inactivo
BEFORE UPDATE ON Profesor
FOR EACH ROW
BEGIN
    IF NEW.estado = 'Inactivo' THEN
        UPDATE Usuario SET estado = 'Inactivo' WHERE id_usuario = NEW.id_usuario;
    END IF;
END $$

CREATE TRIGGER tr_materia_inactiva
BEFORE UPDATE ON Materias
FOR EACH ROW
BEGIN
    IF NEW.estado = 'Inactiva' THEN
        UPDATE Curso_materia SET id_profesor = NULL WHERE id_materia = NEW.id_materia;
    END IF;
END $$

DELIMITER ;

-- ========================================
-- DATOS DE PRUEBA
-- ========================================

INSERT INTO Usuario (usuario, contrasena, tipo_usua) VALUES
('admin1', 'admin123', 'admin'),
('profe.juan', 'clavejuan', 'profesor'),
('profe.maria', 'clavemaria', 'profesor');

INSERT INTO Profesor (nombre, id_usuario) VALUES
('Juan Pérez', 2),
('María Gómez', 3);

INSERT INTO Materias (nombre, id_profesor) VALUES
('Matemáticas', 1),
('Ciencias', 1),
('Lengua Española', 2),
('Historia', 2);

INSERT INTO Curso (grado, grupo, salon, cupos) VALUES
(5, 'A', 'Salon 101', 30),
(6, 'B', 'Salon 202', 28);

INSERT INTO Estudiantes (documento, nombre, apellido) VALUES
(1001, 'Carlos', 'Rodríguez'),
(1002, 'Laura', 'Martínez'),
(1003, 'Diego', 'López');

INSERT INTO Curso_estudiante (documento, id_curso) VALUES
(1001, 1),
(1002, 1),
(1003, 2);

INSERT INTO Curso_materia (id_curso, id_profesor, id_materia) VALUES
(1, 1, 1),
(1, 1, 2),
(2, 2, 3),
(2, 2, 4);

INSERT INTO Asistencia (documento, id_materia, estado) VALUES
(1001, 1, 'Presente'),
(1002, 2, 'Ausente'),
(1003, 3, 'Presente');

INSERT INTO Curso (grado, grupo, salon, cupos) VALUES
(9, 'A', 'Salon 203', 50) ;
