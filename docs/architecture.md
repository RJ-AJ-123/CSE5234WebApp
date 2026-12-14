# Architecture – Tessera store (CSE 5234 final, Option 1)

**Owner:** Architect David · **Written:** 2026-12-14 · **Covers:** AC-ARCH-1 (diagram), AC-ARCH-2 (cloud mapping), AC-ARCH-3 (security choices)

This document describes the system as it is in the repository. It does not describe planned work. Where something could not be checked from the repository (for example the live IAM policies in AWS), it says so.

The AWS deployment uses resource **names** only. Account IDs, API Gateway IDs, Amplify app IDs, VPC and security group IDs are left out on purpose; where a value is needed it is written as a placeholder such as `<api-id>`.

## 1. Three tiers at a glance

| Tier | What it is | Local (Docker Compose) | AWS |
| --- | --- | --- | --- |
| Presentation | React 19 + TypeScript single-page app (Home, Shop, product, About us, Contact us, cart, shipping → payment → review → confirmation) | `web` container: nginx serves the Vite build on `http://localhost:8000` | AWS Amplify Hosting app `cse5234-store` |
| Business / API | Java 21 Spring Boot services: inventory-management, order-processing, payment, ship, batch-processor | One container per service; nginx routes `/api/*` to them | Amazon API Gateway REST API `cse5234-api` (stage `dev`) → one AWS Lambda function per service |
| Data | MySQL: store database `cse5234`, plus `cse5234_payment` and `cse5234_shipping` owned by their services | `db` container, MySQL 8.4, loaded from `schema.sql` + `seed.sql` | Amazon RDS for MySQL 8.4 instance `database-1` |

## 2. Architecture diagram

### 2.1 Local: `docker compose up --build`

```mermaid
flowchart LR
  user(["Browser<br/>http://localhost:8000"])

  subgraph P["Presentation tier"]
    web["web container<br/>nginx 1.29 + React build<br/>nginx.local.conf"]
  end

  subgraph B["Business / API tier (Spring Boot, Java 21)"]
    inv["inventory<br/>:8081"]
    ord["order-processing<br/>:8080"]
    pay["payment<br/>:8082"]
    ship["ship<br/>:8083"]
  end

  subgraph D["Data tier: db container, MySQL 8.4, host port 3307"]
    db1[("cse5234<br/>ITEM, CUSTOMER_ORDER,<br/>CUSTOMER_ORDER_LINE_ITEM,<br/>SHIPPING_INFO, PAYMENT_INFO")]
    db2[("cse5234_payment<br/>PAYMENT_TRANSACTION")]
    db3[("cse5234_shipping<br/>SHIPMENT, SHIPMENT_PACKET")]
  end

  user -->|"static files"| web
  user -->|"/api/inventory-management/*"| web
  user -->|"/api/order-processing/order"| web
  web -->|"proxy_pass"| inv
  web -->|"proxy_pass"| ord
  ord -->|"GET item: INVENTORY_BASE_URL"| inv
  ord -->|"POST /payment: PAYMENT_BASE_URL"| pay
  ord -->|"POST /shipping: SHIPPING_HTTP_BASE_URL<br/>replaces EventBridge locally"| ship
  inv -->|JDBC| db1
  ord -->|"JDBC, one transaction"| db1
  pay -->|JDBC| db2
  ship -->|JDBC| db3
```

The batch-processor is not part of `compose.yaml`; it is the optional Lab 10 job and only runs on AWS (see 2.2).

### 2.2 AWS deployment

```mermaid
flowchart LR
  user(["Browser"])

  subgraph P["Presentation tier"]
    amp["AWS Amplify Hosting<br/>app cse5234-store, branch main"]
  end

  subgraph B["Business / API tier"]
    apigw["Amazon API Gateway<br/>REST API cse5234-api, stage dev"]
    linv["Lambda<br/>inventory-management"]
    lord["Lambda<br/>order-processing"]
    lpay["Lambda<br/>payment"]
    lship["Lambda<br/>shipping"]
    eb["Amazon EventBridge<br/>default bus, rule<br/>order_processing_trigger_shipping"]
    sns["Amazon SNS<br/>topic shipping"]
    sched["EventBridge Scheduler<br/>batch-processor-every-15-min"]
    lbatch["Lambda<br/>batch-processor"]
  end

  subgraph D["Data tier: VPC, Lambda-to-RDS security groups"]
    rds[("Amazon RDS for MySQL<br/>database-1<br/>cse5234, cse5234_payment,<br/>cse5234_shipping")]
  end

  gha["GitHub Actions<br/>6 deploy workflows"]

  user -->|HTTPS| amp
  user -->|"HTTPS, VITE_API_URL"| apigw
  apigw -->|"/inventory-management/*"| linv
  apigw -->|"/order-processing/order"| lord
  apigw -->|"/payment"| lpay
  apigw -->|"/shipping"| lship
  lord -->|"GET item via API Gateway"| apigw
  lord -->|"POST /payment via API Gateway"| apigw
  lord -->|"PutEvents ShippingRequested"| eb
  eb --> sns
  sns -->|invoke| lship
  sched -->|"rate 15 minutes"| lbatch
  linv -->|"JDBC 3306"| rds
  lord -->|"JDBC 3306"| rds
  lpay -->|"JDBC 3306"| rds
  lship -->|"JDBC 3306"| rds
  lbatch -->|"JDBC 3306"| rds
  gha -.->|"aws lambda update-function-code<br/>one workflow per function"| B
  gha -.->|"create-deployment zip"| amp
```

