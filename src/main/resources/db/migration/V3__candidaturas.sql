-- =====================================================================
-- V3 · Candidaturas y su historial de estados
-- Tablas: candidatura, historial_estado
-- Una oferta tiene como máximo una candidatura. Cada cambio de estado
-- queda registrado automáticamente mediante un trigger.
-- =====================================================================

-- ---------------------------------------------------------------------
-- oferta: clave única auxiliar
-- Necesaria para la clave foránea compuesta desde candidatura:
-- garantiza que una candidatura solo apunta a ofertas de su mismo usuario.
-- ---------------------------------------------------------------------
ALTER TABLE oferta
    ADD CONSTRAINT uq_oferta_id_usuario UNIQUE (id, usuario_id);

-- ---------------------------------------------------------------------
-- candidatura
-- El estado arranca en GUARDADA. Si se borra la oferta, se borra también
-- su candidatura.
-- ---------------------------------------------------------------------
CREATE TABLE candidatura (
    id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    usuario_id         BIGINT       NOT NULL REFERENCES usuario (id) ON DELETE CASCADE,
    oferta_id          BIGINT       NOT NULL,
    estado             VARCHAR(20)  NOT NULL DEFAULT 'GUARDADA',
    fecha_envio        DATE,
    contacto           VARCHAR(200),
    notas              TEXT,
    proximo_paso       VARCHAR(300),
    fecha_proximo_paso DATE,

    -- Clave foránea compuesta: la oferta debe ser del mismo usuario.
    CONSTRAINT fk_candidatura_oferta FOREIGN KEY (oferta_id, usuario_id)
        REFERENCES oferta (id, usuario_id) ON DELETE CASCADE,

    -- Una candidatura por oferta.
    CONSTRAINT uq_candidatura_oferta UNIQUE (oferta_id),

    CONSTRAINT ck_candidatura_estado CHECK (estado IN (
        'GUARDADA', 'ENVIADA', 'EN_PROCESO', 'ENTREVISTA', 'OFERTA', 'DESCARTADA'
    ))
);

-- ---------------------------------------------------------------------
-- historial_estado
-- Una fila por cada cambio de estado de una candidatura.
-- estado_anterior es NULL en la primera fila (la creación).
-- ---------------------------------------------------------------------
CREATE TABLE historial_estado (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    candidatura_id  BIGINT      NOT NULL REFERENCES candidatura (id) ON DELETE CASCADE,
    estado_anterior VARCHAR(20),
    estado_nuevo    VARCHAR(20) NOT NULL,
    fecha           TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- ---------------------------------------------------------------------
-- Trigger del historial
-- Al insertar una candidatura registra su estado inicial (anterior NULL).
-- Al actualizar, solo se dispara si el estado cambia de verdad.
-- ---------------------------------------------------------------------
CREATE FUNCTION registrar_historial_estado() RETURNS trigger AS $$
BEGIN
    IF TG_OP = 'INSERT' THEN
        INSERT INTO historial_estado (candidatura_id, estado_anterior, estado_nuevo)
        VALUES (NEW.id, NULL, NEW.estado);
    ELSE
        INSERT INTO historial_estado (candidatura_id, estado_anterior, estado_nuevo)
        VALUES (NEW.id, OLD.estado, NEW.estado);
    END IF;
    RETURN NULL;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER tg_candidatura_historial_insercion
    AFTER INSERT ON candidatura
    FOR EACH ROW
    EXECUTE FUNCTION registrar_historial_estado();

CREATE TRIGGER tg_candidatura_historial_cambio
    AFTER UPDATE OF estado ON candidatura
    FOR EACH ROW
    WHEN (OLD.estado IS DISTINCT FROM NEW.estado)
    EXECUTE FUNCTION registrar_historial_estado();

-- ---------------------------------------------------------------------
-- Índices
-- ---------------------------------------------------------------------
CREATE INDEX ix_candidatura_usuario_estado ON candidatura (usuario_id, estado);
CREATE INDEX ix_historial_estado_candidatura ON historial_estado (candidatura_id);
