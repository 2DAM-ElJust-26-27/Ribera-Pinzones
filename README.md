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