Notes on the AWS diagram:

- The browser loads the site from Amplify and calls API Gateway directly; the base URL is baked into the build from `VITE_API_URL` (`https://<api-id>.execute-api.us-east-2.amazonaws.com/dev`).
- order-processing reaches inventory and payment **through API Gateway** (`INVENTORY_BASE_URL`, `PAYMENT_BASE_URL` are stage URLs), the same way a third-party client would.
- Shipping is asynchronous: EventBridge rule → SNS topic `shipping` → `shipping` Lambda (`ShippingLambdaHandler` reads the SNS record). An order still succeeds if publishing fails; the error is logged.
- All resources are in region `us-east-2`. `infra/teardown.sh` lists the full set of resources and deletes them on request.

### 2.3 Checkout request (the path the demo shows)

```mermaid
sequenceDiagram
  autonumber
  participant B as Browser (React)
  participant G as nginx /api (local) or API Gateway (AWS)
  participant O as order-processing
  participant I as inventory-management
  participant P as payment
  participant DB as MySQL cse5234
  participant S as ship (HTTP locally, EventBridge → SNS on AWS)

  B->>G: POST /order-processing/order {items, shipping incl. email, payment}
  G->>O: forward
  O->>I: GET /inventory-management/inventory/items/{id} (each line)
  I-->>O: 200 item, or 404 → order returns 400 "Product not found"
  alt not enough stock
    O-->>B: 409 {productId, availableQuantity}, nothing written
  else enough stock
    O->>DB: BEGIN, then UPDATE ITEM SET AVAILABLE_QUANTITY = AVAILABLE_QUANTITY - q WHERE AVAILABLE_QUANTITY >= q
    O->>P: POST /payment
    P-->>O: confirmationToken PAY-<uuid>, or decline → 402 and ROLLBACK
    O->>DB: INSERT SHIPPING_INFO, CUSTOMER_ORDER (CONFIRMATION_NUMBER, TOTAL_PRICE, CUSTOMER_EMAIL), line items (UNIT_PRICE, LINE_TOTAL), then COMMIT
    O-)S: ShippingRequested (async, after commit)
    O-->>B: 200 {confirmationNumber: CONF-000042}
  end
```

Source: `services/order-processing/README.md` and `OrderPlacementService.place` (`@Transactional`).

## 3. Cloud mapping: local component → AWS service

