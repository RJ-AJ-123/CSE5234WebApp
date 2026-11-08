# ship (shipping service)

Lab 9 shipping microservice. It plays the role of an independent shipping company: its own Lambda (`shipping`) and its own database (`cse5234_shipping`). It starts the shipping process by storing a shipment and returning a token.

## Inputs

The same JSON (`ShippingRequest`) arrives in two ways:

1. **Asynchronously (orders):** order-processing puts a `ShippingRequested` event on EventBridge. The rule `order_processing_trigger_shipping` sends it to the SNS topic `shipping`, which invokes this Lambda. The handler reads each `Records[].Sns.Message`, parses it as the EventBridge event, and reads its `detail`. An EventBridge rule that targets the Lambda directly also works.
2. **Synchronously:** `POST /shipping` through API Gateway returns `{"shippingToken": "SHIP-<uuid>"}`.

```json
{
  "businessId": "CSE5234-STORE-001",
  "orderConfirmation": "CONF-000042",
  "address": { "name": "Test User", "addressLine1": "281 W Lane Ave", "addressLine2": null,
               "city": "Columbus", "state": "OH", "zip": "43210" },
  "numberOfPackets": 2,
  "packetWeights": [10.0, 3.0]
}
```

`businessId` is the store's registration ID with the shipping company. `orderConfirmation` is optional for direct calls. `packetWeights` must have one positive weight (lb) per packet. Invalid requests return `400` over HTTP and fail the invocation for events.

EventBridge and SNS deliver at least once. A shipment is unique per `businessId` + `orderConfirmation`, so a redelivered event returns the existing token and does not create a second shipment.

## Database

The service sets up its own database at startup, as inventory did in Lab 8, so nobody has to connect to RDS by hand: the MySQL driver creates `cse5234_shipping` if it is missing (`createDatabaseIfNotExist`), and `spring.sql.init` runs [`src/main/resources/db/schema.sql`](src/main/resources/db/schema.sql) (`CREATE TABLE IF NOT EXISTS` for `SHIPMENT` and `SHIPMENT_PACKET`). Both are skipped when already done, so every cold start is safe. Set `DB_INIT_MODE=never` to turn table creation off. The database user needs `CREATE` permission (the RDS `admin` user has it).

[`db/schema.sql`](db/schema.sql) is the same schema as a standalone script, for running by hand in a MySQL client.

## Lambda configuration

| Setting | Value |
|---|---|
| Function | `shipping` |
| Runtime | Java 21 |
| Handler | `com.cse5234.ship.lambda.ShippingLambdaHandler` (handles SNS, EventBridge and API Gateway events) |
| `MAIN_CLASS` | `com.cse5234.ship.ShipApplication` |
| `DB_URL` | `jdbc:mysql://<rds-endpoint>:3306/cse5234_shipping` |
| `DB_USERNAME`, `DB_PASSWORD` | database user for the shipping database |
| Memory / timeout | 1024 MB / 30 s |

Note the handler is **not** `SpringDelegatingLambdaContainerHandler`: that handler only understands API Gateway events. `ShippingLambdaHandler` passes API Gateway events on to it.

Test events in `events-examples/`: `sns-shipping-requested.json` (what the SNS subscription delivers) and `post-shipping.json` (API Gateway).

## Build

```shell
mvn -f services/ship/pom.xml package
```

Upload `target/ship-0.0.1-SNAPSHOT.jar`. The [Deploy shipping](../../.github/workflows/deploy-shipping.yml) workflow does this on pushes to `main`.
