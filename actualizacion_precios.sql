/* Integridad del CRUD de precios por producto. */
IF EXISTS (
    SELECT 1
    FROM dbo.Precios
    WHERE DeletedAt IS NULL
    GROUP BY ProductoId, NombreId
    HAVING COUNT(*) > 1
)
BEGIN
    RAISERROR('Existen precios activos duplicados por producto y tipo. Corrija los datos antes de aplicar la restriccion.', 16, 1);
    RETURN;
END;
GO

IF NOT EXISTS (
    SELECT 1
    FROM sys.indexes
    WHERE name = 'UX_Precios_Producto_Nombre_Activo'
      AND object_id = OBJECT_ID('dbo.Precios')
)
BEGIN
    CREATE UNIQUE INDEX UX_Precios_Producto_Nombre_Activo
        ON dbo.Precios (ProductoId, NombreId)
        WHERE DeletedAt IS NULL;
END;
GO
