USE [DonAndresAPP]
GO

/*
    Migracion incremental para modulo de caja.

    Decisiones de migracion:
    - Las ventas historicas quedan con SesionCajaId = NULL para no inventar historial de caja.
    - Las ventas historicas se marcan como REGISTRADA si Estado estaba NULL.
    - Las ventas nuevas deben registrar SesionCajaId desde la aplicacion.
    - MovimientosCaja solo debe registrar movimientos que afectan caja.
*/

IF OBJECT_ID(N'[dbo].[Cajas]', N'U') IS NULL
BEGIN
    CREATE TABLE [dbo].[Cajas](
        [CajaId] [int] IDENTITY(1,1) NOT NULL,
        [Nombre] [nvarchar](80) NOT NULL,
        [Descripcion] [nvarchar](150) NULL,
        [Activa] [bit] NOT NULL CONSTRAINT [DF_Cajas_Activa] DEFAULT ((1)),
        [CreatedAt] [datetime] NULL CONSTRAINT [DF_Cajas_CreatedAt] DEFAULT (getdate()),
        [UpdatedAt] [datetime] NULL CONSTRAINT [DF_Cajas_UpdatedAt] DEFAULT (getdate()),
        [DeletedAt] [datetime] NULL,
        CONSTRAINT [PK_Cajas] PRIMARY KEY CLUSTERED ([CajaId] ASC)
    ) ON [PRIMARY]
END
GO

IF NOT EXISTS (
    SELECT 1
    FROM sys.indexes
    WHERE name = N'UQ_Cajas_Nombre'
      AND object_id = OBJECT_ID(N'[dbo].[Cajas]')
)
BEGIN
    CREATE UNIQUE INDEX [UQ_Cajas_Nombre]
    ON [dbo].[Cajas]([Nombre])
    WHERE [DeletedAt] IS NULL;
END
GO

IF NOT EXISTS (
    SELECT 1
    FROM [dbo].[Cajas]
    WHERE [Nombre] = N'Caja Principal'
      AND [DeletedAt] IS NULL
)
BEGIN
    INSERT INTO [dbo].[Cajas] ([Nombre], [Descripcion], [Activa])
    VALUES (N'Caja Principal', N'Caja inicial para operaciones nuevas', 1);
END
GO

IF OBJECT_ID(N'[dbo].[SesionesCaja]', N'U') IS NULL
BEGIN
    CREATE TABLE [dbo].[SesionesCaja](
        [SesionCajaId] [int] IDENTITY(1,1) NOT NULL,
        [CajaId] [int] NOT NULL,
        [UsuarioAperturaId] [int] NOT NULL,
        [UsuarioCierreId] [int] NULL,
        [FechaApertura] [datetime] NOT NULL CONSTRAINT [DF_SesionesCaja_FechaApertura] DEFAULT (getdate()),
        [FechaCierre] [datetime] NULL,
        [MontoInicial] [decimal](10, 2) NOT NULL CONSTRAINT [DF_SesionesCaja_MontoInicial] DEFAULT ((0)),
        [MontoEsperado] [decimal](10, 2) NULL,
        [MontoContado] [decimal](10, 2) NULL,
        [Diferencia] [decimal](10, 2) NULL,
        [Estado] [nvarchar](20) NOT NULL CONSTRAINT [DF_SesionesCaja_Estado] DEFAULT (N'ABIERTA'),
        [ObservacionApertura] [nvarchar](250) NULL,
        [ObservacionCierre] [nvarchar](250) NULL,
        [CreatedAt] [datetime] NULL CONSTRAINT [DF_SesionesCaja_CreatedAt] DEFAULT (getdate()),
        [UpdatedAt] [datetime] NULL CONSTRAINT [DF_SesionesCaja_UpdatedAt] DEFAULT (getdate()),
        [DeletedAt] [datetime] NULL,
        CONSTRAINT [PK_SesionesCaja] PRIMARY KEY CLUSTERED ([SesionCajaId] ASC),
        CONSTRAINT [FK_SesionesCaja_Cajas] FOREIGN KEY([CajaId]) REFERENCES [dbo].[Cajas] ([CajaId]),
        CONSTRAINT [FK_SesionesCaja_UsuarioApertura] FOREIGN KEY([UsuarioAperturaId]) REFERENCES [dbo].[Usuarios] ([UsuarioId]),
        CONSTRAINT [FK_SesionesCaja_UsuarioCierre] FOREIGN KEY([UsuarioCierreId]) REFERENCES [dbo].[Usuarios] ([UsuarioId]),
        CONSTRAINT [CK_SesionesCaja_Estado] CHECK ([Estado] IN (N'ABIERTA', N'CERRADA', N'ANULADA')),
        CONSTRAINT [CK_SesionesCaja_MontoInicial] CHECK ([MontoInicial] >= 0),
        CONSTRAINT [CK_SesionesCaja_MontoEsperado] CHECK ([MontoEsperado] IS NULL OR [MontoEsperado] >= 0),
        CONSTRAINT [CK_SesionesCaja_MontoContado] CHECK ([MontoContado] IS NULL OR [MontoContado] >= 0),
        CONSTRAINT [CK_SesionesCaja_Fechas] CHECK ([FechaCierre] IS NULL OR [FechaCierre] >= [FechaApertura])
    ) ON [PRIMARY]
