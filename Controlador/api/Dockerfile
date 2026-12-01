# Construïm amb Gradle i distribuïm només l'aplicació i les dependències.
FROM gradle:9.7.1-jdk21 AS construccio
WORKDIR /workspace/Controlador/api
RUN chown gradle:gradle /workspace/Controlador/api
COPY --chown=gradle:gradle Controlador/api/settings.gradle.kts Controlador/api/build.gradle.kts ./
COPY --chown=gradle:gradle Controlador/api/src/main/java /workspace/Controlador/api/src/main/java
COPY --chown=gradle:gradle Modelo/api/src/main/java /workspace/Modelo/api/src/main/java
COPY --chown=gradle:gradle Vista/api/src/main/java /workspace/Vista/api/src/main/java
USER gradle
RUN gradle --no-daemon installDist

FROM eclipse-temurin:21-jre-jammy
RUN groupadd --system ribera && useradd --system --gid ribera --uid 10001 --create-home ribera
WORKDIR /app
COPY --from=construccio --chown=ribera:ribera /workspace/Controlador/api/build/install/ribera-api/ ./
USER ribera
EXPOSE 8080
ENTRYPOINT ["/app/bin/ribera-api"]
