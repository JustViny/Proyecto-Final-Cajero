DROP TABLE IF EXISTS transacciones CASCADE;
DROP TABLE IF EXISTS sesiones CASCADE;
DROP TABLE IF EXISTS clientes CASCADE;
DROP TABLE IF EXISTS admins CASCADE;

-- Función para generar número de cuenta único de 7 dígitos
CREATE
OR REPLACE FUNCTION generar_numero_cuenta() RETURNS VARCHAR AS $$
DECLARE
nuevo VARCHAR(7);
BEGIN
    LOOP
nuevo := LPAD(FLOOR(RANDOM() * 9999999)::INT::TEXT, 7, '0');
        EXIT
WHEN NOT EXISTS (SELECT 1 FROM clientes WHERE numero_cuenta = nuevo);
END LOOP;
RETURN nuevo;
END;
$$
LANGUAGE plpgsql;

CREATE TABLE clientes
(
    id            SERIAL PRIMARY KEY,
    numero_cuenta VARCHAR(7)     NOT NULL UNIQUE,
    pin           VARCHAR(64)    NOT NULL UNIQUE,
    nombre        VARCHAR(100)   NOT NULL,
    saldo         DECIMAL(12, 2) NOT NULL DEFAULT 0.00
);

CREATE TABLE transacciones
(
    id         SERIAL PRIMARY KEY,
    cliente_id INTEGER        NOT NULL REFERENCES clientes (id) ON DELETE CASCADE,
    tipo       VARCHAR(20)    NOT NULL,
    monto      DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    fecha      TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE sesiones
(
    id                SERIAL PRIMARY KEY,
    cliente_id        INTEGER   REFERENCES clientes (id) ON DELETE SET NULL,
    fecha_inicio      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_cierre      TIMESTAMP,
    intentos_fallidos INTEGER   NOT NULL DEFAULT 0
);

CREATE TABLE admins
(
    id       SERIAL PRIMARY KEY,
    usuario  VARCHAR(50)  NOT NULL UNIQUE,
    password VARCHAR(64)  NOT NULL,
    nombre   VARCHAR(100) NOT NULL
);

-- Clientes de prueba (PIN 1234 y 5678 en SHA-256)
INSERT INTO clientes (numero_cuenta, pin, nombre, saldo)
VALUES (generar_numero_cuenta(), '03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4', 'Juan', 1000.00),
       (generar_numero_cuenta(), 'f8638b979b2f4f793ddb6dbd197e0ee25a7a6ea32b0ae22f5e3c5d119d839e75', 'Maria', 1000.00);

-- Admin (ADMIN_2025)
INSERT INTO admins (usuario, password, nombre)
VALUES ('admin', '260fa7dc91e3858288b2a2df55df82d57d4bb9c7f46a880e0bd97340441aacfc', 'Administrador');

-- Mostrar números de cuenta asignados para las pruebas
SELECT id, numero_cuenta, nombre
FROM clientes;