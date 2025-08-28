-- Script de creación de la tabla usuarios para CrediYa Auth Service
-- PostgreSQL

CREATE TABLE IF NOT EXISTS usuarios (
    id VARCHAR(36) PRIMARY KEY,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    fecha_nacimiento DATE,
    direccion VARCHAR(255),
    telefono VARCHAR(15),
    correo_electronico VARCHAR(100) NOT NULL UNIQUE,
    salario_base DECIMAL(15,2) NOT NULL CHECK (salario_base >= 0 AND salario_base <= 15000000),
    fecha_creacion DATE NOT NULL,
    fecha_actualizacion DATE NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT true
);

-- Índices para optimizar búsquedas
CREATE INDEX IF NOT EXISTS idx_usuarios_correo_electronico ON usuarios(correo_electronico);
CREATE INDEX IF NOT EXISTS idx_usuarios_activo ON usuarios(activo);
CREATE INDEX IF NOT EXISTS idx_usuarios_fecha_creacion ON usuarios(fecha_creacion);

-- Comentarios para documentación
COMMENT ON TABLE usuarios IS 'Tabla de usuarios del sistema CrediYa Auth Service';
COMMENT ON COLUMN usuarios.id IS 'Identificador único UUID del usuario';
COMMENT ON COLUMN usuarios.nombres IS 'Nombres del usuario (campo obligatorio)';
COMMENT ON COLUMN usuarios.apellidos IS 'Apellidos del usuario (campo obligatorio)';
COMMENT ON COLUMN usuarios.fecha_nacimiento IS 'Fecha de nacimiento del usuario';
COMMENT ON COLUMN usuarios.direccion IS 'Dirección de residencia del usuario';
COMMENT ON COLUMN usuarios.telefono IS 'Número de teléfono del usuario';
COMMENT ON COLUMN usuarios.correo_electronico IS 'Correo electrónico único del usuario (campo obligatorio)';
COMMENT ON COLUMN usuarios.salario_base IS 'Salario base del usuario, debe estar entre 0 y 15,000,000';
COMMENT ON COLUMN usuarios.fecha_creacion IS 'Fecha de creación del registro';
COMMENT ON COLUMN usuarios.fecha_actualizacion IS 'Fecha de última actualización del registro';
COMMENT ON COLUMN usuarios.activo IS 'Indica si el usuario está activo en el sistema';
