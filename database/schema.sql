-- ============================================================================
-- CHN - Sistema de Gestión de Préstamos Bancarios
-- Esquema de Base de Datos - Microsoft SQL Server (T-SQL)
-- Normalización: 3NF con justificaciones de desnormalización donde aplica
-- ============================================================================

IF NOT EXISTS (SELECT name FROM sys.databases WHERE name = 'chn_prestamos')
BEGIN
    CREATE DATABASE chn_prestamos;
END
GO

USE chn_prestamos;
GO

-- ============================================================================
-- TABLA: usuarios
-- Usuarios del sistema (operadores, gerentes, administradores)
-- ============================================================================
IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'usuarios')
BEGIN
    CREATE TABLE usuarios (
        id                  BIGINT IDENTITY(1,1) PRIMARY KEY,
        correo_electronico  NVARCHAR(255)   NOT NULL UNIQUE,
        contrasena_hash     NVARCHAR(512)   NOT NULL,
        nombre_completo     NVARCHAR(200)   NOT NULL,
        rol                 NVARCHAR(50)    NOT NULL CHECK (rol IN ('ADMIN', 'GERENTE', 'OPERADOR')),
        activo              BIT             NOT NULL DEFAULT 1,
        fecha_creacion      DATETIME2       NOT NULL DEFAULT GETUTCDATE(),
        fecha_actualizacion DATETIME2       NOT NULL DEFAULT GETUTCDATE()
    );
END
GO

-- ============================================================================
-- TABLA: clientes
-- Información personal de clientes del banco
-- 3NF: Cada atributo depende funcionalmente solo de la clave primaria
-- ============================================================================
IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'clientes')
BEGIN
    CREATE TABLE clientes (
        id                      BIGINT IDENTITY(1,1) PRIMARY KEY,
        nombre                  NVARCHAR(100)   NOT NULL,
        apellido                NVARCHAR(100)   NOT NULL,
        numero_identificacion   NVARCHAR(50)    NOT NULL UNIQUE,
        fecha_nacimiento        DATE            NOT NULL,
        direccion               NVARCHAR(500)   NOT NULL,
        correo_electronico      NVARCHAR(255)   NOT NULL,
        telefono                NVARCHAR(20)    NOT NULL,
        activo                  BIT             NOT NULL DEFAULT 1,
        fecha_creacion          DATETIME2       NOT NULL DEFAULT GETUTCDATE(),
        fecha_actualizacion     DATETIME2       NOT NULL DEFAULT GETUTCDATE()
    );

    CREATE INDEX IX_clientes_identificacion ON clientes (numero_identificacion);
    CREATE INDEX IX_clientes_nombre_apellido ON clientes (nombre, apellido);
END
GO

-- ============================================================================
-- TABLA: solicitudes_prestamo
-- Solicitudes de préstamo realizadas por clientes
-- Estado: EN_PROCESO, APROBADO, RECHAZADO
-- ============================================================================
IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'solicitudes_prestamo')
BEGIN
    CREATE TABLE solicitudes_prestamo (
        id                      BIGINT IDENTITY(1,1) PRIMARY KEY,
        cliente_id              BIGINT          NOT NULL,
        monto_solicitado        DECIMAL(18,2)   NOT NULL CHECK (monto_solicitado > 0),
        plazo_meses             INT             NOT NULL CHECK (plazo_meses > 0 AND plazo_meses <= 360),
        tasa_interes_anual      DECIMAL(5,2)    NOT NULL CHECK (tasa_interes_anual >= 0),
        proposito               NVARCHAR(500)   NULL,
        estado                  NVARCHAR(20)    NOT NULL DEFAULT 'EN_PROCESO'
                                CHECK (estado IN ('EN_PROCESO', 'APROBADO', 'RECHAZADO')),
        fecha_solicitud         DATETIME2       NOT NULL DEFAULT GETUTCDATE(),
        fecha_resolucion        DATETIME2       NULL,
        resuelto_por_usuario_id BIGINT          NULL,
        motivo_resolucion       NVARCHAR(1000)  NULL,
        fecha_creacion          DATETIME2       NOT NULL DEFAULT GETUTCDATE(),
        fecha_actualizacion     DATETIME2       NOT NULL DEFAULT GETUTCDATE(),

        CONSTRAINT FK_solicitudes_cliente
            FOREIGN KEY (cliente_id) REFERENCES clientes(id) ON DELETE CASCADE,
        CONSTRAINT FK_solicitudes_usuario
            FOREIGN KEY (resuelto_por_usuario_id) REFERENCES usuarios(id)
    );

    CREATE INDEX IX_solicitudes_cliente ON solicitudes_prestamo (cliente_id);
    CREATE INDEX IX_solicitudes_estado ON solicitudes_prestamo (estado);
END
GO

