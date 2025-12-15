-- Limpiar y recrear la base de datos de Biblioteca
-- Ejecutar en MySQL para resetear completamente

DROP DATABASE IF EXISTS biblioteca_db;
CREATE DATABASE biblioteca_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE biblioteca_db;

-- Las tablas se crearán automáticamente cuando inicie la aplicación
FLUSH PRIVILEGES;
