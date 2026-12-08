[![CI](https://github.com/Yareaj/Prestamos-GrupoLuna/actions/workflows/ci.yml/badge.svg)](https://github.com/Yareaj/Prestamos-GrupoLuna/actions/workflows/ci.yml)

# Prestamos-GrupoLuna

Laboratorios 6 y 7 — Testing y CI/CD · Ingeniería de Software II (2016702) · UNAL Bogotá · 2026-II

Dominio: préstamo de equipos del laboratorio (continuación del Laboratorio 4).

## Stack

| # | Pieza | Herramienta | Versión |
|---|-------|-------------|---------|
| 1 | Framework de pruebas | JUnit 5 (Jupiter) | 5.11.3 |
| 2 | Librería de dobles (mocks) | Mockito (`mockito-core` + `mockito-junit-jupiter`) | 5.14.2 |
| 3 | Cliente HTTP + conversión JSON | `java.net.http.HttpClient` (JDK) + Gson | JDK 17+ / 2.11.0 |
| 4 | Servidor HTTP de prueba local | OkHttp MockWebServer | 4.12.0 |
| 5 | Cobertura | JaCoCo (`jacoco-maven-plugin`) | 0.8.12 |

Lenguaje: Java 17+ · Construcción: Maven 3.9+

## Estructura

```
Prestamos-GrupoLuna/
├── pom.xml
├── README.md
└── src/
    ├── main/java/co/edu/unal/seii/prestamos/
    │   ├── domain/   # entidades, reglas, contratos y casos de uso
    │   └── data/     # adaptadores (API HTTP de equipos)
    └── test/java/co/edu/unal/seii/prestamos/
        ├── domain/   # pruebas unitarias y TDD
        └── data/     # pruebas de integración con MockWebServer
```

## Comandos

Requisitos: JDK 17 o superior y Maven en el `PATH` (`java -version`, `mvn -v`).

**Comando único de pruebas** (el mismo que ejecuta el pipeline):

```bash
mvn -B verify
```

Compila, ejecuta todas las pruebas y genera el reporte de cobertura.

| Acción | Comando |
|--------|---------|
| Todas las pruebas + cobertura (comando único) | `mvn -B verify` |
| Solo las pruebas | `mvn test` |
| Ejecutar una clase de pruebas | `mvn test -Dtest=PrestamoTest` |
| Ejecutar un solo método | `mvn test -Dtest=PrestamoTest#renovar_porSegundaVez_lanzaError` |
| Abrir el reporte HTML | `target/site/jacoco/index.html` |
| Limpiar | `mvn clean` |

El reporte de JaCoCo muestra la cobertura de líneas y ramas por paquete (`domain` y `data`).

## Integración continua

Cada `push` a `main` y cada pull request ejecutan `mvn -B verify` en GitHub Actions
(`.github/workflows/ci.yml`). Las versiones se publican creando una etiqueta `v*`
(`.github/workflows/release.yml`).
