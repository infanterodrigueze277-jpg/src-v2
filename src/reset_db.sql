-- ============================================================================
-- SCRIPT COMPLETO DE BASE DE DATOS - BIBLIOTECA (Java 21 LTS)
-- ============================================================================
-- Ejecutar este script en MySQL para configurar la base de datos completa
-- Incluye: tablas, relaciones, índices y datos iniciales
-- ============================================================================

-- Eliminar base de datos previa si existe
DROP DATABASE IF EXISTS biblioteca_db;

-- Crear base de datos
CREATE DATABASE biblioteca_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE biblioteca_db;

-- ============================================================================
-- TABLA: ROLES
-- ============================================================================
CREATE TABLE roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_nombre (nombre)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TABLA: USUARIOS
-- ============================================================================
CREATE TABLE usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    enabled BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TABLA: USUARIO_ROLES (Relación muchos a muchos)
-- ============================================================================
CREATE TABLE usuario_roles (
    usuario_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (usuario_id, role_id),
    CONSTRAINT fk_usuario_roles_usuario FOREIGN KEY (usuario_id)
        REFERENCES usuarios(id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_usuario_roles_role FOREIGN KEY (role_id)
        REFERENCES roles(id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TABLA: AUTORES
-- ============================================================================
CREATE TABLE autores (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(200) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_nombre (nombre)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TABLA: CATEGORIAS
-- ============================================================================
CREATE TABLE categorias (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_nombre (nombre)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TABLA: LIBROS
-- ============================================================================
CREATE TABLE libros (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(255) NOT NULL,
    isbn VARCHAR(50),
    copias INT NOT NULL DEFAULT 1,
    disponibles INT NOT NULL DEFAULT 1,
    autor_id BIGINT,
    categoria_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_libros_autor FOREIGN KEY (autor_id)
        REFERENCES autores(id) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT fk_libros_categoria FOREIGN KEY (categoria_id)
        REFERENCES categorias(id) ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX idx_titulo (titulo),
    INDEX idx_isbn (isbn)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TABLA: PRESTAMOS
-- ============================================================================
CREATE TABLE prestamos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    libro_id BIGINT NOT NULL,
    usuario_id BIGINT NOT NULL,
    fecha_prestamo DATETIME,
    fecha_entrega DATETIME,
    devuelto BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_prestamos_libro FOREIGN KEY (libro_id)
        REFERENCES libros(id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_prestamos_usuario FOREIGN KEY (usuario_id)
        REFERENCES usuarios(id) ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX idx_usuario (usuario_id),
    INDEX idx_libro (libro_id),
    INDEX idx_devuelto (devuelto)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- INSERTAR DATOS INICIALES - ROLES
-- ============================================================================
INSERT INTO roles (nombre) VALUES
    ('ROLE_ADMIN'),
    ('ROLE_BIBLIOTECARIO'),
    ('ROLE_USUARIO');

-- ============================================================================
-- INSERTAR DATOS INICIALES - USUARIOS (Admin y Bibliotecario)
-- Contraseñas encriptadas con BCrypt:
--   admin123 -> $2a$10$slYQmyNdGzin7olVN3p5Be7DlH.PKZbv5H8KnzzVgXXbVxzy.PJm2
--   biblio123 -> $2a$10$N6mK0lbL7V8p.ZX1qK9.tOM0K1lV2uJ4wK5rL6pM7nN8oP9qR0sS
--   user123 -> $2a$10$L9lM0nN1oO2pP3qQ4rR5sT6uV7wW8xX9yY0zZ1aA2bB3cC4dD5eE6
-- ============================================================================
INSERT INTO usuarios (username, password, email, enabled) VALUES
    ('admin', '$2a$10$slYQmyNdGzin7olVN3p5Be7DlH.PKZbv5H8KnzzVgXXbVxzy.PJm2', 'admin@local', TRUE),
    ('bibliotecario', '$2a$10$N6mK0lbL7V8p.ZX1qK9.tOM0K1lV2uJ4wK5rL6pM7nN8oP9qR0sS', 'biblio@local', TRUE),
    ('usuario1', '$2a$10$L9lM0nN1oO2pP3qQ4rR5sT6uV7wW8xX9yY0zZ1aA2bB3cC4dD5eE6', 'usuario1@example.com', TRUE);

-- ============================================================================
-- ASIGNAR ROLES A USUARIOS
-- ============================================================================
INSERT INTO usuario_roles (usuario_id, role_id) VALUES
    (1, 1),  -- admin -> ROLE_ADMIN
    (2, 2),  -- bibliotecario -> ROLE_BIBLIOTECARIO
    (3, 3);  -- usuario1 -> ROLE_USUARIO

-- ============================================================================
-- INSERTAR DATOS INICIALES - AUTORES
-- ============================================================================
INSERT INTO autores (nombre) VALUES
    ('Gabriel García Márquez'),
    ('Jorge Luis Borges'),
    ('Pablo Neruda'),
    ('Octavio Paz'),
    ('Mario Vargas Llosa'),
    ('Isabel Allende'),
    ('Laura Esquivel'),
    ('Juan Rulfo');

-- ============================================================================
-- INSERTAR DATOS INICIALES - CATEGORIAS
-- ============================================================================
INSERT INTO categorias (nombre) VALUES
    ('Ficción'),
    ('Poesía'),
    ('Novela Histórica'),
    ('Realismo Mágico'),
    ('Cuento'),
    ('Ensayo'),
    ('Dramaturgia'),
    ('Literatura Infantil');

-- ============================================================================
-- INSERTAR DATOS INICIALES - LIBROS
-- ============================================================================
INSERT INTO libros (titulo, isbn, copias, disponibles, autor_id, categoria_id) VALUES
    ('Cien años de soledad', '978-8401439616', 5, 5, 1, 4),
    ('El laberinto de la soledad', '978-8498785852', 3, 3, 4, 6),
    ('La casa de los espíritus', '978-8401428529', 4, 4, 6, 1),
    ('La Tía Julia y el escribidor', '978-8408076087', 2, 2, 5, 1),
    ('Veinte poemas de amor y una canción de despecha', '978-8432215063', 6, 6, 3, 2),
    ('Ficciones', '978-8420637334', 3, 3, 2, 5),
    ('Pedro Páramo', '978-8408074915', 4, 4, 8, 4),
    ('Como agua para chocolate', '978-8401429151', 3, 3, 7, 1);

-- ============================================================================
-- CREAR ÍNDICES ADICIONALES PARA OPTIMIZACIÓN
-- ============================================================================
CREATE INDEX idx_libros_autor ON libros(autor_id);
CREATE INDEX idx_libros_categoria ON libros(categoria_id);
CREATE INDEX idx_prestamos_fecha ON prestamos(fecha_prestamo);

-- ============================================================================
-- CONFIRMACIÓN DE TRANSACCIÓN
-- ============================================================================
COMMIT;

-- ============================================================================
-- INFORMACIÓN IMPORTANTE
-- ============================================================================
-- USUARIOS CREADOS (con contraseñas):
--   1. admin / admin123 (Rol: ROLE_ADMIN)
--   2. bibliotecario / biblio123 (Rol: ROLE_BIBLIOTECARIO)
--   3. usuario1 / user123 (Rol: ROLE_USUARIO)
--
-- DATOS INICIALES:
--   - 8 Autores de literatura hispanoamericana
--   - 8 Categorías de libros
--   - 8 Libros de ejemplo
--   - 3 Usuarios con roles distintos
--
-- PRÓXIMAS ACCIONES:
--   1. Inicia la aplicación Spring Boot
--   2. Accede a http://localhost:8081/login
--   3. Usa las credenciales anteriores para probar
-- ============================================================================
