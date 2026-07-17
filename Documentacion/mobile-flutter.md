# App Movil Flutter

`panaderia_mobile` es el cliente movil del sistema. Consume solo `PanaderiaAPIREST`; no debe conectarse a RMI ni a SQL Server.

## Arquitectura Simplificada

Para reducir complejidad academica se usa MVVM simplificado:

```text
Page
  -> ViewModel
     -> Repository
        -> ApiClient
```

No se usan use cases, data sources separados, inyeccion avanzada ni Clean Architecture completa.

## Dependencias

```yaml
http
provider
go_router
flutter_secure_storage
intl
cupertino_icons
```

No se agregaron `dio`, `get_it`, `flutter_bloc`, `freezed`, `hive` ni `sqflite` para mantener la base simple.

## Estructura

```text
lib/
├── main.dart
├── app/
│   ├── app.dart
│   ├── app_router.dart
│   └── app_theme.dart
├── core/
│   ├── config/
│   │   └── environment.dart
│   ├── network/
│   │   ├── api_client.dart
│   │   └── api_exception.dart
│   ├── permissions/
│   │   └── permission_service.dart
│   ├── session/
│   │   └── session_manager.dart
│   ├── storage/
│   │   └── session_storage.dart
│   └── widgets/
│       ├── app_button.dart
│       ├── app_feedback.dart
│       ├── app_text_field.dart
│       ├── empty_state.dart
│       └── loading_view.dart
└── features/
    ├── auth/
    │   ├── models/
    │   ├── pages/
    │   ├── repositories/
    │   └── viewmodels/
    ├── home/
    │   └── pages/
    ├── cash/
    │   ├── models/
    │   ├── pages/
    │   ├── repositories/
    │   └── viewmodels/
    └── products/
        ├── models/
        ├── pages/
        ├── repositories/
        └── viewmodels/
```

## API Base URL

Por defecto, Android Emulator usa:

```text
http://10.0.2.2:8082
```

Esto apunta al `localhost` de la PC anfitriona.

Para ejecutar con otra IP o puerto:

```bash
flutter run --dart-define=API_BASE_URL=http://192.168.1.20:8082
```

Ejemplo real para dispositivo fisico Android conectado por USB:

```bash
flutter run -d 10AEB91JDY000Y1 --dart-define=API_BASE_URL=http://192.168.15.27:8082
```

Casos comunes:

| Entorno | URL sugerida |
|---|---|
| Android Emulator | `http://10.0.2.2:8082` |
| Dispositivo fisico Android | `http://IP_DE_LA_PC:8082` |
| iOS Simulator | `http://localhost:8082` |

Si se usa un dispositivo fisico, la PC y el telefono deben estar en la misma red y el firewall debe permitir conexiones al puerto `8082`.

Alternativa por USB con Android:

```bash
adb reverse tcp:8082 tcp:8082
flutter run -d DEVICE_ID --dart-define=API_BASE_URL=http://127.0.0.1:8082
```

El `ApiClient` tiene timeout de 12 segundos para evitar que login o listados queden cargando indefinidamente cuando la API no responde.

## Flujo De Login

```text
LoginPage
  -> LoginViewModel
     -> AuthRepository
        -> ApiClient.post('/api/auth/login')
        -> SessionManager guarda sesion
        -> SessionStorage guarda en flutter_secure_storage
```

Se guarda:

```text
token
usuario
roles
permisos
```

El JWT se guarda con `flutter_secure_storage`.

## Navegacion

Se usa `go_router`.

Rutas actuales:

```text
/login
/home
/products
```

Reglas:

- Sin sesion: redirige a `/login`.
- Con sesion: redirige de `/login` a `/home`.
- Logout limpia sesion y vuelve a `/login`.

## Permisos

Los permisos vienen del login y se guardan en la sesion.

Uso:

```dart
final permissions = context.read<PermissionService>();

if (permissions.has('productos.listar')) {
  // mostrar modulo productos
}
```

La app solo oculta opciones. La seguridad real la valida `PanaderiaAPIREST`.

## Crear Un Nuevo Modulo

Ejemplo: clientes.

Crear:

```text
features/clients/models/client.dart
features/clients/repositories/client_repository.dart
features/clients/viewmodels/client_list_view_model.dart
features/clients/pages/client_list_page.dart
```

Flujo recomendado:

```text
ClientListPage
  -> ClientListViewModel
     -> ClientRepository
        -> ApiClient.get('/api/clientes')
```

Registrar la ruta en:

