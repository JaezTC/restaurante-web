# Restaurante Web — Registro de Pedidos y Facturación

Evaluación Final de Construcción de Software (ASUC00947). Versión web de los módulos construidos en el PA03.
Java 17 (servidor HTTP del JDK), HTML/CSS/JavaScript, H2, Maven, JUnit 5, JaCoCo, PMD y Docker.

## Ejecutar sin Docker
Requiere JDK 17+ y Maven 3.9+.

```powershell
mvn clean verify
java -jar target/restaurante-web.jar
```

Abrir http://localhost:8080

## Ejecutar con Docker

```powershell
docker build -t restaurante-web .
docker run --rm -p 8080:8080 -v restaurante-datos:/app/datos restaurante-web
```

## Ramas
- `main`: versiones entregables (etiqueta `v1.0.0`).
- `develop`: integración. El trabajo se hace en ramas `feature/*`.

Pruebas documentadas: [docs/PRUEBAS.md](docs/PRUEBAS.md)
