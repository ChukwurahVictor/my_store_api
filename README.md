# Store Management API

A enterprise-grade, multi-tenant e-commerce and retail store management backend built with **Spring Boot 3**, **Java 17**, **PostgreSQL**, and **Redis**.

The platform enables multi-branch store operations, inventory catalog versioning, stock receipts, customer relationship management, order & invoice processing, cursor-based pagination, and a multi-tenant security architecture with configurable store roles.

---

## Key Features

* **Multi-Tenant Store Management**:
  * Scoped tenant isolation where operations are bound to specific stores.
  * Hierarchical store structure supporting parent stores and subsidiaries.
* **Flexible Onboarding & Owner Auto-Binding**:
  * **Self-Serve Onboarding**: Automatically binds registering store creators as `OWNER`.
  * **Admin Onboarding**: Allows platform Super Admins to onboard stores and assign/register owners inline.
* **Configurable Store Role System**:
  * **System Default Roles**: System-seeded roles (`OWNER`, `ADMIN`, `MANAGER`, `CASHIER`, `STAFF`).
  * **Custom Store Roles**: Store owners and admins can define custom roles specific to their store branches.
* **Authentication & Token Management**:
  * JWT Access and Refresh token authentication with BCrypt password encoding.
  * Redis-backed token store supporting real-time refresh token revocation and stateless logout.
* **Inventory & Stock Management**:
  * Item catalog tracking with version control (`ItemVersion`).
  * Stock receipt tracking and stock adjustments.
* **Order, Invoice & Payment Processing**:
  * Full workflow from cart/order placement to invoice generation and payment tracking.
* **Opaque Cursor Pagination**:
  * Efficient, high-performance cursor pagination over `createdAt` + `id` to handle large data sets without $O(N)$ offset performance penalties.
* **Automated Seeders**:
  * Startup seeder (`AdminSeeder`) that initializes standard admin user accounts from environment variables.
* **API Documentation**:
  * Interactive OpenAPI 3 / Swagger UI specification.

---

## Tech Stack

* **Core**: Java 17, Spring Boot 3.5.14
* **Database & Persistence**: PostgreSQL, Spring Data JPA, Hibernate
* **Caching & Session**: Redis (`spring-boot-starter-data-redis`)
* **Security**: Spring Security, JJWT (`io.jsonwebtoken:0.12.6`), BCrypt
* **Environment Configuration**: `springboot3-dotenv` (5.1.0)
* **API Documentation**: SpringDoc OpenAPI UI (`org.springdoc:springdoc-openapi-starter-webmvc-ui:2.8.6`)
* **Build Tool**: Maven

---

## Getting Started

### Prerequisites

Ensure you have the following installed on your machine:

* **Java Development Kit (JDK) 17+**
* **PostgreSQL 14+**
* **Redis 6+**
* **Apache Maven** (or use the included `./mvnw` wrapper)

### Environment Configuration

Create a `.env` file in the root directory of the project (same level as `pom.xml`). You can copy and customize the parameters below:

```env
# Server Configuration
SERVER_PORT=8080

# Database Configuration
DB_HOST=localhost
DB_PORT=5432
DB_NAME=store_db
DB_USERNAME=postgres
DB_PASSWORD=postgres

# Redis Configuration
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=

# JWT Configuration
JWT_SECRET=secret
JWT_ACCESS_EXPIRY=900000
JWT_REFRESH_EXPIRY=604800000

# Default Super Admin Credentials (Automated Seeder)
ADMIN_FIRSTNAME=Super
ADMIN_LASTNAME=Admin
ADMIN_EMAIL=admin@store.com
ADMIN_PASSWORD=Password123
```

---

## Building and Running

### 1. Start Database & Caching Services

Ensure PostgreSQL and Redis servers are running locally on your specified ports.

### 2. Compile the Project

```bash
./mvnw clean compile
```

### 3. Run the Application

```bash
./mvnw spring-boot:run
```

Upon startup, the application will automatically:

1. Initialize the PostgreSQL database schema.
2. Seed system-default roles (`OWNER`, `ADMIN`, `MANAGER`, `CASHIER`, `STAFF`).
3. Seed the default Admin user using your `.env` settings.

---

## API Reference & Endpoints Summary

Base URL: `http://localhost:8080/api/v1`

### Authentication (`/api/v1/auth`)

| Method   | Endpoint      | Description                                           | Access        |
| :------- | :------------ | :---------------------------------------------------- | :------------ |
| `POST` | `/register` | Register a new user (`Contact`)                     | Public        |
| `POST` | `/login`    | Authenticate user and receive JWT tokens              | Public        |
| `POST` | `/refresh`  | Refresh access token using `X-Refresh-Token` header | Public        |
| `POST` | `/logout`   | Revoke tokens and log out                             | Authenticated |

### Store Management (`/api/v1/stores`)

| Method     | Endpoint                       | Description                                                 | Access                |
| :--------- | :----------------------------- | :---------------------------------------------------------- | :-------------------- |
| `POST`   | `/`                          | Create a store (Auto-binds owner or registers inline owner) | Authenticated / Admin |
| `GET`    | `/{id}`                      | Get store details by ID                                     | Store Access          |
| `GET`    | `/`                          | List all stores for current authenticated contact           | Authenticated         |
| `PATCH`  | `/{id}`                      | Update store details                                        | Store Owner / Admin   |
| `DELETE` | `/{id}`                      | Soft-delete a store                                         | Store Owner           |
| `GET`    | `/{id}/subsidiaries`         | Get subsidiary stores                                       | Store Access          |
| `POST`   | `/{id}/contacts`             | Attach a contact/user to store with a role                  | Store Owner / Admin   |
| `GET`    | `/{id}/contacts`             | List contacts attached to store                             | Store Access          |
| `DELETE` | `/{id}/contacts/{contactId}` | Remove contact from store                                   | Store Owner / Admin   |

### Store Roles (`/api/v1/stores/{storeId}/roles`)

| Method   | Endpoint | Description                                         | Access              |
| :------- | :------- | :-------------------------------------------------- | :------------------ |
| `GET`  | `/`    | List available system defaults & custom store roles | Store Access        |
| `POST` | `/`    | Create a custom role unique to the store branch     | Store Owner / Admin |

### Contacts (`/api/v1/contacts`)

| Method   | Endpoint  | Description                          | Access        |
| :------- | :-------- | :----------------------------------- | :------------ |
| `POST` | `/`     | Create a contact record              | Authenticated |
| `GET`  | `/{id}` | Get contact profile by ID            | Authenticated |
| `GET`  | `/`     | List contacts with cursor pagination | Authenticated |

---

## Interactive Documentation (Swagger UI)

Once the application is running, access the interactive Swagger UI documentation at:

- **Swagger UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **OpenAPI JSON**: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

---

## Running Unit & Integration Tests

To run the test suite:

```bash
./mvnw test
```

---

## License

This project is licensed under the MIT License.
