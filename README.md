# PRODUCT MANAGEMENT SYSTEM

Spring Boot backend for product pricing and campaign-based discounts.

## Tech Stack
- Java 21
- Spring Boot 4
- Spring Web
- Spring Data JPA
- Bean Validation (Jakarta)
- MySQL
- Maven

## Features
- Create single and bulk products
- Fetch products with pagination
- Track product price history
- Create campaigns with per-product discount mapping
- Validate campaign rules (dates, duplicates, missing products, discount ranges)
- Refresh and apply campaign discounts
- Campaign lifecycle status:
  - `SCHEDULED`
  - `ACTIVE`
  - `ENDED`

## Project Structure
- `src/main/java/com/example/SaleCampaign/controller` - API endpoints
- `src/main/java/com/example/SaleCampaign/service` - business logic
- `src/main/java/com/example/SaleCampaign/entity` - JPA entities
- `src/main/java/com/example/SaleCampaign/repository` - JPA repositories
- `src/main/java/com/example/SaleCampaign/dto` - request/response models
- `src/main/resources/application.properties` - app config

## Configuration
By default, app reads DB values from environment variables:

- `DB_URL` (default: `jdbc:mysql://localhost:3306/Sale?createDatabaseIfNotExist=true`)
- `DB_USER` (default: `root`)
- `DB_PASS` (default: empty)

`spring.jpa.hibernate.ddl-auto=update` is enabled.

## Run Locally
1. Install Java 21 JDK.
2. Start MySQL.
3. From project root, run:

```bash
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

## API Endpoints
Base URL: `http://localhost:8080`

- `POST /api/products` - create one product
- `POST /api/products/saveproducts` - bulk create products
- `GET /api/products` - list products (paged)
- `GET /api/products/{productId}` - get product by id
- `GET /api/products/{productId}/price-history` - product price history (paged)
- `POST /api/campaigns` - create campaign
- `POST /api/admin/refresh-discounts` - recalculate campaign discount effects and statuses

## Campaign Status Logic
Status is updated during refresh (`/api/admin/refresh-discounts`):

- `ACTIVE` when `startDate <= today <= endDate`
- `ENDED` when `endDate < today`
- `SCHEDULED` otherwise

## API Docs
If springdoc is enabled and app is running:
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`

## Error Response Format
Errors are returned in a consistent JSON shape:

```json
{
  "timestamp": "2026-03-06T11:30:00Z",
  "status": 400,
  "error": "400 BAD_REQUEST",
  "message": "Validation failed",
  "path": "/api/campaigns",
  "errors": [
    { "field": "title", "message": "title is required" }
  ]
}
```

## Notes
- `postman/` is ignored in git (`.gitignore`) for local test collections.
- Run discount refresh after campaign creation to see current active/ended effects immediately.
