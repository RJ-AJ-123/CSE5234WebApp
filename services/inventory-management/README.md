# Inventory management

Inventory microservice built with Java 21 and Spring Boot 4.1.1. It uses the same Lambda adapter and packaging approach as `order-processing`.

- `InventoryManagementApplication`: Spring Boot entry point.
- `controller/InventoryController`: HTTP routes, query parameters, status codes, and CORS.
- `service/InventoryService`: Reads products from the `ITEM` table in RDS (Lab 8) with `JdbcClient`.
- `config/InventoryDataInitializer`: On startup, creates or patches the `ITEM` table and inserts the 5 products if it is empty.
- `src/main/resources/db/`: SQL scripts for the `ITEM` table and its 5 products.
- `dto/Item`: Product JSON fields.

## API

| Endpoint | Response |
|---|---|
| `GET /inventory-management/inventory` | Array of all products |
| `GET /inventory-management/inventory/items/{id}` | One product object |
| `GET /inventory-management/inventory/items?name=mouse` | Array of products whose names contain the search term, ignoring case |
| `GET /inventory-management/inventory/items?id=p2` | One product object; retains the original query parameter format |

Product fields are `id, name, price, availableQuantity, imageUrl, categoryId, category, description`.
An unknown ID or unmatched name returns HTTP 404 with `{"error":"..."}`. ID lookup takes priority over name lookup.
CORS allows any origin, GET/OPTIONS, and the Content-Type header. Product data and image filenames are preserved from the original implementation.

## Database (Lab 8)

Products live in the `ITEM` table of the team's RDS MySQL database. The API `id` is the `PRODUCT_ID` column (`p1`..`p5`, matched ignoring case), and the JSON fields are unchanged from Lab 7. The team's table uses `PRODUCT_ID` in place of the lab script's `ITEM_NUMBER`.

| JSON field | `ITEM` column |
|---|---|
| `id` | `PRODUCT_ID` |
| `name` | `NAME` |
| `price` | `UNIT_PRICE` |
| `availableQuantity` | `AVAILABLE_QUANTITY` |
| `description` | `DESCRIPTION` |
| `imageUrl` | `IMAGE_URL` |
| `categoryId` | `CATEGORY_ID` |
| `category` | `CATEGORY` |

`IMAGE_URL`, `CATEGORY_ID` and `CATEGORY` are not in the lab's sample script; the team's RDS table already has them. The service sets up the table itself on startup (`config/InventoryDataInitializer`), so nobody has to connect to RDS by hand:

1. If `ITEM` does not exist, it runs `db/schema.sql`.
2. If any of the three extra columns is missing, it adds it (same as `db/alter-item-table.sql`).
3. If `ITEM` is empty, it runs `db/data.sql` to insert the 5 products. Existing rows are never changed.

Each step is skipped when already done, so it is safe on every cold start. Set the environment variable `INVENTORY_INIT_DATA=false` to turn it off. The SQL files can also be run by hand in a MySQL client.

The service reads its connection from three environment variables (set them on the Lambda under Configuration > Environment variables):

| Variable | Example |
|---|---|
| `DB_URL` | `jdbc:mysql://<rds-endpoint>:3306/<database-name>`, or `jdbc:mysql://<rds-endpoint>:3306/` to detect the database |
| `DB_USERNAME` | the RDS user |
| `DB_PASSWORD` | the RDS password |

If `DB_URL` ends at `/` with no database name, `config/DatabaseNameResolver` connects at startup, picks the database that holds the `ITEM` table (or the only non-system database if none has it yet) and logs `using database '<name>'` to CloudWatch. If it cannot choose, startup fails with a message listing the databases; add the name to `DB_URL`.

The Lambda must be able to reach RDS on port 3306: either the RDS instance is publicly accessible and its security group allows inbound 3306, or the Lambda runs in the same VPC with a security group rule between them.

Tests load the same `schema.sql` and `data.sql` into an in-memory H2 database, so `mvn package` and the deploy workflow do not need RDS.

## Build

Run from the repository root with JDK 21 and Maven installed:

```shell
mvn -f services/inventory-management/pom.xml package
```

Upload `services/inventory-management/target/inventory-management-0.0.1-SNAPSHOT.jar`, which includes the dependencies required by Lambda. Do not deploy `original-*.jar`.
For local development, run `InventoryManagementApplication` in your IDE. The default port is 8081; set `PORT` to override it.

## Lambda configuration

Use the existing `inventory-management` function and API Gateway routes in `us-east-2`.
When migrating from the original native handler to Spring Boot, configure these settings once:

1. Keep the Java 21 runtime and set **Handler** to:

   ```text
   com.amazonaws.serverless.proxy.spring.SpringDelegatingLambdaContainerHandler
   ```

2. Under Configuration > Environment variables, set **MAIN_CLASS** to:

   ```text
   com.cse5234.inventorymanagement.InventoryManagementApplication
   ```

Use 1024 MB of memory and a 30-second timeout as starting settings for Spring Boot cold starts.
Keep the existing execution role, API paths, REST API Lambda proxy integration, and Gateway OPTIONS configuration.
The order service continues to call these HTTP endpoints and read `availableQuantity`; its URL and response field remain unchanged.

## Validation

`mvn package` runs the endpoint regression tests. The three JSON files in `events-examples/` are Lambda console test inputs that simulate API Gateway REST proxy events.
They should return all five products, product p2, and an array containing Wireless Mouse, respectively.
After deployment, also check that an unknown ID returns HTTP 404 and that responses include the expected CORS headers.

## Automatic deployment with GitHub Actions

Both services have independent deployment workflows:

| Workflow | Service directory | Lambda function |
|---|---|---|
| [Deploy inventory](../../.github/workflows/deploy-inventory.yml) | `services/inventory-management` | `inventory-management` |
| [Deploy order processing](../../.github/workflows/deploy-order-processing.yml) | `services/order-processing` | `order-processing` |

In repository Settings > Secrets and variables > Actions > Secrets, add the existing IAM user's access keys:

- `AWS_ACCESS_KEY_ID`
- `AWS_SECRET_ACCESS_KEY`

Both workflows use these secrets. The IAM user needs `lambda:UpdateFunctionCode` and `lambda:GetFunction` permissions on both Lambda functions.
Each workflow defines `AWS_REGION=us-east-2` and its own `LAMBDA_FUNCTION` in `env`.

After the workflows are merged into `main`, a push to `main` that changes a service directory or its workflow automatically deploys that service.
To deploy manually, open Actions, select the workflow, and choose Run workflow with the `main` branch. Other branches do not deploy.

Each workflow uses Java 21 to run Maven `clean package`, including tests. After a successful build, it uploads the service JAR and waits for the Lambda code update to succeed.
Existing Handler, `MAIN_CLASS`, runtime, API Gateway settings, and the order function's `INVENTORY_BASE_URL` are preserved.
A successful workflow confirms the build and code update; use the example events or HTTP requests to verify application behavior afterward.

`frontend/.env.example` contains only the public API address used by the browser. The workflows do not read this file.
Store actual AWS access keys only in GitHub Actions Secrets.
