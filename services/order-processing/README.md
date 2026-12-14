# order-processing

Order microservice: `POST /order-processing/order`.

Checkout flow (immediate stock deduction):

1. **Inventory (sync):** `GET /inventory-management/inventory/items/{id}` for each product, to check available quantity and read the name and price. Not enough stock returns `409`. An unknown product ID (inventory answers `404`) returns `400` with `{"message": "Product not found: <id>", "productId": "<id>"}`; nothing is reserved or charged. Only an unreachable or failing inventory service returns `502`.
2. **Stock and payment (sync):** `OrderPlacementService` begins a transaction on the shared inventory/order database and conditionally deducts each item's stock. This rechecks current quantities even if another checkout passed the inventory API check at the same time. A shortage returns `409` before calling payment and rolls back all stock changes. It then calls `POST {PAYMENT_BASE_URL}/payment`. A rejected payment returns `402`; an unreachable payment service returns `502`; both roll back local stock changes.
3. **Persist and commit:** the order is saved with the payment `confirmationToken` in `CUSTOMER_ORDER.PAYMENT_CONFIRMATION_TOKEN`, status `Processed`, `TOTAL_PRICE` and `CONFIRMATION_NUMBER` (`CONF-` + zero-padded order ID); each line saves `UNIT_PRICE` (catalog price at checkout) and `LINE_TOTAL`. Steps 2 and 3 are one database transaction (`OrderPlacementService.place`, `@Transactional`): the stock deduction, `SHIPPING_INFO`, `CUSTOMER_ORDER`, the confirmation number and every line item commit together, or none of them do. `Processed` means stock has been accounted for, not that the shipment has been delivered. The legacy batch processor only selects `New`, so it cannot deduct this order again. No card data is stored by the storefront.
4. **Shipping (async):** `PutEvents` to EventBridge (`EventBusName=default`, `Source=cse5234.order`, `DetailType=ShippingRequested`). Each line item is one packet weighing quantity x `SHIPPING_ITEM_WEIGHT_LBS`. If publishing fails the order still succeeds (it is paid and saved) and the error is logged.

See [ship](../ship/README.md) for the event `detail` format.

## Configuration

The service reads these environment variables. On AWS, set them on the Lambda under Configuration > Environment variables; never commit the password.

| Variable | Example |
|---|---|
| `DB_URL` | `jdbc:mysql://<rds-endpoint>:3306/<database-name>` |
| `DB_USERNAME` | the RDS user |
| `DB_PASSWORD` | the RDS password |
| `INVENTORY_BASE_URL` | `https://<api-id>.execute-api.us-east-2.amazonaws.com/dev` |
| `PAYMENT_BASE_URL` | `https://<api-id>.execute-api.us-east-2.amazonaws.com/dev` (the service calls `/payment` under it) |
| `PAYMENT_TIMEOUT_SECONDS` | optional, default `15`; bounds the payment request while stock rows are locked |
| `SHIPPING_BUSINESS_ID` | optional, default `CSE5234-STORE-001` |
| `SHIPPING_ITEM_WEIGHT_LBS` | optional, default `1.0` |
| `SHIPPING_EVENT_BUS` | optional, default `default` |
| `AWS_USE_DUALSTACK_ENDPOINT` | `true` if the Lambda reaches AWS APIs over IPv6 only (no NAT) |

The first five are required. The execution role needs `events:PutEvents` on the event bus.

## Database tables

The database and the `ITEM`, `SHIPPING_INFO`, `PAYMENT_INFO`, `CUSTOMER_ORDER` and `CUSTOMER_ORDER_LINE_ITEM` tables must be provisioned before deployment. `DB_URL` must point to the same database as inventory-management, and its database user must have permission to update `ITEM`. Apart from the Lab 9 column change below, the service does not create or alter tables at startup; schema changes are managed separately and must match `src/main/resources/mapper/OrderMapper.xml`.

`OrderPlacementService` owns the transaction; `OrderRepository` joins it. Both use `OrderMapper`, whose SQL is defined in the XML file. MyBatis writes generated primary keys into `GeneratedId` holders so the related rows can reference them within the same transaction. The existing JDBC datasource settings still provide the MySQL connection.

## Saved orders

