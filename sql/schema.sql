CREATE DATABASE IF NOT EXISTS motorsur_eft
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE motorsur_eft;

CREATE TABLE IF NOT EXISTS propietarios (
    id_propietario INT AUTO_INCREMENT PRIMARY KEY,
    rut VARCHAR(12) NOT NULL UNIQUE,
    nombre_completo VARCHAR(120) NOT NULL,
    telefono VARCHAR(15) NOT NULL
);

CREATE TABLE IF NOT EXISTS vehiculos (
    id_vehiculo INT AUTO_INCREMENT PRIMARY KEY,
    id_propietario INT NOT NULL,
    patente VARCHAR(10) NOT NULL UNIQUE,
    tipo_vehiculo VARCHAR(15) NOT NULL,
    marca VARCHAR(50) NOT NULL,
    modelo VARCHAR(50) NOT NULL,
    anio INT NOT NULL,
    kilometraje INT NOT NULL,
    estado VARCHAR(20) NOT NULL,
    puertas INT NULL,
    combustible VARCHAR(20) NULL,
    cilindrada INT NULL,
    tipo_uso VARCHAR(20) NULL,
    capacidad_toneladas DECIMAL(6,2) NULL,
    ejes INT NULL,
    CONSTRAINT fk_vehiculo_propietario
        FOREIGN KEY (id_propietario) REFERENCES propietarios(id_propietario)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

INSERT IGNORE INTO propietarios (rut, nombre_completo, telefono) VALUES
('16482910-4', 'Rodrigo Fuentes', '984512309'),
('18329401-K', 'Camila Paredes', '972194850');

INSERT IGNORE INTO vehiculos (
    id_propietario, patente, tipo_vehiculo, marca, modelo, anio, kilometraje, estado,
    puertas, combustible, cilindrada, tipo_uso, capacidad_toneladas, ejes
) VALUES
(1, 'ABCD12', 'AUTO', 'Toyota', 'Corolla', 2021, 42000, 'Recibido', 4, 'Bencina', NULL, NULL, NULL, NULL),
(1, 'EFGH34', 'AUTO', 'Hyundai', 'Accent', 2019, 68000, 'En reparacion', 4, 'Diesel', NULL, NULL, NULL, NULL),
(1, 'JKL56', 'MOTO', 'Yamaha', 'MT-03', 2022, 12500, 'Recibido', NULL, NULL, 321, 'Urbana', NULL, NULL),
(2, 'MNOP78', 'CAMION', 'Freightliner', 'M2', 2018, 154000, 'Listo', NULL, NULL, NULL, NULL, 12.50, 3);
