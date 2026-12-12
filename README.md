# Tessera — CSE 5234 Three-Tier E-Commerce App

A three-tier online store built across the CSE 5234 labs:

| Tier | Technology | Location |
| --- | --- | --- |
| Presentation | React 19 + TypeScript + Vite | [`frontend/`](frontend/) |
| Business logic | Java 21 / Spring Boot REST microservices, deployed as AWS Lambda behind API Gateway | [`services/`](services/) |
| Data | MySQL 8 (AWS RDS) | [`services/database/`](services/database/) |

## Repository layout

```
frontend/                     React storefront (catalog, cart, checkout, order confirmation)
  src/api/                    REST client for the backend (inventory + order endpoints)
services/
  inventory-management/       GET products / stock from the ITEM table        (port 8081)
  order-processing/           Validates stock, takes payment, persists orders  (port 8080)
  payment/                    Payment authorization service                    (port 8082)
  ship/                       Shipping service (publishes shipping events)     (port 8083)
  batch-processor/            Scheduled Lambda that processes pending orders
  database/
    schema.sql                Creates the cse5234 database and tables
    seed.sql                  Inserts the 20 demo products
    migrations/               Incremental changes for an existing database
    catalog/, tools/          Product catalog data and import scripts
  .env.example                Environment variables the services read
.github/workflows/            CI/CD: deploy each service to Lambda, frontend to Amplify
infra/                        AWS teardown script
nlp-llm/                      Lab 11 LLM exercises (not part of the store)
docs/design/                  Design assets
```

Each service folder has its own README with endpoint details and example Lambda events.

## Running locally

### Prerequisites

- Node.js 20+ and npm
- JDK 21 and Maven 3.9+
- A MySQL 8 database (local or RDS)

### 1. Database

```sql
-- from services/database/
SOURCE schema.sql;
SOURCE seed.sql;
```

The payment and ship services create their own databases (`cse5234_payment`, `cse5234_shipping`) on startup; standalone scripts are in `services/payment/db/` and `services/ship/db/`.

### 2. Backend services

Set the variables listed in [`services/.env.example`](services/.env.example) in your shell (never commit real values), then start each service in its own terminal:

```bash
mvn -f services/inventory-management/pom.xml spring-boot:run   # :8081
mvn -f services/payment/pom.xml spring-boot:run                # :8082
mvn -f services/ship/pom.xml spring-boot:run                   # :8083
mvn -f services/order-processing/pom.xml spring-boot:run       # :8080
```

Build and run tests with `mvn -f services/<service>/pom.xml clean package`. `order-processing` includes `OrderStockTransactionTest`, which runs against an in-memory H2 database.

### 3. Frontend

```bash
cd frontend
npm install
cp .env.example .env.local   # set VITE_API_URL to the API base URL
npm run dev                  # http://localhost:5173
```

## Deployment

GitHub Actions workflows in `.github/workflows/` package each service and deploy it to AWS Lambda, and deploy the frontend to AWS Amplify. They read `AWS_ACCESS_KEY_ID` and `AWS_SECRET_ACCESS_KEY` from the repository's Actions secrets; no credentials are stored in the repository.
