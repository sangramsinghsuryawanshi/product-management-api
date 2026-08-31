# Product Management API — Architecture Documentation

This document outlines the architectural principles, component designs, security mechanisms, database topologies, and operational workflows of the **Product Management API**.

---

## 1. High-Level System Architecture

The Product Management API is constructed following a strict **Layered Architecture** with distinct separation of concerns between presentation, business logic, data persistence, and identity security.

```mermaid
graph TD
    Client[HTTP Client / Frontend / Swagger UI / Mobile]
    
    subgraph Spring Boot Application
        SecurityFilter[Security Filter Chain & JwtAuthenticationFilter]
        ControllerLayer[Controller Layer / REST Endpoints]
        ServiceLayer[Service Layer / Business Logic & Transactions]
        MapperLayer[Mapper Layer / DTO - Entity Transformation]
        RepoLayer[Repository Layer / Spring Data JPA]
    end
    
    subgraph Persistence
        MySQL[(MySQL 8 Database / H2 in Tests)]
        FlywayEngine[Flyway Database Migration Engine]
    end

    Client -->|HTTP Request with Bearer JWT| SecurityFilter
    SecurityFilter -->|Authenticated Principal| ControllerLayer
    ControllerLayer -->|DTO Requests| ServiceLayer
    ServiceLayer <-->|Object Mapping| MapperLayer
    ServiceLayer -->|Entities| RepoLayer
    RepoLayer <-->|JPA / Hibernate / JDBC| MySQL
    FlywayEngine -.->|Schema Versioning V1-V5| MySQL
```

---

## 2. Layered Responsibilities

| Layer | Component | Core Responsibility |
| :--- | :--- | :--- |
| **Controller** | `AuthController`, `ProductController`, `ItemController` | Handles HTTP routing, input validation via Jakarta Validation (`@Valid`), OpenAPI documentation, and maps HTTP status codes. **Contains no business logic.** |
| **Security** | `JwtAuthenticationFilter`, `JwtService`, `CustomUserDetailsService` | Stateless token extraction, cryptographic verification, SecurityContext population, and role enforcement. |
| **Service** | `ProductService`, `ItemService`, `AuthService`, `RefreshTokenService` | Encapsulates business logic, orchestrates repository interactions, manages `@Transactional` boundaries, enforces reuse security checks. |
| **Mapper** | `ProductMapper`, `ItemMapper` | Isolates JPA entities from external consumers by mapping to/from strict DTOs. Prevents entity leakage and recursive JSON serialization. |
| **Repository** | `ProductRepository`, `ItemRepository`, `UserRepository`, `RefreshTokenRepository` | Standardized database operations via Spring Data JPA with database-level pagination. |
| **Exception** | `GlobalExceptionHandler` | Translates domain exceptions (`ResourceNotFoundException`, `ConflictException`, `InvalidTokenException`, validation errors) into unified RFC 7807-compliant JSON error responses without leaking internal stack traces. |

---

## 3. Authentication & JWT Token Lifecycle

```mermaid
sequenceDiagram
    autonumber
    actor Client
    participant AuthCtrl as AuthController
    participant AuthSvc as AuthService
    participant TokenSvc as RefreshTokenService
    participant JwtSvc as JwtService
    participant DB as MySQL Database

    Note over Client, DB: 1. User Registration / Login Flow
    Client->>AuthCtrl: POST /api/v1/auth/login (username, password)
    AuthCtrl->>AuthSvc: login(LoginRequest)
    AuthSvc->>DB: Verify credentials (BCrypt verification)
    AuthSvc->>JwtSvc: generateAccessToken(UserDetails)
    JwtSvc-->>AuthSvc: Access Token (JWT, 15 min expiration)
    AuthSvc->>TokenSvc: createRefreshToken(User)
    TokenSvc->>DB: Persist opaque UUID refresh token (7 days)
    TokenSvc-->>AuthSvc: Refresh Token
    AuthSvc-->>AuthCtrl: AuthResponse (accessToken, refreshToken, expiresIn)
    AuthCtrl-->>Client: 200 OK with Tokens

    Note over Client, DB: 2. Authenticated API Request Flow
    Client->>SecurityFilter: GET /api/v1/products (Header: Bearer <accessToken>)
    SecurityFilter->>JwtSvc: Validate signature, expiration & extract claims
    SecurityFilter->>SecurityContext: Set UsernamePasswordAuthenticationToken
    SecurityFilter->>ProductCtrl: Dispatch to ProductController
    ProductCtrl->>Client: 200 OK with Paged Products
```

