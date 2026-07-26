# Library Management REST API

REST API for managing **Authors, Books, Members, and Loans** using **Java 21**, **Spring Boot 3**, **Spring Data JPA/Hibernate**, and **MySQL** (H2 for testing).

## Features

* CRUD operations for authors, books, members, and loans
* Pagination, sorting, and filtering
* DTO-based API design
* Bean Validation with consistent error responses
* Transactional borrow/return operations
* OpenAPI/Swagger documentation

## Run

Requirements: JDK 21+, Maven 3.9+, MySQL 8.

```bash
mvn spring-boot:run
```

Override database credentials if needed:

```bash
mvn spring-boot:run -D"spring-boot.run.jvmArguments=-DDB_USERNAME=root -DDB_PASSWORD=secret"
```

Or set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` as environment variables.

Build and run:

```bash
mvn clean package
java -jar target/library-management-api-1.0.0.jar
```

## API Docs

* Swagger UI: `http://localhost:8080/swagger-ui.html`
* OpenAPI: `http://localhost:8080/v3/api-docs`

## Endpoints

* `/api/v1/authors`
* `/api/v1/books`
* `/api/v1/members`
* `/api/v1/loans`

Supports standard REST operations (GET, POST, PUT, PATCH, DELETE) with appropriate HTTP status codes.

## Design

* Layered architecture (Controller → Service → Repository)
* DTOs prevent entity exposure and recursive serialization
* Lazy loading with `@EntityGraph` for optimized queries
* Global exception handling using `@RestControllerAdvice`

## Business Rules

* Maximum **5** active loans per member
* Loan period: **14 days**
* Only **ACTIVE** members can borrow
* Duplicate active loans are not allowed
* Borrow/return updates available copies transactionally
* Referenced authors, books, and members cannot be deleted
