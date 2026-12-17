# MotorSur - EFT DSY1102

Aplicación de escritorio en JavaFX + Maven con arquitectura MVC, patrón DAO/Repository y persistencia en MySQL.

## Requisitos previos
- Java 17
- Maven
- MySQL Server local (puerto 3306)

## Configuración rápida
1. Ejecutar el script `sql/schema.sql` en MySQL Workbench o consola de MySQL.
2. Revisar usuario y clave en `src/main/java/org/example/motorsur/db/ConexionDB.java`.
   - Por defecto: `root` sin clave en `localhost:3306/motorsur_eft`.
3. Abrir el proyecto en IntelliJ IDEA como proyecto Maven.
4. Ejecutar `Launcher.java` o con Maven: `mvn javafx:run`.

## Estructura
- `model/`: jerarquía OOP (`Vehiculo`, `Auto`, `Moto`, `Camion`), interfaz `Mantenible`, entidad `Propietario`.
- `db/`: `ConexionDB` centralizada.
- `dao/`: interfaz `VehiculoDao` e implementación `VehiculoDaoImpl` con `PreparedStatement`.
- `repository/`: `VehiculoRepository` (centraliza operaciones y aplica regla R4: 10% descuento con 3 o más vehículos por propietario).
- `controller/`: `MainController` (tabla observable, búsqueda en tiempo real y filtro por tipo I3) y `FormController` (registro y edición en vista secundaria).
- `sql/schema.sql`: creación de base de datos, tablas y datos de prueba.
- `docs/MER_MotorSur.md`: modelo entidad-relación normalizado en 3FN.
