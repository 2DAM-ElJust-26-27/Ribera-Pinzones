CREATE SCHEMA IF NOT EXISTS ribera;

SET search_path TO ribera;

-- ---------------------------------------------------------------------
-- 1. FONTS  (fonts.json)
-- ---------------------------------------------------------------------
CREATE TABLE fonts (
    codi         VARCHAR(10)  PRIMARY KEY,          -- F01, W03...
    referencia   TEXT         NOT NULL              -- URL o descripció
);

-- ---------------------------------------------------------------------
-- 2. CATÀLEGS  (catalegs.csv, columna "tipus")
-- ---------------------------------------------------------------------
CREATE TABLE formes_juridiques (
    id      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    codi    VARCHAR(30)  NOT NULL UNIQUE,           -- FJ01
    nom     VARCHAR(100) NOT NULL
);

CREATE TABLE tipus_centre (
    id      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    codi    VARCHAR(30)  NOT NULL UNIQUE,           -- TC06
    nom     VARCHAR(100) NOT NULL
);

CREATE TABLE collectius (
    id      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    codi    VARCHAR(30)  NOT NULL UNIQUE,           -- COL_MAJORS
    nom     VARCHAR(100) NOT NULL
);

-- ---------------------------------------------------------------------
-- 3. TERRITORI  (territori.csv)
-- ---------------------------------------------------------------------
CREATE TABLE comarques (
    id      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    codi    VARCHAR(30)  NOT NULL UNIQUE,           -- COM_RA
    nom     VARCHAR(100) NOT NULL                   -- la Ribera Alta
);

CREATE TABLE municipis (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    codi         VARCHAR(30)  NOT NULL UNIQUE,      -- MUN40 (no és codi INE)
    nom          VARCHAR(100) NOT NULL,
    comarca_id   BIGINT       NOT NULL REFERENCES comarques(id),
    font_codi    VARCHAR(10)  REFERENCES fonts(codi)
);
CREATE INDEX idx_municipis_comarca ON municipis(comarca_id);

-- ---------------------------------------------------------------------
-- 4. ENTITATS  (entitats.xml)
-- ---------------------------------------------------------------------
CREATE TABLE entitats (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    codi                VARCHAR(30)  UNIQUE,        -- ENT03
    nom                 VARCHAR(150) NOT NULL,
    forma_juridica_id   BIGINT       REFERENCES formes_juridiques(id),
    sector              VARCHAR(50),                -- ej: Públic
    adreca              VARCHAR(200),
    municipi_id         BIGINT       REFERENCES municipis(id),
    codi_postal         VARCHAR(5)   CHECK (codi_postal ~ '^[0-9]{5}$'),
    font_codi           VARCHAR(10)  REFERENCES fonts(codi),
    adreca_font_codi    VARCHAR(10)  REFERENCES fonts(codi)
);
CREATE INDEX idx_entitats_municipi ON entitats(municipi_id);

-- ---------------------------------------------------------------------
-- 5. CENTRES  (centres.json)
-- ---------------------------------------------------------------------
CREATE TABLE centres (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    codi                VARCHAR(30)  UNIQUE,        -- CEN05
    nom                 VARCHAR(150) NOT NULL,      -- ej: CEAM de Cullera
    tipus_centre_id     BIGINT       REFERENCES tipus_centre(id),
    titular_id          BIGINT       REFERENCES entitats(id),   -- nul si no acreditat
    gestor_id           BIGINT       REFERENCES entitats(id),   -- nul si no acreditat
    adreca              VARCHAR(200),
    municipi_id         BIGINT       REFERENCES municipis(id),
    codi_postal         VARCHAR(5)   CHECK (codi_postal ~ '^[0-9]{5}$'),
    latitud             DOUBLE PRECISION CHECK (latitud  BETWEEN -90  AND 90),
    longitud            DOUBLE PRECISION CHECK (longitud BETWEEN -180 AND 180),
    precisio_punt       VARCHAR(50),                -- ej: punt_publicat
    font_punt           VARCHAR(10)  REFERENCES fonts(codi),
    imatge              TEXT,                       -- ruta o URL
    font_codi           VARCHAR(10)  REFERENCES fonts(codi),
    adreca_font_codi    VARCHAR(10)  REFERENCES fonts(codi),
    -- coordenades desconegudes = NULL (mai (0,0)); van sempre juntes
    CHECK ((latitud IS NULL) = (longitud IS NULL))
);
CREATE INDEX idx_centres_municipi ON centres(municipi_id);
CREATE INDEX idx_centres_tipus    ON centres(tipus_centre_id);
CREATE INDEX idx_centres_titular  ON centres(titular_id);
CREATE INDEX idx_centres_gestor   ON centres(gestor_id);

-- ---------------------------------------------------------------------
-- 6. SERVEIS  (serveis.json)
-- ---------------------------------------------------------------------
CREATE TABLE serveis (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    codi            VARCHAR(30)  UNIQUE,            -- SER12
    nom             VARCHAR(200) NOT NULL,          -- nom descriptiu, no oficial
    descripcio      VARCHAR(300),
    modalitat_codi  VARCHAR(30),                    -- sense catàleg encara: sense FK
    via_acces       TEXT,
    cobertura       TEXT,
    imatge          TEXT,
    observacions    TEXT,
    font_codi       VARCHAR(10)  REFERENCES fonts(codi)
);