```text
lib/app/app_router.dart
```

Agregar entrada al menu en:

```text
features/home/pages/home_page.dart
```

Validar visibilidad con permisos:

```dart
permissions.has('clientes.listar')
```

## Modulos Implementados Como Base

### Auth

- Login funcional.
- Guarda token, usuario, roles y permisos.
- Logout desde home.

### Home

- Muestra usuario actual.
- Muestra roles.
- Muestra menu segun permisos.

### Products

- Lista productos desde `GET /api/productos`.
- Permite buscar con `texto`.
- Puede obtener detalle desde `GET /api/productos/{id}`.
- Puede obtener stock desde `GET /api/productos/{id}/stock`.
- La venta rapida obtiene precios desde `GET /api/productos/{id}/precios`.
- Sirve como ejemplo para otros modulos.

Endpoints compartidos disponibles para el Integrante 5:

```text
GET /api/productos
GET /api/productos?texto=pan
GET /api/productos/{id}
GET /api/productos/{id}/stock
GET /api/productos/{id}/precios
```

Repositorios moviles relacionados:

```text
ProductRepository.list
ProductRepository.getById
ProductRepository.getStock
SaleRepository.getProductPrices
```

### Employees API Ready

El backend ya expone el modulo de empleados. El siguiente desarrollo movil debe consumir los endpoints compartidos, no crear una API especifica para Flutter:

```text
GET /api/trabajadores?page=1&size=10&estado=activos
GET /api/trabajadores/{id}
POST /api/trabajadores
PUT /api/trabajadores/{id}
DELETE /api/trabajadores/{id}
PUT /api/trabajadores/{id}/activar
GET /api/catalogos/tipos-documento
GET /api/catalogos/cargos
```

Estructura sugerida:

```text
features/employees/
├── models/employee.dart
├── repositories/employee_repository.dart
├── viewmodels/employee_list_view_model.dart
├── viewmodels/employee_form_view_model.dart
└── pages/employee_list_page.dart
```

La visibilidad del modulo usa `trabajadores.listar`. Las acciones usan `trabajadores.crear`, `trabajadores.editar`, `trabajadores.desactivar` y `trabajadores.activar`. Reutilizar `ApiClient`, `AppFeedback`, `LoadingView` y `EmptyState`; mantener las validaciones de documento, salario y fechas tambien en el formulario, pero siempre mostrar el mensaje que devuelva la API ante un `400`.

El payload, filtros paginados y reglas de baja logica estan documentados en `Documentacion/api-rest-endpoints.md`, seccion **Empleados**.

### Surtidos API Ready

El cliente movil puede reutilizar el contrato de surtidos sin conectarse a RMI ni SQL Server:

```text
GET /api/surtidos?page=1&size=10&estado=activos
GET /api/surtidos/{id}
GET /api/surtidos/disponibles
POST /api/surtidos/{id}/sugerencia
```

La sugerencia requiere `presupuesto` y `nombrePrecioId`, y devuelve productos con cantidad, stock, precio unitario y subtotal. Para ventas moviles se agregan esos resultados al carrito local y se registra la venta normal mediante `POST /api/ventas`.

### Caja Movil

La app incluye un modulo compacto en `/cash`, pensado para el inicio y cierre de turno desde movil. No incluye historial ni movimientos manuales para mantener la vista enfocada.

Funciones incluidas:

```text
Consultar caja abierta y resumen del turno
Abrir caja con saldo inicial y observacion opcional
Cerrar caja con efectivo contado y observacion opcional
Enviar la sesion abierta a ventas rapidas realizadas despues de abrir caja
```

Endpoints consumidos:

```text
GET /api/caja/cajas
GET /api/caja/cajas/{id}/sesion-abierta
POST /api/caja/sesiones
GET /api/caja/sesiones/{id}/resumen
PUT /api/caja/sesiones/{id}/cerrar
```

La entrada de menu se muestra con cualquiera de `caja.abrir`, `caja.cerrar` o `caja.reportes.listar`. Abrir y cerrar siguen protegidos por la API con sus permisos especificos.

## Verificacion

Comandos ejecutados correctamente:

```bash
flutter pub get
flutter analyze
flutter test
```

## Que No Hacer

- No consumir RMI desde Flutter.
- No conectarse a SQL Server desde Flutter.
- No guardar contrasenas.
- No guardar JWT en `shared_preferences`.
- No crear use cases/data sources si no son necesarios para el alcance academico.
- No duplicar llamadas HTTP fuera de `ApiClient`.
