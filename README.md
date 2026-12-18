# Procurement & Inventory Management System

A backend application built with **Microservices Architecture** using Java 21, Spring Boot 3.5.16, PostgreSQL 16, Flyway, and Docker Compose.

This system manages supplier information, product catalogs, warehouse inventory, purchase orders (PO), and goods receipt notes (GRN). It demonstrates backend engineering practices, service separation, database management, and inter-service communication.

## 1. System Architecture

The application consists of two independent Spring Boot microservices and one PostgreSQL database instance with separate databases for each service.

```text
procurement-inventory-system/
│
├── docker/
│   └── init-db.sql
│
├── inventory-service/
│   ├── src/
│   └── Dockerfile
│
├── procurement-service/
│   ├── src/
│   └── Dockerfile
│
├── docker-compose.yml
└── README.md
```

### Service Responsibilities

**Inventory Service — Port 8081**

Responsible for:
- Supplier management.
- Product catalog management.
- Stock-in, stock-out, and stock adjustments.
- Stock availability tracking.
- Inventory movement history.
- Inventory reporting and valuation.

**Procurement Service — Port 8082**

Responsible for:
- Purchase order creation and management.
- Purchase order approval and cancellation.
- Goods receipt note processing.
- Receiving goods against approved purchase orders.
- Synchronizing received stock with Inventory Service.

### Inter-Service Communication

The Procurement Service communicates synchronously with the Inventory Service using Spring `RestClient`.

The integration handles two main scenarios:

1. **Purchase Order Creation**
   - Validates supplier information.
   - Validates product information.
   - Creates a purchase order with `DRAFT` status.

2. **Goods Receipt Processing**
   - Validates the purchase order.
   - Processes received quantities.
   - Sends stock-in requests to Inventory Service.
   - Updates inventory through stock movement records.

Each service maintains its own database to ensure separation of data ownership.

## 2. Technology Stack

| Category | Technology |
|---|---|
| Programming Language | Java 21 |
| Framework | Spring Boot 3.5.16 |
| Build Tool | Maven |
| API | RESTful API |
| ORM | Spring Data JPA / Hibernate |
| Database | PostgreSQL 16 |
| Database Migration | Flyway |
| API Documentation | Springdoc OpenAPI / Swagger UI |
| HTTP Client | Spring RestClient |
| Validation | Jakarta Bean Validation |
| Monitoring | Spring Boot Actuator |
| Containerization | Docker |
| Orchestration | Docker Compose |

## 3. Assessment Requirements

This project demonstrates the following middle-level backend development concepts.

### 3.1 Spring IoC (Inversion of Control)

Implemented using:
- Constructor-based dependency injection.
- `@Service` for business logic components.
- `@Repository` for data access components.
- `@Component` for reusable application components.
- `@Configuration` and `@Bean` for explicit bean configuration.

Example: `RestClientConfig` provides a reusable RestClient bean for inter-service communication.

### 3.2 Java Stream API

Applied in service-layer processing and reporting, including:
- Filtering collections.
- Mapping entities into DTOs.
- Grouping data.
- Sorting results.
- Aggregating numerical values.

Examples include report generation and DTO transformation.

### 3.3 Intermediate Native SQL Query

Implemented using PostgreSQL Native SQL queries in `ReportRepository`.

SQL features include:
- `LEFT JOIN` for combining related data.
- `COALESCE` for handling nullable values.
- `SUM(CASE WHEN ...)` for conditional aggregation.
- `GROUP BY` for data summarization.
- Nullable parameter casting for optional filtering.

These queries support inventory valuation, movement summaries, and low-stock reporting.

### 3.4 Containerization & Microservices

Implemented using:
- Multi-stage Dockerfiles for each Spring Boot service.
- Docker Compose for application orchestration.
- PostgreSQL container with persistent volume.
- Separate databases for Inventory and Procurement.
- Container-to-container communication through Docker networking.
- Health checks and service startup dependencies.

## 4. Database Architecture

