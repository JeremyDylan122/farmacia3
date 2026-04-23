CREATE SCHEMA IF NOT EXISTS inventario;

CREATE TABLE IF NOT EXISTS inventario.inventarios (
    id BIGSERIAL PRIMARY KEY,
    codigo_medicamento BIGINT NOT NULL UNIQUE,
    cantidad_disponible INTEGER NOT NULL,
    stock_minimo INTEGER NOT NULL,
    alerta_stock_bajo BOOLEAN NOT NULL
);

CREATE TABLE IF NOT EXISTS inventario.movimientos_inventario (
    id BIGSERIAL PRIMARY KEY,
    inventario_id BIGINT NOT NULL,
    tipo_movimiento VARCHAR(20) NOT NULL,
    cantidad INTEGER NOT NULL,
    motivo VARCHAR(200) NOT NULL,
    usuario_responsable VARCHAR(80) NOT NULL,
    fecha_movimiento TIMESTAMP NOT NULL,
    CONSTRAINT fk_movimiento_inventario
        FOREIGN KEY (inventario_id) REFERENCES inventario.inventarios (id)
);

CREATE TABLE IF NOT EXISTS inventario.solicitudes_compra (
    id BIGSERIAL PRIMARY KEY,
    inventario_id BIGINT NOT NULL,
    codigo_medicamento BIGINT NOT NULL,
    cantidad_solicitada INTEGER NOT NULL,
    estado VARCHAR(20) NOT NULL,
    motivo VARCHAR(200) NOT NULL,
    fecha_creacion TIMESTAMP NOT NULL,
    CONSTRAINT fk_solicitud_inventario
        FOREIGN KEY (inventario_id) REFERENCES inventario.inventarios (id)
);

CREATE INDEX IF NOT EXISTS idx_inventario_alerta ON inventario.inventarios (alerta_stock_bajo);
CREATE INDEX IF NOT EXISTS idx_solicitud_estado ON inventario.solicitudes_compra (estado);
