# Radar Junior

API en Java 21 + Spring Boot 4 + PostgreSQL + Flyway para organizar la búsqueda de empleo junior.

## Reglas

- Código, comentarios, nombres de clases y métodos, y documentación en español.
- Prioridad absoluta: la solución más sencilla que funcione. Nada de abstracciones,
  patrones ni clases "por si acaso". Si dudas entre dos opciones, la más simple.
- Paquetes por funcionalidad: `es.radarjunior.empresa`, `.oferta`, `.tecnologia`, `.comun`.
  No paquetes por capa.
- DTOs como `record`. Las entidades JPA nunca salen de los controladores.
- El esquema lo gestiona Flyway; Hibernate en `ddl-auto: validate`.
  Nunca modificar una migración ya aplicada: crear una nueva.
- Hasta la fase 3 no hay login: el usuario actual se obtiene de una interfaz
  `UsuarioActual` con el método `id()`, que de momento devuelve el usuario demo.

## Convenciones

- Errores con `ResponseStatusException`; `spring.mvc.problemdetails.enabled` los devuelve como `ProblemDetail`. Sin `@RestControllerAdvice` salvo que haga falta.
- Respuestas como `record` con un método estático `de(Entidad)`. Valores por defecto de la petición (p. ej., lista `null` → `List.of()`) en el constructor compacto del `record`.
- Servicios con `@Transactional` y `readOnly` en las lecturas. Búsquedas siempre por id + `usuarioId` (recurso ajeno = 404).
- Al actualizar no se llama a `save`: basta el dirty checking.
- Comprobaciones de existencia con `existsBy...`, sin cargar la entidad.
- Ids de otras tablas como `Long`, sin relaciones JPA entre agregados.
- Tests de API: integración con MockMvc + Testcontainers, `@ActiveProfiles("dev")` y `@Transactional`.
- En los tests de crear y actualizar, `flush()` + `clear()` del `EntityManager` y volver a leer con GET.
- Los ids de tecnologías en los tests se buscan por nombre, nunca a mano.
- Si crear y actualizar aceptan campos distintos, cada uno tiene su propio record de petición.
- Las entidades que solo escribe la BD (p. ej., `HistorialEstado`) llevan `@Immutable`.
- La lógica pura (p. ej., las transiciones de estado) se prueba con tests unitarios sin Spring.
- Los datos previos de un test que no son su objeto se crean con el repositorio, no con la API.

## Cómo arrancar

Requisitos: JDK 21 (con `JAVA_HOME` apuntando a él) y Docker Desktop en marcha.

```
docker compose up -d
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

## Antes de dar una tarea por terminada

`./mvnw test` tiene que pasar.

## Git

Nunca ejecutes `git init`, `git commit` ni `git push`: los commits los hace Francisco.
Al terminar una tarea, propón solo el mensaje del commit.
