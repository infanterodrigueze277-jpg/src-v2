-- INSERTAR DATOS INICIALES - ROLES
INSERT INTO roles (nombre) VALUES
    ('ROLE_ADMIN'),
    ('ROLE_BIBLIOTECARIO'),
    ('ROLE_USUARIO');

-- INSERTAR DATOS INICIALES - USUARIOS
INSERT INTO usuarios (username, password, email, enabled) VALUES
    ('admin', '$2a$10$slYQmyNdGzin7olVN3p5Be7DlH.PKZbv5H8KnzzVgXXbVxzy.PJm2', 'admin@local', TRUE),
    ('bibliotecario', '$2a$10$N6mK0lbL7V8p.ZX1qK9.tOM0K1lV2uJ4wK5rL6pM7nN8oP9qR0sS', 'biblio@local', TRUE),
    ('usuario1', '$2a$10$L9lM0nN1oO2pP3qQ4rR5sT6uV7wW8xX9yY0zZ1aA2bB3cC4dD5eE6', 'usuario1@example.com', TRUE);

-- ASIGNAR ROLES A USUARIOS
INSERT INTO usuario_roles (usuario_id, role_id) VALUES
    (1, 1),  -- admin -> ROLE_ADMIN
    (2, 2),  -- bibliotecario -> ROLE_BIBLIOTECARIO
    (3, 3);  -- usuario1 -> ROLE_USUARIO

-- INSERTAR DATOS INICIALES - AUTORES
INSERT INTO autores (nombre) VALUES
    ('Gabriel García Márquez'),
    ('Jorge Luis Borges'),
    ('Pablo Neruda'),
    ('Octavio Paz'),
    ('Mario Vargas Llosa'),
    ('Isabel Allende'),
    ('Laura Esquivel'),
    ('Juan Rulfo');

-- INSERTAR DATOS INICIALES - CATEGORIAS
INSERT INTO categorias (nombre) VALUES
    ('Ficción'),
    ('Poesía'),
    ('Novela Histórica'),
    ('Realismo Mágico'),
    ('Cuento'),
    ('Ensayo'),
    ('Dramaturgia'),
    ('Literatura Infantil');

-- INSERTAR DATOS INICIALES - LIBROS
INSERT INTO libros (titulo, isbn, copias, disponibles, autor_id, categoria_id) VALUES
    ('Cien años de soledad', '978-8401439616', 5, 5, 1, 4),
    ('El laberinto de la soledad', '978-8498785852', 3, 3, 4, 6),
    ('La casa de los espíritus', '978-8401428529', 4, 4, 6, 1),
    ('La Tía Julia y el escribidor', '978-8408076087', 2, 2, 5, 1),
    ('Veinte poemas de amor y una canción de despecha', '978-8432215063', 6, 6, 3, 2),
    ('Ficciones', '978-8420637334', 3, 3, 2, 5),
    ('Pedro Páramo', '978-8408074915', 4, 4, 8, 4),
    ('Como agua para chocolate', '978-8401429151', 3, 3, 7, 1);
