# Guía de configuración

## Introducción

### Propósito

Este documento detalla los pasos necesarios para clonar ChambApp y levantar en una computadora de desarrollo la base de datos, el backend y el frontend, y para verificar que los tres están integrados.

### Alcance

La guía abarca el entorno completo en local:

| Parte | Tecnología | Carpeta |
|-------|------------|---------|
| Base de datos | PostgreSQL 16, con migraciones de Liquibase | `docker-compose.yml` y `backend/src/main/resources/db/changelog/` |
| Backend | Spring Boot 4.1 con Java 26 y Gradle 9.8 | `backend/` |
| Frontend | Ver [lineamientos del frontend](../05-diseno/lineamientos-frontend.md) | `frontend/` |

La base de datos se puede levantar de dos formas, con los mismos datos de conexión: con Docker (opción A, recomendada) o con PostgreSQL instalado en la computadora (opción B, para equipos donde no se puede usar Docker, como los laboratorios de la universidad).

### Requisitos Previos

| Herramienta | Versión | Para qué |
|-------------|---------|----------|
| Git | 2.40 o superior | Clonar el repositorio |
| JDK | 26 | Compilar y ejecutar el backend |
| IntelliJ IDEA | 2026.1 o superior (Community o Ultimate), con soporte para Java 26 | Abrir y ejecutar el backend |
| Docker Desktop | 4.30 o superior, con WSL 2 en Windows | Opción A de base de datos |
| PostgreSQL | 16 | Opción B de base de datos, solo si no se usa Docker |
| Node.js | 22.12 o superior (también sirve 20.19 o superior) | Frontend |

No hace falta instalar Gradle: el repositorio incluye el *wrapper* (`gradlew` y `gradlew.bat`), que descarga la versión correcta la primera vez. Si `JAVA_HOME` apunta a otra versión de Java, Gradle usa igual el JDK 26 que encuentre instalado, porque el proyecto lo declara como *toolchain*.

Los comandos de esta guía están escritos para PowerShell en Windows. Cuando un comando cambia en Git Bash, macOS o Linux, se indica debajo. La diferencia principal es que ahí se usa `./gradlew` en lugar de `.\gradlew.bat` y `cp` en lugar de `copy`.

## Configuración

### Paso 1: Clonar el proyecto

```powershell
git clone https://github.com/<usuario>/chambapp-if6100.git
cd chambapp-if6100
```

### Paso 2: Crear el archivo de variables de ambiente

Todas las credenciales se leen de variables de ambiente. El repositorio solo incluye el ejemplo `.env.example`; el archivo real `.env` está en `.gitignore` y nunca se sube.

```powershell
copy .env.example .env
```

En Git Bash, macOS o Linux:

```bash
cp .env.example .env
```

Abra `.env` y complete dos valores:

1. Cambie `DB_PASSWORD` por una contraseña propia.
2. Genere el secreto con el que el backend firma los JWT y péguelo en `JWT_SECRET`. Debe ser una cadena Base64 de al menos 64 bytes:

   ```powershell
   [Convert]::ToBase64String([byte[]](1..64 | ForEach-Object { Get-Random -Maximum 256 }))
   ```

   En Git Bash, macOS o Linux:

   ```bash
   openssl rand -base64 64 | tr -d '\n'; echo
   ```

   Copie la línea completa (unos 88 caracteres) y péguela después de `JWT_SECRET=`, sin comillas, sin espacios y en una sola línea. No escriba el secreto a mano: si no es Base64 válido, el backend no arranca.

El resto de valores puede quedar igual:

