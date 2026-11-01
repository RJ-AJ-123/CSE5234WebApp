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

On startup, `config/OrderSchemaInitializer` runs `db/order-schema.sql`, which creates `SHIPPING_INFO`, `PAYMENT_INFO`, `CUSTOMER_ORDER` and `CUSTOMER_ORDER_LINE_ITEM` only if they do not exist. Tables created earlier with the lab script are migrated in place: missing columns are added (for example `PRODUCT_ID` in the line item table) and narrow `varchar` columns are widened (`CVV varchar(3)` becomes `varchar(4)`). Old columns and rows are kept. If several Lambda instances start at once, a failed `ALTER` (for example, another instance already added the column) is only logged and the schema is checked again. If a column is still missing or too narrow afterwards (for example, the DB user cannot alter tables), startup fails with the list of problems, so the problem shows up at deploy time instead of as failed orders. Set `ORDER_INIT_SCHEMA=false` to turn it off.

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

`mvn test` needs no environment variables: `src/test/resources/config/application.yaml` points the tests at an in-memory H2 database. It is not packaged into the jar.
