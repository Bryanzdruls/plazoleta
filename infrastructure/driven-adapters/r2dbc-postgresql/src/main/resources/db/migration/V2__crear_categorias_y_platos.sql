CREATE TABLE categorias (
    id          BIGINT GENERATED ALWAYS AS IDENTITY,
    nombre      VARCHAR(50)  NOT NULL,
    descripcion VARCHAR(200) NOT NULL,
    CONSTRAINT pk_categorias PRIMARY KEY (id),
    CONSTRAINT uq_categorias_nombre UNIQUE (nombre)
);

INSERT INTO categorias (nombre, descripcion) VALUES
    ('Entradas', 'Porciones pequeñas para abrir el apetito'),
    ('Platos fuertes', 'Platos principales del menú'),
    ('Comidas rápidas', 'Hamburguesas, perros, pizzas y similares'),
    ('Postres', 'Preparaciones dulces'),
    ('Bebidas', 'Jugos, gaseosas y bebidas calientes');

CREATE TABLE platos (
    id             BIGINT GENERATED ALWAYS AS IDENTITY,
    nombre         VARCHAR(100) NOT NULL,
    precio         INTEGER      NOT NULL,
    descripcion    VARCHAR(500) NOT NULL,
    url_imagen     VARCHAR(500) NOT NULL,
    id_categoria   BIGINT       NOT NULL,
    id_restaurante BIGINT       NOT NULL,
    activo         BOOLEAN      NOT NULL DEFAULT TRUE,
    creado_en      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT pk_platos PRIMARY KEY (id),
    CONSTRAINT ck_platos_precio CHECK (precio > 0),
    CONSTRAINT fk_platos_categoria FOREIGN KEY (id_categoria) REFERENCES categorias (id),
    CONSTRAINT fk_platos_restaurante FOREIGN KEY (id_restaurante) REFERENCES restaurantes (id)
);

CREATE INDEX ix_platos_listado ON platos (id_restaurante, id_categoria) WHERE activo;
