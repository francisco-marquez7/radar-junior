-- =====================================================================
-- V1 · Esquema inicial de Radar Junior
-- Tablas: usuario, empresa, oferta, tecnologia, tecnologia_alias,
--         oferta_tecnologia
-- Las tablas de candidaturas, perfil y uso de IA llegan en migraciones
-- posteriores (fases 2, 3 y 5).
-- =====================================================================

-- ---------------------------------------------------------------------
-- usuario
-- Se crea ya en V1 porque todas las tablas de datos cuelgan de él.
-- El registro y el login llegan en la fase 3.
-- ---------------------------------------------------------------------
CREATE TABLE usuario (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email         VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    nombre        VARCHAR(100) NOT NULL,
    fecha_alta    TIMESTAMPTZ  NOT NULL DEFAULT now(),

    CONSTRAINT uq_usuario_email UNIQUE (email),
    CONSTRAINT ck_usuario_email_minusculas CHECK (email = lower(email))
);

-- ---------------------------------------------------------------------
-- empresa
-- Cada usuario tiene sus propias empresas.
-- ---------------------------------------------------------------------
CREATE TABLE empresa (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    usuario_id BIGINT       NOT NULL REFERENCES usuario (id) ON DELETE CASCADE,
    nombre     VARCHAR(150) NOT NULL,
    web        VARCHAR(255),
    sector     VARCHAR(100),
    ciudad     VARCHAR(100),

    CONSTRAINT uq_empresa_usuario_nombre UNIQUE (usuario_id, nombre),
    -- Necesaria para la clave foránea compuesta desde oferta:
    -- garantiza que una oferta solo apunta a empresas de su mismo usuario.
    CONSTRAINT uq_empresa_id_usuario UNIQUE (id, usuario_id)
);

-- ---------------------------------------------------------------------
-- oferta
-- Los salarios se guardan siempre en bruto anual y en euros.
-- salario_texto conserva lo que decía la oferta.
-- ---------------------------------------------------------------------
CREATE TABLE oferta (
    id                    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    usuario_id            BIGINT       NOT NULL REFERENCES usuario (id) ON DELETE CASCADE,
    empresa_id            BIGINT,
    puesto                VARCHAR(200) NOT NULL,
    ubicacion             VARCHAR(150),
    modalidad             VARCHAR(20),
    salario_min_anual     INTEGER,
    salario_max_anual     INTEGER,
    salario_texto         VARCHAR(200),
    experiencia_min_meses INTEGER,
    texto_original        TEXT,
    url                   VARCHAR(500),
    fecha_publicacion     DATE,
    fecha_alta            TIMESTAMPTZ  NOT NULL DEFAULT now(),

    -- Clave foránea compuesta: la empresa debe ser del mismo usuario.
    -- Si se borra la empresa, la oferta se conserva sin empresa
    -- (SET NULL solo sobre empresa_id; requiere PostgreSQL 15 o superior).
    CONSTRAINT fk_oferta_empresa FOREIGN KEY (empresa_id, usuario_id)
        REFERENCES empresa (id, usuario_id) ON DELETE SET NULL (empresa_id),

    CONSTRAINT ck_oferta_modalidad
        CHECK (modalidad IN ('PRESENCIAL', 'HIBRIDO', 'REMOTO')),
    CONSTRAINT ck_oferta_salario_positivo
        CHECK (salario_min_anual > 0 AND salario_max_anual > 0),
    CONSTRAINT ck_oferta_salario_rango
        CHECK (salario_min_anual <= salario_max_anual),
    CONSTRAINT ck_oferta_experiencia
        CHECK (experiencia_min_meses >= 0)
);

-- ---------------------------------------------------------------------
-- tecnologia
-- Catálogo común a todos los usuarios.
-- ---------------------------------------------------------------------
CREATE TABLE tecnologia (
    id        BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre    VARCHAR(80) NOT NULL,
    categoria VARCHAR(30) NOT NULL,

    CONSTRAINT uq_tecnologia_nombre UNIQUE (nombre),
    CONSTRAINT ck_tecnologia_categoria CHECK (categoria IN (
        'LENGUAJE', 'FRAMEWORK', 'BASE_DE_DATOS', 'NUBE_DEVOPS',
        'TESTING', 'PLATAFORMA', 'HERRAMIENTA'
    ))
);

-- ---------------------------------------------------------------------
-- tecnologia_alias
-- Cada forma de escribir una tecnología apunta a su nombre canónico.
-- El alias se guarda normalizado: en minúsculas, sin espacios ni guiones
-- (la misma regla que aplica el backend en Java antes de buscar).
--   "Spring Boot" -> "springboot"    "Node.js" -> "node.js"
-- ---------------------------------------------------------------------
CREATE TABLE tecnologia_alias (
    alias         VARCHAR(80) PRIMARY KEY,
    tecnologia_id BIGINT NOT NULL REFERENCES tecnologia (id) ON DELETE CASCADE,

    CONSTRAINT ck_alias_normalizado
        CHECK (alias = lower(alias) AND alias !~ '[[:space:]-]' AND alias <> '')
);

-- ---------------------------------------------------------------------
-- oferta_tecnologia (N:M)
-- obligatoria = true  -> "se requiere"
-- obligatoria = false -> "se valora"
-- ---------------------------------------------------------------------
CREATE TABLE oferta_tecnologia (
    oferta_id     BIGINT  NOT NULL REFERENCES oferta (id) ON DELETE CASCADE,
    tecnologia_id BIGINT  NOT NULL REFERENCES tecnologia (id) ON DELETE RESTRICT,
    obligatoria   BOOLEAN NOT NULL DEFAULT true,

    PRIMARY KEY (oferta_id, tecnologia_id)
);

-- Los índices de búsqueda (oferta.usuario_id, oferta_tecnologia.tecnologia_id...)
-- se añaden en la fase 2, en su propia migración.
