# Review Findings (QA Wang)

Code review and defect log for the CSE 5234 final (Option 1). Each finding lists what was wrong, why it matters, the fix, and how QA re-verified it. Raw evidence is in [`docs/test-results/`](test-results/README.md).

Reviewed on 2026-12-14 (UTC) at `main` `237ad6a`; F-3 re-verified at `0676470`.

| ID | Severity | Area / AC | Status |
| --- | --- | --- | --- |
| F-1 | High | Order API, unknown product returns 502 (AC-BIZ-5) | Fixed in `3dd859b`, re-verified |
| F-2 | High | Raw card number and CVV columns in `PAYMENT_INFO` (AC-DATA-4) | Fixed in `3e89c72`, re-verified locally; RDS still open |
| F-3 | Low | `batch-processor` does not build with Maven older than 3.9 | Fixed in `0676470`, re-verified (unit tests for the module still missing) |
| F-4 | Low | 409 body has no `message` field, unlike 400 (AC-BIZ-5) | Open → Qiang (optional) |
| F-5 | Medium | `docker compose up` on a fresh volume: payment and ship can exit before MySQL accepts TCP connections (AC-INT-4, AC-ARCH-4) | Fixed in final check, re-verified |

---

## F-1 · Unknown product ID in an order returned 502 Bad Gateway

**Found by:** PM Lin's status pass (`acceptance-status.md`, AC-BIZ-5), confirmed by QA reading the code at `3dd859b^`.

**What was wrong**
- `OrderService.processOrder` looks up every order line with `InventoryClient.getItem(productId)`.
- For an ID that does not exist, the inventory service correctly answers **404** `{"error":"Item not found: …"}`.
- `InventoryClient.getItem` called `.retrieve().body(...)` with no status handler, so Spring's `RestClient` turned the 404 into an `HttpClientErrorException`, which is a `RestClientException`.
- `OrderService` caught every `RestClientException` the same way: `throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Unable to check inventory.")`.

**Impact:** a client mistake (bad product ID) was reported as a server outage (502). The caller could not tell "this product does not exist" from "inventory is down", the response did not name the product, and the frontend showed the generic "could not place your order, please try again" message, which invites a retry that can never succeed. AC-BIZ-5 requires 4xx for bad input with a message that names the problem.

**Fix** (Backend Qiang, `3dd859b`, line endings tidied in `c2e09b4`)
- `InventoryClient` maps an inventory **404** to a new `ProductNotFoundException` (not a `RestClientException`).
- `OrderService` catches it first and returns **400** `{"message": "Product not found: <id>", "productId": "<id>"}` before any stock change, payment or row is written.
- A real transport failure or inventory 5xx still gives **502**.

**Re-verification (QA)**
- Unit tests reviewed and run: `InventoryClientTest` (200 → item, 404 → `ProductNotFoundException` and *not* `RestClientException`, 500 → still `RestClientException`) and `OrderServiceTest.unknownProductIs400NamingTheProductBeforeAnyStockOrPaymentChange` (`verifyNoInteractions(placement, shipping)` proves nothing was reserved or charged). order-processing: 27 passed ([mvn-order-processing.txt](test-results/mvn-order-processing.txt)).
- Live, against `docker compose` through the nginx gateway ([integration-demo.txt](test-results/integration-demo.txt), case 3):
  `POST /api/order-processing/order` with `productId: "no-such-item"` → **HTTP 400** `{"productId":"no-such-item","message":"Product not found: no-such-item"}`.

---

## F-2 · `PAYMENT_INFO` kept `CARD_NUM` and `CVV` columns

