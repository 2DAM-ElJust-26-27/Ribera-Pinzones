# Proyecto Ribera Pinzones

El código de la aplicación se organiza por capas MVC:

- `Modelo/`: modelos y persistencia.
- `Vista/`: cliente Flutter y vistas HTTP del API.
- `Controlador/`: controladores, servicios, procesos de importación y configuración de compilación/despliegue.
- `Controlador/api/`: proyecto Gradle, Dockerfile, Docker Compose del API y scripts SQL.
- `Controlador/conversor_dades/`: proyecto Gradle del importador y sus datos de entrada.
- `.vscode/`: configuración del espacio de trabajo de VS Code, mantenida en la raíz.

## Ejecutar y probar

- Flutter: desde `Vista/app_flutter`, ejecutar `flutter pub get` y `flutter test`.
- API y PostgreSQL: desde `Controlador/api`, copiar `.env.example` a `.env` y ejecutar `docker compose up --build`.
- Importador: desde `Controlador/conversor_dades`, ejecutar `.\gradlew.bat :app:run`.