| Local component (repo file) | Role | AWS service and resource | How it is deployed / configured |
| --- | --- | --- | --- |
| `frontend/` built by `frontend/Dockerfile`, served by nginx (`web`) | Static React SPA | **AWS Amplify Hosting**, app `cse5234-store`, branch `main` | `.github/workflows/deploy-frontend.yml`: `npm ci && npm run build`, zip `dist/`, `aws amplify create-deployment` + `start-deployment`. API URL and Amplify app ID come from the GitHub repository variables `VITE_API_URL` and `AMPLIFY_APP_ID`. |
| `frontend/nginx.local.conf` (`location /api/...`) | Single entry point that routes paths to services | **Amazon API Gateway** REST API `cse5234-api`, stage `dev`, Lambda proxy integration | Routes listed in section 4. Configured in the console (no IaC in the repo). |
| `services/inventory-management` (`inventory` container, :8081) | Catalog and stock read API | **AWS Lambda** `inventory-management`, Java 21 | Handler `com.amazonaws.serverless.proxy.spring.SpringDelegatingLambdaContainerHandler`, env `MAIN_CLASS`, `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`. `deploy-inventory.yml`. |
| `services/order-processing` (`order-processing` container, :8080) | Checkout: stock check, payment, persist order | **AWS Lambda** `order-processing`, Java 21 | Same handler; env adds `INVENTORY_BASE_URL`, `PAYMENT_BASE_URL` (API Gateway stage URLs). `deploy-order-processing.yml`. |
| `services/payment` (`payment` container, :8082) | Mock card authorisation, returns `PAY-<uuid>` | **AWS Lambda** `payment` | Same handler; own DB `cse5234_payment`. `deploy-payment.yml`. |
| `services/ship` (`ship` container, :8083) | Shipment record and token | **AWS Lambda** `shipping` | Handler `com.cse5234.ship.lambda.ShippingLambdaHandler` (SNS, EventBridge and API Gateway events); own DB `cse5234_shipping`. `deploy-shipping.yml`. |
| `SHIPPING_HTTP_BASE_URL` (order-processing → ship over HTTP, local only) | Asynchronous hand-off of shipping requests | **Amazon EventBridge** (default bus, rule `order_processing_trigger_shipping`) → **Amazon SNS** topic `shipping` → `shipping` Lambda | Event `Source=cse5234.order`, `DetailType=ShippingRequested`. When `SHIPPING_HTTP_BASE_URL` is empty, order-processing uses EventBridge. |
| `services/batch-processor` (not in compose) | Optional Lab 10 job: processes `New` orders | **AWS Lambda** `batch-processor` + **EventBridge Scheduler** `batch-processor-every-15-min` | Handler `com.cse5234.batch.BatchProcessorHandler::handleRequest`. New web orders are saved as `Processed`, so the job skips them. |
| `db` container (MySQL 8.4) + `services/database/schema.sql`, `seed.sql` | Relational data | **Amazon RDS for MySQL 8.4**, instance `database-1` | Schema and seed run once by hand from a MySQL client; later changes as numbered migrations (section 5). payment and ship create their own databases on start (`createDatabaseIfNotExist`). |
| `compose.yaml` network (`db:3306`) | Private network between services and DB | **VPC** with security groups between the Lambdas and RDS (`lambda-rds-*`, `rds-lambda-1`) | Lambdas that use the DB run in the VPC subnets. |
| `.env` (git-ignored) → `MYSQL_ROOT_PASSWORD` | Local DB password | **Lambda environment variables** `DB_PASSWORD` (per function) | Set in the Lambda console; never committed. |
| `compose.yaml` itself / `docker compose up --build` | Builds and starts everything | **GitHub Actions** workflows in `.github/workflows/` | One workflow per service + frontend, on push to `main` or manual run. AWS keys from the repository's Actions secrets. |
| Container logs (`docker compose logs`) | Logs | **Amazon CloudWatch Logs** `/aws/lambda/<function>` | Automatic for Lambda. |

### Why these services

- **Lambda per service** keeps each lab service independently deployable with no servers to manage, and costs nothing when idle, which suits a store that only sees traffic during grading and demos. The trade-off is Spring Boot cold starts (1024 MB / 30 s timeout recommended in the service READMEs).
- **API Gateway** gives one public HTTPS entry point and path-based routing to separate functions, the same job nginx does locally, so the frontend only knows one base URL.
- **RDS for MySQL** keeps the same engine as local Docker, so `schema.sql`, `seed.sql` and the migrations run unchanged in both places.
- **Amplify Hosting** serves the static build over HTTPS with SPA rewrites and no server.
- **EventBridge + SNS** decouples shipping from checkout: a slow or failing shipping service cannot fail or slow a paid order.

## 4. API route mapping

The frontend calls `API_URL + path`. Locally `API_URL` is `/api` (set in `frontend/Dockerfile`); on AWS it is the API Gateway stage URL.

| Path after the base URL | Local nginx target | AWS API Gateway → Lambda | Used by |
| --- | --- | --- | --- |
| `GET /inventory-management/inventory` | `inventory:8081` | → `inventory-management` | Home, Shop |
| `GET /inventory-management/inventory/items/{id}` | `inventory:8081` | → `inventory-management` | Product page, order-processing |
| `GET /inventory-management/inventory/items?name=…` | `inventory:8081` | → `inventory-management` | search API |
| `POST /order-processing/order` | `order-processing:8080` | → `order-processing` | Place order |
| `POST /payment` | `payment:8082` | → `payment` | order-processing only |
| `POST /shipping` | `ship:8083` | → `shipping` | synchronous test path; orders use EventBridge |

## 5. Data tier

- `services/database/schema.sql` creates `cse5234` with `ITEM`, `SHIPPING_INFO`, `PAYMENT_INFO`, `CUSTOMER_ORDER`, `CUSTOMER_ORDER_LINE_ITEM` (PKs, FKs, `UNIQUE(PRODUCT_ID)`, `UNIQUE(CONFIRMATION_NUMBER)`, non-negative checks).
- `services/database/seed.sql` inserts the 20 demo products.
- Migrations for a database created before the current schema (a fresh database from `schema.sql` already has every change):

