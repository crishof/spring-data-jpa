# Spring Data JPA

![Java](https://img.shields.io/badge/Java-25-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.0-brightgreen)
![Hibernate](https://img.shields.io/badge/Hibernate-7.x-59666C)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue)
![Maven](https://img.shields.io/badge/Maven-3.9-red)

Proyecto académico (nº 06 de la serie) centrado en **Spring Data JPA**: jerarquía de
repositorios, derived queries, `@Query` (JPQL y nativo), paginación con `Page`/`Slice`,
`Specification`, proyecciones (interface / class / dynamic), repositorios custom con
Criteria API, `@Lock` pesimista y `@Transactional` (propagación e isolation).

---

## 1. ¿Qué es Spring Data JPA?

**JPA** es la especificación de persistencia de Java; **Hibernate** es su implementación.
Con JPA/Hibernate "puro" escribes tú mismo el `EntityManager`, las queries y las
implementaciones de tus DAOs.

**Spring Data JPA** es una **capa de abstracción sobre JPA**: defines una *interface* de
repositorio y Spring **genera la implementación en runtime**. A partir del nombre del método
(`findByEmailAndActive`) deriva el JPQL, integra paginación y ordenamiento, ejecuta
`Specification` dinámicas y mapea proyecciones — sin que escribas una sola línea de SQL.

> En resumen: **JPA/Hibernate** = *cómo* se persiste. **Spring Data JPA** = *cuánto boilerplate te ahorras* encima.

---

## 2. Tecnologías

| Tecnología      | Versión | Uso                                             |
|-----------------|---------|-------------------------------------------------|
| Java            | 25      | Lenguaje (records, text blocks, pattern switch) |
| Spring Boot     | 4.1.0   | Framework base                                  |
| Hibernate ORM   | 7.x     | Implementación JPA                              |
| Jakarta JPA     | 3.2     | Especificación de persistencia                  |
| PostgreSQL      | 16      | Base de datos de producción                     |
| Flyway          | (BOM)   | Migraciones versionadas                         |
| H2              | (BOM)   | Base de datos en memoria para tests             |
| JUnit 5 + Mockito + AssertJ | (BOM) | Testing                             |

---

## 3. Estructura del proyecto

```
src/main/java/com/crishof/datajpa/
├── SpringDataJpaApplication.java
├── config/           JpaAuditingConfig (@EnableJpaAuditing separado), DataInitializer
├── entity/           Employee, Department, Project, Skill, EmployeeSkill (@Embeddable)
├── enums/            EmployeeLevel, ProjectStatus, SkillCategory, SkillProficiency
├── repository/       EmployeeRepository (todas las features), Custom + CustomImpl, resto
├── specification/    EmployeeSpecification (métodos estáticos), EmployeeFilter (record)
├── dto/
│   ├── projection/   interface-based (Summary, DepartmentStats, Name) + impl manual
│   ├── response/     EmployeeDto, EmployeeSummaryDto (record), PagedResponseDto<T>
│   └── request/      EmployeeRequest, EmployeeFilterRequest
├── service/          EmployeeService + impl (@Transactional) + demo/ (5 servicios)
├── controller/       EmployeeController + demo/ (query-methods, pagination, projections, specs)
└── exception/        GlobalExceptionHandler (ProblemDetail RFC 7807)

src/main/resources/
├── application.yml           PostgreSQL + Hibernate validate + Flyway
└── db/migration/             V1__create_schema.sql, V2__seed_data.sql
```

---

## 4. Conceptos cubiertos

| Concepto                       | Clase / Interface                         | Descripción                                             |
|--------------------------------|-------------------------------------------|---------------------------------------------------------|
| `CrudRepository`               | (base de `JpaRepository`)                 | save, findById, delete, count, existsById               |
| `PagingAndSortingRepository`   | (base de `JpaRepository`)                 | findAll(Pageable), findAll(Sort)                        |
| `JpaRepository`                | `EmployeeRepository`                      | flush, saveAndFlush, batch, getReferenceById            |
| `JpaSpecificationExecutor`     | `EmployeeRepository`                      | findAll/one/count(Specification)                        |
| Derived Queries                | `EmployeeRepository`                      | JPQL generado desde el nombre del método                |
| `@Query` JPQL                  | `searchByNameAndFilters`                  | JPQL explícito con parámetros nombrados                 |
| `@Query` nativeQuery           | `findHiredBetween`                        | SQL puro cuando JPQL no basta                           |
| `@Modifying`                   | `applyDepartmentSalaryIncrease`           | UPDATE/DELETE en batch + `clearAutomatically`           |
| `Page<T>`                      | `PaginationDemoService`                   | paginación con COUNT total                              |
| `Slice<T>`                     | `PaginationDemoService`                   | paginación sin COUNT (scroll infinito)                  |
| `Sort` / `PageRequest`         | `PaginationDemoService`                   | ordenamiento simple, compuesto y dinámico               |
| `Specification<T>`             | `EmployeeSpecification`                   | filtros dinámicos componibles con `.and()`/`.or()`      |
| Interface-based projection     | `EmployeeSummaryProjection`               | proxy generado por Spring (getters → alias)             |
| Class-based projection         | `EmployeeSummaryDto` (record)             | constructor expression `new ...(...)` en JPQL           |
| Dynamic projections            | `<T> findById(Long, Class<T>)`            | misma query, tipo de retorno parametrizado              |
| `@Lock` PESSIMISTIC            | `findByIdForUpdate`                       | SELECT ... FOR UPDATE / FOR SHARE                       |
| `@Transactional` propagación   | `TransactionalDemoService`                | REQUIRED, REQUIRES_NEW, NEVER, SUPPORTS, ...            |
| `@Transactional` isolation     | `TransactionalDemoService`                | READ_COMMITTED, SERIALIZABLE, readOnly, timeout         |
| Auditing                       | `JpaAuditingConfig`                       | @CreatedBy/@LastModifiedBy vía `AuditorAware`           |
| Custom repository              | `EmployeeRepositoryCustomImpl`            | Criteria API + Streams + window function nativa         |

---

## 5. Derived query keywords

| Keyword          | JPQL generado         | Ejemplo                                 |
|------------------|-----------------------|-----------------------------------------|
| `Is` / `Equals`  | `=`                   | `findByEmail`                           |
| `Not`            | `!=`                  | `findByActiveNot`                       |
| `Like`           | `LIKE`                | `findByNameLike`                        |
| `Containing`     | `LIKE %param%`        | `findByFirstNameContainingIgnoreCase`   |
| `StartingWith`   | `LIKE param%`         | `findByLastNameStartingWith`            |
| `GreaterThan`    | `>`                   | `findBySalaryGreaterThan`               |
| `LessThanEqual`  | `<=`                  | `findBySalaryLessThanEqual`             |
| `Between`        | `BETWEEN`             | `findBySalaryBetween`                   |
| `In`             | `IN (...)`            | `findByLevelIn`                         |
| `IsNull`         | `IS NULL`             | `findByDepartmentIsNull`                |
| `True` / `False` | `= true` / `= false`  | `findByActive`                          |
| `After` / `Before` | `>` / `<` (fechas)  | `findByHireDateAfter`                   |
| `Top` / `First`  | `LIMIT`               | `findTop5ByOrderBySalaryDesc`           |
| `Distinct`       | `SELECT DISTINCT`     | `findDistinctByLevelIn`                 |
| `OrderBy`        | `ORDER BY`            | `findFirstByOrderBySalaryDesc`          |

---

## 6. Tipos de propagación `@Transactional`

| Tipo            | Si hay transacción  | Si no hay transacción | Caso de uso                         |
|-----------------|---------------------|-----------------------|-------------------------------------|
| `REQUIRED`      | Se une a ella       | Crea una nueva        | Default: la mayoría de métodos      |
| `REQUIRES_NEW`  | Suspende + nueva    | Crea una nueva        | Audit log independiente             |
| `NEVER`         | Lanza excepción     | Ejecuta sin tx        | Validar ausencia de transacción     |
| `SUPPORTS`      | Se une a ella       | Ejecuta sin tx        | Read-only flexible                  |
| `NOT_SUPPORTED` | Suspende + sin tx   | Ejecuta sin tx        | Operaciones largas / llamadas HTTP  |
| `MANDATORY`     | Se une a ella       | Lanza excepción       | Sub-operaciones obligatorias        |

**Isolation levels** (PostgreSQL default = `READ_COMMITTED`):
`READ_UNCOMMITTED` (dirty reads) · `READ_COMMITTED` (sin dirty reads) ·
`REPEATABLE_READ` (sin non-repeatable reads) · `SERIALIZABLE` (máxima consistencia).

---

## 7. `Page<T>` vs `Slice<T>`

| Aspecto              | `Page<T>`                          | `Slice<T>`                         |
|----------------------|------------------------------------|------------------------------------|
| Query COUNT extra    | Sí (`SELECT COUNT(*)`)             | No                                 |
| Conoce total         | `getTotalElements` / `getTotalPages` | No                              |
| Sabe si hay siguiente| Sí                                 | Sí (`hasNext`)                     |
| Coste                | Mayor (2 queries)                  | Menor (1 query)                    |
| Cuándo usarlo        | Barra de paginación "1 de 10"      | Scroll infinito / "cargar más"     |

---

## 8. Cómo ejecutar

```bash
# 1. Levantar PostgreSQL
docker compose up -d

# 2. Ejecutar la aplicación (Flyway aplica V1 y V2 automáticamente)
./mvnw spring-boot:run

# 3. Ejecutar los tests (usan H2 en memoria, no requieren Docker)
./mvnw test
```

### Endpoints de ejemplo

```bash
# CRUD + paginación
curl "http://localhost:8080/api/v1/employees?page=0&size=5&sortBy=salary&sortDir=desc"
curl "http://localhost:8080/api/v1/employees/1"

# Búsqueda dinámica (Specification + proyección)
curl "http://localhost:8080/api/v1/employees/search?minSalary=70000&remote=true"

# Demos por feature
curl "http://localhost:8080/api/demo/pagination/page?page=0&size=3"
curl "http://localhost:8080/api/demo/pagination/slice?level=SENIOR&size=3"
curl "http://localhost:8080/api/demo/query-methods/department-stats"
curl "http://localhost:8080/api/demo/query-methods/salary-stats"
curl "http://localhost:8080/api/demo/projections/interface"
curl "http://localhost:8080/api/demo/specifications/search?minSalary=80000&remote=true"
```

---

## 9. Notas de compatibilidad Spring Boot 4

Spring Boot 4 **modularizó** muchas autoconfiguraciones que antes venían en los starters.
Correcciones aplicadas y confirmadas en este proyecto:

- **`@EnableJpaAuditing` en clase separada** (`JpaAuditingConfig`), importada en los tests
  con `@Import(...)`: el slice `@DataJpaTest` no carga la clase principal.
- **`spring-boot-flyway`**: necesario además de `flyway-core` y `flyway-database-postgresql`
  para que la autoconfiguración de Flyway se ejecute al arrancar.
- **`spring-boot-data-jpa-test`**: necesario para el slice `@DataJpaTest`, que ahora vive en
  `org.springframework.boot.data.jpa.test.autoconfigure`.
- **`TestEntityManager`** ahora en `org.springframework.boot.jpa.test.autoconfigure`.
- **Jackson 3 sin módulo Hibernate estable**: `@JsonIgnore` en todas las relaciones
  bidireccionales; las respuestas REST usan **DTOs/proyecciones**, nunca entidades con
  relaciones LAZY.

---

## 10. Serie de proyectos

| #  | Proyecto | Descripción |
|----|----------|-------------|
| 01 | [java-oop-fundamentals](https://github.com/crishof/java-oop-fundamentals) | POO, generics, records, sealed classes, patrones |
| 02 | [java-collections-streams](https://github.com/crishof/java-collections-streams) | Collections Framework y Streams API |
| 03 | [spring-core-ioc](https://github.com/crishof/spring-core-ioc) | Spring Core, IoC, DI y AOP |
| 04 | [spring-rest-api](https://github.com/crishof/spring-rest-api) | REST API con Spring MVC y OpenAPI |
| 05 | [spring-jpa-hibernate](https://github.com/crishof/spring-jpa-hibernate) | JPA, Hibernate, relaciones y caché |
| 06 | [spring-data-jpa](https://github.com/crishof/spring-data-jpa) ← *este proyecto* | Spring Data JPA, paginación y specs |
| 07 | [spring-security-jwt](https://github.com/crishof/spring-security-jwt) | Spring Security, JWT y OAuth2 |
| 08 | [spring-testing](https://github.com/crishof/spring-testing) | Testing profesional con JUnit y Testcontainers |
| 09 | [spring-async](https://github.com/crishof/spring-async) | @Async, CompletableFuture y Scheduling |
| 10 | [spring-rabbitmq](https://github.com/crishof/spring-rabbitmq) | Mensajería con RabbitMQ y AMQP |
| 11 | [spring-kafka](https://github.com/crishof/spring-kafka) | Event streaming con Apache Kafka |
| 12 | [spring-docker](https://github.com/crishof/spring-docker) | Containerización con Docker y Compose |
| 13 | [spring-cicd](https://github.com/crishof/spring-cicd) | CI/CD con GitHub Actions |
| 14 | [ecommerce-layered-architecture](https://github.com/crishof/ecommerce-layered-architecture) | Monolito en capas (N-Tier) |
| 15 | [ecommerce-modular-monolith](https://github.com/crishof/ecommerce-modular-monolith) | Monolito modular por dominios |
| 16 | [ecommerce-hexagonal](https://github.com/crishof/ecommerce-hexagonal) | Arquitectura hexagonal (Ports & Adapters) |
| 17 | [ecommerce-clean-architecture](https://github.com/crishof/ecommerce-clean-architecture) | Clean Architecture (Uncle Bob) |
| 18 | [ecommerce-cqrs-event-sourcing](https://github.com/crishof/ecommerce-cqrs-event-sourcing) | CQRS y Event Sourcing |
| 19 | [ecommerce-microservices](https://github.com/crishof/ecommerce-microservices) | Microservicios con Spring Cloud |
| 20 | [ecommerce-saga-pattern](https://github.com/crishof/ecommerce-saga-pattern) | Saga Pattern y transacciones distribuidas |
| 21 | [ecommerce-observability](https://github.com/crishof/ecommerce-observability) | Observabilidad con Prometheus y Grafana |

---
_Autor: **Cristian Hoffmann** — Proyecto académico Java 25 / Spring Boot 4.1.0._
