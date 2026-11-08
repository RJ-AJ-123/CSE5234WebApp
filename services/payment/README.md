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

Run [`db/schema.sql`](db/schema.sql) once with a MySQL client. It creates the `cse5234_payment` database and the `PAYMENT_TRANSACTION` table. Using a separate database (or a separate RDS instance) keeps the payment data independent of the storefront.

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
