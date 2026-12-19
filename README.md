# ElizaPOS — Punto de Venta Papelería Elizabeth

Sistema de punto de venta de escritorio desarrollado para la gestión de inventario, ventas, clientes y reportes de **Papelería Elizabeth**.

## Características principales

- **Autenticación y control de sesiones:** Inicio y cierre de sesión con roles (`admin` y `empleado`), registro de hora de entrada/salida, duración y caducidad automática de sesión.
- **Control de inventario:** Alta, consulta, modificación y eliminación de productos, con alertas visuales de **stock bajo** y **productos por caducar o caducados**.
- **Módulo de ventas:** Carrito de compras por código de barras, validación de stock y caducidad, cálculo de cambio y soporte para distintos métodos de pago (`Efectivo`, `Tarjeta`, `Transferencia`, `Fiado`).
- **Gestión de clientes:** Registro y control de clientes con saldo pendiente (crédito/fiado).
- **Reportes y exportación:** Consulta de ventas por rango de fechas, gráfica de barras y exportación a **PDF** y **Excel (`.xlsx`)**.
- **Base de datos lista para módulos adicionales:** Incluye tablas normalizadas para `detalle_ventas`, `devoluciones`, `abonos_clientes`, `movimientos_inventario` y `cortes_caja`.

## Tecnologías utilizadas

- **Lenguaje:** Java 13
- **Interfaz gráfica:** JavaFX 13.0.2 (FXML)
- **Gestor de proyecto:** Maven
- **Base de datos:** MySQL 8.0+ / MariaDB 10.5+ (`mysql-connector-j 8.3.0`)
- **Reportes:** OpenPDF 1.3.30 (PDF) y Apache POI 5.2.3 (Excel)

## Cómo ejecutar el proyecto

1. **Crear la base de datos:** Importa y ejecuta el script `database/elizapos_completo.sql` en tu servidor MySQL o MariaDB.
2. **Configurar la conexión:** Abre `src/main/java/Conexion/Conexion.java` y ajusta el usuario y la contraseña según tu instalación local de MySQL.
3. **Abrir y ejecutar:** Abre la carpeta del proyecto (`Proyect_papev2`) en NetBeans (o tu IDE compatible con Maven), compila las dependencias y ejecuta la clase `com.mycompany.proyect_pape.MainLauncher`.


## Autora

- **Olga Lidia Ortiz**
