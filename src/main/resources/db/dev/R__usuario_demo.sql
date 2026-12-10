-- =====================================================================
-- Usuario de desarrollo (solo perfil "dev")
-- Mientras no exista el login (fase 3), la API trabaja con este usuario.
-- Es una migración repetible: Flyway la vuelve a ejecutar si cambia.
-- =====================================================================

INSERT INTO usuario (email, password_hash, nombre)
VALUES ('demo@radarjunior.dev', 'sin-uso-hasta-la-fase-3', 'Usuario demo')
ON CONFLICT (email) DO NOTHING;
