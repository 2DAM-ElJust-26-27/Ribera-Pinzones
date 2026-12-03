CREATE SCHEMA IF NOT EXISTS ribera;

SET search_path TO ribera;

-- ---------------------------------------------------------------------
-- 1. CATALEGS  (formes_juridiques, tipus_centre, collectius)
-- ---------------------------------------------------------------------
CREATE TABLE formes_juridiques (
    codi    VARCHAR(30)  PRIMARY KEY,           -- FJ01
    nom     VARCHAR(100) NOT NULL
);
 
CREATE TABLE tipus_centre (
    codi    VARCHAR(30)  PRIMARY KEY,           -- TC06
    nom     VARCHAR(100) NOT NULL
);
 
CREATE TABLE collectius (
    codi    VARCHAR(30)  PRIMARY KEY,           -- COL_MAJORS
    nom     VARCHAR(100) NOT NULL
);
 
-- ---------------------------------------------------------------------
-- 2. TERRITORI (+ comarques)
-- ---------------------------------------------------------------------
CREATE TABLE comarques (
    codi    VARCHAR(30)  PRIMARY KEY,           -- COM_RA
    nom     VARCHAR(100) NOT NULL
);
 
CREATE TABLE territori (
    codi           VARCHAR(30)  PRIMARY KEY,      -- MUN40
    nom            VARCHAR(100) NOT NULL,
    comarca_codi   VARCHAR(30)  NOT NULL REFERENCES comarques(codi)
);
CREATE INDEX idx_territori_comarca ON territori(comarca_codi);
 
-- ---------------------------------------------------------------------
-- 3. ENTITATS
-- ---------------------------------------------------------------------
CREATE TABLE entitats (
    codi                 VARCHAR(30)    PRIMARY KEY,        -- ENT03
    nom                  VARCHAR(150)   NOT NULL,
    forma_juridica_codi  VARCHAR(30)    REFERENCES formes_juridiques(codi),
    sector               VARCHAR(50),                      -- ej: Públic
    adreca               VARCHAR(200),
    territori_codi         VARCHAR(30)    REFERENCES territori(codi),
    codi_postal          VARCHAR(5)     CHECK (codi_postal ~ '^[0-9]{5}$')
);
CREATE INDEX idx_entitats_territori ON entitats(territori_codi);
 
-- ---------------------------------------------------------------------
-- 4. CENTRES
-- ---------------------------------------------------------------------
CREATE TABLE centres (
    codi                VARCHAR(30)      PRIMARY KEY,   -- CEN05
    nom                 VARCHAR(150)     NOT NULL,      -- ej: CEAM de Cullera
    tipus_centre_codi   VARCHAR(30)      REFERENCES tipus_centre(codi),
    titular_codi        VARCHAR(30)      REFERENCES entitats(codi),   -- nul si no acreditat
    gestor_codi         VARCHAR(30)      REFERENCES entitats(codi),   -- nul si no acreditat
    adreca              VARCHAR(200),
    territori_codi      VARCHAR(30)      REFERENCES territori(codi),
    codi_postal         VARCHAR(5)       CHECK (codi_postal ~ '^[0-9]{5}$'),
    latitud             DOUBLE PRECISION CHECK (latitud  BETWEEN -90  AND 90),  -- rang vàlid de latitud (pol sud..pol nord)
    longitud            DOUBLE PRECISION CHECK (longitud BETWEEN -180 AND 180), -- rang vàlid de longitud (oest..est de Greenwich)
    precisio_punt       VARCHAR(50),                -- ej: punt_publicat
    imatge              TEXT,                       -- ruta o URL
    -- coordenades desconegudes = NULL (mai (0,0)); van sempre juntes
    CHECK ((latitud IS NULL) = (longitud IS NULL))
);
CREATE INDEX idx_centres_territori ON centres(territori_codi);
CREATE INDEX idx_centres_tipus     ON centres(tipus_centre_codi);
CREATE INDEX idx_centres_titular   ON centres(titular_codi);
CREATE INDEX idx_centres_gestor    ON centres(gestor_codi);
 
-- ---------------------------------------------------------------------
-- 5. SERVEIS
-- ---------------------------------------------------------------------
CREATE TABLE serveis (
    codi            VARCHAR(30)  PRIMARY KEY,   -- SER12
    nom             VARCHAR(200) NOT NULL,      -- nom descriptiu, no oficial
    descripcio      VARCHAR(300),
    modalitat_codi  VARCHAR(30),                -- sense catàleg encara: sense FK
    via_acces       TEXT,                       -- son TEXT porque no sabemos la longitud
    cobertura       TEXT,
    imatge          TEXT,
    observacions    TEXT
);
 
-- Relació N:M servei <-> col·lectiu (JSON -> "collectius": [codis])
CREATE TABLE serveis_collectius (
    servei_codi     VARCHAR(30) NOT NULL REFERENCES serveis(codi)     ON DELETE CASCADE, -- borrar si esborrem un servei
    collectiu_codi  VARCHAR(30) NOT NULL REFERENCES collectius(codi),
    PRIMARY KEY (servei_codi, collectiu_codi)
);
CREATE INDEX idx_serveis_collectius_col ON serveis_collectius(collectiu_codi);
 