| Variable | Valor por defecto | Uso |
|----------|-------------------|-----|
| `DB_HOST` | `localhost` | Servidor de PostgreSQL |
| `DB_PORT` | `5432` | Puerto de PostgreSQL en la computadora |
| `DB_NAME` | `chambapp` | Nombre de la base de datos |
| `DB_USER` | `chambapp` | Usuario de la base de datos |
| `DB_PASSWORD` | `cambie-esta-clave` | Contraseña del usuario |
| `JWT_SECRET` | (vacío) | Secreto para firmar los JWT de las rutas `/api/private/**` |
| `ADMIN_PASSWORD_HASH` | Hash BCrypt de la contraseña de demostración `Admin2026!` | Contraseña de la cuenta de administrador que crea Liquibase la primera vez |
| `JWT_EXPIRATION` | `18000000` (5 horas), comentada | Duración de la sesión en milisegundos; solo se descomenta para cambiarla |
| `LIQUIBASE_CONTEXTS` | `default,demo`, comentada | Qué datos iniciales se cargan. Con `default` se omiten las cuentas y solicitudes de demostración del paso 8 |
| `BACKEND_PORT` | `8080` | Puerto del backend |
| `FRONTEND_URL` | `http://localhost:5173` | Origen del frontend que el backend acepta (CORS) |

El mismo `.env` lo leen Docker Compose y el backend, así que los datos de conexión se definen en un solo lugar.

`ADMIN_PASSWORD_HASH` se deja tal cual, sin comillas. Como el hash tiene signos `$`, Docker Compose muestra avisos como `The "m7XTG..." variable is not set`. Son inofensivos: el contenedor de la base no usa esa variable, y el backend lee el valor completo. No se deben agregar comillas ni duplicar los `$`, porque el backend leería el hash con esos caracteres y el inicio de sesión del administrador fallaría.

### Paso 3, opción A: Levantar la base de datos con Docker

1. Abra Docker Desktop y espere a que indique que está en ejecución.
2. Desde la raíz del repositorio, ejecute:

   ```powershell
   docker compose up -d
   ```

   La primera vez descarga la imagen oficial `postgres:16`. El contenedor se llama `chambapp-db` y guarda los datos en el volumen `chambapp-datos`, por lo que no se pierden al detenerlo.

3. Verifique que el contenedor quedó en estado `healthy`:

   ```powershell
   docker compose ps
   ```

Para detener la base de datos se usa `docker compose stop`, y para volver a levantarla, `docker compose up -d`.

### Paso 3, opción B: Usar PostgreSQL instalado localmente

