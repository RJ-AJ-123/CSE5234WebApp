# Tessera — CSE 5234 Three-Tier E-Commerce App

A three-tier online store built across the CSE 5234 labs. Architecture diagram, local-to-AWS mapping and security choices: [`docs/architecture.md`](docs/architecture.md).

| Tier | Technology | Location |
| --- | --- | --- |
| Presentation | React 19 + TypeScript + Vite | [`frontend/`](frontend/) |
| Business logic | Java 21 / Spring Boot REST microservices, deployed as AWS Lambda behind API Gateway | [`services/`](services/) |
| Data | MySQL 8 (AWS RDS) | [`services/database/`](services/database/) |

## Repository layout

```
frontend/                     React storefront (home, catalog, about, contact, cart, checkout, confirmation)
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
docs/                         Architecture, acceptance criteria, test results, team handoff log
docs/design/                  Design assets
```

Each service folder has its own README with endpoint details and example Lambda events.

## Running locally

### Quick start: everything in Docker (recommended)

Requires only Git and Docker Desktop (Compose v2). No JDK, Node.js, MySQL or AWS account is needed. Free host ports **8000** (website) and **3307** (MySQL).

```bash
git clone <repository-url> && cd <repository-folder>
cp .env.example .env        # PowerShell: Copy-Item .env.example .env
# edit .env: MYSQL_ROOT_PASSWORD=<any value>, used only by the local MySQL container
docker compose up --build
```

`docker compose` stops with "Set MYSQL_ROOT_PASSWORD in .env" if `.env` is missing. The first build downloads Maven and npm dependencies and takes several minutes; later starts are fast.

Then open **http://localhost:8000**. This starts:

| Container | What it is |
| --- | --- |
| `db` | MySQL 8.4, initialised from `services/database/schema.sql` and `seed.sql` (host port 3307) |
| `inventory`, `order-processing`, `payment`, `ship` | The four Spring Boot services |
| `web` | The built React app behind nginx, which also routes `/api/*` to the services, the job API Gateway does in AWS |

In AWS, order-processing sends shipping requests through EventBridge. Locally it posts them straight to the ship service (`SHIPPING_HTTP_BASE_URL`), so no AWS account or credentials are needed.

Check that it works (in a second terminal):

```bash
curl http://localhost:8000/api/inventory-management/inventory      # JSON array of 20 products
docker compose exec db sh -c 'mysql -uroot -p"$MYSQL_ROOT_PASSWORD" cse5234'   # MySQL shell on the store database
```

```sql
SELECT PRODUCT_ID, NAME, AVAILABLE_QUANTITY FROM ITEM;
SELECT CONFIRMATION_NUMBER, CUSTOMER_EMAIL, TOTAL_PRICE, STATUS FROM CUSTOMER_ORDER ORDER BY ID DESC;
```

**Database schema and seed.** The `db` container runs `services/database/schema.sql` and `seed.sql` only when its volume is empty (first start). That fresh schema already includes every migration. If you ran an older version of this project before, the old volume keeps the old tables: either reset it with `docker compose down -v` (deletes all local orders), or apply the migrations in `services/database/migrations/` as described in [`services/database/README.md`](services/database/README.md) (`003_drop_card_columns.sql` removes stored card numbers and CVVs, `004_order_totals.sql` adds confirmation number, total, customer email and line prices).

`docker compose down` stops everything; `docker compose down -v` also deletes the local database.

### Manual setup (without Docker)

Prerequisites: Node.js **22.12+** (Vitest 5 and Vite 8 do not run on older Node), JDK 21, Maven 3.8+ (3.9 recommended), and a MySQL 8 server.

1. Load the store database (`schema.sql` creates `cse5234`; on an existing database run the migrations instead, see [`services/database/README.md`](services/database/README.md)):

   ```bash
   mysql -u root -p < services/database/schema.sql
   mysql -u root -p < services/database/seed.sql
   ```

   The payment and ship services create their own databases (`cse5234_payment`, `cse5234_shipping`) on startup.

