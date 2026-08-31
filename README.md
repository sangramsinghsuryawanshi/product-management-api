# Product Management API

[![Java 17](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Flyway](https://img.shields.io/badge/Flyway-Database%20Migrations-red.svg)](https://flywaydb.org/)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)

A production-grade RESTful API built with **Java 17**, **Spring Boot 3.2.5**, **Spring Security 6**, and **MySQL 8**. The application implements full Product & Item CRUD operations with database-level pagination, robust Jakarta validation, centralized error handling, stateless JWT authentication, and secure Refresh Token Rotation with replay attack detection.

---

## Table of Contents

- [Overview](#overview)
- [Key Features](#key-features)
- [Architecture & Design](#architecture--design)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Database Schema & Migrations](#database-schema--migrations)
- [Security & Authentication Flow](#security--authentication-flow)
- [API Endpoints Reference](#api-endpoints-reference)
- [Error Handling](#error-handling)
- [Pagination](#pagination)
- [Running Locally](#running-locally)
- [Running with Docker & Docker Compose](#running-with-docker--docker-compose)
- [Running Tests](#running-tests)
- [Configuration Reference](#configuration-reference)
- [API Usage Examples (cURL)](#api-usage-examples-curl)
- [Architecture & Design Decisions](#architecture--design-decisions)
- [Postman Collection](#postman-collection)

---

## Overview

The **Product Management API** provides an enterprise-ready backend solution designed around Products and their associated inventory Items. It separates business logic cleanly across layered components (Controller → Service → Repository → Database), ensures strict data encapsulation through DTOs, and manages database schema evolution deterministically using Flyway migrations.

---

## Key Features

- **Product & Item CRUD**: Complete lifecycle management for products and associated items with cascade persistence and deletion.
- **Stateless JWT Security**: HMAC-SHA256 authenticated REST endpoints with configurable token lifetimes.
- **Refresh Token Rotation**: Automatic token rotation upon refresh and instant invalidation of all user sessions upon detecting revoked token reuse.
- **Role-Based Access Control (RBAC)**: Fine-grained method/request authorization distinguishing `ROLE_USER` (read-only access) and `ROLE_ADMIN` (write and management capabilities).
- **Database-Level Pagination**: Zero in-memory pagination; queries leverage Spring Data JPA `Pageable` for constant-time performance on large datasets.
- **Audit Field Automation**: Automatic capture of `createdBy`, `createdOn`, `modifiedBy`, and `modifiedOn` derived directly from the authenticated security context.
- **Jakarta Validation**: Strict input payload constraint validation with field-specific error messages.
- **Centralized Error Handling**: RFC 7807-inspired standardized JSON error payloads; sensitive stack traces and database errors are never exposed.
- **Database Versioning via Flyway**: Clean SQL migrations (`V1` to `V5`) establishing structured tables, foreign keys, and indexes.
- **OpenAPI 3 / Swagger Documentation**: Interactive UI with built-in JWT Bearer token authentication support.
- **Multi-Stage Containerization**: Optimized Docker build producing lightweight, non-root runtime containers managed via Docker Compose.
- **Comprehensive Test Suite**: Unit tests with Mockito and full end-to-end integration tests using in-memory H2.

---

## Architecture & Design

The project strictly follows a layered architectural style:

```
[ HTTP Client / Frontend ]
          │
          ▼
[ Security Filter Chain (JwtAuthenticationFilter) ]
          │
          ▼
[ Controller Layer ] (REST API Endpoints, DTO Validation, OpenAPI Annotations)
          │
          ▼
[ Service Layer ] (Business Logic, Transaction Boundaries, Auditing, Security Rules)
          │
          ▼
[ Mapper Layer ] (Entity <-> DTO Conversions)
          │
          ▼
[ Repository Layer ] (Spring Data JPA, Database-level Pagination)
          │
          ▼
[ MySQL 8 Database / H2 Test DB ] (Flyway Versioned Schema)
```

For comprehensive architectural blueprints, sequence diagrams, and lifecycle flows, see [docs/architecture.md](docs/architecture.md).

---

## Tech Stack

- **Language**: Java 17 LTS
- **Framework**: Spring Boot 3.2.5
- **Web & Security**: Spring MVC, Spring Security 6, JJWT 0.12.5
- **Persistence**: Spring Data JPA, Hibernate 6.4, MySQL Connector/J
- **Database Migrations**: Flyway Core, Flyway MySQL
- **Validation**: Jakarta Bean Validation (`hibernate-validator`)
- **Documentation**: SpringDoc OpenAPI 2.5.0 (Swagger UI)
- **Utilities**: Project Lombok
- **Testing**: JUnit 5, Mockito, Spring Boot Test, MockMvc, H2 In-Memory Database
- **Containerization**: Docker, Docker Compose

---

## Project Structure

```
product-management-api/
├── .mvn/wrapper/                      # Maven Wrapper configuration and binaries
├── docs/                              # Architecture and Postman documentation
│   ├── architecture.md               # Detailed architectural diagrams & design rationale
│   └── postman/                      # Postman Collection & Environment JSON files
│       ├── Product_Management_API.postman_collection.json
│       └── Local_Environment.postman_environment.json
├── src/
│   ├── main/
│   │   ├── java/com/zest/assignment/
│   │   │   ├── config/               # Security, OpenAPI, CORS, and JPA configs
│   │   │   │   ├── CorsConfig.java
│   │   │   │   ├── JpaConfig.java
│   │   │   │   ├── OpenApiConfig.java
│   │   │   │   └── SecurityConfig.java
│   │   │   ├── controller/           # REST Controllers
│   │   │   │   ├── AuthController.java
│   │   │   │   ├── ItemController.java
│   │   │   │   └── ProductController.java
│   │   │   ├── dto/                  # Data Transfer Objects (Request/Response/Error)
│   │   │   │   ├── auth/             # LoginRequest, RegisterRequest, AuthResponse, etc.
│   │   │   │   ├── common/           # PagedResponse generic wrapper
│   │   │   │   ├── error/            # ErrorResponse, ValidationErrorResponse
│   │   │   │   ├── item/             # ItemCreateRequest, ItemResponse
│   │   │   │   └── product/          # ProductCreateRequest, ProductUpdateRequest, ProductResponse
│   │   │   ├── entity/               # JPA Entities (User, Role, Product, Item, RefreshToken)
│   │   │   ├── exception/            # Custom Exceptions & GlobalExceptionHandler
│   │   │   ├── mapper/               # ProductMapper, ItemMapper
│   │   │   ├── repository/           # Spring Data JPA Repositories
│   │   │   ├── security/             # JwtService, JwtAuthFilter, CustomUserDetails/Service
│   │   │   ├── service/              # Business Services (ProductService, AuthService, etc.)
│   │   │   └── ProductManagementApplication.java
│   │   └── resources/
│   │       ├── db/migration/         # Flyway versioned SQL migrations (V1 - V5)
│   │       ├── application.yml       # Base configuration with environment overrides
│   │       └── application-prod.yml  # Production profile overrides
│   └── test/
│       ├── java/com/zest/assignment/
│       │   ├── controller/           # MockMvc Controller Unit Tests
│       │   ├── integration/          # Full SpringBootTest H2 Integration Tests
│       │   ├── security/             # JwtService Unit Tests
│       │   └── service/              # Service Layer Unit Tests (Mockito)
│       └── resources/
│           └── application-test.yml  # Test profile (H2, test JWT secret)
├── .env.example                       # Example environment variables template
├── .gitignore                         # Git ignore configuration
├── Dockerfile                         # Multi-stage container build
├── docker-compose.yml                 # MySQL 8 + Spring Boot container orchestration
├── mvnw / mvnw.cmd                    # Maven Wrapper executable scripts
├── pom.xml                            # Project Object Model dependencies & plugins
└── README.md                          # Project documentation
```

---

## Database Schema & Migrations

Database schema versioning is managed strictly through **Flyway**. Hibernate DDL auto-generation is disabled (`ddl-auto=validate`) to ensure production stability.

### Migrations Inventory

| Migration | File | Purpose |
| :--- | :--- | :--- |
| **V1** | `V1__create_users.sql` | Creates `users` table with username, hashed password, role, created_on. |
| **V2** | `V2__create_products.sql` | Creates `products` table with product_name, audit columns. |
| **V3** | `V3__create_items.sql` | Creates `items` table with FK constraint to `products(id)` ON DELETE CASCADE. |
| **V4** | `V4__create_refresh_tokens.sql` | Creates `refresh_tokens` table with FK to `users(id)`, expiry, revoked status, replaced_by. |
| **V5** | `V5__add_indexes.sql` | Creates targeted performance indexes on query & FK columns. |

### Indexing Decisions

- `idx_products_created_on`: Optimizes `ORDER BY created_on DESC` queries during pagination.
- `idx_products_name`: Accelerates product lookups by name.
- `idx_items_product_id`: Eliminates table scans when fetching items by product ID or executing cascade deletes.
- `idx_users_username`: Accelerates credential authentication checks and unique constraint validations.
- `idx_refresh_tokens_token`: Ensures sub-millisecond lookup during token rotation.
- `idx_refresh_tokens_user_id`: Enables fast bulk token invalidation on reuse attack detection or logout.

---

## Security & Authentication Flow

1. **Password Hashing**: User passwords are encrypted using **BCrypt** with automatic salt generation. Plain-text passwords are never stored or logged.
2. **Access Tokens**: Short-lived (default 15 minutes / 900 seconds) stateless JWTs signed with HMAC-SHA256 containing user identity and role authorities.
3. **Refresh Tokens**: Opaque UUID tokens stored in the database with configurable lifespan (default 7 days / 604,800 seconds).
4. **Token Rotation**: Each call to `/api/v1/auth/refresh` revokes the incoming token and issues a new refresh token and access token.
5. **Replay & Reuse Detection**: If a previously revoked refresh token is presented, the system detects a potential token compromise, immediately invalidates all active sessions for that user, and returns `401 Unauthorized`.
6. **Logout**: Calling `/api/v1/auth/logout` explicitly revokes the session's refresh token.

---

## API Endpoints Reference

### Authentication Endpoints (`/api/v1/auth`)

| Method | Endpoint | Access | Description | Status Code |
| :---: | :--- | :---: | :--- | :---: |
| `POST` | `/api/v1/auth/register` | Public | Register a new user (`ROLE_USER` or `ROLE_ADMIN`) | `201 Created` |
| `POST` | `/api/v1/auth/login` | Public | Authenticate user and receive access + refresh tokens | `200 OK` |
| `POST` | `/api/v1/auth/refresh` | Public | Exchange refresh token for new access & rotated refresh token | `200 OK` |
| `POST` | `/api/v1/auth/logout` | Public | Revoke refresh token and terminate session | `204 No Content` |

### Product Endpoints (`/api/v1/products`)

| Method | Endpoint | Access | Description | Status Code |
| :---: | :--- | :---: | :--- | :---: |
| `POST` | `/api/v1/products` | `ROLE_ADMIN` | Create a product with associated items | `201 Created` |
| `GET` | `/api/v1/products` | `ROLE_USER`, `ROLE_ADMIN` | Retrieve paginated list of products | `200 OK` |
| `GET` | `/api/v1/products/{id}` | `ROLE_USER`, `ROLE_ADMIN` | Retrieve a single product by ID | `200 OK` |
| `PUT` | `/api/v1/products/{id}` | `ROLE_ADMIN` | Update an existing product | `200 OK` |
| `DELETE` | `/api/v1/products/{id}` | `ROLE_ADMIN` | Delete a product and its associated items | `204 No Content` |
| `GET` | `/api/v1/products/{id}/items` | `ROLE_USER`, `ROLE_ADMIN` | Retrieve inventory items for a product | `200 OK` |

### Swagger / OpenAPI Documentation

When the application is running, the interactive Swagger UI is accessible at:
- **Swagger UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **OpenAPI JSON Docs**: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

To test protected endpoints in Swagger UI:
1. Call `POST /api/v1/auth/login` or `POST /api/v1/auth/register` to receive an `accessToken`.
2. Click the **Authorize 🔓** button at the top right of the Swagger UI.
3. Enter `Bearer <your_token>` and click **Authorize**.

---

## Error Handling

All error responses adhere to a consistent JSON structure:

### Standard Error Response (e.g., 404 Not Found)
```json
{
  "timestamp": "2026-08-31T20:30:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Product not found with id: 100",
  "path": "/api/v1/products/100"
}
```

### Validation Failure Response (400 Bad Request)
```json
{
  "timestamp": "2026-08-31T20:30:00Z",
  "status": 400,
  "error": "Validation Failed",
  "message": "Request validation failed",
  "path": "/api/v1/products",
  "errors": {
    "productName": "Product name is required",
    "items[0].quantity": "Quantity must be a positive integer"
  }
}
```

---

## Pagination

Pagination is implemented at the database level using Spring Data `Pageable`.

### Query Parameters
- `page`: 0-indexed page number (default: `0`)
- `size`: Number of records per page (default: `10`)
- `sort`: Sorting field and direction (e.g., `createdOn,desc` or `productName,asc`)

### Paged Response Format
```json
{
  "content": [
    {
      "id": 1,
      "productName": "MacBook Pro",
      "createdBy": "admin",
      "createdOn": "2026-08-31T20:30:00Z",
      "modifiedBy": null,
      "modifiedOn": null
    }
  ],
  "pageNumber": 0,
  "pageSize": 10,
  "totalElements": 1,
  "totalPages": 1,
  "first": true,
  "last": true
}
```

---

## Running Locally

### Prerequisites
- **JDK 17** installed and configured (`java -version`)
- **MySQL 8.0** running locally (or via Docker)

### Step 1: Clone the Repository
```bash
git clone <YOUR_GITHUB_REPOSITORY_URL>
cd product-management-api
```

### Step 2: Configure Environment
Copy the example environment file:
```bash
cp .env.example .env
```
Ensure your local MySQL database `product_db` exists:
```sql
CREATE DATABASE product_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### Step 3: Run the Application
Using the Maven Wrapper:
```bash
# Windows
.\mvnw spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

The application will start on `http://localhost:8080`.

---

## Running with Docker & Docker Compose

Docker Compose automatically spins up a MySQL 8 container and builds the multi-stage Spring Boot container with health check dependencies.

### Step 1: Start Services
```bash
docker compose up --build
```

### Step 2: Stop Services
```bash
docker compose down
```
To remove persistent database volumes as well:
```bash
docker compose down -v
```

---

## Running Tests

The test suite runs with an isolated in-memory **H2** database and does not require an active MySQL instance.

```bash
# Run all unit and integration tests
./mvnw clean test

# Windows Powershell
.\mvnw clean test
```

### Test Coverage Breakdown
- **Unit Tests**:
  - `ProductServiceTest`: Product creation, retrieval, updates, deletions, pagination, and not found handling.
  - `AuthServiceTest`: User registration, duplicate username rejection, login, token refresh, and logout.
  - `RefreshTokenServiceTest`: Token generation, rotation, expiration checks, revocation, and reuse detection.
  - `JwtServiceTest`: JWT token generation, signature validation, expiration detection, and claim extraction.
  - `ItemServiceTest`: Product items query and missing product handling.
  - `AuthControllerTest`: MockMvc tests for all authentication endpoints, validation errors, and status codes.
  - `ProductControllerTest`: MockMvc tests for all product endpoints and RBAC validation.
  - `ItemControllerTest`: MockMvc tests for item retrieval endpoints.
- **Integration Tests**:
  - `AuthIntegrationTest`: End-to-end user lifecycle (Register → Login → Refresh Rotation → Replay Attack Invalidation → Logout).
  - `ProductIntegrationTest`: Complete product lifecycle, RBAC enforcement (`ROLE_USER` 403 vs `ROLE_ADMIN` 201), cascade deletion of items, and database-level pagination.

---

## Configuration Reference

The following environment variables can be customized in `.env` or in container configurations:

| Variable | Description | Default |
| :--- | :--- | :--- |
| `SERVER_PORT` | Application HTTP Port | `8080` |
| `DB_HOST` | MySQL database host | `localhost` |
| `DB_PORT` | MySQL database port | `3306` |
| `DB_NAME` | MySQL database name | `product_db` |
| `DB_USERNAME` | MySQL database username | `app_user` |
| `DB_PASSWORD` | MySQL database password | `app_password` |
| `JWT_SECRET` | 256-bit cryptographic secret for HMAC-SHA256 | `404E6352...` |
| `JWT_ACCESS_EXPIRATION` | Access token lifespan in seconds | `900` (15 min) |
| `JWT_REFRESH_EXPIRATION` | Refresh token lifespan in seconds | `604800` (7 days) |
| `APP_ALLOWED_ORIGINS` | Comma-separated list of allowed CORS origins | `http://localhost:3000,http://localhost:8080` |

---

## API Usage Examples (cURL)

### 1. Register an Admin Account
```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "adminPassword123!",
    "role": "ROLE_ADMIN"
  }'
```

### 2. Login
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "adminPassword123!"
  }'
```
*Response contains `accessToken` and `refreshToken`.*

### 3. Create Product with Items (ADMIN Only)
```bash
curl -X POST http://localhost:8080/api/v1/products \
  -H "Authorization: Bearer <ACCESS_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "productName": "MacBook Pro 16",
    "items": [
      { "quantity": 10 },
      { "quantity": 25 }
    ]
  }'
```

### 4. Get Products (Paginated)
```bash
curl -X GET "http://localhost:8080/api/v1/products?page=0&size=10&sort=createdOn,desc" \
  -H "Authorization: Bearer <ACCESS_TOKEN>"
```

### 5. Get Product by ID
```bash
curl -X GET http://localhost:8080/api/v1/products/1 \
  -H "Authorization: Bearer <ACCESS_TOKEN>"
```

### 6. Get Product Items
```bash
curl -X GET http://localhost:8080/api/v1/products/1/items \
  -H "Authorization: Bearer <ACCESS_TOKEN>"
```

### 7. Update Product (ADMIN Only)
```bash
curl -X PUT http://localhost:8080/api/v1/products/1 \
  -H "Authorization: Bearer <ACCESS_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "productName": "MacBook Pro 16 M3 Max"
  }'
```

### 8. Delete Product (ADMIN Only)
```bash
curl -X DELETE http://localhost:8080/api/v1/products/1 \
  -H "Authorization: Bearer <ACCESS_TOKEN>"
```

### 9. Rotate Refresh Token
```bash
curl -X POST http://localhost:8080/api/v1/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "<REFRESH_TOKEN>"
  }'
```

### 10. Logout
```bash
curl -X POST http://localhost:8080/api/v1/auth/logout \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "<REFRESH_TOKEN>"
  }'
```

---

## Architecture & Design Decisions

| Decision | Implementation | Rationale |
| :--- | :--- | :--- |
| **Data Transfer Objects (DTOs)** | Request/Response DTOs | Decouples internal database entities from external API contracts. Prevents infinite JSON recursion and mass assignment vulnerabilities. |
| **Short-Lived Access Tokens (15 min)** | Stateless JWT | Limits the impact of token interception while enabling scalable, stateless authorization without querying the database on every request. |
| **Refresh Token Rotation** | Database-backed opaque UUIDs | Implements one-time-use refresh tokens. Replaying a revoked token immediately invalidates all active sessions for the compromised account. |
| **Database-Level Pagination** | Spring Data `Pageable` | Generates SQL `LIMIT` and `OFFSET` clauses directly at the database engine to guarantee constant memory usage. |
| **Service Layer Transactions** | `@Transactional` | Enforces ACID guarantees across multi-entity operations (e.g. Product + Items cascade creation, token rotation). |
| **Auditing Isolation** | Server-derived username | `createdBy` and `modifiedBy` are extracted from the verified `SecurityContextHolder` to prevent client spoofing. |
| **HTTPS Termination** | Deployment configuration | TLS/HTTPS is best handled at the ingress/reverse proxy level (Nginx, Traefik, AWS ALB) to separate certificate management from application logic. |

---

## Postman Collection

A pre-configured Postman Collection with automated token extraction scripts is located under [`docs/postman/`](docs/postman/):
1. Import `Product_Management_API.postman_collection.json`.
2. Import `Local_Environment.postman_environment.json`.
3. Select the `Product Management API - Local` environment.
4. Run `Register Admin` or `Login Admin` — access tokens are automatically saved to environment variables for subsequent requests.
