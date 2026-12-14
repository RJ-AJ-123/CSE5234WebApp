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
compose.yaml                  Runs the whole app locally (reads .env, see .env.example)
.github/workflows/            CI/CD: deploy each service to Lambda, frontend to Amplify
infra/                        AWS teardown script
nlp-llm/                      Lab 11 LLM exercises (not part of the store)
docs/design/                  Design assets
```

Each service folder has its own README with endpoint details and example Lambda events.

## Running locally

### Quick start: everything in Docker (recommended)

Requires only Docker Desktop. From the repository root:

```bash
cp .env.example .env        # then set MYSQL_ROOT_PASSWORD in .env (git-ignored)
docker compose up --build
```

Then open **http://localhost:8000**. This starts:

| Container | What it is |
| --- | --- |
| `db` | MySQL 8.4, initialised from `services/database/schema.sql` and `seed.sql` (host port 3307) |
| `inventory`, `order-processing`, `payment`, `ship` | The four Spring Boot services |
| `web` | The built React app behind nginx, which also routes `/api/*` to the services, the job API Gateway does in AWS |

In AWS, order-processing sends shipping requests through EventBridge. Locally it posts them straight to the ship service (`SHIPPING_HTTP_BASE_URL`), so no AWS account or credentials are needed. `docker compose down -v` stops everything and deletes the local database.

### Manual setup (without Docker)

Prerequisites: Node.js 20+, JDK 21, Maven 3.9+, and a MySQL 8 database.

1. Load the database from `services/database/`:

   ```sql
   SOURCE schema.sql;
   SOURCE seed.sql;
   ```

   The payment and ship services create their own databases (`cse5234_payment`, `cse5234_shipping`) on startup.

2. Set the variables listed in [`services/.env.example`](services/.env.example) in your shell (never commit real values), then start each service in its own terminal:

   ```bash
   mvn -f services/inventory-management/pom.xml spring-boot:run   # :8081
   mvn -f services/payment/pom.xml spring-boot:run                # :8082
   mvn -f services/ship/pom.xml spring-boot:run                   # :8083
   mvn -f services/order-processing/pom.xml spring-boot:run       # :8080
   ```

3. Start the frontend:

   ```bash
   cd frontend
   npm install
   cp .env.example .env.local   # set VITE_API_URL to the API base URL
   npm run dev                  # http://localhost:5173
   ```

## Tests

| Area | Command | What is covered |
| --- | --- | --- |
| Frontend | `cd frontend && npm test` | Order pricing, stock status, card formatting, payment/shipping validation, and how the order API maps 200/400/402/409 responses |
| inventory-management | `mvn -f services/inventory-management/pom.xml test` | Product lookup by ID and name (case, LIKE escaping) and the REST endpoints, including 404s |
| order-processing | `mvn -f services/order-processing/pom.xml test` | Request validation, all-or-nothing stock rejection (409), order totals, payment decline (402), inventory outage (502), shipping events; plus transaction tests on H2 (rollback, concurrent buyers) |
| payment | `mvn -f services/payment/pom.xml test` | Card, CVV and amount validation; only a masked card number is stored |
| ship | `mvn -f services/ship/pom.xml test` | Shipment validation, idempotent duplicate events, SNS/EventBridge event parsing |

Without a local JDK and Maven, run the backend tests in Docker:

```bash
docker run --rm -v "$PWD/services:/src" -w /src maven:3.9-eclipse-temurin-21 \
  sh -c 'for s in inventory-management order-processing payment ship; do mvn -q -f $s/pom.xml test || exit 1; done'
```

## Deployment

GitHub Actions workflows in `.github/workflows/` package each service and deploy it to AWS Lambda, and deploy the frontend to AWS Amplify. They read `AWS_ACCESS_KEY_ID` and `AWS_SECRET_ACCESS_KEY` from the repository's Actions secrets; no credentials are stored in the repository.