2. Start each service in its own terminal. [`services/.env.example`](services/.env.example) lists every variable. Two of them differ per service, so set them per terminal rather than once for the whole shell: `DB_URL` (payment and ship use their own database) and `PORT` (leave it unset; each service has its own default port).

   ```bash
   # common to every terminal (bash; in PowerShell use $env:DB_USERNAME="root" etc.)
   export DB_USERNAME=root DB_PASSWORD=<your-local-password>

   DB_URL=jdbc:mysql://localhost:3306/cse5234 \
     mvn -f services/inventory-management/pom.xml spring-boot:run          # :8081
   DB_URL=jdbc:mysql://localhost:3306/cse5234_payment \
     mvn -f services/payment/pom.xml spring-boot:run                       # :8082
   DB_URL=jdbc:mysql://localhost:3306/cse5234_shipping \
     mvn -f services/ship/pom.xml spring-boot:run                          # :8083
   DB_URL=jdbc:mysql://localhost:3306/cse5234 \
   INVENTORY_BASE_URL=http://localhost:8081 PAYMENT_BASE_URL=http://localhost:8082 \
   SHIPPING_HTTP_BASE_URL=http://localhost:8083 AWS_REGION=us-east-2 \
     mvn -f services/order-processing/pom.xml spring-boot:run              # :8080
   ```

   Each service can be called directly, for example `curl http://localhost:8081/inventory-management/inventory`.

3. Start the frontend:

   ```bash
   cd frontend
   npm ci
   cp .env.example .env.local   # optional; PowerShell: Copy-Item .env.example .env.local
   npm run dev                  # http://localhost:5173
   ```

   The Vite dev server proxies the same `/api/*` routes that nginx serves in Docker (see `frontend/vite.config.ts`), so the browser reaches all four services from step 2 through one URL and needs no CORS setup:

   | Dev server path | Service |
   | --- | --- |
   | `/api/inventory-management/*` | inventory-management, `http://localhost:8081` |
   | `/api/order-processing/*` | order-processing, `http://localhost:8080` |
   | `/api/payment` | payment, `http://localhost:8082` |
   | `/api/shipping` | ship, `http://localhost:8083` |

   `VITE_API_URL` defaults to `/api` in dev, so `.env.local` is only needed to change something: set `VITE_API_URL` to the API Gateway stage URL to use the shared AWS API instead, or set `DEV_INVENTORY_URL`, `DEV_ORDER_URL`, `DEV_PAYMENT_URL` or `DEV_SHIPPING_URL` if a service runs on another port. Check the proxy with `curl http://localhost:5173/api/inventory-management/inventory`. If a service is not running, the dev server logs `[dev proxy] ... failed` and the store shows "Couldn't load products".

## Tests

Recorded runs with raw output are in [`docs/test-results/`](docs/test-results/README.md).

| Area | Command | What is covered |
| --- | --- | --- |
| Frontend | `cd frontend && npm ci && npm test` (`npm ci` once, after cloning) | Order pricing, stock status, card formatting, payment/shipping validation, and how the order API maps 200/400/402/409 responses |
| inventory-management | `mvn -f services/inventory-management/pom.xml test` | Product lookup by ID and name (case, LIKE escaping) and the REST endpoints, including 404s |
| order-processing | `mvn -f services/order-processing/pom.xml test` | Request validation, all-or-nothing stock rejection (409), order totals, payment decline (402), inventory outage (502), shipping events; plus transaction tests on H2 (rollback, concurrent buyers) |
| payment | `mvn -f services/payment/pom.xml test` | Card, CVV and amount validation; only a masked card number is stored |
| ship | `mvn -f services/ship/pom.xml test` | Shipment validation, idempotent duplicate events, SNS/EventBridge event parsing |
| batch-processor | `mvn -f services/batch-processor/pom.xml test` | Build check only; the module has no tests |

The backend tests need no database: order-processing's transaction tests use an in-memory H2 database.

Without a local JDK and Maven, run the backend tests in Docker:

```bash
# PowerShell: replace "$PWD/services" with "${PWD}/services" and the line breaks with backticks
docker run --rm -v "$PWD/services:/src" -w /src maven:3.9-eclipse-temurin-21 \
  sh -c 'for s in inventory-management order-processing payment ship; do mvn -q -f $s/pom.xml test || exit 1; done'
```

## Deployment

GitHub Actions workflows in `.github/workflows/` package each service and deploy it to AWS Lambda, and deploy the frontend to AWS Amplify. They read `AWS_ACCESS_KEY_ID` and `AWS_SECRET_ACCESS_KEY` from the repository's Actions secrets; no credentials are stored in the repository. The frontend workflow also needs two repository variables (Settings → Secrets and variables → Actions → Variables): `VITE_API_URL` (the API Gateway stage URL, `https://<api-id>.execute-api.us-east-2.amazonaws.com/dev`) and `AMPLIFY_APP_ID` (the ID of the Amplify app `cse5234-store`). `infra/teardown.sh` takes the AWS IDs as environment variables; see [`infra/README.md`](infra/README.md). How each local component maps to its AWS service is in [`docs/architecture.md`](docs/architecture.md#3-cloud-mapping-local-component--aws-service).
