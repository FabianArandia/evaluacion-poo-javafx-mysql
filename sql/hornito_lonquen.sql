-- Restaurante Hornito de Lonquen - Evaluacion Parcial 3 (DSY1102)
-- ADVERTENCIA: elimina y vuelve a crear la base de datos completa.
SET NAMES utf8mb4;

DROP DATABASE IF EXISTS hornito_lonquen;
CREATE DATABASE hornito_lonquen CHARACTER SET utf8mb4;
USE hornito_lonquen;

CREATE TABLE cliente (
    id_cliente      INT          NOT NULL AUTO_INCREMENT,
    nombre_completo VARCHAR(100) NOT NULL,
    numero_mesa     TINYINT      NOT NULL,
    PRIMARY KEY (id_cliente),
    CONSTRAINT uq_cliente_nombre_mesa UNIQUE (nombre_completo, numero_mesa),
    CONSTRAINT chk_cliente_mesa CHECK (numero_mesa BETWEEN 1 AND 25)
) ENGINE=InnoDB;

-- El total no se guarda: lo calcula la aplicacion.
CREATE TABLE pedido (
    codigo_comanda     VARCHAR(10)  NOT NULL,
    nombre_preparacion VARCHAR(100) NOT NULL,
    cantidad           TINYINT      NOT NULL,
    modalidad          ENUM('LOCAL','LLEVAR') NOT NULL,
    estado             ENUM('INGRESADO','EN_COCINA','LISTO_PARA_SERVIR','ENTREGADO') NOT NULL DEFAULT 'INGRESADO',
    tipo               ENUM('EMPANADA','PLATO_CARTA','POSTRE_CASERO') NOT NULL,
    id_cliente         INT          NOT NULL,
    PRIMARY KEY (codigo_comanda),
    CONSTRAINT chk_pedido_cantidad CHECK (cantidad BETWEEN 1 AND 10),
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (id_cliente)
) ENGINE=InnoDB;

CREATE TABLE empanada (
    codigo_comanda VARCHAR(10) NOT NULL,
    tipo_masa      ENUM('TRADICIONAL','HOJA','INTEGRAL') NOT NULL,
    relleno        ENUM('PINO_CARNE','QUESO_CAMARON','NAPOLITANA','VEGETARIANA') NOT NULL,
    PRIMARY KEY (codigo_comanda),
    CONSTRAINT fk_empanada_pedido FOREIGN KEY (codigo_comanda)
        REFERENCES pedido (codigo_comanda) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE plato_carta (
    codigo_comanda   VARCHAR(10) NOT NULL,
    preparacion_base ENUM('PASTEL_CHOCLO','HUMITAS','PLATEADA_HORNO','COSTILLAR') NOT NULL,
    agregado         ENUM('ENSALADA_CHILENA','PAPAS_COCIDAS','SIN_AGREGADO') NOT NULL,
    PRIMARY KEY (codigo_comanda),
    CONSTRAINT fk_plato_carta_pedido FOREIGN KEY (codigo_comanda)
        REFERENCES pedido (codigo_comanda) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE postre_casero (
    codigo_comanda VARCHAR(10) NOT NULL,
    variedad       ENUM('MOTE_HUESILLOS','LECHE_ASADA','SOPAIPILLAS_PASADAS') NOT NULL,
    tamano_porcion ENUM('NORMAL','GRANDE') NOT NULL,
    PRIMARY KEY (codigo_comanda),
    CONSTRAINT fk_postre_casero_pedido FOREIGN KEY (codigo_comanda)
        REFERENCES pedido (codigo_comanda) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Datos de prueba: un pedido de cada tipo
INSERT INTO cliente (id_cliente, nombre_completo, numero_mesa) VALUES
    (1, 'María González', 4),
    (2, 'Pedro Soto', 12),
    (3, 'Camila Rojas', 7);

INSERT INTO pedido (codigo_comanda, nombre_preparacion, cantidad, modalidad, estado, tipo, id_cliente) VALUES
    ('A1', 'Empanadas de pino',   3, 'LOCAL',  'INGRESADO',         'EMPANADA',      1),
    ('A2', 'Pastel de choclo',    2, 'LOCAL',  'EN_COCINA',         'PLATO_CARTA',   2),
    ('A3', 'Mote con huesillos',  1, 'LLEVAR', 'LISTO_PARA_SERVIR', 'POSTRE_CASERO', 3);

INSERT INTO empanada (codigo_comanda, tipo_masa, relleno) VALUES ('A1', 'HOJA', 'PINO_CARNE');
INSERT INTO plato_carta (codigo_comanda, preparacion_base, agregado) VALUES ('A2', 'PASTEL_CHOCLO', 'ENSALADA_CHILENA');
INSERT INTO postre_casero (codigo_comanda, variedad, tamano_porcion) VALUES ('A3', 'MOTE_HUESILLOS', 'GRANDE');
