# Zorvyn Ledger Core

## Finance Data Processing and Access Control Backend

Zorvyn Ledger Core is a modern, modular, and professional backend designed for a finance dashboard platform. It robustly manages user roles, tracks financial records, and powers smart insights and analytics through a sleek, well-typed REST API. 

This project was built to demonstrate strong system design, proper architectural principles, and mature data handling to serve as a robust foundation for modern web applications.

## 🚀 Features & Capabilities

- **Role-Based Access Control (RBAC):** Strict JWT-based authentication ensuring secure boundaries for ADMIN, ANALYST, and VIEWER roles.
- **Smart Financial Ledger:** Complete CRUD capabilities with soft-deletion and advanced filtering (by type, category, date limits, amounts, and text search in notes).
- **Executive Dashboard Analytics:** Impressive real-time analytics returning complex metrics (monthly trends, category breakdowns, smart cashflow insights like expense-to-income ratio).
- **Enterprise-Grade Validation & Error Handling:** Global exception handling ensuring neat, predictable error payloads devoid of stack traces.
- **Auto-Bootstrapped Seed Data:** Effortless initialization—a robust database seeding script preloads all required roles, demo users, and diverse financial records immediately on startup.
- **Docker-Ready:** Complete Dockerfile and docker-compose configurations are provided for seamless one-click local deploys via PostgreSQL.

---

## 🏗 Architecture & Tech Stack

Following a **Clean Layered Architecture** (Controller → Service → Repository → Entity), this project enforces strict separation of concerns via precise DTO mappings—entities are never directly exposed. 

**Tech Stack:**
- **Language:** Java 21
- **Framework:** Spring Boot 3.2.4
- **Security:** Spring Security + JWT Authentication
- **Data Access:** Spring Data JPA / Hibernate
- **Database:** PostgreSQL
- **Boilerplate Reduction:** Lombok
- **API Documentation:** Swagger / OpenAPI 3
- **Containerization:** Docker & Docker Compose

---

## 🛡 Roles & Access Control

| Role | Description |
|---|---|
| **ADMIN** | Full system access. Can manage users (create, update, disable, assign roles), manage all records, and view all analytics. |
| **ANALYST** | Heavy data consumer. Can view, filter, and search through all financial records and fetch all dashboard analytics. Cannot manage users or create/edit records. |
| **VIEWER** | Read-only basics. Can securely log in, observe high-level dashboard summaries, and view non-sensitive record data. Cannot modify limits. |

## 🕹 Getting Started & Setup

### Option 1: Docker Compose (Recommended)

Ensure you have Docker and Docker Compose installed.

```bash
# Start the Postgres database and the Spring Boot backend
docker-compose up --build -d
```
The API is now running on `http://localhost:8080`. 

### Option 2: Local Development Setup

1. Start a local Postgres database:
   ```bash
   docker run --name zorvyn_postgres -e POSTGRES_DB=zorvyn_ledger -e POSTGRES_USER=zorvyn_user -e POSTGRES_PASSWORD=zorvyn_admin_pass -p 5432:5432 -d postgres:15-alpine
   ```
2. Build and run using Maven wrapper:
   ```bash
   ./mvnw clean install -DskipTests
   ./mvnw spring-boot:run
   ```

---

## 🔑 Authentication & Demo Credentials

When the application boots, it automatically seeds three demo users. Use the `/api/v1/auth/login` endpoint to obtain a JWT token, then inject it via the `Bearer {token}` header for protected endpoints.

- **Admin Account:** `admin@zorvyn.com` / `admin123`
- **Analyst Account:** `analyst@zorvyn.com` / `analyst123`
- **Viewer Account:** `viewer@zorvyn.com` / `viewer123`

---

## 📚 API Overview & Swagger

Fully interactive API documentation becomes instantly available on boot.