END
GO

IF NOT EXISTS (
    SELECT 1
    FROM sys.indexes
    WHERE name = N'UQ_SesionesCaja_Caja_Abierta'
      AND object_id = OBJECT_ID(N'[dbo].[SesionesCaja]')
)
BEGIN
    CREATE UNIQUE INDEX [UQ_SesionesCaja_Caja_Abierta]
    ON [dbo].[SesionesCaja]([CajaId])
    WHERE [Estado] = N'ABIERTA' AND [DeletedAt] IS NULL;
END
GO

IF NOT EXISTS (
    SELECT 1
    FROM sys.indexes
    WHERE name = N'IX_SesionesCaja_CajaId'
      AND object_id = OBJECT_ID(N'[dbo].[SesionesCaja]')
)
BEGIN
    CREATE INDEX [IX_SesionesCaja_CajaId]
    ON [dbo].[SesionesCaja]([CajaId]);
END
GO

IF COL_LENGTH(N'[dbo].[MetodosPago]', N'AfectaCaja') IS NULL
BEGIN
    ALTER TABLE [dbo].[MetodosPago]
    ADD [AfectaCaja] [bit] NOT NULL CONSTRAINT [DF_MetodosPago_AfectaCaja] DEFAULT ((1));
END
GO

IF COL_LENGTH(N'[dbo].[Ventas]', N'SesionCajaId') IS NULL
BEGIN
    ALTER TABLE [dbo].[Ventas]
    ADD [SesionCajaId] [int] NULL;
END
GO

IF COL_LENGTH(N'[dbo].[Ventas]', N'Estado') IS NULL
BEGIN
    ALTER TABLE [dbo].[Ventas]
    ADD [Estado] [nvarchar](20) NULL;
END
GO

UPDATE [dbo].[Ventas]
SET [Estado] = N'REGISTRADA'
WHERE [Estado] IS NULL;
GO

IF NOT EXISTS (
    SELECT 1
    FROM sys.foreign_keys
    WHERE name = N'FK_Ventas_SesionesCaja'
      AND parent_object_id = OBJECT_ID(N'[dbo].[Ventas]')
)
BEGIN
    ALTER TABLE [dbo].[Ventas] WITH CHECK
    ADD CONSTRAINT [FK_Ventas_SesionesCaja]
    FOREIGN KEY([SesionCajaId]) REFERENCES [dbo].[SesionesCaja] ([SesionCajaId]);
END
GO

IF NOT EXISTS (
    SELECT 1
    FROM sys.check_constraints
    WHERE name = N'CK_Ventas_Estado'
      AND parent_object_id = OBJECT_ID(N'[dbo].[Ventas]')
)
BEGIN
    ALTER TABLE [dbo].[Ventas] WITH CHECK
    ADD CONSTRAINT [CK_Ventas_Estado]
    CHECK ([Estado] IS NULL OR [Estado] IN (N'REGISTRADA', N'ANULADA'));
END
GO

IF NOT EXISTS (
    SELECT 1
    FROM sys.indexes
    WHERE name = N'IX_Ventas_SesionCajaId'
      AND object_id = OBJECT_ID(N'[dbo].[Ventas]')
)
BEGIN
    CREATE INDEX [IX_Ventas_SesionCajaId]
    ON [dbo].[Ventas]([SesionCajaId]);
END
GO

