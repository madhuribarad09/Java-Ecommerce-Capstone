# Architecture and Build Notes

## Layer responsibilities
- Controller: maps HTTP requests, validates request DTOs and returns HTTP responses.
- Service: enforces business rules. `OrderService.place` is transactional and checks stock before saving.
- Repository: Spring Data JPA interfaces provide persistence operations.
- Entity: maps Java objects to relational tables.
- DTO: defines the input contract and validation constraints.
- Exception: centralizes 400, 404 and 409 error responses.

## Order placement flow
1. Validate the request body.
2. Find the customer.
3. Find each product and check available stock.
4. Decrease stock and calculate the total using `BigDecimal`.
5. Attach order items and persist the order in one transaction.

If a line fails validation (for example, insufficient stock), the transaction rolls back.

## Build
Java 17 and Maven are required. `mvn clean package` compiles, tests and packages the application. The Spring Boot Maven plugin creates an executable JAR under `target/`.