**Found by:** PM Lin (AC-DATA-4); the user decided to drop both columns (`acceptance.md`, Decisions #2).

**What was wrong**
- `services/database/schema.sql` created `PAYMENT_INFO` with `CARD_NUM VARCHAR(255)` and `CVV VARCHAR(4)` (left over from Lab 8). Migration `001` even backfilled `CARD_NUM` with a masked value.
- Since Lab 9 no code writes `PAYMENT_INFO`, but the schema still *offered* a place to store a full card number and a CVV, and any existing rows from Lab 8 could still hold them.

**Impact:** the exam says the card number and CVV must never be stored. Even an unused column is a risk: one mapper change or a reused old database would persist cardholder data, and storing a CVV after authorization is never allowed (PCI DSS). A grader reading `schema.sql` would see a CVV column.

**Fix** (Backend Qiang, `3e89c72`)
- `schema.sql`: `PAYMENT_INFO` no longer has `CARD_NUM` or `CVV`.
- New `services/database/migrations/003_drop_card_columns.sql`: drops each column only if it exists (safe to rerun), keeps the rows and the `CUSTOMER_ORDER` foreign key.
- Orders keep only the mock payment reference `CUSTOMER_ORDER.PAYMENT_CONFIRMATION_TOKEN` (`PAY-<uuid>`). The separate payment database keeps only a masked number (`************1111`) and no CVV.

**Re-verification (QA)**
- Code: `grep -rni "card_num|cvv"` over `services/` (excluding tests and migrations 001/003). Remaining hits are only the payment service's in-memory validation (`PaymentService` CVV pattern), the masked `PAYMENT_TRANSACTION.CARD_NUM` and comments saying the CVV is never stored. `OrderRequest.PaymentRequest.toString()` is redacted, so the card does not reach logs through `toString`.
- Live, fresh `docker compose` database after one successful order ([integration-demo.txt](test-results/integration-demo.txt), "AC-DATA-4" section):
  - `SHOW COLUMNS FROM cse5234.PAYMENT_INFO` → `ID, CARD_HOLDER_NAME, CARD_LAST_FOUR, EXPIRATION_DATE, HOLDER_NAME, EXP_DATE`; 0 rows.
  - `CUSTOMER_ORDER.PAYMENT_INFO_ID_FK = NULL`, `PAYMENT_CONFIRMATION_TOKEN = PAY-f0133e13-…`.
  - `cse5234_payment.PAYMENT_TRANSACTION` → `CARD_NUM = ************1111`, no CVV column.
  - `docker compose logs` searched for the test card number `4111111111111111` and `cvvCode` → 0 matches.

**Still open**
- Migration 003 has not been run on AWS RDS. Qiang could not check whether RDS still exists (no AWS credentials). If it does, run 003 there after a backup, only with the user's go-ahead. Do not rerun migration 001 after 003: 001 writes `CARD_NUM`.
- AC-DATA-4 counts as **Met for the local deployment**; RDS stays Partial until 003 is run there or the RDS instance is confirmed torn down.

---

## F-3 · `batch-processor` fails to compile with Maven 3.8

**Found by:** QA, running `mvn -B test` for every service ([mvn-batch-processor.txt](test-results/mvn-batch-processor.txt)).

**What is wrong:** `services/batch-processor/pom.xml` has no Spring Boot parent and does not pin `maven-compiler-plugin`. Maven 3.8.1 then uses compiler plugin 3.1, which ignores `<maven.compiler.release>21</maven.compiler.release>` and compiles for Java 5: `Source option 5 is no longer supported. Use 8 or later.` With Maven 3.9.16 (the `maven:3.9-eclipse-temurin-21` image the Dockerfile uses) it builds ([mvn-batch-processor-maven39-jdk21.txt](test-results/mvn-batch-processor-maven39-jdk21.txt)).

**Impact:** a grader on an older Maven (for example the one bundled with IntelliJ 2022) gets a build failure for this module. The module also has **no tests**.

**Fix** (Backend Qiang, `0676470`): the pom pins `maven-compiler-plugin` **3.15.0** (the version the other services get from `spring-boot-starter-parent` 4.1.1) with `<release>${maven.compiler.release}</release>` (21).

**Re-verification (QA)** on the same machine and the same setup that failed (JDK 25.0.2, Maven 3.8.1), `mvn -B clean package` in `services/batch-processor` ([mvn-batch-processor-after-fix.txt](test-results/mvn-batch-processor-after-fix.txt)):
- `maven-compiler-plugin:3.15.0:compile` → "Compiling 2 source files with javac [debug release 21]"
- shaded JAR built, **BUILD SUCCESS**, exit code 0
- `BatchProcessorHandler.class` has class file major version **65** (Java 21), so a Java 21 Lambda runtime can load it even when it is built with a newer JDK.

**Still open (optional):** the module still has **no unit tests** ("No tests to run."). Suggested to Qiang; does not block the build.

---

## F-4 · 409 "insufficient stock" response has no human-readable message

**Found by:** QA during the integration demo (case 2): `409 {"availableQuantity":13,"productId":"tessera-02"}`.

**What is wrong:** the 400 responses carry a `message` field, the 409 does not. The React app builds its own text ("Only N left of …"), so the UI is fine, but an API client or grader calling the endpoint directly sees no message. AC-BIZ-5 asks for a clear message naming the item.

**Suggested fix (@Qiang, optional):** add `"message": "Not enough stock for <productId>: <n> available"` to the 409 body, keeping the existing keys so `frontend/src/api/order.ts` does not change.

---

## Review of Qiang's new tests (requested in his 04:45 handoff)

Commits `f3c72f2`, `3dd859b`, `64c2d69`, `b8987c2`. All 27 order-processing tests pass on JDK 25 / Maven 3.8.1 (Qiang ran them on JDK 21 / Maven 3.9).

| Test | Verdict | Notes |
| --- | --- | --- |
| `OrderStockTransactionTest.successSavesConfirmationNumberTotalAndLinePrices` | Good | Checks number = `CONF-` + ID, total, both lines' unit price and line total, email, and the amount sent to payment. Confirmed live: `CONF-000001`, total 136.00, line 68.00 × 2. |
| `…stockPaymentAndOrderRowsRunInOneTransactionThatOthersCannotSeeUntilCommit` | Good | Asserts inside the payment mock, while the transaction is open: own connection sees stock 8, a second connection still sees 10. An `AssertionError` is not caught by `OrderService` (it catches `RuntimeException` subclasses only), so a failure inside the mock really fails the test. |
| `…failureOnTheLastWriteRollsBackStockShippingOrderAndLines` | Good, slightly coupled | Uses a test-only `CHECK (CONFIRMATION_NUMBER IS NULL)` to fail the last write. It depends on the confirmation number being written by an `UPDATE` after the insert; if that design changes the test fails loudly rather than passing silently, which is acceptable. |
| `InventoryClientTest` (3) | Good | Uses `MockRestServiceServer`, no network. The `isNotInstanceOf(RestClientException.class)` check is exactly what guards F-1. |
| `OrderServiceTest.unknownProductIs400…` | Good | Also proves no stock or shipping interaction. |
| `OrderServiceTest.malformedEmailIs400ButAMissingEmailIsAccepted` | Good | Backend regex is identical to the frontend's `EMAIL_PATTERN`. The backend accepts a missing email on purpose (older clients); the frontend requires it. Documented, not a defect. |

Mutation check claimed by Qiang (both transaction tests fail without `@Transactional`) was not repeated by QA.

**Gap filled by QA:** the frontend email validation had no tests (Mei left them for QA). Added 15 cases to `frontend/src/utils/validation.test.ts` in `c502922`: empty/blank → "Email is required."; 8 malformed addresses → field-specific message; 3 valid addresses; trimming; over 254 characters; only the `email` key is set when the rest of the address is valid. `npm test`: 36 passed.

---

## F-5 · Fresh `docker compose up`: payment and ship can start before MySQL accepts connections

**Found by:** the final check on 2026-12-14 21:25 UTC, running `docker compose -p cse5234final up -d --build` on a new, empty volume, then two orders.

**What happened:** both orders returned `HTTP 502`. `docker compose ps -a` showed `payment Exited (1)` and `ship Exited (1)`. The payment log ended with `Application run failed … Failed to execute database script … CommunicationsException: Communications link failure … Connection refused`, and order-processing logged `Payment service call failed … I/O error on POST request for "http://payment:8082/payment"`. Stock for both items stayed the same and no order rows were written, so the transaction handling itself was correct.

**Why:** the `db` health check ran `mysqladmin ping -h localhost`, which uses the Unix socket. While the MySQL image runs `schema.sql` and `seed.sql` on a new volume it starts a temporary server with networking turned off, and a socket ping already answers. Compose therefore marked `db` healthy and started the services, whose TCP connections were refused. The services had no restart policy, so payment and ship stayed down. Earlier runs passed because the timing happened to be favourable.

**Fix (`compose.yaml`):** the health check now pings `127.0.0.1` (TCP), which only answers once the real server is listening, and the four Java services have `restart: on-failure` as a second safety net.

**Re-verification:** `docker compose -p cse5234final down -v`, then `up -d --build` on a new volume: `db` healthy after the init scripts, all six containers up, no `Application run failed` in the payment or ship logs. Two orders → `CONF-000001` and `CONF-000002`, both `HTTP 200`, stock 17 → 16 and 9 → 7 (`docs/test-results/two-orders.txt`).

