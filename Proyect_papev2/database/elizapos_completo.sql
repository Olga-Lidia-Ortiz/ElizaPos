-- =====================================================================
--  ElizaPOS - Papelería Elizabeth
--  Base de datos completa (MySQL 8.0+ / MariaDB 10.5+)
--
--  * Compatible con el código actual del proyecto (mismos nombres de
--    tablas y columnas) e incluye las tablas para las funciones que faltan
--    (detalle de venta, devoluciones, corte de caja, abonos de fiado y
--    movimientos de inventario).
--  * Si ya tienes datos en 'elizapos', respáldalos antes (mysqldump) y no
--    ejecutes este script encima: usa una base nueva o pídeme la migración.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS elizapos
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE elizapos;

-- ---------------------------------------------------------------------
-- USUARIOS (admin = propietaria, empleado = vendedores; 3 usuarios en total)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS usuarios (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    nombre      VARCHAR(100) NOT NULL,
    usuario     VARCHAR(50)  NOT NULL,
    password    VARCHAR(255) NOT NULL,            -- hoy el sistema compara texto plano; ver nota final
    rol         VARCHAR(20)  NOT NULL DEFAULT 'empleado',
    activo      TINYINT(1)   NOT NULL DEFAULT 1,
    creado_en   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_usuarios_usuario (usuario),
    CONSTRAINT ck_usuarios_rol CHECK (rol IN ('admin', 'empleado'))
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- PRODUCTOS (la clave primaria es el código de barras => búsqueda instantánea)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS productos (
    codigo_barras   VARCHAR(50)   NOT NULL PRIMARY KEY,
    nombre          VARCHAR(150)  NOT NULL,
    descripcion     VARCHAR(255)  NULL,
    precio_compra   DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    precio_venta    DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    stock           INT           NOT NULL DEFAULT 0,
    stock_minimo    INT           NOT NULL DEFAULT 5,
    fecha_caducidad DATE          NULL,            -- NULL = no caduca
    creado_en       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizado_en  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_productos_nombre (nombre),             -- búsqueda por nombre (LIKE 'texto%')
    KEY idx_productos_caducidad (fecha_caducidad), -- alertas de caducidad
    KEY idx_productos_stock (stock, stock_minimo), -- alertas de stock bajo
    FULLTEXT KEY ft_productos_busqueda (nombre, descripcion),
    CONSTRAINT ck_productos_stock   CHECK (stock >= 0),
    CONSTRAINT ck_productos_precios CHECK (precio_compra >= 0 AND precio_venta >= 0)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- CLIENTES (solo quienes piden fiado)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS clientes (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    nombre          VARCHAR(120)  NOT NULL,
    telefono        VARCHAR(20)   NULL,
    saldo_pendiente DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    creado_en       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_clientes_nombre (nombre)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- CORTES DE CAJA (se crea antes que ventas porque ventas lo referencia)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS cortes_caja (
    id                    INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id            INT           NOT NULL,
    fecha_apertura        DATETIME      NOT NULL,
    fecha_corte           DATETIME      NOT NULL,
    fondo_inicial         DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    total_efectivo        DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    total_tarjeta         DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    total_transferencia   DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    total_fiado           DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    total_abonos          DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    total_devoluciones    DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    efectivo_esperado     DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    efectivo_contado      DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    diferencia            DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    observaciones         VARCHAR(255)  NULL,
    KEY idx_cortes_fecha (fecha_corte),
    KEY idx_cortes_usuario (usuario_id),
    CONSTRAINT fk_cortes_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- VENTAS
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS ventas (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id   INT           NOT NULL,
    cliente_id   INT           NULL,                       -- NULL = cliente de mostrador
    total        DECIMAL(10,2) NOT NULL,
    metodo_pago  VARCHAR(20)   NOT NULL DEFAULT 'Efectivo',
    pago_con     DECIMAL(10,2) NULL,
    cambio       DECIMAL(10,2) NULL,
    estado       VARCHAR(15)   NOT NULL DEFAULT 'COMPLETADA',
    fecha        DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    corte_id     INT           NULL,                       -- corte de caja que la incluyó
    KEY idx_ventas_fecha (fecha),                          -- reportes por rango de fechas
    KEY idx_ventas_usuario_fecha (usuario_id, fecha),
    KEY idx_ventas_cliente (cliente_id),
    KEY idx_ventas_corte (corte_id),
    CONSTRAINT fk_ventas_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id),
    CONSTRAINT fk_ventas_cliente FOREIGN KEY (cliente_id) REFERENCES clientes(id) ON DELETE SET NULL,
    CONSTRAINT fk_ventas_corte   FOREIGN KEY (corte_id)   REFERENCES cortes_caja(id) ON DELETE SET NULL,
    CONSTRAINT ck_ventas_pago    CHECK (metodo_pago IN ('Efectivo', 'Tarjeta', 'Transferencia', 'Fiado')),
    CONSTRAINT ck_ventas_estado  CHECK (estado IN ('COMPLETADA', 'CANCELADA'))
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- DETALLE DE VENTA (qué se vendió). Guarda código y nombre del producto como
-- "foto" del momento: si luego se elimina o renombra el producto, el
-- historial no se rompe.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS detalle_ventas (
    id                 INT AUTO_INCREMENT PRIMARY KEY,
    venta_id           INT           NOT NULL,
    codigo_producto    VARCHAR(50)   NOT NULL,
    nombre_producto    VARCHAR(150)  NOT NULL,
    cantidad           INT           NOT NULL,
    precio_unitario    DECIMAL(10,2) NOT NULL,
    costo_unitario     DECIMAL(10,2) NOT NULL DEFAULT 0.00,   -- para calcular utilidad
    subtotal           DECIMAL(10,2) NOT NULL,
    cantidad_devuelta  INT           NOT NULL DEFAULT 0,
    KEY idx_detalle_venta (venta_id),
    KEY idx_detalle_producto (codigo_producto),
    CONSTRAINT fk_detalle_venta FOREIGN KEY (venta_id) REFERENCES ventas(id) ON DELETE CASCADE,
    CONSTRAINT ck_detalle_cantidad CHECK (cantidad > 0 AND cantidad_devuelta >= 0 AND cantidad_devuelta <= cantidad)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- DEVOLUCIONES (cuando se vendió algo mal)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS devoluciones (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    venta_id        INT           NOT NULL,
    detalle_id      INT           NOT NULL,
    usuario_id      INT           NOT NULL,
    cantidad        INT           NOT NULL,
    monto           DECIMAL(10,2) NOT NULL,
    motivo          VARCHAR(255)  NULL,
    regresa_stock   TINYINT(1)    NOT NULL DEFAULT 1,
    fecha           DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_devol_fecha (fecha),
    KEY idx_devol_venta (venta_id),
    CONSTRAINT fk_devol_venta   FOREIGN KEY (venta_id)   REFERENCES ventas(id),
    CONSTRAINT fk_devol_detalle FOREIGN KEY (detalle_id) REFERENCES detalle_ventas(id),
    CONSTRAINT fk_devol_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id),
    CONSTRAINT ck_devol_cantidad CHECK (cantidad > 0)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- ABONOS DE CLIENTES (pagos de deuda de fiado)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS abonos_clientes (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    cliente_id  INT           NOT NULL,
    usuario_id  INT           NOT NULL,
    monto       DECIMAL(10,2) NOT NULL,
    fecha       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_abonos_cliente (cliente_id),
    KEY idx_abonos_fecha (fecha),
    CONSTRAINT fk_abonos_cliente FOREIGN KEY (cliente_id) REFERENCES clientes(id) ON DELETE CASCADE,
    CONSTRAINT fk_abonos_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id),
    CONSTRAINT ck_abonos_monto CHECK (monto > 0)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- MOVIMIENTOS DE INVENTARIO (control de entradas y salidas, lo que pidió el cliente)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS movimientos_inventario (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    codigo_producto   VARCHAR(50)  NOT NULL,
    tipo              VARCHAR(20)  NOT NULL,          -- ENTRADA, SALIDA_VENTA, DEVOLUCION, AJUSTE, MERMA
    cantidad          INT          NOT NULL,          -- positivo suma, negativo resta
    stock_resultante  INT          NOT NULL,
    usuario_id        INT          NULL,
    referencia        VARCHAR(100) NULL,              -- ej. "venta 123"
    fecha             DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_mov_producto_fecha (codigo_producto, fecha),
    KEY idx_mov_fecha (fecha),
    CONSTRAINT fk_mov_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE SET NULL,
    CONSTRAINT ck_mov_tipo CHECK (tipo IN ('ENTRADA', 'SALIDA_VENTA', 'DEVOLUCION', 'AJUSTE', 'MERMA'))
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- SESIONES (secuencia de inicio: inicio, salida, duración, caducidad)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS sesiones (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id        INT         NOT NULL,
    fecha_inicio      DATETIME    NOT NULL,
    fecha_salida      DATETIME    NULL,               -- NULL = sesión abierta
    duracion_segundos INT         NULL,
    fecha_caducidad   DATETIME    NOT NULL,
    estado            VARCHAR(20) NOT NULL DEFAULT 'ACTIVA',   -- ACTIVA, CERRADA, CADUCADA, INTERRUMPIDA
    KEY idx_sesiones_usuario (usuario_id, fecha_inicio),
    KEY idx_sesiones_inicio (fecha_inicio),
    CONSTRAINT fk_sesiones_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- VISTAS ÚTILES PARA REPORTES
-- ---------------------------------------------------------------------
CREATE OR REPLACE VIEW v_productos_alerta AS
SELECT codigo_barras, nombre, stock, stock_minimo, fecha_caducidad,
       CASE
           WHEN fecha_caducidad IS NOT NULL AND fecha_caducidad < CURDATE() THEN 'CADUCADO'
           WHEN fecha_caducidad IS NOT NULL AND fecha_caducidad <= DATE_ADD(CURDATE(), INTERVAL 7 DAY) THEN 'POR_CADUCAR'
           WHEN stock <= stock_minimo THEN 'STOCK_BAJO'
       END AS alerta
FROM productos
WHERE stock <= stock_minimo
   OR (fecha_caducidad IS NOT NULL AND fecha_caducidad <= DATE_ADD(CURDATE(), INTERVAL 7 DAY));

CREATE OR REPLACE VIEW v_ventas_por_semana AS
SELECT YEARWEEK(fecha, 1) AS semana,
       MIN(DATE(fecha))   AS desde,
       COUNT(*)           AS num_ventas,
       SUM(total)         AS total_vendido
FROM ventas
WHERE estado = 'COMPLETADA'
GROUP BY YEARWEEK(fecha, 1);

-- ---------------------------------------------------------------------
-- DATOS INICIALES (CAMBIAR LAS CONTRASEÑAS ANTES DE USAR EN PRODUCCIÓN)
-- ---------------------------------------------------------------------
INSERT INTO usuarios (nombre, usuario, password, rol) VALUES
    ('Propietaria', 'admin',     'admin123', 'admin'),
    ('Empleado 1',  'empleado1', 'emp123',   'empleado'),
    ('Empleado 2',  'empleado2', 'emp123',   'empleado');

-- NOTA: el sistema compara la contraseña en texto plano (el cliente no pidió
-- seguridad por ahora). Cuando se quiera mejorar, la columna ya mide 255 y
-- admite guardar un hash (por ejemplo BCrypt).
