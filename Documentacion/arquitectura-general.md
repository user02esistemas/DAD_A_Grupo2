# Arquitectura General

## Flujo Principal

```text
Web / Movil
  -> HTTP/JSON
PanaderiaAPIREST
  -> Java RMI
PanaderiaRMIServidor
  -> JDBC
SQL Server DonAndresAPP
```

## Responsabilidades Por Capa

| Capa | Proyecto | Responsabilidad |
|---|---|---|
| Contrato compartido | `PanaderiaRMIInterface` | DTOs serializables e interfaces RMI. |
| Servicio remoto | `PanaderiaRMIServidor` | Implementa interfaces RMI, DAOs, reglas de negocio y SQL. |
| API | `PanaderiaAPIREST` | Expone endpoints HTTP/JSON, JWT y permisos. |
| Clientes | Web / Movil | Consumen API REST y muestran interfaz segun permisos. |

## Reglas De Comunicacion

- Web y movil no consumen RMI directamente.
- La API REST no se conecta directamente a SQL Server.
- Los DTOs viajan por RMI y se serializan a JSON desde la API.
- Los permisos se consultan en login desde RMI y se guardan dentro del JWT.
- El servidor RMI publica servicios con nombres estables.

## Servicios RMI Publicados

```text
catalogoService
cajaService
productoService
personaService
ventaService
seguridadService
reporteService
```

## Base De Datos

La base usada por el proyecto es:

```text
DonAndresAPP
```



## Librerias Compartidas

```text
Library/PanaderiaRMIInterface.jar
Library/sqljdbc4.jar
```

`PanaderiaAPIREST` solo necesita `PanaderiaRMIInterface.jar`.

`PanaderiaRMIServidor` necesita `PanaderiaRMIInterface.jar` y `sqljdbc4.jar`.
