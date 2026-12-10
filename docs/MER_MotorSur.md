# Modelo Entidad-Relación (MER) Normalizado - Taller Mecánico MotorSur

## Cardinalidad
- **Propietarios (1) —— (N) Vehículos**
  - Un propietario puede tener registrados uno o varios vehículos.
  - Cada vehículo pertenece obligatoriamente a un único propietario (`id_propietario` como FK).

## Entidades y Atributos (3FN)

### 1. Tabla `propietarios`
| Columna | Tipo | Restricción |
|---|---|---|
| `id_propietario` | INT | PK, AUTO_INCREMENT |
| `rut` | VARCHAR(12) | NOT NULL, UNIQUE |
| `nombre_completo` | VARCHAR(120) | NOT NULL |
| `telefono` | VARCHAR(15) | NOT NULL |

### 2. Tabla `vehiculos`
| Columna | Tipo | Restricción |
|---|---|---|
| `id_vehiculo` | INT | PK, AUTO_INCREMENT |
| `id_propietario` | INT | NOT NULL, FK -> `propietarios(id_propietario)` |
| `patente` | VARCHAR(10) | NOT NULL, UNIQUE |
| `tipo_vehiculo` | VARCHAR(15) | NOT NULL (`AUTO`, `MOTO`, `CAMION`) |
| `marca` | VARCHAR(50) | NOT NULL |
| `modelo` | VARCHAR(50) | NOT NULL |
| `anio` | INT | NOT NULL |
| `kilometraje` | INT | NOT NULL |
| `estado` | VARCHAR(20) | NOT NULL (`Recibido`, `En reparacion`, `Listo`, `Entregado`) |
| `puertas` | INT | NULL (solo Auto) |
| `combustible` | VARCHAR(20) | NULL (solo Auto) |
| `cilindrada` | INT | NULL (solo Moto) |
| `tipo_uso` | VARCHAR(20) | NULL (solo Moto) |
| `capacidad_toneladas` | DECIMAL(6,2) | NULL (solo Camión) |
| `ejes` | INT | NULL (solo Camión) |
