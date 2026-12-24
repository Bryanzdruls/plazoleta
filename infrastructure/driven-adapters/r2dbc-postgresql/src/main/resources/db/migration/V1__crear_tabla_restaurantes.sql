CREATE TABLE restaurantes (
    id             BIGINT GENERATED ALWAYS AS IDENTITY,
    nombre         VARCHAR(100) NOT NULL,
    nit            VARCHAR(20)  NOT NULL,
    direccion      VARCHAR(200) NOT NULL,
    telefono       VARCHAR(13)  NOT NULL,
    url_logo       VARCHAR(500) NOT NULL,
    id_propietario BIGINT       NOT NULL,
    creado_en      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT pk_restaurantes PRIMARY KEY (id),
    CONSTRAINT uq_restaurantes_nit UNIQUE (nit),
    CONSTRAINT ck_restaurantes_nit CHECK (nit ~ '^[0-9]+$'),
    CONSTRAINT ck_restaurantes_telefono CHECK (telefono ~ '^\+?[0-9]+$'),
    CONSTRAINT ck_restaurantes_nombre CHECK (nombre !~ '^[0-9]+$')
);

CREATE INDEX ix_restaurantes_propietario ON restaurantes (id_propietario);
