# Etapa 1: compila y ejecuta las pruebas (si una falla, no se genera la imagen)
FROM maven:3.9-eclipse-temurin-17 AS construccion
WORKDIR /src
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B clean verify

# Etapa 2: imagen final solo con el JRE y la aplicación, sin usuario root
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=construccion /src/target/restaurante-web.jar app.jar
RUN useradd --system app && mkdir datos && chown app datos
USER app
ENV HOST=0.0.0.0 PORT=8080 TZ=America/Lima
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