The system uses PostgreSQL 16 with two separate databases:

| Service | Database |
|---|---|
| Inventory Service | `inventory_db` |
| Procurement Service | `procurement_db` |

Database initialization is handled through:

`docker/init-db.sql`

Database schema migrations are managed independently by Flyway in each service.

This separation ensures that each microservice owns and manages its own data.

## 5. Getting Started

### Prerequisites

Make sure the following tools are installed:

- Java 21 (optional for running outside Docker).
- Maven (optional if Maven Wrapper is included).
- Docker Desktop.
- Git.

### Run with Docker Compose

Navigate to the project root directory:

```powershell
cd procurement-inventory-system
```

Build and start all containers:

```powershell
docker compose up --build -d
```

Check container status:

```powershell
docker compose ps
```

View application logs:

```powershell
docker compose logs -f inventory-service procurement-service
```

### Stop Containers

```powershell
docker compose down
```

To remove containers and database volumes:

```powershell
docker compose down -v
```

**Warning:** The `-v` option permanently removes the PostgreSQL data stored in the Compose volume.

## 6. API Documentation & Health Checks

Swagger UI provides interactive API documentation for each service.

| Service | Base URL | Swagger UI | Health Check |
|---|---|---|---|
| Inventory | `localhost:8081` | `/swagger-ui.html` | `/actuator/health` |
| Procurement | `localhost:8082` | `/swagger-ui.html` | `/actuator/health` |

Full URLs:

**Inventory Service**
- Swagger: http://localhost:8081/swagger-ui.html
- OpenAPI JSON: http://localhost:8081/v3/api-docs
- Health: http://localhost:8081/actuator/health

**Procurement Service**
- Swagger: http://localhost:8082/swagger-ui.html
- OpenAPI JSON: http://localhost:8082/v3/api-docs
- Health: http://localhost:8082/actuator/health

Note: Swagger UI is available when Springdoc OpenAPI dependencies and the default Swagger UI path are configured correctly.

## 7. API Endpoints

The application provides **27 REST API endpoints** across two microservices.

### 7.1 Inventory Service — 20 Endpoints

Base URL: `http://localhost:8081`

**Inventory Management — 5 Endpoints**

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/inventory/{productId}/movements` | Get paginated stock movement history |
| GET | `/api/inventory/{productId}/availability` | Check stock availability |
| POST | `/api/inventory/{productId}/stock-out` | Deduct product stock |
| POST | `/api/inventory/{productId}/stock-in` | Add product stock |
| POST | `/api/inventory/{productId}/adjustment` | Adjust stock quantity |

**Product Management — 6 Endpoints**

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/products` | List and filter products |
| GET | `/api/products/{id}` | Get product details |
| GET | `/api/products/sku/{sku}` | Find product by SKU |
| POST | `/api/products` | Create a product |
| PUT | `/api/products/{id}` | Update product information |
| DELETE | `/api/products/{id}` | Soft delete a product |

**Inventory Reports — 3 Endpoints**

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/reports/valuation-by-category` | Get stock valuation grouped by category |
| GET | `/api/reports/movement-summary` | Get aggregated stock movement per product |
| GET | `/api/reports/low-stock` | Get products below their reorder point |

**Supplier Management — 6 Endpoints**

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/suppliers` | List and search suppliers |
| GET | `/api/suppliers/{id}` | Get supplier details |
| POST | `/api/suppliers` | Create a supplier |
| PUT | `/api/suppliers/{id}` | Update supplier information |
| DELETE | `/api/suppliers/{id}` | Deactivate a supplier |

### 7.2 Procurement Service — 7 Endpoints

Base URL: `http://localhost:8082`

**Goods Receipt Management — 2 Endpoints**

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/goods-receipts` | List goods receipts |
| POST | `/api/goods-receipts` | Receive goods and synchronize inventory stock |

**Purchase Order Management — 5 Endpoints**

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/purchase-orders` | List purchase orders |
| GET | `/api/purchase-orders/{id}` | Get purchase order details |
| POST | `/api/purchase-orders` | Create a purchase order with DRAFT status |
| POST | `/api/purchase-orders/{id}/approve` | Approve a purchase order |
| POST | `/api/purchase-orders/{id}/cancel` | Cancel a purchase order |