---

## 4. Refresh Token Rotation & Reuse Detection Flow

To guard against token theft and replay attacks, the API implements strict **Refresh Token Rotation with Reuse Detection**:

1. Every refresh request revokes the presented refresh token and issues a brand-new refresh token.
2. The old token stores a reference to its replacement token (`replaced_by`).
3. If an attacker attempts to replay a previously revoked refresh token, the server detects the breach and **immediately invalidates all active sessions for that user**.

```mermaid
sequenceDiagram
    autonumber
    actor Client
    participant AuthCtrl as AuthController
    participant TokenSvc as RefreshTokenService
    participant DB as MySQL Database

    Client->>AuthCtrl: POST /api/v1/auth/refresh (refreshToken: R1)
    AuthCtrl->>TokenSvc: verifyAndRotateRefreshToken(R1)
    TokenSvc->>DB: Find R1
    
    alt R1 is Active (Not Expired, Not Revoked)
        TokenSvc->>TokenSvc: Generate new Refresh Token R2
        TokenSvc->>DB: Mark R1 as revoked, set replaced_by = R2
        TokenSvc->>DB: Save R2
        TokenSvc-->>AuthCtrl: Return R2 and new Access Token
        AuthCtrl-->>Client: 200 OK (New Tokens)
    else R1 was Already Revoked (Replay Attack Detected!)
        TokenSvc->>DB: Invalidate ALL active refresh tokens for this user
        TokenSvc-->>AuthCtrl: Throw InvalidTokenException
        AuthCtrl-->>Client: 401 Unauthorized (Session terminated)
    end
```

---

## 5. Role-Based Access Control (RBAC) Matrix

Security permissions are configured at the HTTP filter and method level using Spring Security:

| Endpoint | HTTP Method | Public | ROLE_USER | ROLE_ADMIN | Notes |
| :--- | :---: | :---: | :---: | :---: | :--- |
| `/api/v1/auth/register` | `POST` | ✅ | ✅ | ✅ | Open user registration |
| `/api/v1/auth/login` | `POST` | ✅ | ✅ | ✅ | Open login |
| `/api/v1/auth/refresh` | `POST` | ✅ | ✅ | ✅ | Token refresh rotation |
| `/api/v1/auth/logout` | `POST` | ✅ | ✅ | ✅ | Revokes refresh token |
| `/swagger-ui/**`, `/v3/api-docs/**` | `GET` | ✅ | ✅ | ✅ | API Documentation |
| `/api/v1/products` | `GET` | ❌ | ✅ | ✅ | Paginated product list |
| `/api/v1/products/{id}` | `GET` | ❌ | ✅ | ✅ | Retrieve single product |
| `/api/v1/products/{id}/items` | `GET` | ❌ | ✅ | ✅ | Retrieve product items |
| `/api/v1/products` | `POST` | ❌ | ❌ | ✅ | Create product with items |
| `/api/v1/products/{id}` | `PUT` | ❌ | ❌ | ✅ | Update product name |
| `/api/v1/products/{id}` | `DELETE` | ❌ | ❌ | ✅ | Delete product and cascade items |

---

## 6. Database Schema & Indexing Strategy

```mermaid
erDiagram
    USERS ||--o{ REFRESH_TOKENS : "has"
    PRODUCTS ||--o{ ITEMS : "contains"

    USERS {
        bigint id PK "Auto Increment"
        varchar(50) username UK "Indexed, Not Null"
        varchar(255) password "BCrypt Hashed, Not Null"
        varchar(20) role "ROLE_USER / ROLE_ADMIN, Not Null"
        timestamp created_on "Audit timestamp, Not Null"
    }

    REFRESH_TOKENS {
        bigint id PK "Auto Increment"
        varchar(255) token UK "Indexed, Unique UUID, Not Null"
        bigint user_id FK "Indexed, References USERS(id) ON DELETE CASCADE"
        timestamp expiry_date "Expiration timestamp, Not Null"
        boolean revoked "Revocation flag, Default false"
        timestamp created_on "Creation timestamp, Not Null"
        varchar(255) replaced_by "Replacement token tracking"
    }

    PRODUCTS {
        bigint id PK "Auto Increment"
        varchar(100) product_name "Indexed, Product Title, Not Null"
        varchar(50) created_by "Server-audited Creator, Not Null"
        timestamp created_on "Indexed, Sortable timestamp, Not Null"
        varchar(50) modified_by "Audited user who last updated"
        timestamp modified_on "Audit update timestamp"
    }

    ITEMS {
        bigint id PK "Auto Increment"
        bigint product_id FK "Indexed, References PRODUCTS(id) ON DELETE CASCADE"
        int quantity "Item Quantity, Not Null"
    }
```

