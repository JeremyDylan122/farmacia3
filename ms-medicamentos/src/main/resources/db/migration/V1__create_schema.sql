CREATE SCHEMA IF NOT EXISTS medicamentos;

CREATE TABLE IF NOT EXISTS medicamentos.recetas (
    id BIGSERIAL PRIMARY KEY,
    codigo VARCHAR(3) NOT NULL UNIQUE,
    tipo_receta VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS medicamentos.medicamentos (
    id BIGSERIAL PRIMARY KEY,
    codigo BIGINT NOT NULL UNIQUE,
    nombre VARCHAR(120) NOT NULL,
    cantidad_comprimidos INTEGER NOT NULL,
    receta_id BIGINT NULL,
    CONSTRAINT fk_medicamentos_receta
        FOREIGN KEY (receta_id) REFERENCES medicamentos.recetas (id)
);

CREATE INDEX IF NOT EXISTS idx_medicamentos_nombre ON medicamentos.medicamentos (nombre);
