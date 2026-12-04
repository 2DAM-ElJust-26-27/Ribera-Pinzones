# Proyecto Ribera Pinzones

El código de la aplicación se organiza por capas MVC:

- `Modelo/`: modelos y persistencia.
- `Vista/`: cliente Flutter y vistas HTTP del API.
- `Controlador/`: controladores, servicios y configuración de compilación/despliegue.
- `Controlador/api/`: proyecto Gradle, Dockerfile y Docker Compose del API.
- `Controlador/postgres/`: scripts SQL de inicialización de PostgreSQL.
- `conversor_dades/`: proyecto Gradle del importador.
- `Controlador/dades/`: datos de entrada utilizados por el importador.
- `.vscode/`: configuración del espacio de trabajo de VS Code, mantenida en la raíz.

## Ejecutar y probar

- Flutter: desde `Vista/app_flutter`, ejecutar `flutter pub get` y `flutter test`.
- API y PostgreSQL: desde `Controlador/api`, ejecutar `Copy-Item .env.example ..\.env` y `docker compose --env-file ..\.env up --build`.
- Importador: desde `conversor_dades`, ejecutar `.\gradlew.bat :app:run`.

Al ejecutar `org.connectantribera.Main` directamente desde VS Code, la API carga
el `.env` del directorio actual, `Controlador/.env` o `Controlador/api/.env`.
También se puede indicar una ruta concreta mediante `APP_ENV_FILE`. Las variables
definidas en el entorno del sistema tienen prioridad sobre las del archivo. Para
la ejecución local, la conexión JDBC se deriva de `POSTGRES_DB`, `POSTGRES_USER`,
`POSTGRES_PASSWORD` y `POSTGRES_PORT` (por defecto, `5432`); Compose configura su
propia URL interna para la API dentro de Docker.
El importador de datos usa `POSTGRES_PORT` para conectarse a PostgreSQL en
`localhost`, sin tomar la URL interna `AD_DB_URL` de la API.