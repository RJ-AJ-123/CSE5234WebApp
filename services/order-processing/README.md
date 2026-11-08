# order-processing

Order microservice: `POST /order-processing/order`.

Lab 9 flow:

1. **Inventory (sync):** `GET /inventory-management/inventory/items/{id}` for each product, to check available quantity and read the name and price. Not enough stock returns `409`.
2. **Payment (sync):** `POST {PAYMENT_BASE_URL}/payment` with the card details and the order total. A rejected payment returns `402`; an unreachable payment service returns `502`.
3. **Persist:** the order is saved with the payment `confirmationToken` in `CUSTOMER_ORDER.PAYMENT_CONFIRMATION_TOKEN`. No card data is stored by the storefront.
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
| `SHIPPING_BUSINESS_ID` | optional, default `CSE5234-STORE-001` |
| `SHIPPING_ITEM_WEIGHT_LBS` | optional, default `1.0` |
| `SHIPPING_EVENT_BUS` | optional, default `default` |
| `AWS_USE_DUALSTACK_ENDPOINT` | `true` if the Lambda reaches AWS APIs over IPv6 only (no NAT) |

The first five are required. The execution role needs `events:PutEvents` on the event bus.

## Database tables

The database and the `SHIPPING_INFO`, `PAYMENT_INFO`, `CUSTOMER_ORDER` and `CUSTOMER_ORDER_LINE_ITEM` tables must be provisioned before deployment. Set `DB_URL` to include the database name. Apart from the Lab 9 column change below, the service does not create or alter tables at startup; schema changes are managed separately and must match `src/main/resources/mapper/OrderMapper.xml`.

`OrderRepository` retains the transaction and card masking. It calls the `OrderMapper` interface, whose SQL is defined in the XML file. MyBatis writes generated primary keys into `GeneratedId` holders so the related rows can reference them within the same transaction. The existing JDBC datasource settings still provide the MySQL connection.

## Saved orders

After the stock check and payment pass, an order is saved in one transaction to `SHIPPING_INFO`, `CUSTOMER_ORDER` (with `PAYMENT_CONFIRMATION_TOKEN`) and one `CUSTOMER_ORDER_LINE_ITEM` per product. The confirmation number is the `CUSTOMER_ORDER.ID`, e.g. order 42 returns `CONF-000042`.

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

Run `mvn clean package` to compile and package the service. No automated test suite or H2 database is included.

Before merging or deploying, validate the running service using test payment and shipping details:

1. Submit an order with a quantity greater than available stock. Expect HTTP 409 with the product ID and available quantity, and no new order.
2. Submit an order with a valid quantity. Expect HTTP 200 with a confirmation number. This creates a real test order, a `PAYMENT_TRANSACTION` row in the payment database, and (through EventBridge and SNS) a `SHIPMENT` row in the shipping database.
3. For this implementation, use the numeric ID in the confirmation number to inspect `CUSTOMER_ORDER` and its related line items, shipping and payment records in RDS.
4. Submit missing required fields or a non-positive quantity. Expect HTTP 400.
5. Submit an invalid card number (for example `41`). Expect HTTP 402 and no new order.

These checks require running inventory and payment services, EventBridge access and a reachable RDS database. Order processing checks stock but does not decrement it.
