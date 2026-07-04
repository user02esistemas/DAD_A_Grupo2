# Seguridad, JWT Y Permisos

## Decision Implementada

Se usa la opcion A:

```text
Guardar permisos dentro del JWT.
```

## Flujo De Login

```text
POST /api/auth/login
  -> PanaderiaAPIREST recibe usuario/password
  -> API llama seguridadService.login() por RMI
  -> RMI consulta Usuarios, Roles y Permisos en SQL Server
  -> RMI devuelve SesionDTO
  -> API genera JWT con usuarioId, nombreUsuario y permisos
  -> Cliente guarda token
```

## Flujo De Endpoint Protegido

```text
Cliente envia Authorization: Bearer TOKEN
  -> API valida firma y expiracion
  -> API reconstruye AuthContext
  -> Controller exige permiso con PermissionGuard
  -> API consume RMI
  -> API responde JSON
```

## Archivos Clave

```text
PanaderiaAPIREST/src/security/AuthContext.java
PanaderiaAPIREST/src/security/AuthFilter.java
PanaderiaAPIREST/src/security/JwtUtil.java
PanaderiaAPIREST/src/security/PermissionGuard.java
PanaderiaAPIREST/src/security/Permisos.java
```

## 401 Vs 403

| Codigo | Caso |
|---|---|
| 401 | No hay token, token invalido o token expirado. |
| 403 | Token valido, pero sin permiso requerido. |

## Uso En Controllers

Ejemplo:

```java
if (PermissionGuard.requirePermission(exchange, Permisos.PRODUCTOS_LISTAR) == null) {
    return;
}
```

## Importante

- Los permisos reales viven en SQL Server, tabla `Permisos`.
- `Permisos.java` solo centraliza nombres para evitar errores de escritura.
- Los nombres en `Permisos.java` deben coincidir exactamente con `Permisos.Nombre` en BD.
- Si un permiso cambia en BD, actualizar `Permisos.java` y los controllers afectados.
- Si se modifican permisos de un usuario, el token conserva permisos anteriores hasta expirar.

## Variables De API

`JWT_SECRET` es obligatorio y debe tener al menos 16 caracteres.

No subir secretos reales al repositorio.
