# batch-processor

Scheduled batch job (Lab 10, optional objective). Every 15 minutes it takes the `New` orders, reduces inventory by the ordered quantities and sets the orders to `Processed`.

This remains the legacy Lab 10 path for `New` orders. Current order-processing deducts stock within the checkout transaction and saves new orders as `Processed`; this job skips those orders, preventing a second deduction. See [order-processing rollout instructions](../order-processing/README.md#rollout-from-the-lab-10-batch-flow) before transitioning an existing deployment.

## How it runs

- Lambda `batch-processor` (Java 21, handler `com.cse5234.batch.BatchProcessorHandler::handleRequest`), in the same VPC subnets and security groups as `order-processing` so it can reach RDS. It needs no internet access.
- EventBridge Scheduler schedule `batch-processor-every-15-min`, `rate(15 minutes)`, invokes it through the role `batch-processor-scheduler-role`.
- `.github/workflows/deploy-batch-processor.yml` builds and uploads the jar on push to `main`.

## What one run does

1. Selects up to `BATCH_SIZE` orders with `CUSTOMER_ORDER.STATUS = 'New'`, oldest first.
2. Processes each order in its own transaction:
   - locks the order row and checks it is still `New` (so overlapping runs never process an order twice);
   - adds up the quantities per `PRODUCT_ID` from `CUSTOMER_ORDER_LINE_ITEM`;
   - locks those `ITEM` rows and checks there is enough stock for the whole order;
   - reduces `ITEM.AVAILABLE_QUANTITY` and sets the order to `Processed`, then commits.
3. An order with too little stock, an unknown product, a line without a product ID or no lines is rolled back, logged and left `New`; the next run tries it again.
4. Logs one line per order and a summary, and returns `{found, processed, skipped, failed}`. A database connection error fails the invocation.

## Configuration

| Variable | Example |
|---|---|
| `DB_URL` | `jdbc:mysql://<rds-endpoint>:3306/<database-name>` (the store database, same as order-processing) |
| `DB_USERNAME` | the RDS user |
| `DB_PASSWORD` | the RDS password (never commit it) |
| `BATCH_SIZE` | optional, default `100` orders per run |

## Build and verify

```bash
mvn -f services/batch-processor/pom.xml clean package
# upload target/batch-processor-0.0.1-SNAPSHOT.jar (not original-*.jar)
```

1. For the legacy batch behavior, use a controlled `New` order whose stock has not already been deducted. Current website orders are saved as `Processed` and must be skipped.
2. Invoke the function manually (Lambda console > Test, any payload) or wait for the schedule.
3. CloudWatch `/aws/lambda/batch-processor` shows `Order <id>: Processed (p1 -2)`; a fresh inventory read shows the reduced quantity. A browser that loaded the catalog earlier must reload to see a legacy batch change.
4. Run it again: the order is not processed twice.
