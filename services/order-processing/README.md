# order-processing

Order microservice for Lab 7/8: `POST /order-processing/order` checks stock with inventory-management and returns a confirmation number.

## Configuration

The service reads these environment variables. On AWS, set them on the Lambda under Configuration > Environment variables; never commit the password.

| Variable | Example |
|---|---|
| `DB_URL` | `jdbc:mysql://<rds-endpoint>:3306/<database-name>` |
| `DB_USERNAME` | the RDS user |
| `DB_PASSWORD` | the RDS password |
| `INVENTORY_BASE_URL` | `https://<api-id>.execute-api.us-east-2.amazonaws.com/dev` |

All four variables are required. `INVENTORY_BASE_URL` must point to the deployed inventory API; there is no placeholder URL fallback.

## Database tables

The database and the `SHIPPING_INFO`, `PAYMENT_INFO`, `CUSTOMER_ORDER` and `CUSTOMER_ORDER_LINE_ITEM` tables must be provisioned before deployment. Set `DB_URL` to include the database name. The service does not create, alter, or validate the table schema at startup; schema changes are managed separately and must match `src/main/resources/mapper/OrderMapper.xml`.

`OrderRepository` retains the transaction and card masking. It calls the `OrderMapper` interface, whose SQL is defined in the XML file. MyBatis writes generated primary keys into `GeneratedId` holders so the related rows can reference them within the same transaction. The existing JDBC datasource settings still provide the MySQL connection.

## Saved orders

After the stock check passes, an order is saved in one transaction to `SHIPPING_INFO`, `PAYMENT_INFO`, `CUSTOMER_ORDER` and one `CUSTOMER_ORDER_LINE_ITEM` per product. The confirmation number is the `CUSTOMER_ORDER.ID`, e.g. order 42 returns `CONF-000042`.

Payment details are not stored in full: `PAYMENT_INFO.CARD_NUM` keeps only the last four digits (`************1111`) and `CVV` stays `NULL`, since a CVV must not be kept after a transaction.

## Run locally

```bash
cd services/order-processing
DB_URL=jdbc:mysql://<host>:3306/<database> DB_USERNAME=<user> DB_PASSWORD=<password> \
INVENTORY_BASE_URL=https://<api-id>.execute-api.us-east-2.amazonaws.com/dev \
PORT=8080 mvn spring-boot:run
```

## Manual validation

Run `mvn clean package` to compile and package the service. No automated test suite or H2 database is included.

Before merging or deploying, validate the running service using test payment and shipping details:

1. Submit an order with a quantity greater than available stock. Expect HTTP 409 with the product ID and available quantity, and no new order.
2. Submit an order with a valid quantity. Expect HTTP 200 with a confirmation number. This creates a real test order.
3. For this implementation, use the numeric ID in the confirmation number to inspect `CUSTOMER_ORDER` and its related line items, shipping and payment records in RDS.
4. Submit missing required fields or a non-positive quantity. Expect HTTP 400.

These checks require a running inventory service and reachable RDS database. Order processing checks stock but does not decrement it.