-- ---------------------------------------------------------------------
-- 6. CONTACTES, HORARIS I FRANGES
-- ---------------------------------------------------------------------
CREATE TABLE contactes (
    codi          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,     -- codi autogenerat
    entitat_codi  VARCHAR(30) REFERENCES entitats(codi) ON DELETE CASCADE,  -- borrar si esborrem una entitat
    centre_codi   VARCHAR(30) REFERENCES centres(codi)  ON DELETE CASCADE,  -- borrar si esborrem un centre
    servei_codi   VARCHAR(30) REFERENCES serveis(codi)  ON DELETE CASCADE,  -- borrar si esborrem un servei
    tipus         VARCHAR(30)  NOT NULL,                               -- telèfon | correu | web
    valor         VARCHAR(255) NOT NULL,
    -- Cada fila pertany a un únic propietari y els altres dos NULL
    CHECK (num_nonnulls(entitat_codi, centre_codi, servei_codi) = 1)
);

-- Evitar duplicar contactes
CREATE UNIQUE INDEX uq_contactes_entitat ON contactes (entitat_codi, tipus, valor) WHERE entitat_codi IS NOT NULL;
CREATE UNIQUE INDEX uq_contactes_centre  ON contactes (centre_codi,  tipus, valor) WHERE centre_codi  IS NOT NULL;
CREATE UNIQUE INDEX uq_contactes_servei  ON contactes (servei_codi,  tipus, valor) WHERE servei_codi  IS NOT NULL;
 

CREATE TABLE horaris (
    codi            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,     -- codi autogenerat
    entitat_codi    VARCHAR(30) REFERENCES entitats(codi) ON DELETE CASCADE,  -- borrar si esborrem una entitat
    centre_codi     VARCHAR(30) REFERENCES centres(codi)  ON DELETE CASCADE,  -- borrar si esborrem un centre
    servei_codi     VARCHAR(30) REFERENCES serveis(codi)  ON DELETE CASCADE,  -- borrar si esborrem un servei
    tipus           VARCHAR(30),
    descripcio      VARCHAR(200) NOT NULL,          -- ej: DIARIA, RESIDENCIAL O DIARIA
    zona_horaria    VARCHAR(50)  NOT NULL DEFAULT 'Europe/Madrid',
    vigent_des_de   DATE,
    vigent_fins_a   DATE,
    -- Cada fila pertany a un únic propietari y els altres dos NULL
    CHECK (num_nonnulls(entitat_codi, centre_codi, servei_codi) = 1),
    -- Comproba que la data final no pot ser anterior a la inicial. Si falta alguna, no es comprova res.
    CHECK (vigent_fins_a IS NULL OR vigent_des_de IS NULL OR vigent_fins_a >= vigent_des_de)
);

-- Evitar duplicar horaris
CREATE UNIQUE INDEX uq_horaris_entitat ON horaris (entitat_codi, COALESCE(tipus, ''), descripcio) WHERE entitat_codi IS NOT NULL;
CREATE UNIQUE INDEX uq_horaris_centre  ON horaris (centre_codi,  COALESCE(tipus, ''), descripcio) WHERE centre_codi  IS NOT NULL;
CREATE UNIQUE INDEX uq_horaris_servei  ON horaris (servei_codi,  COALESCE(tipus, ''), descripcio) WHERE servei_codi  IS NOT NULL;


CREATE TABLE franges_horari (
    codi              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,                 -- codi autogenerat
    horari_codi       BIGINT      NOT NULL REFERENCES horaris(codi) ON DELETE CASCADE, -- borrar si esborrem un horari
    dia_setmana       VARCHAR(10) NOT NULL,
    hora_inici        TIME        NOT NULL,
    hora_fi           TIME        NOT NULL,
    final_dia_seguent BOOLEAN     NOT NULL DEFAULT FALSE,  -- Indica si la franja acaba el dia següent (ej: 22:00-06:00)
    UNIQUE (horari_codi, dia_setmana, hora_inici, hora_fi), -- Evita repetir la mateixa franja dins del mateix horari
    -- Comprobar que el dia de la setmana es correcte
    CHECK (dia_setmana IN ('dilluns','dimarts','dimecres','dijous','divendres','dissabte','diumenge'))
);
 
-- ---------------------------------------------------------------------
-- 7. PRESTACIONS
-- ---------------------------------------------------------------------
CREATE TABLE prestacions (
    codi          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY, -- codi autogenerat
    servei_codi   VARCHAR(30) NOT NULL REFERENCES serveis(codi)  ON DELETE CASCADE,
    entitat_codi  VARCHAR(30) NOT NULL REFERENCES entitats(codi),
    UNIQUE (servei_codi, entitat_codi)
);
CREATE INDEX idx_prestacions_entitat ON prestacions(entitat_codi);
 
CREATE TABLE prestacions_centres (
    prestacio_codi  BIGINT      NOT NULL REFERENCES prestacions(codi) ON DELETE CASCADE,
    centre_codi     VARCHAR(30) NOT NULL REFERENCES centres(codi),
    PRIMARY KEY (prestacio_codi, centre_codi)
);
CREATE INDEX idx_prestacions_centres_centre ON prestacions_centres(centre_codi);