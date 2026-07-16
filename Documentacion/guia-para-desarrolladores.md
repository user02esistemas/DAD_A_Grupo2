# Guia Para Desarrolladores

Esta guia define como continuar el proyecto sin romper la arquitectura.

## Regla Central

```text
Web / Movil -> API REST -> RMI -> SQL Server
```

No saltarse capas.

## Clonar El Proyecto

```bash
git clone https://github.com/JeanJairo06/SistemaPanaderiaDistribuido.git
cd SistemaPanaderiaDistribuido
```

## Preparar Base De Datos

Ejecutar el script de base de datos o importar el archivo `.bacpac` disponible en Drive.

```text
script.sql
```

## Cambiar A Tu Rama De Trabajo

Actualizar la informacion de ramas remotas:

```bash
git fetch --all
```

Verificar las ramas disponibles:

```bash
git branch
```

Cambiar a tu rama:

```bash
git checkout feature/tu_rama
```

Si Git no reconoce la rama localmente:

```bash
git checkout -b feature/tu_rama origin/feature/tu_rama
```

## Antes De Empezar A Trabajar

Actualizar tu rama antes de modificar archivos:

```bash
git pull origin feature/tu_rama
```

## Ejecutar El Proyecto

Ejecutar los proyectos en este orden desde NetBeans:

```text
1. PanaderiaRMIServidor
2. PanaderiaAPIREST
3. PanaderiaWebCliente
```

Ingresar a la URL:

```text
http://localhost:8080/PanaderiaWebCliente/login.jsp
```

Credenciales de prueba:

```text
usuario: tu_nombre
contraseña: tu_nombre123
```

## Subir Una Nueva Funcionalidad

Comprobar que cambios existen:

```bash
git status
```

Agregar archivos:

```bash
git add .
```

Crear commit:

```bash
git commit -m "feat: funcionalidad"
```

Subir cambios a tu rama:

```bash
git push origin feature/nombre-de-tu-rama
```

## Crear Pull Request

Crear el Pull Request en GitHub desde tu rama hacia `develop`:

```text
feature/nombre-de-tu-rama -> develop
```

Importante:

```text
No trabajar directamente en main ni en develop.
```

## Actualizar Tu Rama Con Develop

Antes de actualizar, revisar el estado del repositorio:

```bash
git status
```

Cambiar a `develop` y actualizarlo:

```bash
git checkout develop
git pull origin develop
```

Volver a tu rama, integrar los cambios de `develop` y subirlos:

```bash
git checkout feature/nombre-de-tu-rama
git merge develop
git push origin feature/nombre-de-tu-rama
```

## Agregar Una Funcionalidad Nueva

Ejemplo: clientes, ventas, reportes o usuarios.

### 1. Revisar Contrato RMI

Buscar si ya existe DTO o metodo en `PanaderiaRMIInterface`.

Si falta algo:

- Agregar DTO en `src/dto/modulo`.
- Agregar firma en `src/rmi/I...Service.java`.
- Compilar `PanaderiaRMIInterface`.
- Actualizar `Library/PanaderiaRMIInterface.jar`.
- Actualizar servidor y API.

No cambiar firmas compartidas sin coordinar con el lider.

### 2. Implementar DAO En Servidor RMI

Ubicacion:

```text
PanaderiaRMIServidor/src/dao/modulo
```

Ejemplos:

```text
dao/producto/ProductoDAO.java
dao/persona/ClienteDAO.java
dao/venta/VentaDAO.java
dao/reporte/ReporteDAO.java
```

Reglas:

- Usar `ConexionBD.obtenerConexion()`.
- Cerrar recursos con try-with-resources.
- No retornar `ResultSet` fuera del DAO.
- Mapear filas SQL a DTOs.
- Aplicar eliminacion logica segun `Documentacion/eliminacion-logica.md`.

### 3. Implementar Service RMI

Ubicacion:

```text
PanaderiaRMIServidor/src/service
```

El service debe implementar la interfaz RMI correspondiente y delegar al DAO.

Errores SQL deben convertirse a `RemoteException`.

### 4. Crear Controller En API REST

Ubicacion:

```text
PanaderiaAPIREST/src/controller/modulo
```

Ejemplo:

```text
controller/persona/ClienteController.java
controller/venta/VentaController.java
controller/reporte/ReporteController.java
```

### 5. Registrar Ruta En `ApiServer`

Archivo:

```text
PanaderiaAPIREST/src/http/ApiServer.java
```

Ejemplo:

```java
} else if (path.startsWith("/api/clientes")) {
    clienteController.handle(exchange, path);
}
```

### 6. Validar Permisos

Usar `PermissionGuard`.

Ejemplo:

```java
if (PermissionGuard.requirePermission(exchange, Permisos.CLIENTES_LISTAR) == null) {
    return;
}
```

Si falta una constante, agregarla en:

```text
PanaderiaAPIREST/src/security/Permisos.java
```

El valor debe coincidir exactamente con la BD.

### 7. Responder JSON Estandar

Usar:

```java
ResponseUtil.ok(exchange, data);
ResponseUtil.error(exchange, 400, "Mensaje");
```

No escribir respuestas manuales si no es necesario.

### 8. Probar Con Postman

Flujo minimo:

```text
POST /api/auth/login
Copiar token
Enviar Authorization: Bearer TOKEN
Probar endpoint protegido
```

## Que No Hacer

- No conectar API REST directo a SQL Server.
- No conectar web/movil directo a RMI.
- No duplicar DTOs con nombres distintos para la misma entidad.
- No subir `.env`, passwords ni secretos.
- No subir `build/` ni `dist/`.
- No cambiar `PanaderiaRMIInterface` sin avisar.

## Estructura Esperada De Nuevos Modulos API

```text
PanaderiaAPIREST/src/controller/
├── auth/
├── catalogo/
├── health/
├── producto/
├── persona/
├── venta/
├── seguridad/
└── reporte/
```

## Estructura Esperada De Nuevos DAOs

```text
PanaderiaRMIServidor/src/dao/
├── catalogo/
├── persona/
├── producto/
├── reporte/
├── seguridad/
└── venta/
```

## Criterio De Terminado

Una tarea se considera terminada cuando:

- Compila.
- Usa DTOs compartidos.
- La logica principal esta en RMI.
- La API consume RMI, no SQL.
- El endpoint valida JWT y permisos.
- Devuelve JSON estandar.
- Se probo flujo normal y error principal.
- Se documento el endpoint agregado.
