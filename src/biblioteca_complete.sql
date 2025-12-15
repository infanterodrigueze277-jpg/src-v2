-- ============================================================================
-- SCRIPT DE CREACIÓN COMPLETO - SISTEMA DE BIBLIOTECA (CORREGIDO)
-- ============================================================================
-- Este script está listo para ejecutarse en phpMyAdmin
-- Creará la base de datos, tablas, relaciones y datos de ejemplo
-- ============================================================================

-- Crear la base de datos
DROP DATABASE IF EXISTS biblioteca;
CREATE DATABASE IF NOT EXISTS biblioteca CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE biblioteca;

-- ============================================================================
-- TABLA: ROLES
-- ============================================================================
CREATE TABLE roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE,
    descripcion VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TABLA: USUARIOS
-- ============================================================================
CREATE TABLE usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    enabled BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TABLA: USUARIO_ROLES (Relación Many-to-Many)
-- ============================================================================
CREATE TABLE usuario_roles (
    usuario_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (usuario_id, role_id),
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TABLA: AUTORES
-- ============================================================================
CREATE TABLE autores (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    biografia TEXT,
    nacionalidad VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TABLA: CATEGORÍAS
-- ============================================================================
CREATE TABLE categorias (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    descripcion TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TABLA: EDITORIALES (NUEVA)
-- ============================================================================
CREATE TABLE editoriales (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TABLA: LIBROS
-- ============================================================================
CREATE TABLE libros (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(255) NOT NULL,
    isbn VARCHAR(20) UNIQUE,
    copias INT DEFAULT 1,
    disponibles INT DEFAULT 1,
    autor_id BIGINT,
    categoria_id BIGINT,
    editorial_id BIGINT, -- Corregido: Referencia a tabla editoriales
    anio_publicacion INT,
    descripcion TEXT,
    imagen_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (autor_id) REFERENCES autores(id) ON DELETE SET NULL,
    FOREIGN KEY (categoria_id) REFERENCES categorias(id) ON DELETE SET NULL,
    FOREIGN KEY (editorial_id) REFERENCES editoriales(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TABLA: PRÉSTAMOS
-- ============================================================================
CREATE TABLE prestamos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    libro_id BIGINT NOT NULL,
    usuario_id BIGINT NOT NULL,
    fecha_prestamo DATE NOT NULL,
    fecha_devolucion_esperada DATE NOT NULL,
    fecha_devolucion_real DATE,
    estado VARCHAR(20) DEFAULT 'ACTIVO', -- ACTIVO, DEVUELTO, VENCIDO
    observaciones TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (libro_id) REFERENCES libros(id) ON DELETE CASCADE,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- INSERCIÓN DE DATOS
-- ============================================================================

-- ROLES
INSERT INTO roles (nombre, descripcion) VALUES
('ROLE_ADMIN', 'Administrador del sistema con acceso completo'),
('ROLE_BIBLIOTECARIO', 'Bibliotecario con permisos de gestión'),
('ROLE_USUARIO', 'Usuario regular del sistema');

-- USUARIOS
-- USUARIOS (Password para todos: "password")
INSERT INTO usuarios (username, email, password, enabled) VALUES
('admin', 'admin@local', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', TRUE),
('bibliotecario', 'biblio@local', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', TRUE),
('usuario1', 'usuario1@example.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', TRUE);

-- USUARIO_ROLES
INSERT INTO usuario_roles (usuario_id, role_id) VALUES
(1, 1), (2, 2), (3, 3);

-- AUTORES
INSERT INTO autores (nombre, nacionalidad) VALUES
('Gabriel García Márquez', 'Colombiano'),
('Jorge Luis Borges', 'Argentino'),
('Pablo Neruda', 'Chileno'),
('Octavio Paz', 'Mexicano'),
('Mario Vargas Llosa', 'Peruano'),
('Isabel Allende', 'Chilena'),
('Laura Esquivel', 'Mexicana'),
('Juan Rulfo', 'Mexicano');

-- CATEGORÍAS
INSERT INTO categorias (nombre, descripcion) VALUES
('Ficción', 'Obras narrativas de ficción literaria'),
('Poesía', 'Colecciones de poemas y obras poéticas'),
('Novela Histórica', 'Narrativa basada en hechos históricos'),
('Realismo Mágico', 'Ficción con elementos fantásticos en contextos realistas'),
('Cuento', 'Relatos breves y cuentos cortos'),
('Ensayo', 'Obras de análisis y reflexión'),
('Dramaturgia', 'Obras teatrales y dramáticas'),
('Literatura Infantil', 'Libros dirigidos al público infantil');

-- EDITORIALES
INSERT INTO editoriales (nombre) VALUES
('Editorial Sudamericana'),
('Fondo de Cultura Económica'),
('Plaza & Janés'),
('Seix Barral'),
('Alfaguara'),
('Cátedra'),
('Planeta'),
('Anagrama');

-- LIBROS
INSERT INTO libros (titulo, isbn, copias, disponibles, autor_id, categoria_id, editorial_id, anio_publicacion, imagen_url) VALUES
('Cien años de soledad', '978-8401439616', 5, 5, 1, 4, 1, 1967, 'https://placehold.co/400x600?text=Cien+Años'),
('El laberinto de la soledad', '978-8498785852', 3, 3, 4, 6, 2, 1950, 'https://placehold.co/400x600?text=Laberinto'),
('La casa de los espíritus', '978-8401428529', 4, 4, 6, 1, 3, 1982, 'https://placehold.co/400x600?text=Casa+Espiritus'),
('La Tía Julia y el escribidor', '978-8408076087', 2, 2, 5, 1, 4, 1977, 'https://placehold.co/400x600?text=Tia+Julia'),
('Veinte poemas de amor y una canción desesperada', '978-8432215063', 6, 6, 3, 2, 5, 1924, 'https://placehold.co/400x600?text=20+Poemas'),
('Ficciones', '978-8420637334', 3, 3, 2, 5, 1, 1944, 'https://placehold.co/400x600?text=Ficciones'),
('Pedro Páramo', '978-8408074915', 4, 4, 8, 4, 2, 1955, 'https://placehold.co/400x600?text=Pedro+Paramo'),
('Como agua para chocolate', '978-8401429151', 3, 3, 7, 1, 7, 1989, 'https://placehold.co/400x600?text=Agua+Chocolate');
