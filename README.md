# Library Management REST API

Layered Spring Boot REST API over a relational database: **Author – Book – Member – Loan**.

Java 21 · Spring Boot 3.4.1 · Spring Data JPA / Hibernate 6 · MySQL 8 (H2 for tests) · springdoc-openapi 2.7.0

---

## Run

Requirements: JDK 21+, Maven 3.9+, a running MySQL 8.

```bash
mvn spring-boot:run
```

The schema `library_db` is created automatically (`createDatabaseIfNotExist=true`) and Hibernate
generates the tables (`spring.jpa.hibernate.ddl-auto=update`). Demo data is inserted on the first
start against an empty database.

Different credentials? Override without touching the code:

```bash
mvn spring-boot:run -D"spring-boot.run.jvmArguments=-DDB_USERNAME=root -DDB_PASSWORD=secret"
```
or set the environment variables `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`.

Package and run the jar:

```bash
mvn clean package
java -jar target/library-management-api-1.0.0.jar
```

## API documentation

| What | URL |
|------|-----|
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |

---

## Endpoints

### Authors — `/api/v1/authors`

| Method | Path | Success | Notes |
|--------|------|---------|-------|
| GET | `/` | 200 | paged: `?page=0&size=10&sort=lastName,asc`, filter `?lastName=` |
| GET | `/{id}` | 200 | includes flat book summaries; 404 if unknown |
| POST | `/` | **201** | `Location` header; 409 on duplicate name |
| PUT | `/{id}` | 200 | 404 if unknown |
| DELETE | `/{id}` | **204** | 409 while the author still has books |

### Books — `/api/v1/books`

| Method | Path | Success | Notes |
|--------|------|---------|-------|
| GET | `/` | 200 | paged + `?title=&genre=&authorId=&availableOnly=` |
| GET | `/{id}` | 200 | 404 if unknown |
| POST | `/` | **201** | `Location` header; 409 on duplicate ISBN; 404 on unknown author |
| PUT | `/{id}` | 200 | 409 if the new total is below the copies on loan |
| DELETE | `/{id}` | **204** | 409 if loans reference the book |

### Members — `/api/v1/members`

| Method | Path | Success | Notes |
|--------|------|---------|-------|
| GET | `/` | 200 | paged + `?status=ACTIVE` |
| GET | `/{id}` | 200 | 404 if unknown |
| POST | `/` | **201** | 409 on duplicate email |
| PUT | `/{id}` | 200 | |
| PATCH | `/{id}/status` | 200 | partial update → PATCH, not PUT |
| DELETE | `/{id}` | **204** | 409 if loans reference the member |

### Loans — `/api/v1/loans`

| Method | Path | Success | Notes |
|--------|------|---------|-------|
| GET | `/` | 200 | paged + `?memberId=&status=` |
| GET | `/{id}` | 200 | |
| POST | `/` | **201** | borrow: decreases `availableCopies` in the same transaction |
| POST | `/{id}/return` | **200** | state transition on an existing resource, so 200 and not 201 |

### Status code semantics

| Code | When |
|------|------|
| 200 OK | successful read / update / state transition |
| 201 Created | resource created — with a `Location` header |
| 204 No Content | successful delete, empty body |
| 400 Bad Request | bean-validation failure, malformed JSON, wrong path-variable type, unknown sort property |
| 404 Not Found | the id does not exist (never 200 with an empty body) |
| 405 / 415 | wrong HTTP method / wrong `Content-Type` |
| 409 Conflict | duplicate unique value, or a business rule conflicting with the current state |
| 500 | unexpected — logged with a stack trace, generic message to the client |

---

## Design notes

### Bidirectional JPA associations and the recursion trap

`Author 1 ── N Book` and `Book/Member 1 ── N Loan` are mapped in both directions. Serializing
those entities straight from a controller makes Jackson walk
`Author → books → author → books → …` until the stack blows up (`StackOverflowError`).

This project avoids it structurally rather than with annotations:

* entities never reach the HTTP layer — every payload is a `record` DTO;
* nested references are **flat summaries** (`AuthorSummaryResponse`, `BookSummaryResponse`) that
  hold no back reference, so the object graph always terminates;
* `toString()` on the entities never prints a collection.

`@JsonManagedReference` / `@JsonBackReference` would be the alternative, but they only patch the
serialization symptom while still exposing the persistence model as the API contract.

### Lazy loading

Every `@ManyToOne` is `LAZY` and `spring.jpa.open-in-view` is `false`, so lazy proxies cannot be
touched after the transaction ends. Mapping to DTOs happens inside the `@Transactional` service
methods. The N+1 problem is handled with `@EntityGraph` (`findWithAuthorById`,
`findWithBooksById`, loan queries) and with a fetch-join `Specification` for the book search.

### Validation and error handling

Bean Validation annotations live on the request DTOs (`@NotBlank`, `@Size`, `@Pattern`, `@Email`,
`@Min`, `@Max`, `@Past`, `@Positive`). `@Valid` on the controller triggers them; a single
`@RestControllerAdvice` turns every failure into the same `ErrorResponse` shape:

```json
{
  "timestamp": "2026-07-26T12:00:00.000+04:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed for 2 field(s)",
  "path": "/api/v1/books",
  "fieldErrors": [
    { "field": "isbn", "rejectedValue": "123", "message": "ISBN must contain exactly 10 or 13 digits" },
    { "field": "totalCopies", "rejectedValue": 0, "message": "Total copies must be at least 1" }
  ]
}
```

### Business rules (service layer)

* a member holds at most **5** active loans; default loan period **14** days;
* only `ACTIVE` members may borrow; the same member cannot borrow the same title twice at once;
* borrowing requires a free copy; borrow/return update `availableCopies` in the same transaction;
* an author with books, and a book/member referenced by loans, cannot be deleted (409).

---

## Quick check

```bash
# create an author -> 201
curl -i -X POST http://localhost:8080/api/v1/authors \
  -H "Content-Type: application/json" \
  -d '{"firstName":"Isaac","lastName":"Asimov","birthDate":"1920-01-02","nationality":"American"}'

# create a book -> 201 + Location
curl -i -X POST http://localhost:8080/api/v1/books \
  -H "Content-Type: application/json" \
  -d '{"title":"Foundation","isbn":"9780553293357","publicationYear":1951,"genre":"Science fiction","totalCopies":3,"authorId":1}'

# unknown id -> 404
curl -i http://localhost:8080/api/v1/books/999999

# invalid payload -> 400 with fieldErrors
curl -i -X POST http://localhost:8080/api/v1/books \
  -H "Content-Type: application/json" \
  -d '{"title":"","isbn":"123","publicationYear":1200,"totalCopies":0}'

# paged + sorted list
curl -i "http://localhost:8080/api/v1/books?page=0&size=5&sort=title,asc"
```
