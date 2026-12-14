-- =====================================================================
-- V4 · Índices de búsqueda y vista del mercado
-- =====================================================================

-- ---------------------------------------------------------------------
-- Índices pendientes de V1
-- ---------------------------------------------------------------------
CREATE INDEX ix_oferta_usuario ON oferta (usuario_id);
CREATE INDEX ix_oferta_tecnologia_tecnologia ON oferta_tecnologia (tecnologia_id);

-- ---------------------------------------------------------------------
-- v_tecnologias_mas_pedidas
-- Por usuario y tecnología: en cuántas de sus ofertas aparece (ofertas)
-- y en cuántas de ellas es obligatoria (obligatoria).
-- ---------------------------------------------------------------------
CREATE VIEW v_tecnologias_mas_pedidas AS
SELECT o.usuario_id,
       t.id        AS tecnologia_id,
       t.nombre,
       t.categoria,
       COUNT(*)                                  AS ofertas,
       COUNT(*) FILTER (WHERE ot.obligatoria)    AS obligatoria
FROM oferta_tecnologia ot
JOIN oferta o     ON o.id = ot.oferta_id
JOIN tecnologia t ON t.id = ot.tecnologia_id
GROUP BY o.usuario_id, t.id, t.nombre, t.categoria;