-- Relació N:M servei <-> col·lectiu (JSON "collectius": [codis])
CREATE TABLE serveis_collectius (
    servei_id     BIGINT NOT NULL REFERENCES serveis(id)     ON DELETE CASCADE,
    collectiu_id  BIGINT NOT NULL REFERENCES collectius(id),
    PRIMARY KEY (servei_id, collectiu_id)
);
CREATE INDEX idx_serveis_collectius_col ON serveis_collectius(collectiu_id);

-- ---------------------------------------------------------------------
-- 7. CONTACTES, HORARIS I FRANGES  (compartits per entitats, centres i serveis)
--    Cada fila pertany a EXACTAMENT UN propietari (entitat, centre o servei).
-- ---------------------------------------------------------------------
CREATE TABLE contactes (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    entitat_id  BIGINT REFERENCES entitats(id) ON DELETE CASCADE,
    centre_id   BIGINT REFERENCES centres(id)  ON DELETE CASCADE,
    servei_id   BIGINT REFERENCES serveis(id)  ON DELETE CASCADE,
    tipus       VARCHAR(30)  NOT NULL,              -- telèfon | correu | web
    valor       VARCHAR(255) NOT NULL,
    font_codi   VARCHAR(10)  REFERENCES fonts(codi),
    CHECK (num_nonnulls(entitat_id, centre_id, servei_id) = 1)
);
-- Unicitat per propietari (evita duplicar en repetir la càrrega)
CREATE UNIQUE INDEX uq_contactes_entitat ON contactes (entitat_id, tipus, valor) WHERE entitat_id IS NOT NULL;
CREATE UNIQUE INDEX uq_contactes_centre  ON contactes (centre_id,  tipus, valor) WHERE centre_id  IS NOT NULL;
CREATE UNIQUE INDEX uq_contactes_servei  ON contactes (servei_id,  tipus, valor) WHERE servei_id  IS NOT NULL;

CREATE TABLE horaris (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    entitat_id      BIGINT REFERENCES entitats(id) ON DELETE CASCADE,
    centre_id       BIGINT REFERENCES centres(id)  ON DELETE CASCADE,
    servei_id       BIGINT REFERENCES serveis(id)  ON DELETE CASCADE,
    tipus           VARCHAR(30),
    descripcio      VARCHAR(200) NOT NULL,          -- ej: DIARIA, RESIDENCIAL O DIARIA
    zona_horaria    VARCHAR(50)  NOT NULL DEFAULT 'Europe/Madrid',
    vigent_des_de   DATE,
    vigent_fins_a   DATE,
    font_codi       VARCHAR(10)  REFERENCES fonts(codi),
    CHECK (num_nonnulls(entitat_id, centre_id, servei_id) = 1),
    CHECK (vigent_fins_a IS NULL OR vigent_des_de IS NULL OR vigent_fins_a >= vigent_des_de)
);
CREATE UNIQUE INDEX uq_horaris_entitat ON horaris (entitat_id, COALESCE(tipus, ''), descripcio) WHERE entitat_id IS NOT NULL;
CREATE UNIQUE INDEX uq_horaris_centre  ON horaris (centre_id,  COALESCE(tipus, ''), descripcio) WHERE centre_id  IS NOT NULL;
CREATE UNIQUE INDEX uq_horaris_servei  ON horaris (servei_id,  COALESCE(tipus, ''), descripcio) WHERE servei_id  IS NOT NULL;

CREATE TABLE franges_horari (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    horari_id         BIGINT   NOT NULL REFERENCES horaris(id) ON DELETE CASCADE,
    dia_setmana       SMALLINT NOT NULL CHECK (dia_setmana BETWEEN 1 AND 7),  -- 1 dilluns .. 7 diumenge
    hora_inici        TIME     NOT NULL,
    hora_fi           TIME     NOT NULL,
    final_dia_seguent BOOLEAN  NOT NULL DEFAULT FALSE,
    UNIQUE (horari_id, dia_setmana, hora_inici, hora_fi)
);

-- ---------------------------------------------------------------------
-- 8. PRESTACIONS  (servei + entitat que el presta, i on)
--    Pissarra: Servicios --(prestar)-- Entidad ; Centro --(se ofrece en)-- prestación
-- ---------------------------------------------------------------------
CREATE TABLE prestacions (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    servei_id   BIGINT      NOT NULL REFERENCES serveis(id)  ON DELETE CASCADE,
    entitat_id  BIGINT      NOT NULL REFERENCES entitats(id),
    font_codi   VARCHAR(10) REFERENCES fonts(codi),
    UNIQUE (servei_id, entitat_id)
);
CREATE INDEX idx_prestacions_entitat ON prestacions(entitat_id);

CREATE TABLE prestacions_centres (
    prestacio_id  BIGINT      NOT NULL REFERENCES prestacions(id) ON DELETE CASCADE,
    centre_id     BIGINT      NOT NULL REFERENCES centres(id),
    font_codi     VARCHAR(10) REFERENCES fonts(codi),
    PRIMARY KEY (prestacio_id, centre_id)
);
CREATE INDEX idx_prestacions_centres_centre ON prestacions_centres(centre_id);