Stock deduction and inserts into `SHIPPING_INFO`, `CUSTOMER_ORDER` (with `PAYMENT_CONFIRMATION_TOKEN`, `STATUS='Processed'`) and one `CUSTOMER_ORDER_LINE_ITEM` per product share one transaction. The confirmation number is the `CUSTOMER_ORDER.ID`, e.g. order 42 returns `CONF-000042`.

The frontend reloads the shared catalog after a confirmed order or a `409`. It takes stock from the inventory API rather than subtracting quantities only in the browser. A failed catalog reload exposes the existing Retry action and does not convert a confirmed order into a failed order.

## Rollout from the Lab 10 batch flow

This changes the optional Lab 10 behavior: new orders no longer wait for the 15-minute batch. No new database columns or scheduler changes are required.

1. Pause new checkouts during the backend transition and allow existing invocations to finish.
2. Run the existing batch processor and verify there are no outstanding `New` orders. Resolve skipped orders separately; do not simply relabel them `Processed` without reconciling stock and payment. Otherwise new purchases could consume stock owed to old paid orders.
3. Deploy order-processing, then the frontend. Keep the existing batch available for legacy `New` orders. An old order-processing version must not continue receiving checkout traffic.
4. Verify a controlled order reduces stock before HTTP 200, the frontend reloads it, and a subsequent batch run leaves that stock unchanged.

Stock rows are locked in product-ID order while payment is in progress. This is a bounded, small-store solution using the project's existing shared database, not a distributed inventory reservation system. A payment timeout can have an unknown remote outcome, and a successful payment followed by a database/commit failure cannot be refunded by a SQL rollback. The existing application still needs payment idempotency, reconciliation/refunds and reliable shipping-event delivery before real commercial use. Do not blindly retry an ambiguous payment.

Since Lab 9 no payment details are stored by the storefront; `PAYMENT_INFO` receives no new rows. At startup `config/OrderSchemaInitializer` applies the Lab 9 column change itself (adds `PAYMENT_CONFIRMATION_TOKEN`, makes `PAYMENT_INFO_ID_FK` nullable), like Lab 8's inventory initializer; each step is skipped when already done. Set `ORDER_SCHEMA_INIT=false` to turn it off and run `../database/migrations/002_payment_token.sql` by hand instead.

## Run locally

```bash
cd services/order-processing
DB_URL=jdbc:mysql://<host>:3306/<database> DB_USERNAME=<user> DB_PASSWORD=<password> \
INVENTORY_BASE_URL=https://<api-id>.execute-api.us-east-2.amazonaws.com/dev \
PAYMENT_BASE_URL=https://<api-id>.execute-api.us-east-2.amazonaws.com/dev \
AWS_REGION=us-east-2 PORT=8080 mvn spring-boot:run
```

## Manual validation

Run `mvn clean package` to test and package the service. `OrderStockTransactionTest` runs the real MyBatis mapper and Spring transactions against an isolated H2 database with stubbed external services. It covers immediate stock commit, concurrent buyers for the final item, multi-item rollback, payment decline/transport failure, database insert failure, a failure on the last write (confirmation number) rolling back every row and the stock, uncommitted changes being invisible to other connections, saved totals and line prices, shipping-event failure and legacy-batch exclusion. These tests do not contact AWS or charge a card; MySQL/AWS deployment still needs the controlled checks below.

Before merging or deploying, validate the running service using test payment and shipping details:

1. Submit an order with a quantity greater than available stock. Expect HTTP 409 with the product ID and available quantity, and no new order.
2. Submit an order with a valid quantity. Expect HTTP 200 with a confirmation number and an immediately reduced `ITEM.AVAILABLE_QUANTITY`. This creates a real test order with status `Processed`, a `PAYMENT_TRANSACTION` row in the payment database, and (through EventBridge and SNS) a `SHIPMENT` row in the shipping database. Return to the catalog without a browser reload and verify its stock. Running the batch afterwards must not deduct the order again.
3. For this implementation, use the numeric ID in the confirmation number to inspect `CUSTOMER_ORDER` and its related line items, shipping and payment records in RDS.
4. Submit missing required fields or a non-positive quantity. Expect HTTP 400.
5. Submit an invalid card number (for example `41`). Expect HTTP 402 and no new order.

These deployment checks require running inventory and payment services, EventBridge access and a reachable RDS database.
