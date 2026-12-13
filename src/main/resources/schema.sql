-- Esquema de la base de datos del módulo Registro de Pedidos y Facturación
CREATE TABLE IF NOT EXISTS camarero (
    dni      CHAR(8)      PRIMARY KEY,
    nombres  VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS plato (
    codigo          VARCHAR(10)   PRIMARY KEY,
    nombre          VARCHAR(100)  NOT NULL,
    categoria       VARCHAR(30)   NOT NULL,
    precio          DECIMAL(10,2) NOT NULL CHECK (precio >= 0),
    requiere_cocina BOOLEAN       NOT NULL
);

CREATE TABLE IF NOT EXISTS pedido (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    numero_mesa  INT           NOT NULL CHECK (numero_mesa > 0),
    dni_camarero CHAR(8)       NOT NULL REFERENCES camarero(dni),
    fecha_hora   TIMESTAMP     NOT NULL,
    estado       VARCHAR(15)   NOT NULL,
    total        DECIMAL(10,2) NOT NULL
);

CREATE TABLE IF NOT EXISTS detalle_pedido (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_pedido       BIGINT        NOT NULL REFERENCES pedido(id),
    codigo_plato    VARCHAR(10)   NOT NULL REFERENCES plato(codigo),
    cantidad        INT           NOT NULL CHECK (cantidad > 0),
    precio_unitario DECIMAL(10,2) NOT NULL,
    subtotal        DECIMAL(10,2) NOT NULL
);

CREATE TABLE IF NOT EXISTS comprobante (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_pedido         BIGINT        NOT NULL UNIQUE REFERENCES pedido(id),
    tipo              VARCHAR(10)   NOT NULL,
    numero            VARCHAR(15)   NOT NULL UNIQUE,
    documento_cliente VARCHAR(11),
    nombre_cliente    VARCHAR(150),
    base_imponible    DECIMAL(10,2) NOT NULL,
    igv               DECIMAL(10,2) NOT NULL,
    total             DECIMAL(10,2) NOT NULL,
    fecha_emision     TIMESTAMP     NOT NULL
);

-- Datos iniciales (camareros del subsistema RR.HH. y carta)
MERGE INTO camarero KEY (dni) VALUES ('45678912', 'Rojas Quispe, Carlos');
MERGE INTO camarero KEY (dni) VALUES ('47851236', 'Huamán Torres, Lucía');
MERGE INTO camarero KEY (dni) VALUES ('70125489', 'Mendoza Salas, Jorge');

MERGE INTO plato KEY (codigo) VALUES ('P001', 'Lomo saltado',        'Fondo',   32.00, TRUE);
MERGE INTO plato KEY (codigo) VALUES ('P002', 'Ají de gallina',      'Fondo',   28.50, TRUE);
MERGE INTO plato KEY (codigo) VALUES ('P003', 'Ceviche de pescado',  'Entrada', 35.00, TRUE);
MERGE INTO plato KEY (codigo) VALUES ('P004', 'Causa limeña',        'Entrada', 18.00, TRUE);
MERGE INTO plato KEY (codigo) VALUES ('B001', 'Chicha morada (jarra)', 'Bebida', 15.00, FALSE);
MERGE INTO plato KEY (codigo) VALUES ('B002', 'Inca Kola 500 ml',    'Bebida',   6.50, FALSE);
MERGE INTO plato KEY (codigo) VALUES ('D001', 'Mazamorra morada',    'Postre',  10.00, FALSE);