IF OBJECT_ID(N'[dbo].[MovimientosCaja]', N'U') IS NULL
BEGIN
    CREATE TABLE [dbo].[MovimientosCaja](
        [MovimientoCajaId] [int] IDENTITY(1,1) NOT NULL,
        [SesionCajaId] [int] NOT NULL,
        [VentaId] [int] NULL,
        [MetodoPagoId] [int] NOT NULL,
        [UsuarioId] [int] NOT NULL,
        [TipoMovimiento] [nvarchar](30) NOT NULL,
        [Monto] [decimal](10, 2) NOT NULL,
        [Descripcion] [nvarchar](250) NULL,
        [Fecha] [datetime] NOT NULL CONSTRAINT [DF_MovimientosCaja_Fecha] DEFAULT (getdate()),
        [Estado] [nvarchar](20) NOT NULL CONSTRAINT [DF_MovimientosCaja_Estado] DEFAULT (N'ACTIVO'),
        [CreatedAt] [datetime] NULL CONSTRAINT [DF_MovimientosCaja_CreatedAt] DEFAULT (getdate()),
        [UpdatedAt] [datetime] NULL CONSTRAINT [DF_MovimientosCaja_UpdatedAt] DEFAULT (getdate()),
        [DeletedAt] [datetime] NULL,
        CONSTRAINT [PK_MovimientosCaja] PRIMARY KEY CLUSTERED ([MovimientoCajaId] ASC),
        CONSTRAINT [FK_MovimientosCaja_SesionesCaja] FOREIGN KEY([SesionCajaId]) REFERENCES [dbo].[SesionesCaja] ([SesionCajaId]),
        CONSTRAINT [FK_MovimientosCaja_Ventas] FOREIGN KEY([VentaId]) REFERENCES [dbo].[Ventas] ([VentaId]),
        CONSTRAINT [FK_MovimientosCaja_MetodosPago] FOREIGN KEY([MetodoPagoId]) REFERENCES [dbo].[MetodosPago] ([MetodoPagoId]),
        CONSTRAINT [FK_MovimientosCaja_Usuarios] FOREIGN KEY([UsuarioId]) REFERENCES [dbo].[Usuarios] ([UsuarioId]),
        CONSTRAINT [CK_MovimientosCaja_TipoMovimiento] CHECK ([TipoMovimiento] IN (N'VENTA', N'INGRESO', N'EGRESO', N'RETIRO', N'ANULACION', N'AJUSTE')),
        CONSTRAINT [CK_MovimientosCaja_Estado] CHECK ([Estado] IN (N'ACTIVO', N'ANULADO')),
        CONSTRAINT [CK_MovimientosCaja_Monto] CHECK ([Monto] > 0)
    ) ON [PRIMARY]
END
GO

IF NOT EXISTS (
    SELECT 1
    FROM sys.indexes
    WHERE name = N'IX_MovimientosCaja_SesionCajaId'
      AND object_id = OBJECT_ID(N'[dbo].[MovimientosCaja]')
)
BEGIN
    CREATE INDEX [IX_MovimientosCaja_SesionCajaId]
    ON [dbo].[MovimientosCaja]([SesionCajaId]);
END
GO

IF NOT EXISTS (
    SELECT 1
    FROM sys.indexes
    WHERE name = N'IX_MovimientosCaja_VentaId'
      AND object_id = OBJECT_ID(N'[dbo].[MovimientosCaja]')
)
BEGIN
    CREATE INDEX [IX_MovimientosCaja_VentaId]
    ON [dbo].[MovimientosCaja]([VentaId]);
END
GO

IF NOT EXISTS (
    SELECT 1
    FROM sys.indexes
    WHERE name = N'IX_MovimientosCaja_Fecha'
      AND object_id = OBJECT_ID(N'[dbo].[MovimientosCaja]')
)
BEGIN
    CREATE INDEX [IX_MovimientosCaja_Fecha]
    ON [dbo].[MovimientosCaja]([Fecha]);
END
GO

IF NOT EXISTS (
    SELECT 1
    FROM sys.indexes
    WHERE name = N'IX_MovimientosCaja_MetodoPagoId'
      AND object_id = OBJECT_ID(N'[dbo].[MovimientosCaja]')
)
BEGIN
    CREATE INDEX [IX_MovimientosCaja_MetodoPagoId]
    ON [dbo].[MovimientosCaja]([MetodoPagoId]);
END
GO

IF NOT EXISTS (
    SELECT 1
    FROM sys.indexes
    WHERE name = N'IX_MovimientosCaja_UsuarioId'
      AND object_id = OBJECT_ID(N'[dbo].[MovimientosCaja]')
)
BEGIN
    CREATE INDEX [IX_MovimientosCaja_UsuarioId]
    ON [dbo].[MovimientosCaja]([UsuarioId]);
END
GO

/*
    Nota operativa:
    Las ventas existentes conservan SesionCajaId = NULL.
    No se crean sesiones ni movimientos historicos para evitar inconsistencias contables.
*/
