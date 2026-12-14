# Radar Junior

[![CI](https://github.com/francisco-marquez7/radar-junior/actions/workflows/ci.yml/badge.svg)](https://github.com/francisco-marquez7/radar-junior/actions/workflows/ci.yml)

Aplicación web para organizar la búsqueda de empleo tech junior. Pegas el texto de una oferta, la IA extrae sus datos y la aplicación hace seguimiento de la candidatura, muestra qué tecnologías pide el mercado y calcula tu encaje con cada oferta.

> 🚧 En desarrollo · Fase 2 terminada: candidaturas con transiciones de estado, historial por trigger y SQL (índices y vista de mercado).

## Stack

Java 21 · Spring Boot · PostgreSQL + Flyway · Angular · Docker · GitHub Actions

## Cómo ejecutarlo en local

Requisitos: Java 21 y Docker.

```bash
# 1. Arrancar PostgreSQL
docker compose up -d

# 2. Arrancar el backend con el perfil de desarrollo
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Al arrancar, Flyway crea las tablas, carga el catálogo de tecnologías y, en el perfil `dev`, un usuario de prueba.

Para cambiar usuario, contraseña o puerto de la base de datos, copia `.env.example` como `.env` y ajusta los valores.

## API

| Método | Ruta | Descripción |
| --- | --- | --- |
| GET | `/api/empresas` | Lista las empresas del usuario, ordenadas por nombre |
| GET | `/api/empresas/{id}` | Obtiene una empresa |
| POST | `/api/empresas` | Crea una empresa (201) |
| PUT | `/api/empresas/{id}` | Actualiza una empresa |
| DELETE | `/api/empresas/{id}` | Borra una empresa (204) |
| GET | `/api/ofertas` | Lista las ofertas del usuario, de la más reciente a la más antigua |
| GET | `/api/ofertas/{id}` | Obtiene una oferta con sus tecnologías |
| POST | `/api/ofertas` | Crea una oferta (201) |
| PUT | `/api/ofertas/{id}` | Actualiza una oferta, sustituyendo su lista de tecnologías |
| DELETE | `/api/ofertas/{id}` | Borra una oferta (204) |
| GET | `/api/tecnologias` | Lista el catálogo de tecnologías, ordenado por nombre |
| GET | `/api/candidaturas` | Lista las candidaturas del usuario; filtro opcional `?estado=` |
| GET | `/api/candidaturas/{id}` | Obtiene una candidatura |
| POST | `/api/candidaturas` | Crea una candidatura para una oferta (201); estado inicial `GUARDADA` |
| PUT | `/api/candidaturas/{id}` | Actualiza contacto, notas, próximo paso y fechas (no el estado) |
| PATCH | `/api/candidaturas/{id}/estado` | Cambia el estado si la transición está permitida (409 si no) |
| GET | `/api/candidaturas/{id}/historial` | Historial de cambios de estado, en orden |

Documentación interactiva en http://localhost:8080/swagger-ui/index.html

## Estructura de la base de datos

| Migración | Contenido |
| --- | --- |
| `V1__esquema_inicial.sql` | Usuarios, empresas, ofertas, catálogo de tecnologías y alias |
| `V2__catalogo_tecnologias.sql` | 51 tecnologías y sus formas habituales de escribirse |
| `V3__candidaturas.sql` | Candidaturas, historial de estados y trigger que lo rellena |
| `V4__indices_y_vista_mercado.sql` | Índices de búsqueda y vista `v_tecnologias_mas_pedidas` |
| `db/dev/R__usuario_demo.sql` | Usuario de desarrollo (solo perfil `dev`) |

## Decisiones técnicas

- **El esquema lo gestiona Flyway**, no Hibernate (`ddl-auto: validate`).
- **Catálogo de tecnologías con alias:** «Spring Boot», «SpringBoot» y «spring-boot» cuentan como la misma tecnología.
- **Una oferta solo puede apuntar a empresas de su mismo usuario**, garantizado con una clave foránea compuesta.
- **Salarios siempre en bruto anual**, con el texto original guardado aparte.
- **El historial de estados lo escribe un trigger de PostgreSQL**, no la aplicación.
- **Las reglas de transición entre estados están en el enum `EstadoCandidatura`.**
- Desarrollado con Claude Code como asistente de programación. El diseño, la revisión y las decisiones son míos.
