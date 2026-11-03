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

`DB_URL`, `DB_USERNAME` and `DB_PASSWORD` are required: without them the service fails at startup, so a missing setting shows up right away instead of as failed orders.

## Database tables

The database and the `SHIPPING_INFO`, `PAYMENT_INFO`, `CUSTOMER_ORDER` and `CUSTOMER_ORDER_LINE_ITEM` tables must be provisioned before deployment. Set `DB_URL` to include the database name. The service does not create, alter, or validate the table schema at startup; schema changes are managed separately and must match the SQL in `OrderRepository`.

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

## Tests

`mvn test` needs no environment variables: `src/test/resources/config/application.yaml` points the tests at an in-memory H2 database and initializes it with `src/test/resources/db/order-schema.sql`. Both files are test-only and are not packaged into the service jar.
