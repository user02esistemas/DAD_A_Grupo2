# Regla De Eliminacion Logica

Esta regla aplica a todos los modulos y tablas funcionales del sistema: productos, precios, categorias, unidades, personas, usuarios, roles, ventas, caja y cualquier entidad nueva que tenga la columna `DeletedAt`.

## Regla Central

```text
DeletedAt IS NULL  -> registro activo
DeletedAt con fecha -> registro inactivo o eliminado logicamente
```

No usar eliminacion fisica con:

```sql
DELETE FROM Tabla
```

La sentencia `DELETE` de HTTP significa desactivar logicamente el recurso, no borrar la fila de SQL Server.

## DAO

Para desactivar un registro, usar este patron:

```sql
UPDATE Tabla
SET DeletedAt = GETDATE(), UpdatedAt = GETDATE()
WHERE Id = ?
  AND DeletedAt IS NULL
```

El DAO debe devolver `true` solo si se actualizo una fila. Si devuelve `false`, el servicio/API responde que el recurso no existe o ya estaba inactivo.

Ejemplo Java:

```java
public boolean eliminar(int id) throws SQLException {
    String sql = "UPDATE Productos SET DeletedAt = GETDATE(), UpdatedAt = GETDATE() "
            + "WHERE ProductoId = ? AND DeletedAt IS NULL";

    try (Connection cn = ConexionBD.obtenerConexion();
            PreparedStatement ps = cn.prepareStatement(sql)) {
        ps.setInt(1, id);
        return ps.executeUpdate() > 0;
    }
}
```

## Consultas Activas

Todos los listados, busquedas por id, filtros, conteos y reportes operativos deben excluir registros inactivos:

```sql
WHERE t.DeletedAt IS NULL
```

Ejemplo con relaciones:

```sql
SELECT p.ProductoId, p.Nombre, c.Nombre AS Categoria
FROM Productos p
INNER JOIN Categorias c ON c.CategoriaId = p.CategoriaId
WHERE p.DeletedAt IS NULL
  AND c.DeletedAt IS NULL
```

No basta filtrar la tabla principal: una relacion inactiva tambien debe excluirse cuando afecte el flujo operativo.

## API REST

Patron de desactivacion:

```http
DELETE /api/productos/{id}
```

Respuesta esperada:

```json
{
  "success": true,
  "message": "Producto desactivado correctamente.",
  "data": null
}
```

El controlador debe validar permiso antes de invocar RMI. La API no debe ejecutar SQL directamente.

Para una reactivacion futura, usar un endpoint explicito y protegido, por ejemplo:

```http
PUT /api/productos/{id}/activar
```

La reactivacion establece `DeletedAt = NULL`. Los modulos de productos y categorias ya implementan esta regla:

```http
PUT /api/productos/{id}/activar
PUT /api/catalogos/categorias/{id}/activar
```

Los listados administrativos usan el filtro `estado` con estos valores:

```text
activos    valor por defecto
inactivos
todos
```

## Cliente Web Y Movil

- Mostrar solo registros activos en listados normales.
- Usar el termino `Desactivar` si la interfaz permite comunicar claramente que no se borra la informacion.
- Si se mantiene el texto `Eliminar`, la accion debe seguir siendo logica en backend.
- No quitar datos de cache local como sustituto de la desactivacion en backend.

## Excepciones

Solo archivos temporales no persistidos o archivos de imagen reemplazados pueden eliminarse fisicamente del almacenamiento. Las filas de negocio en SQL Server no se borran fisicamente.

## Checklist

- La tabla tiene `DeletedAt`.
- El DAO usa `UPDATE ... SET DeletedAt = GETDATE()`.
- No existe `DELETE FROM` para la entidad.
- Los listados incluyen `DeletedAt IS NULL`.
- Las busquedas por id incluyen `DeletedAt IS NULL`.
- Los conteos/reportes operativos excluyen inactivos.
- La API devuelve `404` si el registro ya esta inactivo o no existe.
- El permiso se valida en API REST.
