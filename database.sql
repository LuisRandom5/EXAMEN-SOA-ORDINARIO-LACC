-- Script para crear la base de datos y las tablas requeridas

-- Es recomendable usar una base de datos específica para el proyecto.
-- CREATE DATABASE IF NOT EXISTS uav_integracion;
-- USE uav_integracion;

-- Tabla para el Módulo Matrícula (SOAP)
CREATE TABLE IF NOT EXISTS alumnos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    matricula VARCHAR(50) NOT NULL UNIQUE,
    carrera VARCHAR(100),
    INDEX(matricula)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Tabla para el Módulo Cursos (REST)
CREATE TABLE IF NOT EXISTS cursos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    fecha_inicio DATE,
    creditos INT NOT NULL,
    INDEX(nombre),
    INDEX(fecha_inicio)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Datos de ejemplo (opcional)
INSERT INTO alumnos (nombre, matricula, carrera) VALUES
('Juan Perez', 'S21001234', 'Ingeniería de Software'),
('Ana Garcia', 'S21005678', 'Redes y Telecomunicaciones');

INSERT INTO cursos (nombre, fecha_inicio, creditos) VALUES
('Arquitectura Orientada a Servicios (SOA)', '2024-08-12', 8),
('Integración de Sistemas', '2024-08-19', 6);
