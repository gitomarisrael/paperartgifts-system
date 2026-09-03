-- =====================================================================
-- V2__insert_data_inicial.sql
-- Segunda migración — carga los datos mínimos para que el sistema funcione
-- =====================================================================
-- Flyway ejecuta este script justo después de V1.
-- Si V1 falló, este no se ejecuta hasta que V1 sea exitoso.
-- =====================================================================


-- ---------------------------------------------------------------
-- CATEGORÍAS base del negocio
-- ---------------------------------------------------------------
-- Estas tres categorías son el núcleo del catálogo de PaperArtGifts.
-- Se pueden agregar más desde la UI una vez el sistema esté en producción.
-- ---------------------------------------------------------------
INSERT INTO categorias (nombre, descripcion) VALUES
    ('Papelería',     'Artículos de papelería variados: cuadernos, bolígrafos, etc.'),
    ('Manualidades',  'Artículos hechos a mano por la dueña del negocio'),
    ('Regalos',       'Regalos para todas las edades y ocasiones');


-- ---------------------------------------------------------------
-- USUARIO ADMINISTRADOR inicial
-- ---------------------------------------------------------------
-- Este usuario permite el primer acceso al sistema.
-- El password_hash corresponde a: Admin1234!
-- Generado con BCrypt strength 10 (el mismo que usa la app).
--
-- IMPORTANTE: Cambiar la contraseña desde la UI en el primer login.
-- Este hash es público en el repositorio, no debe usarse en producción.
-- ---------------------------------------------------------------
INSERT INTO usuarios (nombre, email, password_hash, rol, activo)
VALUES (
    'Administrador',
    'admin@paperart.local',
    -- Hash BCrypt de "Admin1234!" — generado con strength 10
    '$2a$10$/CqX4OLSMghUZASESHsVD.2D6bXXbAt5FEIfs2omASzebA7UMocma',
    'ADMIN',
    true
);
