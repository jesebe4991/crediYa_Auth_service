-- Crear tabla usuarios si no existe
CREATE TABLE IF NOT EXISTS usuarios (
    id VARCHAR(36) PRIMARY KEY,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    fecha_nacimiento DATE NOT NULL,
    direccion VARCHAR(200) NOT NULL,
    telefono VARCHAR(20) NOT NULL,
    correo_electronico VARCHAR(150) NOT NULL UNIQUE,
    salario_base DECIMAL(15,2) NOT NULL,
    fecha_creacion DATE DEFAULT CURRENT_DATE,
    fecha_actualizacion DATE DEFAULT CURRENT_DATE,
    activo BOOLEAN DEFAULT TRUE
);

-- Crear índice para búsquedas por correo electrónico
CREATE INDEX IF NOT EXISTS idx_usuarios_correo_electronico ON usuarios(correo_electronico);

-- Crear índice para búsquedas por fecha de creación
CREATE INDEX IF NOT EXISTS idx_usuarios_fecha_creacion ON usuarios(fecha_creacion);