### Indexing Decision Rationale
1. **`idx_products_created_on`** on `products(created_on)`: Supports high-performance database-level sorting for default paginated feeds (`sort=createdOn,desc`).
2. **`idx_products_name`** on `products(product_name)`: Optimizes lookup and search filtering by product title.
3. **`idx_items_product_id`** on `items(product_id)`: Foreign key index preventing full table scans when fetching items belonging to a product or executing cascade deletes.
4. **`idx_users_username`** on `users(username)`: Accelerates username authentication queries and uniqueness verification during registration.
5. **`idx_refresh_tokens_token`** on `refresh_tokens(token)`: Enables sub-millisecond lookup during token rotation and verification.
6. **`idx_refresh_tokens_user_id`** on `refresh_tokens(user_id)`: Accelerates bulk token invalidation when revoking sessions on reuse detection or user logout.

---

## 7. Transaction Management

Transactional boundaries are strictly managed at the **Service Layer** using `@Transactional`:

- **Read Transactions (`@Transactional(readOnly = true)`)**:
  - `ProductService.getProductById`, `ProductService.getProductsPaged`, `ItemService.getItemsByProductId`, `CustomUserDetailsService.loadUserByUsername`.
  - Informs the persistence provider (Hibernate/JPA) to bypass dirty checking, enabling query optimizations and reducing connection memory overhead.

- **Write Transactions (`@Transactional`)**:
  - `ProductService.createProduct`: Atomically persists the `Product` entity and all associated `Item` child records.
  - `ProductService.updateProduct` & `ProductService.deleteProduct`: Guarantees atomic updates and cascading item deletions.
  - `RefreshTokenService.verifyAndRotateRefreshToken`: Atomically revokes the old token, links `replacedBy`, and persists the new token in a single ACID transaction.

---

## 8. Synchronous vs Asynchronous Design Decision

> **Design Decision Note**: All CRUD operations, authentication, and token rotation endpoints in this service execute **synchronously**.
>
> **Rationale**: 
> 1. Product creation, inventory updates, and authentication require **immediate transactional consistency** (ACID guarantees). Returning an immediate 201/200 HTTP response ensures that clients have guaranteed persistence confirmation before initiating subsequent dependent API calls.
> 2. Asynchronous processing (`@Async` or event-driven workers) is intentionally reserved for decoupled auxiliary tasks (such as sending transactional confirmation emails or push notifications) to avoid introducing unnecessary eventual consistency complexity into core CRUD and security workflows.

---

## 9. Error Handling Architecture

The application implements a centralized `@RestControllerAdvice` (`GlobalExceptionHandler`) to intercept all application exceptions and return consistent error structures:

```mermaid
graph TD
    ExceptionThrown[Exception Thrown in Controller / Service / Security]
    
    subgraph GlobalExceptionHandler
        CheckType{Exception Type}
        H1[ResourceNotFoundException -> 404 Not Found]
        H2[MethodArgumentNotValidException / ConstraintViolationException -> 400 Bad Request]
        H3[InvalidTokenException -> 401 Unauthorized]
        H4[AuthenticationException -> 401 Unauthorized]
        H5[AccessDeniedException -> 403 Forbidden]
        H6[ConflictException -> 409 Conflict]
        H7[Generic Exception -> 500 Internal Server Error]
    end
    
    StandardResponse[Clean JSON ErrorResponse without Stack Traces]
    
    ExceptionThrown --> CheckType
    CheckType -->|Resource Missing| H1
    CheckType -->|Validation Failed| H2
    CheckType -->|Token Invalid/Expired| H3
    CheckType -->|Bad Credentials| H4
    CheckType -->|Role Insufficient| H5
    CheckType -->|Duplicate User| H6
    CheckType -->|Uncaught Error| H7
    
    H1 --> StandardResponse
    H2 --> StandardResponse
    H3 --> StandardResponse
    H4 --> StandardResponse
    H5 --> StandardResponse
    H6 --> StandardResponse
    H7 --> StandardResponse
```
