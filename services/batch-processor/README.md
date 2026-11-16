# batch-processor

Scheduled batch job (Lab 10, optional objective). Every 15 minutes it takes the `New` orders, reduces inventory by the ordered quantities and sets the orders to `Processed`.

Order processing only checks stock when an order is placed; this job is what actually decrements `ITEM.AVAILABLE_QUANTITY`.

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

1. Place an order on the website and note the stock of the product.
2. Invoke the function manually (Lambda console > Test, any payload) or wait for the schedule.
3. CloudWatch `/aws/lambda/batch-processor` shows `Order <id>: Processed (p1 -2)`; the product's stock on the website drops by the ordered quantity.
4. Run it again: the order is not processed twice.