## 8. Error Handling

Both services implement centralized exception handling through `GlobalExceptionHandler`.

The application returns consistent JSON error responses.

Example:

```json
{
  "status": 409,
  "code": "DUPLICATE_RESOURCE",
  "message": "PO number already exists: PO-2026-001"
}
```

Supported error codes include:

| Error Code | HTTP Status | Description |
|---|---|---|
| `RESOURCE_NOT_FOUND` | 404 | Requested resource does not exist |
| `DUPLICATE_RESOURCE` | 409 | Duplicate resource detected |
| `BUSINESS_RULE_VIOLATION` | 409 | Business rule violation |
| `VALIDATION_ERROR` | 400 | Invalid request data |
| `CONSTRAINT_VIOLATION` | 400 | Request constraint violation |
| `DATA_INTEGRITY_VIOLATION` | 409 | Database integrity violation |
| `UPSTREAM_SERVICE_ERROR` | Varies | Upstream service communication error |
| `INTERNAL_ERROR` | 500 | Unexpected internal application error |

## 9. API Testing Examples

The following examples demonstrate the main business workflows.

### 9.1 Create Supplier

**POST** `/api/suppliers`

```json
{
  "supplierCode": "SUP-001",
  "companyName": "PT Sumber Jaya",
  "contactPerson": "Budi Santoso",
  "email": "sales@sumberjaya.co.id",
  "phone": "081234567890",
  "address": "Jakarta"
}
```

### 9.2 Create Purchase Order

**POST** `/api/purchase-orders`

```json
{
  "poNumber": "PO-2026-002",
  "supplierId": "<SUPPLIER_ID>",
  "notes": "Restock Laptop",
  "createdBy": "procurement-admin",
  "items": [
    {
      "productId": "<PRODUCT_ID>",
      "quantity": 10,
      "unitPrice": 15000000
    }
  ]
}
```

A valid supplier and product must exist in Inventory Service before the purchase order can be created.

### 9.3 Receive Goods (GRN)

**POST** `/api/goods-receipts`

```json
{
  "grnNumber": "GRN-2026-001",
  "purchaseOrderId": "<PO_ID>",
  "notes": "Partial delivery",
  "receivedBy": "warehouse-1",
  "items": [
    {
      "productId": "<PRODUCT_ID>",
      "quantityReceived": 4
    }
  ]
}
```

The Procurement Service processes the goods receipt and sends stock-in requests to Inventory Service.

## 10. Business Workflow

The primary procurement and inventory workflow is:

```text
Supplier Registration
        |
        v
Product Registration
        |
        v
Create Purchase Order
        |
        v
Validate Supplier & Product
        |
        v
Purchase Order (DRAFT)
        |
        v
Approve Purchase Order
        |
        v
Receive Goods (GRN)
        |
        v
Update Inventory Stock
        |
        v
Record Stock Movement
```

This workflow demonstrates the interaction between two independent microservices while maintaining separate data ownership.

## 11. Key Engineering Considerations

- **Data Ownership:** Each microservice manages its own database.
- **Database Migration:** Flyway manages version-controlled database schema changes.
- **Dependency Management:** Spring IoC and constructor injection promote loose coupling.
- **Data Processing:** Java Stream API supports collection processing and reporting.
- **SQL Optimization:** Native SQL queries handle reporting and aggregation at the database level.
- **Service Integration:** RestClient enables synchronous communication between services.
- **Containerization:** Docker Compose simplifies local environment setup and deployment.

---

**Project:** Procurement & Inventory Management System  
**Architecture:** Microservices  
**Runtime:** Java 21  
**Framework:** Spring Boot 3.5.16  
**Database:** PostgreSQL 16