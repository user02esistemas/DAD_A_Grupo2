# Guia De Instalacion Y Ejecucion

## Requisitos

- Java 17 o superior.
- SQL Server Express o compatible.
- Base de datos `DonAndresAPP` creada con `script.sql`.
- Puerto `3240` libre para RMI.
- Puerto `8080` libre para API REST.

## 1. Crear Base De Datos

Ejecutar `script.sql` en SQL Server. La base creada debe llamarse:

```text
DonAndresAPP
```

## 2. Ejecutar Servidor RMI

Configurar variables de entorno locales. No subir `.env` al repositorio.

PowerShell:

```powershell
cd D:\WorkSpaceJava\SistemaPanaderiaDistribuido
$env:DB_PASSWORD="TU_PASSWORD_SQL"
java -cp "PanaderiaRMIServidor\dist\PanaderiaRMIServidor.jar;Library\PanaderiaRMIInterface.jar;Library\sqljdbc4.jar" panaderiarmiservidor.PanaderiaRMIServidor
```

Salida esperada:

```text
Servidor RMI de Panaderia Don Andres iniciado.
Puerto RMI: 3240
Base de datos: DonAndresAPP
Servicios publicados: catalogoService, productoService, personaService, ventaService, seguridadService, reporteService
```

Variables disponibles para RMI:

```text
RMI_PORT=3240
DB_HOST=localhost
DB_INSTANCE=SQLEXPRESS
DB_NAME=DonAndresAPP
DB_USER=sa
DB_PASSWORD=...
```

Ver referencia en:

```text
PanaderiaRMIServidor/.env.example
```

## 3. Ejecutar API REST

El servidor RMI debe estar levantado antes de iniciar la API.

PowerShell:

```powershell
cd D:\WorkSpaceJava\SistemaPanaderiaDistribuido
$env:JWT_SECRET="clave_super_segura_de_desarrollo"
java -cp "PanaderiaAPIREST\dist\PanaderiaAPIREST.jar;Library\PanaderiaRMIInterface.jar" panaderiaapirest.PanaderiaAPIREST
```

Salida esperada:

```text
PanaderiaAPIREST iniciada en puerto 8080
RMI destino: localhost:3240
```

Variables disponibles para API:

```text
API_PORT=8080
RMI_HOST=localhost
RMI_PORT=3240
JWT_SECRET=...
JWT_EXPIRATION_SECONDS=3600
```

Ver referencia en:

```text
PanaderiaAPIREST/.env.example
```

## 4. Probar API

Health:

```powershell
Invoke-RestMethod http://localhost:8080/api/health
```

Login:

```powershell
$body = '{"nombreUsuario":"admin","password":"clave"}'
$login = Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/auth/login -Body $body -ContentType "application/json"
$token = $login.data.token
```

Endpoint protegido:

```powershell
$headers = @{ Authorization = "Bearer $token" }
Invoke-RestMethod -Uri http://localhost:8080/api/productos -Headers $headers
```

## Errores Comunes

| Error | Causa probable |
|---|---|
| `Connection refused` | Servidor RMI no esta levantado. |
| `401` | Token ausente, invalido o expirado. |
| `403` | Token valido, pero usuario sin permiso. |
| `Login failed for user` | Credenciales SQL incorrectas. |
| `Configure JWT_SECRET` | Falta definir `JWT_SECRET` con al menos 16 caracteres. |
