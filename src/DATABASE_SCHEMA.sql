-- ============================================================================
-- DATOS INCLUIDOS EN LA BASE DE DATOS
-- ============================================================================

-- TABLA: ROLES
-- ============================================================================
-- ID | NOMBRE
--  1 | ROLE_ADMIN
--  2 | ROLE_BIBLIOTECARIO
--  3 | ROLE_USUARIO

-- TABLA: USUARIOS Y CONTRASEÑAS
-- ============================================================================
-- ID | USERNAME    | EMAIL           | ENABLED | PASSWORD (BCrypt)
--  1 | admin       | admin@local     | TRUE    | admin123
--  2 | bibliotecario | biblio@local  | TRUE    | biblio123
--  3 | usuario1    | usuario1@example.com | TRUE | user123

-- TABLA: AUTORES (8 registros)
-- ============================================================================
--  1 | Gabriel García Márquez
--  2 | Jorge Luis Borges
--  3 | Pablo Neruda
--  4 | Octavio Paz
--  5 | Mario Vargas Llosa
--  6 | Isabel Allende
--  7 | Laura Esquivel
--  8 | Juan Rulfo

-- TABLA: CATEGORÍAS (8 registros)
-- ============================================================================
--  1 | Ficción
--  2 | Poesía
--  3 | Novela Histórica
--  4 | Realismo Mágico
--  5 | Cuento
--  6 | Ensayo
--  7 | Dramaturgia
--  8 | Literatura Infantil

-- TABLA: LIBROS (8 registros)
-- ============================================================================
-- ID | TITULO | ISBN | COPIAS | DISPONIBLES | AUTOR_ID | CATEGORIA_ID
--  1 | Cien años de soledad | 978-8401439616 | 5 | 5 | 1 | 4
--  2 | El laberinto de la soledad | 978-8498785852 | 3 | 3 | 4 | 6
--  3 | La casa de los espíritus | 978-8401428529 | 4 | 4 | 6 | 1
--  4 | La Tía Julia y el escribidor | 978-8408076087 | 2 | 2 | 5 | 1
--  5 | Veinte poemas de amor y una canción de despecha | 978-8432215063 | 6 | 6 | 3 | 2
--  6 | Ficciones | 978-8420637334 | 3 | 3 | 2 | 5
--  7 | Pedro Páramo | 978-8408074915 | 4 | 4 | 8 | 4
--  8 | Como agua para chocolate | 978-8401429151 | 3 | 3 | 7 | 1

-- TABLA: USUARIO_ROLES (Asignación de roles a usuarios)
-- ============================================================================
-- USUARIO_ID | ROLE_ID | SIGNIFICADO
--      1     |    1    | admin -> ROLE_ADMIN
--      2     |    2    | bibliotecario -> ROLE_BIBLIOTECARIO
--      3     |    3    | usuario1 -> ROLE_USUARIO

-- TABLA: PRESTAMOS (vacía inicialmente)
-- ============================================================================
-- Cuando se registren préstamos de libros, se almacenarán aquí

-- ============================================================================
-- QUERIES ÚTILES
-- ============================================================================

-- Ver todos los libros disponibles
-- SELECT l.titulo, l.isbn, l.disponibles, a.nombre as autor, c.nombre as categoria
-- FROM libros l
-- LEFT JOIN autores a ON l.autor_id = a.id
-- LEFT JOIN categorias c ON l.categoria_id = c.id;

-- Ver usuarios y sus roles
-- SELECT u.username, u.email, r.nombre as rol
-- FROM usuarios u
-- LEFT JOIN usuario_roles ur ON u.id = ur.usuario_id
-- LEFT JOIN roles r ON ur.role_id = r.id;

-- Ver libros y cantidad de copias disponibles
-- SELECT titulo, copias, disponibles, (copias - disponibles) as prestados
-- FROM libros;

-- ============================================================================
-- NOTAS IMPORTANTES
-- ============================================================================
-- 1. Las contraseñas están encriptadas con BCrypt
-- 2. La aplicación está configurada para NO modificar la BD (ddl-auto=validate)
-- 3. Todos los caracteres especiales están soportados (UTF-8)
-- 4. Los campos timestamp se generan automáticamente
-- 5. Las relaciones tienen ON DELETE CASCADE para mantener integridad
