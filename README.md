# Radar Junior

Aplicación web para organizar la búsqueda de empleo tech junior. Pegas el texto de una oferta, la IA extrae sus datos y la aplicación hace seguimiento de la candidatura, muestra qué tecnologías pide el mercado y calcula tu encaje con cada oferta.

> 🚧 En desarrollo · Fase 1 terminada: API de empresas, ofertas y catálogo de tecnologías.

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

## Estructura de la base de datos

| Migración | Contenido |
| --- | --- |
| `V1__esquema_inicial.sql` | Usuarios, empresas, ofertas, catálogo de tecnologías y alias |
| `V2__catalogo_tecnologias.sql` | 51 tecnologías y sus formas habituales de escribirse |
| `db/dev/R__usuario_demo.sql` | Usuario de desarrollo (solo perfil `dev`) |

## Decisiones técnicas

- **El esquema lo gestiona Flyway**, no Hibernate (`ddl-auto: validate`).
- **Catálogo de tecnologías con alias:** «Spring Boot», «SpringBoot» y «spring-boot» cuentan como la misma tecnología.
- **Una oferta solo puede apuntar a empresas de su mismo usuario**, garantizado con una clave foránea compuesta.
- **Salarios siempre en bruto anual**, con el texto original guardado aparte.
