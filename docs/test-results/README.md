# Test results (QA Wang)

Run on 2026-12-14 (UTC) on the developer's Windows 11 machine, repo `main` at `c502922` (frontend email tests added) for the unit tests and `237ad6a` for the integration demo (that commit only adds `docs/architecture.md`; no code change). Every `.txt` file in this folder is the raw console output of the command written in its first lines. The only edit is that the Windows user folder in four Maven warnings was replaced with `C:\Users\<user>\`.

## Unit and component tests

| Module | Command | Result | Raw output |
| --- | --- | --- | --- |
| frontend | `npm test` (`vitest run`), Node v24.3.0 | **36 passed / 36**, 5 files | [npm-test-frontend.txt](npm-test-frontend.txt) |
| inventory-management | `mvn -B test`, JDK 25.0.2, Maven 3.8.1 | **11 passed**, 0 failures, 0 errors, BUILD SUCCESS | [mvn-inventory-management.txt](mvn-inventory-management.txt) |
| order-processing | `mvn -B test`, JDK 25.0.2, Maven 3.8.1 | **27 passed**, 0 failures, 0 errors, BUILD SUCCESS | [mvn-order-processing.txt](mvn-order-processing.txt) |
| payment | `mvn -B test`, JDK 25.0.2, Maven 3.8.1 | **6 passed**, 0 failures, 0 errors, BUILD SUCCESS | [mvn-payment.txt](mvn-payment.txt) |
| ship | `mvn -B test`, JDK 25.0.2, Maven 3.8.1 | **12 passed**, 0 failures, 0 errors, BUILD SUCCESS | [mvn-ship.txt](mvn-ship.txt) |
| batch-processor | `mvn -B test`, JDK 25.0.2, Maven 3.8.1 | **BUILD FAILURE** (compile: "Source option 5 is no longer supported") | [mvn-batch-processor.txt](mvn-batch-processor.txt) |
| batch-processor | `mvn -B test` in `maven:3.9-eclipse-temurin-21` (Maven 3.9.16, JDK 21.0.12) | BUILD SUCCESS, **no tests in this module** | [mvn-batch-processor-maven39-jdk21.txt](mvn-batch-processor-maven39-jdk21.txt) |
| batch-processor (after fix `0676470`) | `mvn -B clean package`, JDK 25.0.2, Maven 3.8.1 | BUILD SUCCESS, compiler plugin 3.15.0, `release 21`, class major version 65; no tests | [mvn-batch-processor-after-fix.txt](mvn-batch-processor-after-fix.txt) |

Totals: frontend 36 tests, backend 56 tests (11 + 27 + 6 + 12), all passing. batch-processor has no tests.

Per test class (from the raw output):

- frontend: `validation.test.ts` 23 (8 existing + 15 new email cases), `order.test.ts`, `cardNumber.test.ts`, `orderPricing.test.ts`, `stock.test.ts` (13 together)
- inventory-management: `InventoryControllerTest` 6, `InventoryServiceTest` 5
- order-processing: `OrderServiceTest` 13, `OrderStockTransactionTest` 10, `InventoryClientTest` 3, `ShippingEventPublisherTest` 1
- payment: `PaymentServiceTest` 6
- ship: `ShippingLambdaHandlerTest` 5, `ShippingServiceTest` 7

The batch-processor failure with the local Maven 3.8.1 is a build-config issue, not a test failure: the pom does not pin `maven-compiler-plugin`, so old Maven falls back to compiler plugin 3.1, which ignores `maven.compiler.release` and targets Java 5. With Maven 3.9 (the version the project's Dockerfile uses) it builds. Logged as finding F-3 in [../review-findings.md](../review-findings.md); fixed by Qiang in `0676470` and re-verified with the same Maven 3.8.1 (row above).

## Integration demo with database state (AC-INT-1, AC-INT-2, AC-TEST-3)

Raw output: [integration-demo.txt](integration-demo.txt). Stack start log: [compose-up.txt](compose-up.txt).

Setup: `docker compose -p cse5234qa up -d --build` (separate project name, so MySQL 8.4 starts from a fresh volume loaded with `schema.sql` + `seed.sql`; the older local volume was not touched). Requests go through the nginx gateway at `http://localhost:8000/api/...`, the same path the React app uses. Card data is the synthetic test number `4111111111111111`.

| Case | Request | HTTP | `ITEM` stock (tessera-01 / tessera-02) | Orders / lines / shipping rows |
| --- | --- | --- | --- | --- |
| Before | — | — | 15 / 13 | 0 / 0 / 0 |
| 1. Success | tessera-01 × 2 | **200** `{"confirmationNumber":"CONF-000001"}` | **13** / 13 | **1 / 1 / 1** |
| 2. Insufficient stock | tessera-01 × 1 + tessera-02 × 14 (stock 13) | **409** `{"availableQuantity":13,"productId":"tessera-02"}` | 13 / 13 (unchanged) | 1 / 1 / 1 (unchanged) |
| 3. Unknown product | no-such-item × 1 | **400** `{"productId":"no-such-item","message":"Product not found: no-such-item"}` | — | — |

What the saved order row shows (case 1): `CONFIRMATION_NUMBER = CONF-000001`, `CUSTOMER_EMAIL = buyer@example.com`, `STATUS = Processed`, `TOTAL_PRICE = 136.00`, `PAYMENT_CONFIRMATION_TOKEN = PAY-<uuid>`, `PAYMENT_INFO_ID_FK = NULL`; line item `UNIT_PRICE 68.00`, `QUANTITY 2`, `LINE_TOTAL 136.00`.

Case 2 proves the whole order is rejected: tessera-01 had enough stock, but its stock did not move either, and no order, line or shipping row was written.

AC-DATA-4 check after these orders:

- `cse5234.PAYMENT_INFO` columns: `ID, CARD_HOLDER_NAME, CARD_LAST_FOUR, EXPIRATION_DATE, HOLDER_NAME, EXP_DATE` (no `CARD_NUM`, no `CVV`); 0 rows.
- `cse5234_payment.PAYMENT_TRANSACTION`: one row, `CARD_NUM = ************1111` (masked), no CVV column.
- `docker compose logs` searched for `4111111111111111` and `cvvCode`: 0 matches.

## How to reproduce

```powershell
cd frontend; npm test; cd ..
mvn -B -f services/order-processing/pom.xml test   # same for inventory-management, payment, ship, batch-processor
docker compose -p cse5234qa up -d --build
```

Then send the three `curl` requests and run the `SELECT`s shown in `integration-demo.txt`. Stop the stack with `docker compose -p cse5234qa down` (add `-v` to delete its database volume).

## Final check, 2026-12-14

| File | What it shows |
| --- | --- |
| `final-check-2026-12-14.txt` | Re-run of every unit test: frontend 36, inventory 11, order-processing 27, payment 6, ship 12 passed; batch-processor builds |
| `two-orders.txt` | Fresh database, two orders through the gateway: `CONF-000001` and `CONF-000002`, stock and order rows before/after. Taken after fixing review finding F-5 |
| `screenshots/` | Home, Shop, About Us, Contact Us at 375 px and 1280 px (no horizontal scrolling at either width), and field-level errors on the shipping form, all from the running Docker stack with seed data |
