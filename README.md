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

Al ejecutar `org.connectantribera.Main` directamente desde VS Code, la aplicación
carga `Controlador/api/.env` respecto al directorio de trabajo, que debe ser la
raíz del repositorio. Las variables definidas en el entorno del sistema tienen
prioridad sobre las del archivo. Para la conexión local, si `AD_DB_URL` no está
definida, la URL JDBC se construye con
`POSTGRES_DB` y `POSTGRES_PORT` (por defecto, `5432`); las credenciales se leen
de `AD_DB_USER`/`AD_DB_PASSWORD` o, como alternativa,
`POSTGRES_USER`/`POSTGRES_PASSWORD`. `API_PORT` es opcional y usa `8080` si no
está definido.

El `.env` pasado a Docker Compose también se usa para interpolar variables del
`compose.yml`, que configura la URL interna de PostgreSQL para la API dentro del
contenedor. El importador de datos lee la misma configuración y se conecta a
PostgreSQL en `localhost`, usando `POSTGRES_PORT` en lugar de la URL interna de
la API.