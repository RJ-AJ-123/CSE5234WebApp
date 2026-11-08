# payment

Lab 9 payment microservice. It plays the role of an independent financial institution: it has its own Lambda and its own database (`cse5234_payment`), and shares nothing with inventory-management or order-processing.

## API

`POST /payment`

```json
{ "cardNumber": "4111 1111 1111 1111", "expirationDate": "12/28", "cvvCode": "123",
  "cardHolderName": "Test User", "amount": 59.98 }
```

| Result | Response |
|---|---|
| Accepted | `200 {"confirmationToken": "PAY-<uuid>"}` |
| Missing field, card number not 12-19 digits, CVV not 3-4 digits, negative amount | `400` |

The payment is stored in `PAYMENT_TRANSACTION` with a masked card number (`************1111`). The CVV is never stored. `amount` is optional for direct calls; order-processing always sends the order total.

## Database

The service sets up its own database at startup, as inventory did in Lab 8, so nobody has to connect to RDS by hand: the MySQL driver creates `cse5234_payment` if it is missing (`createDatabaseIfNotExist`), and `spring.sql.init` runs [`src/main/resources/db/schema.sql`](src/main/resources/db/schema.sql) (`CREATE TABLE IF NOT EXISTS` for `PAYMENT_TRANSACTION`). Both are skipped when already done, so every cold start is safe. Set `DB_INIT_MODE=never` to turn table creation off. The database user needs `CREATE` permission (the RDS `admin` user has it).

[`db/schema.sql`](db/schema.sql) is the same schema as a standalone script, for running by hand in a MySQL client.

## Lambda configuration

| Setting | Value |
|---|---|
| Runtime | Java 21 |
| Handler | `com.amazonaws.serverless.proxy.spring.SpringDelegatingLambdaContainerHandler` |
| `MAIN_CLASS` | `com.cse5234.payment.PaymentApplication` |
| `DB_URL` | `jdbc:mysql://<rds-endpoint>:3306/cse5234_payment` |
| `DB_USERNAME`, `DB_PASSWORD` | database user for the payment database |
| Memory / timeout | 1024 MB / 30 s |

API Gateway: `POST /payment` on `cse5234-api` with Lambda proxy integration. `events-examples/post-payment.json` is a Lambda console test event.

## Build

```shell
mvn -f services/payment/pom.xml package
```

Upload `target/payment-0.0.1-SNAPSHOT.jar` (not `original-*.jar`). The [Deploy payment](../../.github/workflows/deploy-payment.yml) workflow does this on pushes to `main` (Lambda function `payment`).
