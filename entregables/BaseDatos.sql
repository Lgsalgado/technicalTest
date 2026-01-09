-- Base de Datos: banking_clients
-- Microservicio: ms-clientes
-- Ejecutar estas sentencias en la base de datos 'banking_clients'

CREATE TABLE IF NOT EXISTS person (
    person_id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    gender VARCHAR(20),
    identification VARCHAR(20) NOT NULL UNIQUE,
    address VARCHAR(200),
    phone VARCHAR(20)
);

CREATE TABLE IF NOT EXISTS customer (
    person_id BIGINT PRIMARY KEY,
    password VARCHAR(255) NOT NULL,
    status BOOLEAN NOT NULL,
    CONSTRAINT fk_customer_person FOREIGN KEY (person_id) REFERENCES person(person_id)
);

-- Base de Datos: banking_accounts
-- Microservicio: ms-cuentas
-- Ejecutar estas sentencias en la base de datos 'banking_accounts'

CREATE TABLE IF NOT EXISTS cuentas (
    id BIGSERIAL PRIMARY KEY,
    numero_cuenta VARCHAR(50) NOT NULL UNIQUE,
    tipo VARCHAR(20) NOT NULL,
    saldo DECIMAL(15, 2) NOT NULL,
    estado VARCHAR(20) NOT NULL,
    fecha_creacion DATE NOT NULL,
    client_id BIGINT NOT NULL
);

CREATE TABLE IF NOT EXISTS movimientos (
    id BIGSERIAL PRIMARY KEY,
    fecha TIMESTAMP NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    monto DECIMAL(15, 2) NOT NULL,
    saldo_resultante DECIMAL(15, 2) NOT NULL,
    cuenta_id BIGINT NOT NULL,
    CONSTRAINT fk_movimientos_cuentas FOREIGN KEY (cuenta_id) REFERENCES cuentas(id)
);
