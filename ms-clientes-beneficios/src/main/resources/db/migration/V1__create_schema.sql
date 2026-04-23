CREATE SCHEMA IF NOT EXISTS clientes_beneficios;

CREATE TABLE IF NOT EXISTS clientes_beneficios.beneficios (
    id BIGSERIAL PRIMARY KEY,
    codigo BIGINT NOT NULL UNIQUE,
    nombre VARCHAR(120) NOT NULL,
    descuento INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS clientes_beneficios.clientes (
    id BIGSERIAL PRIMARY KEY,
    rut VARCHAR(8) NOT NULL,
    dv VARCHAR(1) NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    tipo_salud VARCHAR(20) NOT NULL,
    edad INTEGER NOT NULL,
    beneficio_id BIGINT NULL,
    CONSTRAINT uk_cliente_rut_dv UNIQUE (rut, dv),
    CONSTRAINT fk_cliente_beneficio
        FOREIGN KEY (beneficio_id) REFERENCES clientes_beneficios.beneficios (id)
);

CREATE INDEX IF NOT EXISTS idx_clientes_nombre ON clientes_beneficios.clientes (nombre);
CREATE INDEX IF NOT EXISTS idx_clientes_salud ON clientes_beneficios.clientes (tipo_salud);