-- ============================================================================
-- TABLA: prestamos
-- Préstamos aprobados y activos
-- Desnormalización justificada: saldo_pendiente se almacena aquí por rendimiento
-- en consultas frecuentes de estado de cuenta. Se actualiza transaccionalmente
-- junto con cada pago registrado.
-- ============================================================================
IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'prestamos')
BEGIN
    CREATE TABLE prestamos (
        id                      BIGINT IDENTITY(1,1) PRIMARY KEY,
        solicitud_id            BIGINT          NOT NULL UNIQUE,
        cliente_id              BIGINT          NOT NULL,
        monto_aprobado          DECIMAL(18,2)   NOT NULL CHECK (monto_aprobado > 0),
        tasa_interes_anual      DECIMAL(5,2)    NOT NULL CHECK (tasa_interes_anual >= 0),
        plazo_meses             INT             NOT NULL CHECK (plazo_meses > 0),
        cuota_mensual           DECIMAL(18,2)   NOT NULL CHECK (cuota_mensual > 0),
        saldo_pendiente         DECIMAL(18,2)   NOT NULL CHECK (saldo_pendiente >= 0),
        total_pagado            DECIMAL(18,2)   NOT NULL DEFAULT 0 CHECK (total_pagado >= 0),
        estado                  NVARCHAR(20)    NOT NULL DEFAULT 'ACTIVO'
                                CHECK (estado IN ('ACTIVO', 'PAGADO', 'VENCIDO')),
        fecha_aprobacion        DATETIME2       NOT NULL DEFAULT GETUTCDATE(),
        fecha_vencimiento       DATE            NOT NULL,
        fecha_creacion          DATETIME2       NOT NULL DEFAULT GETUTCDATE(),
        fecha_actualizacion     DATETIME2       NOT NULL DEFAULT GETUTCDATE(),

        CONSTRAINT FK_prestamos_solicitud
            FOREIGN KEY (solicitud_id) REFERENCES solicitudes_prestamo(id),
        CONSTRAINT FK_prestamos_cliente
            FOREIGN KEY (cliente_id) REFERENCES clientes(id)
    );

    CREATE INDEX IX_prestamos_cliente ON prestamos (cliente_id);
    CREATE INDEX IX_prestamos_estado ON prestamos (estado);
END
GO

-- ============================================================================
-- TABLA: pagos
-- Registro de pagos en efectivo realizados por clientes
-- ============================================================================
IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'pagos')
BEGIN
    CREATE TABLE pagos (
        id                      BIGINT IDENTITY(1,1) PRIMARY KEY,
        prestamo_id             BIGINT          NOT NULL,
        monto_pago              DECIMAL(18,2)   NOT NULL CHECK (monto_pago > 0),
        fecha_pago              DATETIME2       NOT NULL DEFAULT GETUTCDATE(),
        metodo_pago             NVARCHAR(50)    NOT NULL DEFAULT 'EFECTIVO'
                                CHECK (metodo_pago IN ('EFECTIVO')),
        numero_recibo           NVARCHAR(50)    NOT NULL UNIQUE,
        registrado_por_usuario_id BIGINT        NULL,
        observaciones           NVARCHAR(500)   NULL,
        fecha_creacion          DATETIME2       NOT NULL DEFAULT GETUTCDATE(),

        CONSTRAINT FK_pagos_prestamo
            FOREIGN KEY (prestamo_id) REFERENCES prestamos(id),
        CONSTRAINT FK_pagos_usuario
            FOREIGN KEY (registrado_por_usuario_id) REFERENCES usuarios(id)
    );

    CREATE INDEX IX_pagos_prestamo ON pagos (prestamo_id);
    CREATE INDEX IX_pagos_fecha ON pagos (fecha_pago);
END
GO

-- ============================================================================
-- DATOS INICIALES
-- ============================================================================
IF NOT EXISTS (SELECT 1 FROM usuarios WHERE correo_electronico = 'admin@chn.com.gt')
BEGIN
    -- Password: Admin123! (BCrypt hash)
    INSERT INTO usuarios (correo_electronico, contrasena_hash, nombre_completo, rol)
    VALUES ('admin@chn.com.gt', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Administrador CHN', 'ADMIN');
END
GO

-- ============================================================================
-- PROCEDIMIENTO: Registrar pago con actualización transaccional de saldo
-- ============================================================================
CREATE OR ALTER PROCEDURE sp_registrar_pago
    @prestamo_id BIGINT,
    @monto_pago DECIMAL(18,2),
    @usuario_id BIGINT = NULL,
    @observaciones NVARCHAR(500) = NULL
AS
BEGIN
    SET NOCOUNT ON;
    BEGIN TRANSACTION;

    DECLARE @saldo_actual DECIMAL(18,2);
    DECLARE @numero_recibo NVARCHAR(50);

    SELECT @saldo_actual = saldo_pendiente
    FROM prestamos WITH (UPDLOCK)
    WHERE id = @prestamo_id AND estado = 'ACTIVO';

    IF @saldo_actual IS NULL
    BEGIN
        ROLLBACK TRANSACTION;
        THROW 50001, 'Préstamo no encontrado o no está activo.', 1;
    END

    IF @monto_pago > @saldo_actual
    BEGIN
        ROLLBACK TRANSACTION;
        THROW 50002, 'El monto del pago excede el saldo pendiente.', 1;
    END

    SET @numero_recibo = CONCAT('REC-', FORMAT(GETUTCDATE(), 'yyyyMMdd'), '-', NEXT VALUE FOR seq_recibo);

    INSERT INTO pagos (prestamo_id, monto_pago, metodo_pago, numero_recibo, registrado_por_usuario_id, observaciones)
    VALUES (@prestamo_id, @monto_pago, 'EFECTIVO', @numero_recibo, @usuario_id, @observaciones);

    UPDATE prestamos
    SET saldo_pendiente = saldo_pendiente - @monto_pago,
        total_pagado = total_pagado + @monto_pago,
        estado = CASE WHEN (saldo_pendiente - @monto_pago) = 0 THEN 'PAGADO' ELSE estado END,
        fecha_actualizacion = GETUTCDATE()
    WHERE id = @prestamo_id;

    COMMIT TRANSACTION;

    SELECT @numero_recibo AS numero_recibo;
END
GO

-- Secuencia para números de recibo
IF NOT EXISTS (SELECT * FROM sys.sequences WHERE name = 'seq_recibo')
BEGIN
    CREATE SEQUENCE seq_recibo AS BIGINT START WITH 1 INCREMENT BY 1;
END
GO
