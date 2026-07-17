# Sistema Panaderia Distribuido

Sistema distribuido para Panaderia Don Andres basado en Java RMI, API REST, JWT, SQL Server y clientes web/movil.

## Arquitectura

```text
Web / Movil
  -> PanaderiaAPIREST HTTP/JSON + JWT
     -> PanaderiaRMIServidor Java RMI
        -> SQL Server DonAndresAPP
```

Reglas principales:

- Web y movil consumen solo `PanaderiaAPIREST`.
- `PanaderiaAPIREST` consume RMI, no SQL Server directamente.
- `PanaderiaRMIServidor` concentra DAOs, reglas de negocio y acceso a SQL Server.
- `PanaderiaRMIInterface` contiene solo DTOs serializables e interfaces RMI.

## Proyectos

| Proyecto | Responsabilidad |
|---|---|
| `PanaderiaRMIInterface` | Contratos compartidos: DTOs e interfaces RMI. |
| `PanaderiaRMIServidor` | Implementa servicios RMI, DAOs y conexion a SQL Server. |
| `PanaderiaAPIREST` | Expone HTTP/JSON, genera JWT y valida permisos. |
| `PanaderiaWebCliente` | Cliente web administrativo JSP que consume la API REST. |
| `Library` | Librerias compartidas: `PanaderiaRMIInterface.jar`, `sqljdbc4.jar`. |
| `script.sql` | Estructura de base de datos `DonAndresAPP`. |

## Orden De Ejecucion

1. Crear/restaurar la base de datos con `script.sql`.
2. Ejecutar `PanaderiaRMIServidor`.
3. Ejecutar `PanaderiaAPIREST`.
4. Consumir la API desde Postman, web o movil.

## Puertos

| Componente | Puerto por defecto |
|---|---|
| RMI Registry | `3240` |
| API REST | `8082` |

## Documentacion

- `Documentacion/arquitectura-general.md`
- `Documentacion/guia-instalacion-ejecucion.md`
- `Documentacion/contratos-rmi.md`
- `Documentacion/api-rest-endpoints.md`
- `Documentacion/seguridad-jwt-permisos.md`
- `Documentacion/permisos-db.md`
- `Documentacion/frontend-web.md`
- `Documentacion/diseno-web-reutilizable.md`
- `Documentacion/eliminacion-logica.md`
- `Documentacion/mobile-flutter.md`
- `Documentacion/guia-para-desarrolladores.md`
- `Documentacion/git-workflow.md`

## Reglas Para El Equipo

- No subir archivos `.env` ni credenciales reales.
- No subir `build/` ni `dist/`.
- Mantener Java 17.
- No modificar DTOs o interfaces RMI sin coordinar con el lider.
- No duplicar logica entre web y movil.
- Toda funcionalidad compartida debe pasar por API REST -> RMI -> SQL Server.
