# Java E-commerce Backend — Capstone Project

A multi-tier Spring Boot REST API for managing products, customers and orders. It includes request validation, centralized exception handling, JPA persistence, API documentation and an optional MySQL profile.

## Technology stack
- Java 17
- Spring Boot 3.4.5
- Spring Web, Spring Data JPA, Bean Validation
- H2 file database by default; optional MySQL profile
- Maven
- OpenAPI / Swagger UI

## Features
- Product create, read, update and delete (CRUD)
- Customer create, read, update and delete (CRUD)
- Place orders containing multiple products
- Check product stock before accepting an order and reduce stock in the same transaction
- View all orders, an order by ID, or orders for one customer
- Update order status
- Validation errors and consistent HTTP error responses
- Swagger API documentation

## Project architecture

The application follows a layered architecture:

```text
Client (Postman / Swagger UI)
          |
          v
Controllers  -> HTTP endpoints and request validation
          |
          v
Services     -> business rules and transaction management
          |
          v
Repositories -> Spring Data JPA database access
          |
          v
Entities     -> relational database model
```

`dto` contains validated request objects. `exception` contains custom exceptions and the global REST exception handler. `config` contains OpenAPI configuration.

## Database design and relationships

| Table | Purpose | Main relationship |
|---|---|---|
| products | Product name, description, price and stock | Referenced by order_items |
| customers | Customer name, unique email and phone | One customer can have many customer_orders |
| customer_orders | Order total, status and creation date | Many orders belong to one customer |
| order_items | Product, quantity and unit price for an order | Many order_items belong to one order; each references one product |

Relationship summary:
- `customers (1) ---- (many) customer_orders`
- `customer_orders (1) ---- (many) order_items`
- `products (1) ---- (many) order_items`

The order item stores the unit price at purchase time so the order retains the price that was used when it was placed.

## Run in Eclipse
1. Install JDK 17 and Eclipse IDE for Java Developers (or Spring Tool Suite).
2. Extract the ZIP file.
3. In Eclipse select **File → Import → Maven → Existing Maven Projects**.
4. Browse to the extracted `Java_Ecommerce_Capstone` folder and select `pom.xml`.
5. Finish the import and wait for Maven dependencies to download. Internet is required for the first dependency download.
6. Open `EcommerceApplication.java`.
7. Right-click → **Run As → Java Application** (or Spring Boot App if Spring Tools is installed).
8. Wait until the console shows that the application has started on port 8080.

The default H2 database is file-based and is created automatically in the project's `data` folder.

## Run from terminal
From the project root:

```bash
mvn clean spring-boot:run
```

Build an executable JAR:

```bash
mvn clean package
java -jar target/ecommerce-backend-1.0.0.jar
```

## API documentation and database console
- Swagger UI: http://localhost:8080/swagger-ui/index.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs
- H2 Console: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:file:./data/ecommerce_db`
  - User: `sa`
  - Password: leave blank

## Main API endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/products` | List products |
| GET | `/api/products/{id}` | Get one product |
| POST | `/api/products` | Create product |
| PUT | `/api/products/{id}` | Update product |
| DELETE | `/api/products/{id}` | Delete product |
| GET | `/api/customers` | List customers |
| GET | `/api/customers/{id}` | Get one customer |
| POST | `/api/customers` | Create customer |
| PUT | `/api/customers/{id}` | Update customer |
| DELETE | `/api/customers/{id}` | Delete customer |
| GET | `/api/orders` | List orders |
| GET | `/api/orders/{id}` | Get one order |
| GET | `/api/orders/customer/{customerId}` | List a customer's orders |
| POST | `/api/orders` | Place an order |
| PATCH | `/api/orders/{id}/status` | Update order status |

## Quick Postman walkthrough

Base URL: `http://localhost:8080`

### 1. Create a product
`POST /api/products`, Body → raw → JSON:
```json
{
  "name": "Wireless Mouse",
  "description": "Bluetooth optical mouse",
  "price": 599.00,
  "stock": 20
}
```
Save the returned product ID.

### 2. Create a customer
`POST /api/customers`:
```json
{
  "name": "Asha Patil",
  "email": "asha@example.com",
  "phone": "9876543210"
}
```
Save the returned customer ID.

### 3. Place an order
`POST /api/orders` (replace IDs with the IDs returned above):
```json
{
  "customerId": 1,
  "items": [
    { "productId": 1, "quantity": 2 }
  ]
}
```
The API calculates the total from current product prices and decreases stock.

### 4. Verify
- `GET /api/orders` to see the order.
- `GET /api/products/1` to confirm the stock decreased.
- `PATCH /api/orders/1/status` with:
```json
{ "status": "PROCESSING" }
```

### 5. Test error handling
Try creating a product with a negative price or placing an order for more stock than is available. The API returns a useful 400 response. Requesting an unknown ID returns 404.

## Optional MySQL setup
1. Create a MySQL database or allow the JDBC URL to create it.
2. Edit `src/main/resources/application-mysql.properties` and replace `CHANGE_ME` with your local MySQL password.
3. Start the app with:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```
Do not commit real database passwords to GitHub. Use environment variables or a local untracked configuration for real deployments.

## Build and troubleshooting
- Use JDK 17, not an older Java runtime.
- Check `java -version` and `mvn -version`.
- Ensure port 8080 is not already in use.
- If Maven dependencies do not download, check your internet connection and update the Maven project in Eclipse.
- H2 is the default, so MySQL is not required for the first run.

## GitHub submission checklist
1. Create a public repository named `java-ecommerce-capstone`.
2. Extract this project and open a terminal in its root directory.
3. Run:
```bash
git init
git add .
git commit -m "Complete Java Spring Boot E-commerce Capstone"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/java-ecommerce-capstone.git
git push -u origin main
```
Replace `YOUR_USERNAME` with your GitHub username.

## Walkthrough demo video plan (2–4 minutes)
1. Show the project package structure and explain Controller → Service → Repository → Entity.
2. Start the Spring Boot application and show the successful startup in the console.
3. Open Swagger UI and demonstrate product creation and listing.
4. Create a customer and place an order.
5. Show the order total and confirm that stock decreased.
6. Demonstrate validation (negative price / insufficient stock) and a 404 response.
7. Briefly show the README database relationship diagram and GitHub repository.

## Important notes
- This is a complete learning/demo backend, not a production payment system. It does not include real payment processing, user login, JWT security, shipping integration or deployment credentials.
- Test the APIs locally before recording your walkthrough and submitting the repository.