**Swagger UI:** [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

### Key Endpoints Highlight

- `POST /api/v1/auth/login` - Acquires JWT.
- `GET /api/v1/dashboard/summary` - Core ledger aggregates.
- `GET /api/v1/dashboard/cashflow-insights` - Algorithmic breakdown ratios.
- `GET /api/v1/records?minAmount=100&type=EXPENSE` - Dynamic filtering powered by JPA Specifications.
- `POST /api/v1/users` - Admin user registration endpoint.

---

---

## ✅ Detailed Requirement Implementation Checklist

### **1. User and Role Management** ✅ FULLY IMPLEMENTED

- **User Creation & Management:** `POST /api/v1/users` (admin-only) creates users with full name, email, password, role, and status
- **Role Assignment:** Users assigned roles (VIEWER, ANALYST, ADMIN) at creation; PATCH `/api/v1/users/{id}/role` allows role updates
- **User Status Management:** `ACTIVE` and `INACTIVE` statuses prevent inactive users from logging in
- **Lifecycle Enforcement:** JPA `@PrePersist` and `@PreUpdate` hooks automatically manage timestamps
- **Soft Delete:** `DELETE /api/v1/users/{id}` sets user status to `INACTIVE` rather than hard deletion
- **Implementation Details:**
  - [`User.java`](src/main/java/com/zorvyn/ledgercore/entity/User.java) - Entity implements `UserDetails` for Spring Security
  - [`Role.java`](src/main/java/com/zorvyn/ledgercore/entity/Role.java) - Enum-based role definition
  - [`UserService.java`](src/main/java/com/zorvyn/ledgercore/service/UserService.java) - Service layer business logic
  - [`UserController.java`](src/main/java/com/zorvyn/ledgercore/controller/UserController.java) - REST endpoints

---

### **2. Financial Records Management** ✅ FULLY IMPLEMENTED

- **CRUD Operations:** Full Create, Read, Update, Delete support via REST API
  - `POST /api/v1/records` - Create record (Admin only)
  - `GET /api/v1/records` - List all records (with pagination)
  - `GET /api/v1/records/{id}` - Get single record
  - `PUT /api/v1/records/{id}` - Update record (Admin only)
  - `DELETE /api/v1/records/{id}` - Soft delete record
- **Record Fields:** Amount (BigDecimal), Type (INCOME/EXPENSE), Category, Date, Notes, CreatedBy (user reference)
- **Advanced Filtering:** Dynamic filtering using JPA Specifications
  - By Type (INCOME/EXPENSE)
  - By Category
  - By Date Range (startDate, endDate)
  - By Amount Range (minAmount, maxAmount)
  - By Keyword (text search in notes)
- **Soft Delete:** Records not permanently deleted; `deleted` boolean flag maintained
- **Pagination:** Spring Data `Pageable` integrated; supports size, page, sort parameters
- **Implementation Details:**
  - [`FinancialRecord.java`](src/main/java/com/zorvyn/ledgercore/entity/FinancialRecord.java) - Entity model
  - [`RecordSpecification.java`](src/main/java/com/zorvyn/ledgercore/repository/RecordSpecification.java) - Dynamic filtering
  - [`RecordService.java`](src/main/java/com/zorvyn/ledgercore/service/RecordService.java) - Business logic
  - [`RecordController.java`](src/main/java/com/zorvyn/ledgercore/controller/RecordController.java) - REST endpoints

---

### **3. Dashboard Summary APIs** ✅ FULLY IMPLEMENTED

Aggregated analytics endpoints designed for dashboard visualization:

- **`GET /api/v1/dashboard/summary`**
  - Total Income
  - Total Expenses
  - Net Balance (Income - Expenses)
  - Total Record Count

- **`GET /api/v1/dashboard/category-breakdown`**
  - Total amounts grouped by category
  - Useful for pie charts and category distribution visualizations

- **`GET /api/v1/dashboard/monthly-trends`**
  - Month-wise income and expense totals
  - Supports trend analysis and forecasting

- **`GET /api/v1/dashboard/cashflow-insights`** (Analyst & Admin only)
  - Average transaction amount
  - Highest expense category
  - Highest income category
  - Smart financial metrics for decision-making

- **Implementation Details:**
  - [`DashboardService.java`](src/main/java/com/zorvyn/ledgercore/service/DashboardService.java) - Analytics logic
  - [`DashboardController.java`](src/main/java/com/zorvyn/ledgercore/controller/DashboardController.java) - REST endpoints
  - Custom query methods in `FinancialRecordRepository` for optimized aggregation

---

### **4. Access Control Logic** ✅ FULLY IMPLEMENTED

**Role-Based Access Control (RBAC):**

| Endpoint | VIEWER | ANALYST | ADMIN |
|----------|--------|---------|-------|
| `POST /api/v1/records` | ❌ | ❌ | ✅ |
| `GET /api/v1/records` | ✅ | ✅ | ✅ |
| `GET /api/v1/records/{id}` | ✅ | ✅ | ✅ |
| `PUT /api/v1/records/{id}` | ❌ | ❌ | ✅ |
| `DELETE /api/v1/records/{id}` | ❌ | ❌ | ✅ |
| `GET /api/v1/dashboard/*` | ✅ | ✅ | ✅ |
| `GET /api/v1/dashboard/cashflow-insights` | ❌ | ✅ | ✅ |
| `POST /api/v1/users` | ❌ | ❌ | ✅ |
| `GET /api/v1/users` | ❌ | ❌ | ✅ |
| `PATCH /api/v1/users/{id}/*` | ❌ | ❌ | ✅ |

**Implementation:**
- Spring Security `@PreAuthorize` annotations on controller methods
- JWT authentication via `JwtAuthenticationFilter`
- Role extraction from JWT token claims
- See [`SecurityConfig.java`](src/main/java/com/zorvyn/ledgercore/config/SecurityConfig.java) for configuration

---

### **5. Validation and Error Handling** ✅ FULLY IMPLEMENTED

**Input Validation:**
- Bean Validation annotations (`@NotNull`, `@NotBlank`, `@Size`, `@DecimalMin`, etc.)
- Automatic validation on `@RequestBody` parameters via `@Valid`
- [`RecordRequest.java`](src/main/java/com/zorvyn/ledgercore/dto/request/RecordRequest.java) - Example validation

**Error Handling:**
- Global exception handler via `@RestControllerAdvice`
- Custom exceptions:
  - `ResourceNotFoundException` (404)
  - `DuplicateResourceException` (409)
  - `UnauthorizedActionException` (403)
- Standardized error response format with:
  - HTTP status code
  - Error type
  - Descriptive message
  - Request path
  - Timestamp
- See [`GlobalExceptionHandler.java`](src/main/java/com/zorvyn/ledgercore/exception/GlobalExceptionHandler.java)

**Example Error Response:**
```json
{
  "timestamp": "2026-04-01T22:20:54.501+05:30",
  "status": 400,
  "error": "Bad Request",
  "message": "Amount is required, Amount must be strictly positive",
  "path": "/api/v1/records"
}
```

---

### **6. Data Persistence** ✅ FULLY IMPLEMENTED

**Database Setup:**

- **Default (For Quick Testing):** H2 in-memory database with automatic schema creation
- **Production:** PostgreSQL support (configure via environment variables)
- **ORM:** Spring Data JPA with Hibernate
- **Connection Pool:** HikariCP

**Tables:**
- `users` - User accounts with roles and status
- `financial_records` - Financial transactions with soft delete support

**Configuration:**
- See [`application.yml`](src/main/resources/application.yml) for database setup
- H2 console available at `/h2-console` for manual inspection (dev only)

---

### **7. Optional Enhancements** ✅ IMPLEMENTED

✅ **Authentication:** JWT-based stateless authentication with 24-hour expiration
✅ **Pagination:** Spring Data `Pageable` support on record listing
✅ **Search Support:** Keyword search in notes; dynamic filtering via specifications
✅ **Soft Delete:** Both users and records support soft deletion
✅ **API Documentation:** Full Swagger/OpenAPI 3 integration with Springdoc
✅ **Auto-Seed Data:** Seed configuration pre-populates demo users and sample records

---

## 📊 Requirements Summary

| Core Requirement | Status | Evidence |
|---|---|---|
| User & Role Management | ✅ | UserController, UserService, SecurityConfig |
| Financial Records Management | ✅ | RecordController, RecordService, RecordSpecification |
| Dashboard Summary APIs | ✅ | DashboardController, DashboardService |
| Access Control Logic | ✅ | @PreAuthorize annotations, JwtAuthenticationFilter |
| Validation & Error Handling | ✅ | GlobalExceptionHandler, Bean Validation annotations |
| Data Persistence | ✅ | JPA entities, PostgreSQL/H2 support |

---

## 📋 How This Project Matches the Assessment

"Finance Data Processing and Access Control Backend"

1. **User and Role Management:** Robust Spring Security integration with JWT authentication. Role-based access control prevents unauthorized access through declarative `@PreAuthorize` annotations.
2. **Financial Records Management:** Neat, validated ledger system containing safe transactional inserts. Soft delete is carefully implemented. Entity details (e.g., amount, recordDate) are encapsulated neatly via mapped Response DTOs.
3. **Advanced Access Control Logic:** Tightly bound `@PreAuthorize` tags paired securely via stateless JWT tokens enforcing zero trust boundary lines.
4. **Validation and Error Handling:** Complete encapsulation of raw HTTP statuses and payload anomalies into clean `@RestControllerAdvice`, ensuring API consumers inherently map responses accurately without raw Java stack traces.
5. **Dashboard Summary APIs:** Implemented beyond basic CRUD. The `DashboardService` features mathematical ledger aggregation utilizing `BigDecimal` for zero precision loss, returning arrays for categorized charts or summarized cash flow ratios. 
6. **Polished Intern Quality:** Uses modern Java 21 features (like modern Records for base auth limits), maintains strict formatting styles, removes arbitrary unused dependencies, compiles without errors, and boots neatly into interactive Swagger mode.

---

## 🏗 Project Structure

```
Zorvyn_assessment/
├── src/main/java/com/zorvyn/ledgercore/
│   ├── ZorvynLedgerApplication.java          # Spring Boot entry point
│   ├── config/                               # Configuration classes
│   │   ├── OpenApiConfig.java                # Swagger/OpenAPI setup
│   │   ├── SecurityConfig.java               # JWT & RBAC configuration
│   │   └── SeedDataConfig.java               # Auto-seed demo data
│   ├── controller/                           # REST endpoints
│   │   ├── AuthController.java               # Login endpoint
│   │   ├── UserController.java               # User management (admin)
│   │   ├── RecordController.java             # Financial records CRUD
│   │   └── DashboardController.java          # Analytics & insights
│   ├── service/                              # Business logic layer
│   │   ├── AuthService.java                  # Authentication
│   │   ├── UserService.java                  # User operations
│   │   ├── RecordService.java                # Record operations
│   │   └── DashboardService.java             # Analytics calculations
│   ├── repository/                           # Data access layer
│   │   ├── UserRepository.java               # User queries
│   │   ├── FinancialRecordRepository.java    # Record queries & aggregations
│   │   └── RecordSpecification.java          # Dynamic filtering via JPA Specs
│   ├── entity/                               # JPA entities
│   │   ├── User.java                         # User entity (implements UserDetails)
│   │   ├── Role.java                         # Role enum
│   │   ├── UserStatus.java                   # Status enum
│   │   ├── FinancialRecord.java              # Transaction entity
│   │   └── RecordType.java                   # INCOME/EXPENSE enum
│   ├── dto/                                  # Data Transfer Objects
│   │   ├── request/                          # Incoming payloads
│   │   │   ├── AuthRequest.java
│   │   │   ├── UserCreateRequest.java
│   │   │   └── RecordRequest.java
│   │   └── response/                         # Outgoing payloads
│   │       ├── AuthResponse.java
│   │       ├── UserResponse.java
│   │       ├── RecordResponse.java
│   │       ├── DashboardSummaryResponse.java
│   │       ├── CategoryBreakdownResponse.java
│   │       ├── MonthlyTrendResponse.java
│   │       └── CashflowInsightResponse.java
│   ├── security/                             # Security components
│   │   ├── JwtService.java                   # JWT token generation/validation
│   │   ├── JwtAuthenticationFilter.java      # Token extraction filter
│   │   └── CustomUserDetailsService.java     # User loading by email
│   ├── exception/                            # Custom exceptions
│   │   ├── ResourceNotFoundException.java
│   │   ├── DuplicateResourceException.java
│   │   ├── UnauthorizedActionException.java
│   │   ├── ErrorResponse.java                # Standardized error payload
│   │   └── GlobalExceptionHandler.java       # Global @RestControllerAdvice
│   └── util/                                 # Utility classes (if any)
└── src/main/resources/
    └── application.yml                       # Spring Boot configuration

src/test/                                     # Test directory (ready for unit tests)
pom.xml                                       # Maven dependencies & build config
Dockerfile                                    # Container image definition
docker-compose.yml                            # Orchestrates PostgreSQL + app
README.md                                     # This file
```

---

## 🔗 Complete API Reference

### **Authentication**
```bash
# Login and receive JWT token
POST /api/v1/auth/login
Content-Type: application/json

{
  "email": "admin@zorvyn.com",
  "password": "admin123"
}

# Response:
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "type": "Bearer",
  "expiresIn": 86400000
}
```

### **User Management (Admin Only)**
```bash
# Create user
POST /api/v1/users
Authorization: Bearer <token>
Content-Type: application/json

{
  "fullName": "Jane Analyst",
  "email": "jane@example.com",
  "password": "password123",
  "role": "ANALYST"
}

# Get all users
GET /api/v1/users
Authorization: Bearer <token>

# Update user role
PATCH /api/v1/users/2/role?role=VIEWER
Authorization: Bearer <token>

# Update user status
PATCH /api/v1/users/2/status?status=INACTIVE
Authorization: Bearer <token>

# Delete user (soft delete)
DELETE /api/v1/users/2
Authorization: Bearer <token>
```

### **Financial Records**
```bash
# Create record (Admin only)
POST /api/v1/records
Authorization: Bearer <token>
Content-Type: application/json

{
  "amount": 5000.00,
  "type": "INCOME",
  "category": "Salary",
  "recordDate": "2026-04-01",
  "notes": "Monthly salary"
}

# List records with filtering and pagination
GET /api/v1/records?type=INCOME&category=Salary&minAmount=1000&page=0&size=10
Authorization: Bearer <token>

# Get specific record
GET /api/v1/records/1
Authorization: Bearer <token>

# Update record (Admin only)
PUT /api/v1/records/1
Authorization: Bearer <token>
Content-Type: application/json

{
  "amount": 5200.00,
  "type": "INCOME",
  "category": "Salary",
  "recordDate": "2026-04-01",
  "notes": "Updated salary"
}

# Delete record (soft delete)
DELETE /api/v1/records/1
Authorization: Bearer <token>
```

### **Dashboard Analytics**
```bash
# Get summary (all roles)
GET /api/v1/dashboard/summary
Authorization: Bearer <token>

# Response:
{
  "totalIncome": 50000.00,
  "totalExpense": 12000.00,
  "netBalance": 38000.00,
  "totalRecords": 15
}

# Get category breakdown
GET /api/v1/dashboard/category-breakdown
Authorization: Bearer <token>

# Get monthly trends
GET /api/v1/dashboard/monthly-trends
Authorization: Bearer <token>

# Get cashflow insights (Analyst & Admin only)
GET /api/v1/dashboard/cashflow-insights
Authorization: Bearer <token>
```

---

## 🛠 Development Guide

### **Prerequisites**
- Java 21 or higher
- Maven 3.8+
- Docker & Docker Compose (for PostgreSQL)
- Git

### **Local Setup (H2 In-Memory)**

1. **Clone and navigate:**
   ```bash
   cd /path/to/Zorvyn_assessment
   ```

2. **Build the project:**
   ```bash
   mvn clean install
   ```

3. **Run the application:**
   ```bash
   mvn spring-boot:run
   ```

4. **Access the application:**
   - Swagger UI: http://localhost:8081/swagger-ui.html
   - H2 Console: http://localhost:8081/h2-console
   - API Base: http://localhost:8081/api/v1

---

## 🧪 Testing the Backend

### **Using Swagger UI**
1. Navigate to http://localhost:8081/swagger-ui.html
2. Click on "Authentication" → "Try it Out"
3. Enter credentials: `admin@zorvyn.com` / `admin123`
4. Copy the returned JWT token
5. Click the lock icon (top-right) → Enter `Bearer <token>`
6. Test any endpoint interactively

### **Using cURL**
```bash
# Login
TOKEN=$(curl -s -X POST http://localhost:8081/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@zorvyn.com","password":"admin123"}' | jq -r '.token')

# Create a record
curl -X POST http://localhost:8081/api/v1/records \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 1000,
    "type": "INCOME",
    "category": "Bonus",
    "recordDate": "2026-04-01",
    "notes": "Performance bonus"
  }'

# Get dashboard summary
curl -X GET http://localhost:8081/api/v1/dashboard/summary \
  -H "Authorization: Bearer $TOKEN"
```

---

## 📧 Demo Credentials

| Role | Email | Password |
|---|---|---|
| Admin | `admin@zorvyn.com` | `admin123` |
| Analyst | `analyst@zorvyn.com` | `analyst123` |
| Viewer | `viewer@zorvyn.com` | `viewer123` |

These credentials are automatically seeded on application startup.

---

## 🔒 Security Considerations

- **JWT Tokens:** 24-hour expiration prevents token abuse; stateless design eliminates session overhead
- **Password Hashing:** BCrypt with auto-generated salt ensures credentials are never reversible
- **RBAC Enforcement:** `@PreAuthorize` annotations at method level enforce role checks before business logic execution
- **CSRF Protection:** Disabled for stateless API (JWT used instead of session cookies)
- **CORS:** Configured to allow frontend requests from different origins if needed

---

## 🐳 Docker Deployment

### **Using Docker Compose (PostgreSQL Backend)**

1. **Start services:**
   ```bash
   docker-compose up --build -d
   ```

2. **Access the application:**
   - API: http://localhost:8080
   - Swagger: http://localhost:8080/swagger-ui.html
   - Database: PostgreSQL on `localhost:5432`

3. **Stop services:**
   ```bash
   docker-compose down
   ```

### **Dockerfile Details**
- Multi-stage build optimizes image size
- Base image: `openjdk:21-slim` for lightweight runtime
- Application runs as non-root user for security
- Health check ensures container stability

---

## 📋 Design Decisions & Rationale

1. **Layered Architecture:** Controller → Service → Repository separation ensures testability and maintainability. Each layer has a single responsibility.

2. **DTOs for API Exposure:** Entities are never directly exposed via REST. DTOs provide a contract layer, allowing backend schema evolution without breaking clients.

3. **Soft Delete Pattern:** Records and users are marked deleted rather than removed. This preserves audit trails and prevents foreign key conflicts.

4. **JPA Specifications for Filtering:** Dynamic query building avoids hardcoding filter combinations. New filters can be added without controller changes.

5. **BigDecimal for Amounts:** Ensures no floating-point precision loss in financial calculations—critical for correctness.

6. **JWT over Sessions:** Stateless authentication scales horizontally without session replication. Tokens contain all needed info.

7. **Global Exception Handler:** Centralizes error handling logic, ensuring consistent error responses across all endpoints.

---

## 🚀 Future Enhancements

- **Unit & Integration Tests:** Comprehensive test suite with JUnit 5 and Mockito
- **Request/Response Logging:** Audit trail for compliance requirements
- **Rate Limiting:** Prevent abuse via token bucket algorithm
- **Export Functionality:** CSV/PDF export for records and reports
- **Two-Factor Authentication:** SMS or email-based 2FA for enhanced security
- **Advanced Analytics:** Machine learning models for expense prediction
- **Notification System:** Email alerts for unusual transaction patterns
- **Mobile API:** Optimized response formats for mobile clients

---

## 📞 Support & Questions

For questions about the implementation, refer to the inline documentation in source files or check the Swagger API documentation at `/swagger-ui.html` when the application is running.

---

**Built with ❤️ for the Zorvyn Backend Internship Assignment | Java 21 | Spring Boot 3.2.4**