| Migration | Change |
| --- | --- |
| `001_align_order_repository.sql` | Aligns the old mixed order column layout with the current `OrderRepository` |
| `002_payment_token.sql` | Adds `CUSTOMER_ORDER.PAYMENT_CONFIRMATION_TOKEN`; payment FK nullable |
| `003_drop_card_columns.sql` | Drops `PAYMENT_INFO.CARD_NUM` and `CVV` (data loss by design, cannot be undone) |
| `004_order_totals.sql` | Adds `CONFIRMATION_NUMBER`, `CUSTOMER_EMAIL`, `TOTAL_PRICE` on orders and `UNIT_PRICE`, `LINE_TOTAL` on line items; backfills confirmation numbers |

- `cse5234_payment.PAYMENT_TRANSACTION` and `cse5234_shipping.SHIPMENT` / `SHIPMENT_PACKET` are created by the payment and ship services at start-up (`spring.sql.init`, `CREATE TABLE IF NOT EXISTS`). Each service owns its database; no service reads another's tables.

## 6. Security choices

| Concern | Choice in this repo | Where |
| --- | --- | --- |
| Card data | The storefront never stores card number or CVV. `PAYMENT_INFO.CARD_NUM`/`CVV` were removed (migration 003). The order keeps only the payment token `PAY-<uuid>`. The payment service validates the card in memory and stores only a masked number (`************1111`). `OrderRequest.PaymentRequest.toString()` is redacted so card data is not logged. | `schema.sql`, `003_drop_card_columns.sql`, `PaymentService`, `OrderRequest` |
| Secrets | No password or key in the repo. Local DB password is in a git-ignored `.env` (`compose.yaml` refuses to start without it). Services read `DB_PASSWORD` from the environment (Lambda environment variables on AWS). Deploy workflows read `AWS_ACCESS_KEY_ID` / `AWS_SECRET_ACCESS_KEY` from GitHub Actions secrets. Only `*.example` files with placeholders are tracked (`.gitignore` blocks `.env`, `.env.*`, keys, `credentials`). | `.env.example`, `services/.env.example`, `frontend/.env.example`, `.gitignore`, `.github/workflows/*` |
| Public configuration | `VITE_API_URL` is public by nature (it ends up in the browser bundle); it holds no secret. In CI it is a repository variable, not hard-coded; so is `AMPLIFY_APP_ID`. AWS resource IDs (account, API Gateway, Amplify, VPC) are not stored in the repo: CI reads repository variables and `infra/teardown.sh` reads environment variables. | `deploy-frontend.yml` |
| Input validation | Two layers. Browser: field-level messages for every shipping, email and payment field (`utils/validation.ts`). Server: order-processing returns 400 for bad input or unknown product, 409 for short stock, 402 for a declined payment; payment re-validates card, expiry, CVV and amount. The server never trusts the browser's prices: unit prices come from inventory at checkout. | `frontend/src/utils/validation.ts`, `OrderService`, `PaymentService` |
| SQL injection | All SQL goes through MyBatis mappers with bound parameters (`#{}`); the name search escapes `LIKE` wildcards. | `*Mapper.xml`, `InventoryServiceTest` |
| Consistency | Stock deduction and all order rows commit in one transaction with a conditional `UPDATE … WHERE AVAILABLE_QUANTITY >= q`, so two buyers cannot oversell. | `OrderPlacementService`, `OrderStockTransactionTest` |
| Database network | Locally the DB is only on the Compose network plus host port 3307 for inspection. On AWS the Lambdas that use the DB run in the VPC and reach RDS through dedicated security groups on port 3306. | `compose.yaml`, `infra/README.md` |
| Least privilege | Each Lambda has its own execution role; EventBridge→SNS and the Scheduler have their own roles. Services that are independent companies (payment, shipping) have separate databases. | `infra/README.md` (roles deleted by teardown) |
| Synthetic data | Seed products, Contact page details and About Us leadership are fictional (`example.com`, `555` numbers). | `seed.sql`, `ContactUsPage.tsx`, `data/executives.ts` |

### Known limits (stated so the report does not over-claim)

- **CORS** is `origins = "*"` on all four controllers. Acceptable for a public read-only catalog; for production it should be limited to the Amplify domain.
- **DB credentials on AWS** are plain Lambda environment variables, not Secrets Manager (an RDS-managed secret exists for `database-1` but the services do not read it). All services share one DB user.
- **GitHub Actions** authenticates with a long-lived IAM access key in repository secrets, not GitHub OIDC with a short-lived role.
- **IAM policies, RDS "publicly accessible" setting and API Gateway throttling** could not be checked from this repository (no IaC, no AWS access in this session). The least-privilege row above describes the role layout, not a policy review.
- **Payment charge rollback:** if the order insert fails after a successful payment call, the local transaction rolls back but the remote payment record stays (noted in the order-processing code). The payment service is a mock, so no money moves.
- Old commits still contain the AWS account ID, API Gateway ID and teammates' emails (see `docs/handoff.md`, repo-hygiene entry); only a history rewrite removes them.