1. Descargue e instale PostgreSQL 16 desde [postgresql.org/download](https://www.postgresql.org/download/). Durante la instalación, anote la contraseña del usuario `postgres` y deje el puerto 5432.
2. Abra **SQL Shell (psql)** o una terminal con `psql`, conéctese como `postgres` y cree el usuario y la base de datos con los valores de su `.env`:

   ```sql
   CREATE USER chambapp WITH PASSWORD 'cambie-esta-clave';
   CREATE DATABASE chambapp OWNER chambapp;
   ```

No se crean tablas a mano: las crea Liquibase cuando arranca el backend.

### Paso 4: Levantar el backend

El backend aplica los *changesets* de Liquibase al arrancar. La primera vez crea todas las tablas y carga los datos iniciales: las tres categorías, las provincias y cantones, la cuenta de administrador y los datos de demostración del paso 8.

**Desde IntelliJ IDEA:**

1. Seleccione `File` > `Open` y abra la carpeta `backend/`.
2. Espere a que IntelliJ importe el proyecto Gradle y descargue las dependencias.
3. Verifique en `File` > `Project Structure` > `Project` que el SDK sea Java 26.
4. Abra `src/main/java/cr/ac/ucr/chambapp/ChambAppApplication.java` y haga clic en el botón de ejecución.

**Desde la terminal:**

```powershell
cd backend
.\gradlew.bat bootRun
```

En Git Bash, macOS o Linux:

```bash
cd backend
./gradlew bootRun
```

En ambos casos el backend toma los valores del `.env` de la raíz del repositorio. En la consola deben aparecer los *changesets* de Liquibase ejecutados, el resumen `UPDATE SUMMARY` con `Previously run: 0` la primera vez y, al final, `Started ChambAppApplication`.

### Paso 5: Verificar el backend

Abra en el navegador [http://localhost:8080/api/public/health](http://localhost:8080/api/public/health). La respuesta debe ser:

```json
{
  "status": "OK",
  "activeCategories": 3,
  "timestamp": "2026-10-21T08:00:00.000-06:00"
}
```

`activeCategories` en 3 confirma que el backend llegó a la base de datos y que la migración inicial se aplicó.

Para comprobar que las rutas privadas están protegidas, abra [http://localhost:8080/api/private/prueba](http://localhost:8080/api/private/prueba). Sin un JWT, la respuesta debe ser `401` con el mensaje "No autorizado".

Para revisar la base de datos directamente con la opción A:

```powershell
docker exec -it chambapp-db psql -U chambapp -d chambapp -c "SELECT name, min_fee, max_fee, commission_percentage FROM service_categories;"
docker exec -it chambapp-db psql -U chambapp -d chambapp -c "SELECT id, author, filename FROM databasechangelog;"
```

Con la opción B, se ejecuta la misma consulta desde `psql` o pgAdmin.

### Paso 6: Levantar el frontend

Con el backend corriendo (paso 5), en otra terminal desde la raíz del repositorio:

```powershell
cd frontend
copy .env.example .env.local
npm install
npm run dev
```

En Git Bash, macOS o Linux:

```bash
cd frontend
cp .env.example .env.local
npm install
npm run dev
```

`VITE_API_URL`, en `.env.local`, indica dónde está el backend. Si el backend corre en otro puerto, cámbielo ahí y reinicie `npm run dev`.

El frontend corre siempre en el puerto 5173, porque es el único origen que el backend acepta por CORS (`FRONTEND_URL`). Si ese puerto está ocupado, `npm run dev` se detiene con un error en lugar de usar otro puerto.

Abra [http://localhost:5173](http://localhost:5173). La página debe mostrar "Estado del backend: OK" y "Categorías activas: 3", que es la respuesta de `GET /api/public/health`. Eso confirma que el frontend llega al backend y el backend a la base de datos. Si se detiene el backend y se recarga la página, debe mostrar "No se pudo conectar con el servidor".

Para verificar los tipos y las convenciones del frontend:

```bash
npm run build
npm run lint
```

Ambos deben terminar sin errores.

### Paso 7: Verificar el backend completo

```powershell
cd backend
.\gradlew.bat build
```

En Git Bash, macOS o Linux:

```bash
cd backend
./gradlew build
```

Este comando corre Checkstyle, las pruebas unitarias de los *handlers* y las pruebas de arquitectura con ArchUnit. Debe terminar con `BUILD SUCCESSFUL`, y es la condición para fusionar cualquier PR.

### Paso 8: Probar con las cuentas de demostración

Los *changesets* crean estas cuentas, que existen solo para la demostración:

| Rol | Correo | Contraseña |
|-----|--------|------------|
| Cliente | `andrea.chaves@correo.cr` | `Cliente2026!` |
| Prestador de servicio | `jorge.brenes@correo.cr` | `Jorge3244Chamba!` |
| Administrador | `admin@chambapp.cr` | `Admin2026!` |

También crean una solicitud pendiente de Andrea en Paraíso, con una respuesta de Jorge, para probar el flujo de punta a punta:

1. Inicie sesión como Andrea en [http://localhost:5173/login](http://localhost:5173/login), abra "Mis solicitudes", entre a "Ver respuestas" y contrate a Jorge.
2. En otro navegador, o en una ventana privada, inicie sesión como Jorge y abra el seguimiento del servicio.
3. Jorge registra «En camino», «En ejecución» y «Completado». La pantalla de Andrea se actualiza en menos de 5 segundos y muestra un aviso con cada cambio.

Se usan dos navegadores porque la sesión se guarda en el navegador: dos cuentas en la misma ventana se reemplazan entre sí.

Para volver a los datos iniciales de la demostración se borra el volumen y se reinicia el backend:

```powershell
docker compose down -v
docker compose up -d
```

Después hay que cerrar sesión e iniciarla de nuevo, porque las cuentas se crean otra vez con identificadores nuevos.

## Problemas frecuentes

| Síntoma | Causa | Solución |
|---------|-------|----------|
| `docker compose up` falla con `port is already allocated` o el backend se conecta a otra base de datos | Hay un PostgreSQL instalado localmente usando el puerto 5432 | Cambie `DB_PORT=5433` en `.env` y ejecute de nuevo `docker compose up -d` |
| El instalador de Docker Desktop dice que falta *Virtual Machine Platform* | Esa función de Windows no está activa y la instalación por usuario no la puede activar | Abra PowerShell como administrador, ejecute `wsl --install`, reinicie la computadora y vuelva a ejecutar el instalador |
| Docker Desktop no inicia en Windows | WSL 2 o la virtualización no están habilitados | Ejecute `wsl --install` como administrador y verifique que la virtualización esté activa en la BIOS. Si no es posible, use la opción B |
| `password authentication failed for user "chambapp"` | Se cambió `DB_PASSWORD` después de crear el volumen; PostgreSQL conserva la contraseña con que se creó | Ejecute `docker compose down -v` para borrar el volumen y luego `docker compose up -d`. Se pierden los datos locales |
| `Could not resolve placeholder 'DB_PASSWORD'` o `'JWT_SECRET'` | El backend no encontró el `.env` o falta esa variable | Verifique que `.env` exista en la raíz del repositorio, que tenga la variable y que el backend se ejecute desde la carpeta `backend/` |
| `JWT_SECRET debe tener al menos 64 bytes codificados en Base64`, `Illegal base64 character` o `Input byte array has incorrect ending byte` al arrancar el backend | `JWT_SECRET` es muy corto o no es Base64 válido: se escribió a mano, quedó cortado o tiene comillas o espacios | Genérelo de nuevo con el comando del paso 2 y péguelo completo en una sola línea |
| `copy: command not found` | Se está usando Git Bash, donde el comando es otro | Use `cp .env.example .env` y `./gradlew` en lugar de `.\gradlew.bat` |
| `gradlew build` falla con mensajes de Checkstyle | El código no cumple las convenciones de los [lineamientos del backend](../05-diseno/lineamientos-backend.md) | Corrija la línea indicada; las violaciones no se suprimen |
| `Validation Failed: 1 changesets check sum` | Se modificó un *changeset* que ya estaba aplicado | Nunca se editan *changesets* aplicados: se crea uno nuevo en `db.changelog-master.xml`. En local, se puede reiniciar con `docker compose down -v` |
| `Cannot find a Java installation matching languageVersion=26` | No hay un JDK 26 instalado | Instale el JDK 26 (por ejemplo, desde `File` > `Project Structure` > `SDKs` > `Download JDK` en IntelliJ) y configúrelo en `Project Structure` |
| `Failed to clean up stale outputs` o `Unable to delete directory ...\build` | La carpeta del repositorio está dentro de OneDrive, que bloquea los archivos de `build/` mientras se sincronizan | Ejecute `.\gradlew.bat --stop`, borre `backend/build/` y vuelva a compilar. La solución definitiva es clonar el repositorio fuera de OneDrive, por ejemplo en `C:\dev\` |
| El navegador muestra un error de CORS al llamar al backend desde el frontend | El frontend corre en un origen distinto de `FRONTEND_URL` | Ajuste `FRONTEND_URL` en `.env` al origen exacto del frontend y reinicie el backend |
| Avisos `The "..." variable is not set. Defaulting to a blank string` al ejecutar `docker compose` | Docker Compose interpreta los `$` del hash de `ADMIN_PASSWORD_HASH` | Son inofensivos. No agregue comillas ni duplique los `$`: el backend dejaría de leer bien el hash |
| Después de `docker compose down -v`, las pantallas privadas muestran errores o "El servicio no existe o no tiene acceso a él" | La sesión del navegador tiene el identificador de una cuenta que ya no existe | Use "Cerrar sesión" e inicie sesión de nuevo |
| La página muestra "No se pudo conectar con el servidor" | El backend no está corriendo o `VITE_API_URL` apunta a otro puerto | Levante el backend (paso 4) y revise `VITE_API_URL` en `frontend/.env.local`; después reinicie `npm run dev` |
| `npm run dev` falla con `Port 5173 is already in use` | Otro proceso, por ejemplo otro `npm run dev`, ya usa el puerto | Cierre ese proceso. No cambie el puerto: el backend solo acepta `http://localhost:5173` por CORS |
| `npm run dev` o `npm install` fallan con un error sobre la versión de Node | La versión de Node.js es anterior a la requerida por Vite | Instale Node.js 22.12 o superior y ejecute de nuevo `npm install` |
