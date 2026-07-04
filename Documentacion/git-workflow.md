# Git Workflow

Esta guia define el flujo de trabajo con Git para el equipo.

## Reglas Principales

- No trabajar directamente en `main`.
- No trabajar directamente en `develop`.
- Cada funcionalidad debe desarrollarse en una rama `feature`.
- Antes de empezar a trabajar, actualizar la rama local.
- Antes de subir cambios, revisar el estado del repositorio.
- Todo cambio debe subirse mediante Pull Request hacia `develop`.

## Clonar El Repositorio

```bash
git clone https://github.com/JeanJairo06/SistemaPanaderiaDistribuido.git
cd SistemaPanaderiaDistribuido
```

## Actualizar Ramas Remotas

```bash
git fetch --all
```

Ver ramas locales:

```bash
git branch
```

Ver ramas locales y remotas:

```bash
git branch -a
```

## Crear O Cambiar A Tu Rama

Cambiar a una rama existente:

```bash
git checkout feature/nombre-de-tu-rama
```

Si la rama existe en remoto, pero no localmente:

```bash
git checkout -b feature/nombre-de-tu-rama origin/feature/nombre-de-tu-rama
```

Crear una rama nueva desde `develop`:

```bash
git checkout develop
git pull origin develop
git checkout -b feature/nombre-de-tu-rama
```

## Nombres De Ramas

Usar nombres claros, en minusculas y separados por guiones.

Formato recomendado:

```text
tipo/descripcion-corta
```

Ejemplos:

```text
feature/login-usuarios
feature/registro-clientes
fix/error-login
docs/git-workflow
refactor/servicio-productos
```

Tipos recomendados:

```text
feature  Nueva funcionalidad
fix      Correccion de errores
docs     Documentacion
refactor Refactor sin cambiar comportamiento
test     Pruebas
chore    Tareas de mantenimiento
```

## Antes De Empezar A Trabajar

Actualizar tu rama:

```bash
git pull origin feature/nombre-de-tu-rama
```

Si necesitas traer cambios recientes de `develop`:

```bash
git checkout develop
git pull origin develop
git checkout feature/nombre-de-tu-rama
git merge develop
```

## Revisar Cambios

Ver archivos modificados:

```bash
git status
```

Ver diferencias antes de commitear:

```bash
git diff
```

## Estandar De Commits

Los commits deben seguir el formato:

```text
tipo: descripcion breve
```

Ejemplos:

```bash
git commit -m "feat: agregar login de usuarios"
git commit -m "fix: corregir validacion de contraseña"
git commit -m "docs: agregar git workflow"
git commit -m "refactor: simplificar servicio de productos"
git commit -m "test: agregar pruebas de autenticacion"
git commit -m "chore: actualizar dependencias"
```

Tipos permitidos:

```text
feat      Nueva funcionalidad
fix       Correccion de errores
docs      Cambios de documentacion
style     Formato, espacios o cambios sin afectar logica
refactor  Refactor de codigo sin cambiar comportamiento
test      Agregar o modificar pruebas
chore     Tareas internas o mantenimiento
build     Cambios de compilacion o dependencias
ci        Cambios de integracion continua
perf      Mejoras de rendimiento
revert    Revertir un cambio anterior
```

Reglas para mensajes de commit:

- Usar minusculas en el tipo.
- Usar descripcion corta y clara.
- No terminar el mensaje con punto.
- Escribir el mensaje en infinitivo o como accion concreta.
- Evitar mensajes genericos como `cambios`, `update`, `fix` o `avance`.

## Crear Un Commit

Revisar cambios:

```bash
git status
```

Agregar todos los archivos modificados:

```bash
git add .
```

Crear commit:

```bash
git commit -m "feat: descripcion de la funcionalidad"
```

Subir cambios:

```bash
git push origin feature/nombre-de-tu-rama
```

## Crear Pull Request

El Pull Request debe ir desde tu rama hacia `develop`.

```text
feature/nombre-de-tu-rama -> develop
```

Antes de crear el Pull Request, verificar:

- El proyecto compila.
- No hay archivos innecesarios en el commit.
- No se subieron credenciales, `.env`, `build/` ni `dist/`.
- La rama esta actualizada con `develop`.
- El mensaje de commit sigue el estandar.

## Actualizar Tu Rama Con Develop

```bash
git status
git checkout develop
git pull origin develop
git checkout feature/nombre-de-tu-rama
git merge develop
git push origin feature/nombre-de-tu-rama
```

## Resolver Conflictos

Si aparecen conflictos durante un `merge`:

```bash
git status
```

Abrir los archivos en conflicto, resolverlos manualmente y luego ejecutar:

```bash
git add .
git commit -m "fix: resolver conflictos con develop"
git push origin feature/nombre-de-tu-rama
```

## Comandos Utiles

Ver historial de commits:

```bash
git log --oneline
```

Ver ramas disponibles:

```bash
git branch -a
```

Ver el remoto configurado:

```bash
git remote -v
```

Descartar cambios de un archivo especifico, solo si estas seguro:

```bash
git checkout -- ruta/del/archivo
```

## Recomendaciones

- Hacer commits pequenos y claros.
- No mezclar muchas funcionalidades en un mismo commit.
- Actualizar tu rama con `develop` antes de abrir Pull Request.
- Revisar siempre `git status` antes de hacer `add`, `commit` o `push`.
- Si tienes dudas con un conflicto, consultar antes de sobrescribir cambios.
