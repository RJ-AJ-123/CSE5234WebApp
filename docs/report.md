# Tessera: A Three-Tier E-Commerce Store Built with AI-Assisted Development

**CSE 5234 Take-Home Final Exam, Autumn 2026 — Option 1 (AI-assisted software development)**

| | |
| --- | --- |
| Student | `<student name>` |
| Work mode | **Individual** (solo, no teammate; so no task allocation table) |
| Repository | `<GitHub repository link>` |
| Prompt log | `docs/prompt-log-draft.md` |
| Demo recording | `<video link>` (script: `docs/demo-script.md`) |

> **Authorship note.** The "writer Lisa" Claude session drafted Sections 1–8 on 2026-12-14 from the files in the repository, and the student reviewed them. The student wrote Sections 9 and 10. AI use is disclosed in Section 8.

---

## Contents

1. Business context
2. Requirements understanding
3. Architecture
4. Technology choices
5. Development approach
6. Review findings and corrections
7. Test results
8. AI tools used and citations
9. My own decisions and verification steps
10. Reflection

List of tables and figures: Table 1 (tiers), Figure 1 (local architecture), Figure 2 (AWS architecture), Table 2 (cloud mapping), Table 3 (technology choices), Table 4 (role sessions), Table 5 (review findings F-1 to F-5), Table 6 (unit test results), Table 7 (integration results).

---

## 1. Business context

Tessera is a fictional online store that resells **secondhand and vintage items**: clothing, jewelry, records, games and other niche collectibles. The About Us page states the mission as giving "rare, secondhand finds a new home" at fair prices in one place that is easy to browse, and the strategy as starting with a curated store run by the company and later growing into a marketplace where individuals can open their own shops (`frontend/src/pages/AboutUsPage.tsx`).

The target customers are young shoppers interested in subculture and niche fashion, plus people who want to sell items they no longer use. *(Source: the customer profile agreed for the lab team's final presentation on 2026-12-02; not stated in the repository.)* The catalog in the demo has **20 synthetic products** (for example "Forest Green Varsity Jacket", "Faded Indigo Denim Jacket"), loaded from `services/database/seed.sql`.

All business data in the submission is synthetic: products, prices and stock come from the seed file, the Contact Us page uses `example.com` addresses and `555` phone numbers, and the leadership profiles on the About Us page are fictional and labeled as sample data (`frontend/src/data/executives.ts`, commit `1681244`).

What the store has to do, from the customer's point of view:

- browse a catalog that shows each product's name, price and available quantity;
- add items to a cart, change quantities, remove items;
- check out with shipping details, an email address and a simulated card payment;
- get a confirmation number, or a clear message if an item does not have enough stock.

## 2. Requirements understanding

The exam's Option 1 text, submission checklist and grading rubric were turned into **57 testable acceptance criteria** in `docs/acceptance.md`, grouped by area: presentation (AC-UI-1..13), business/API (AC-BIZ-1..7), data (AC-DATA-1..6), integration (AC-INT-1..4), testing (AC-TEST-1..5), architecture and security (AC-ARCH-1..6), process and prompt log (AC-PROC-1..4), report (AC-REP-1..4), demo (AC-DEMO-1..5) and submission (AC-SUB-1..3).

The requirements that shaped the design most:

- **Three real tiers.** UI, services and database must run together, not as a mockup (AC-INT-4).
- **No hard-coded catalog.** At least five products with name, price and stock must come from the backend (AC-UI-6).
- **All-or-nothing orders.** If any line exceeds stock, the whole order is rejected with no stock change and no order rows (AC-INT-2); the stock update and order insert happen in one transaction (AC-INT-3).
- **Never store raw card data.** The card number and CVV must not be persisted; only a mock payment reference is kept (AC-DATA-4).
- **Synthetic data only, no secrets in the repo** (AC-BIZ-7, AC-ARCH-6, AC-SUB-3).
- **Evidence over claims.** A criterion only counts as met when a command and its real output are recorded (rule at the top of `docs/acceptance.md`).

The full status of every criterion at 04:35 UTC on 2026-12-14 is in `docs/acceptance-status.md` (25 done, 12 partial, 20 not done at that time). Many of those rows were closed later the same night; the later evidence is in `docs/handoff.md`, `docs/test-results/` and `docs/review-findings.md`.

## 3. Architecture

**Table 1. The three tiers** (source: `docs/architecture.md` §1)

| Tier | What it is | Local (Docker Compose) | AWS |
| --- | --- | --- | --- |
| Presentation | React 19 + TypeScript single-page app: Home, Shop, product, About us, Contact us, cart, shipping → payment → review → confirmation | `web` container: nginx serves the Vite build on `http://localhost:8000` | AWS Amplify Hosting app `cse5234-store` |
| Business / API | Java 21 Spring Boot services: inventory-management, order-processing, payment, ship, batch-processor | One container per service; nginx routes `/api/*` to them | Amazon API Gateway REST API `cse5234-api` → one AWS Lambda function per service |
| Data | MySQL: store database `cse5234`, plus `cse5234_payment` and `cse5234_shipping` owned by their services | `db` container, MySQL 8.4, loaded from `schema.sql` + `seed.sql` | Amazon RDS for MySQL instance `database-1` |

**Figure 1. Local deployment (`docker compose up --build`)** — simplified from `docs/architecture.md` §2.1

```mermaid
flowchart LR
  user(["Browser<br/>localhost:8000"])
  subgraph P["Presentation tier"]
    web["nginx + React build"]
  end
  subgraph B["Business / API tier (Spring Boot, Java 21)"]
    inv["inventory :8081"]
    ord["order-processing :8080"]
    pay["payment :8082"]
    ship["ship :8083"]
  end
  subgraph D["Data tier: MySQL 8.4"]
    db1[("cse5234")]
    db2[("cse5234_payment")]
    db3[("cse5234_shipping")]
  end
  user --> web
  web -->|"/api/inventory-management/*"| inv
  web -->|"/api/order-processing/order"| ord
  ord -->|"GET item"| inv
  ord -->|"POST /payment"| pay
  ord -->|"POST /shipping"| ship
  inv --> db1
  ord -->|"one transaction"| db1
  pay --> db2
  ship --> db3
```

**Figure 2. AWS deployment** — simplified from `docs/architecture.md` §2.2

```mermaid
flowchart LR
  user(["Browser"])
  amp["Amplify Hosting"]
  apigw["API Gateway cse5234-api"]
  subgraph L["Lambda functions"]
    linv["inventory-management"]
    lord["order-processing"]
    lpay["payment"]
    lship["shipping"]
    lbatch["batch-processor"]
  end
  eb["EventBridge"] --> sns["SNS topic shipping"]
  rds[("RDS for MySQL<br/>database-1")]
  user --> amp
  user --> apigw
  apigw --> linv & lord & lpay & lship
  lord -->|ShippingRequested| eb
  sns --> lship
  linv & lord & lpay & lship & lbatch --> rds
```

**How a checkout works** (sequence diagram in `docs/architecture.md` §2.3). The browser posts the cart, shipping details (including email) and payment details to `POST /order-processing/order`. order-processing looks up every line in inventory; an unknown product returns **400**. If any line is short on stock it returns **409** with the product ID and available quantity, and nothing is written. Otherwise, inside one database transaction, it deducts stock with a conditional `UPDATE … WHERE AVAILABLE_QUANTITY >= q`, calls the payment service (a decline returns **402** and rolls back), inserts the shipping row, the order (with confirmation number, total and email) and the line items, then commits and returns `{"confirmationNumber": "CONF-000001"}`. Shipping is notified after the commit (HTTP locally, EventBridge → SNS on AWS).

**Table 2. Cloud mapping** (condensed from `docs/architecture.md` §3)

| Local component | AWS service |
| --- | --- |
| `web` container (nginx + React build) | AWS Amplify Hosting |
| nginx `/api/*` routing (`frontend/nginx.local.conf`) | Amazon API Gateway REST API, Lambda proxy integration |
| inventory, order-processing, payment, ship containers | One AWS Lambda per service (Java 21) |
| order-processing → ship over HTTP | EventBridge rule → SNS topic → shipping Lambda |
| batch-processor (not in compose) | Lambda + EventBridge Scheduler (every 15 minutes) |
| `db` container (MySQL 8.4) | Amazon RDS for MySQL |
| Compose network | VPC with security groups between Lambdas and RDS |
| `.env` (git-ignored) | Lambda environment variables |
| `docker compose up --build` | GitHub Actions deploy workflows |
| Container logs | CloudWatch Logs |

**Security choices** (full table in `docs/architecture.md` §6): no card number or CVV is stored (migration `003` dropped those columns; orders keep only a `PAY-<uuid>` token; the payment service stores a masked number); secrets come from a git-ignored `.env` locally and environment variables / GitHub Actions secrets on AWS; input is validated in the browser and again on the server; SQL goes through MyBatis bound parameters; stock and order rows commit in one transaction so two buyers cannot oversell.

**Known limits** (stated in `docs/architecture.md` §6 so the report does not over-claim): CORS is `*`; DB credentials on AWS are plain Lambda environment variables, not Secrets Manager; GitHub Actions uses a long-lived IAM key; IAM policies and RDS network settings could not be checked from the repository; a remote payment record is not rolled back if the order insert fails afterwards (mock payment, no money moves).

## 4. Technology choices

**Table 3. Technology choices and reasons**

| Area | Choice | Why (source) |
| --- | --- | --- |
| Frontend | React 19 + TypeScript, Vite 8, React Router 6, Vitest | Component-based SPA with typed models for cart, shipping and payment; Vitest runs the validation and pricing tests (`frontend/package.json`). |
| Services | Java 21, Spring Boot 4.1, MyBatis | Each lab service is a small REST API; MyBatis mappers keep SQL explicit and use bound parameters (`services/*/pom.xml`, `*Mapper.xml`). |
| Database | MySQL 8.4 locally, RDS for MySQL on AWS | Same engine in both places, so `schema.sql`, `seed.sql` and the migrations run unchanged (`docs/architecture.md` §3 "Why these services"). |
| Local runtime | Docker Compose + nginx gateway | One command starts all three tiers without an AWS account; nginx gives the browser one base URL, like API Gateway does on AWS (`compose.yaml`, `README.md`). |
| Cloud compute | AWS Lambda per service behind API Gateway | Independently deployable services with no servers to manage and no cost when idle; trade-off is Spring Boot cold starts (`docs/architecture.md` §3). |
| Async shipping | EventBridge + SNS | A slow or failing shipping service cannot fail a paid order (`docs/architecture.md` §3). |
| Frontend hosting | AWS Amplify Hosting | Static build over HTTPS with SPA rewrites, no server. |
| CI/CD | GitHub Actions, one workflow per service plus frontend | Repeatable deploys; AWS keys only in Actions secrets (`.github/workflows/`). |

## 5. Development approach

The final project was built **spec-first, then build, then verify against acceptance criteria**, using separate AI role sessions. The "team" below is a set of Claude sessions, each given one role by the student. They are not real people; the project is individual.

**Step 1 — Specification.** The exam text was converted into 57 acceptance criteria, each with a "how to verify" column and an owner role (`docs/acceptance.md`). Open questions (solo or team, whether to drop the card columns, how the instructor gets repository access) were put to the student and recorded under "Decisions" in the same file.

**Step 2 — Roles and handoff rules.** `docs/roles.md` defines six roles, the files each one owns, and what each must not do (for example, QA does not fix production code, so every finding has to go back to a developer and then be re-verified). Every session reads `roles.md` and `docs/handoff.md` first and appends an entry when it finishes: what it did, files changed, commands run with real output, criteria moved, and the user prompts it received.

**Table 4. Role sessions (all Claude sessions directed by the student)**

| Role | Name | Owned work | Main output |
| --- | --- | --- | --- |
| Product manager | Lin | Acceptance criteria, status audit, assignments | `docs/acceptance.md`, `docs/acceptance-status.md`, `docs/roles.md` |
| Backend engineer | Qiang | Services, schema, migrations | Commits `3e89c72`, `f3c72f2`, `3dd859b`, `64c2d69`, `b8987c2`, `0676470`, `9058418` |
| Frontend engineer | Mei | React pages, checkout, validation | Commits `9b243ab`, `1681244`, `354ab33`, `ebdf769` |
| QA engineer | Wang | Tests, integration run with DB state, review | `docs/test-results/`, `docs/review-findings.md`, commit `c502922` |
| Architect | David | Diagrams, cloud mapping, security, README check | `docs/architecture.md`, README fixes `f0c2690`, `5d6e4a3` |
| Technical writer | Lisa | Report, demo script, prompt log | This report, `docs/demo-script.md`, `docs/prompt-log-draft.md` |

**Step 3 — Status audit.** Before building, PM Lin checked all 57 criteria against the repository without changing code (`docs/acceptance-status.md`). This found the concrete gaps: no Home page, real people on the About Us page, no customer email at checkout, confirmation number and totals not saved, and an unknown product ID returning 502.

**Step 4 — Build.** Frontend and backend sessions worked in parallel in the same working tree. Each item was committed separately with explicit file paths, and each session ran its tests before committing (entries "Frontend Mei" and "Backend Qiang", `docs/handoff.md`). When the frontend started sending `shipping.email`, the request to accept it went to the backend through the handoff log, not by the frontend editing Java code.

**Step 5 — Verify.** QA Wang ran every test suite on the student's machine, ran the full stack in Docker and recorded database state before and after a successful order and a rejected one, reviewed the backend's new tests, and wrote up findings. Defects went back to the owning developer and were re-verified (Section 6). The architect then followed the README on a clean clone to check it works for a new user.

**Step 6 — Document.** Architecture, report, demo script and prompt log were written last, from the recorded evidence.

Git rules used throughout: `main` tracks the submission remote; nothing is pushed to the old team remote; nothing is pushed without the student asking (`docs/roles.md` rule 5, `docs/handoff.md` "PM Lin · push status").

## 6. Review findings and corrections

Full write-up with evidence: `docs/review-findings.md`.

**Table 5. Findings**

| ID | Severity | Finding | Fix | Re-verification |
| --- | --- | --- | --- | --- |
| F-1 | High | An unknown product ID in an order returned **502 Bad Gateway**: the inventory service's 404 became a `RestClientException`, which order-processing reported as "inventory unreachable". | `InventoryClient` maps 404 to `ProductNotFoundException`; order-processing returns **400** `{"message":"Product not found: <id>","productId":"<id>"}` before any stock change or payment (`3dd859b`). | `InventoryClientTest` (200 / 404 / 500), `OrderServiceTest.unknownProductIs400…`; live request through nginx returned 400 (`docs/test-results/integration-demo.txt`, case 3). |
| F-2 | High | `PAYMENT_INFO` still had `CARD_NUM` and `CVV` columns left over from Lab 8. No code wrote them, but the schema offered a place to store raw card data. | Columns removed from `schema.sql`; migration `003_drop_card_columns.sql` drops them if present (`3e89c72`). Orders keep only the `PAY-<uuid>` token. | Live DB after an order: `PAYMENT_INFO` has no card columns; payment DB holds only `************1111`; container logs have 0 matches for the test card number or `cvvCode`. Still open: migration 003 not run on AWS RDS (instance status could not be checked). |
| F-3 | Low | `batch-processor` failed to compile with Maven 3.8 ("Source option 5 is no longer supported") because the compiler plugin was not pinned. | Pinned `maven-compiler-plugin` 3.15.0 with `release 21` (`0676470`). | Same machine and Maven that failed now gives BUILD SUCCESS, class file version 65 (Java 21) (`docs/test-results/mvn-batch-processor-after-fix.txt`). The module still has no unit tests. |
| F-4 | Low | The 409 "insufficient stock" body has no `message` field, unlike 400. The UI builds its own text, so only direct API callers are affected. | Open (optional). | — |
| F-5 | Medium | Found in the final check: on a fresh database volume, `docker compose up` could start payment and ship before MySQL accepted TCP connections, so both exited and orders returned 502 (no stock change, no rows). | `db` health check pings `127.0.0.1` over TCP instead of the socket; services get `restart: on-failure` (`compose.yaml`). | Fresh volume: all containers up, two orders `CONF-000001` and `CONF-000002`, stock reduced correctly (`docs/test-results/two-orders.txt`). |

QA also reviewed the backend's new tests and judged them sound, including a check that the transaction test fails if `@Transactional` is removed (claimed by the backend session; QA did not repeat that mutation check). QA added 15 email validation cases to the frontend tests (`c502922`).

## 7. Test results

All results below are copied from raw console output saved in `docs/test-results/`. Unit tests were run on 2026-12-14 on the student's Windows 11 machine.

**Table 6. Unit and component tests**

| Module | Command | Result |
| --- | --- | --- |
| frontend | `npm test` (Vitest), Node 24.3.0 | **36 passed** (5 files) |
| inventory-management | `mvn -B test`, JDK 25.0.2, Maven 3.8.1 | **11 passed** |
| order-processing | same | **27 passed** |
| payment | same | **6 passed** |
| ship | same | **12 passed** |
| batch-processor | `mvn -B clean package` after fix `0676470` | BUILD SUCCESS, no tests in this module |

Total: 36 frontend tests and 56 backend tests, 0 failures. The architect's clean-clone run in a Linux container got the same counts (`docs/handoff.md`, "Architect David").

What the tests cover (from `docs/test-results/README.md`): field validation for shipping, email and payment (`validation.test.ts`, 23 tests), order totals, card number checks, stock checks and API error mapping on the frontend; inventory lookup and search; order success, insufficient stock, payment decline, bad input and unknown product; transaction rollback on the last write; payment authorization; shipping handlers.

**Table 7. Integration run with database state** (`docs/test-results/integration-demo.txt`; stack started with `docker compose -p cse5234qa up -d --build` on a fresh database; requests sent through the nginx gateway)

| Case | Request | HTTP response | Stock tessera-01 / tessera-02 | Orders / lines / shipping rows |
| --- | --- | --- | --- | --- |
| Before | — | — | 15 / 13 | 0 / 0 / 0 |
| 1. Success | tessera-01 × 2 | **200** `{"confirmationNumber":"CONF-000001"}` | **13** / 13 | **1 / 1 / 1** |
| 2. Insufficient stock | tessera-01 × 1 + tessera-02 × 14 | **409** `{"availableQuantity":13,"productId":"tessera-02"}` | 13 / 13 (unchanged) | 1 / 1 / 1 (unchanged) |
| 3. Unknown product | no-such-item × 1 | **400** `Product not found: no-such-item` | — | — |

Case 2 shows the whole order is rejected: tessera-01 had enough stock, but its stock did not move either, and no rows were written. The saved order in case 1 has `CONFIRMATION_NUMBER = CONF-000001`, `STATUS = Processed`, `TOTAL_PRICE = 136.00`, a synthetic customer email, a `PAY-<uuid>` token and no payment-info foreign key.

**Final check (2026-12-14).** All unit tests were re-run with the same counts (`docs/test-results/final-check-2026-12-14.txt`). A two-order run on a fresh database returned `CONF-000001` and `CONF-000002` (`docs/test-results/two-orders.txt`). Screenshots of Home, Shop, About Us and Contact Us at 375 px and 1280 px, with no horizontal scrolling at either width, and of the field-level checkout errors are in `docs/test-results/screenshots/`.

## 8. AI tools used and citations

- **Claude (Anthropic)** in Claude project threads, working in the local repository folder and, for some threads, through Claude Code Remote Control on the student's machine. Used for: reading and explaining the exam, acceptance criteria, code changes, tests, test runs, architecture document, README checks, this report draft and the demo script, and (in a second Claude project) recording and editing the demo video. The prompts the student sent are in `docs/prompt-log-draft.md`.
- **OpenAI Codex, built-in image generation tool (`image_gen`)** for the image assets made during the earlier labs:
  - the pixel-art mascot sprites, logos and hero collectibles in `frontend/src/assets/brand/`;
  - the fictional seller portraits in `frontend/public/images/sellers/`.

  The prompts and settings for each asset are saved in `frontend/docs/*prompt*` and `docs/design/*.json`, which name the tool as "built-in image_gen". The 20 product photos in `frontend/public/images/tessera/` are also AI-generated images; they do not show real listings.

**Demo video.** The video was produced as follows:

- **Screen operation and assembly (AI).** All on-screen actions in the demo video were carried out by Claude, not by hand. A Playwright script drove a fresh Chrome window through the storefront and checkout, and a scripted terminal ran the real SQL queries against the local Docker MySQL database. ffmpeg recorded the screen, and Claude also assembled the final cut: it aligned the voice-over to the scenes and mixed in the music.
- **Voice-over (student).** The student recorded the voice-over in Audacity, reading a narration script drafted by Claude.
- **Background music (AI).** The background music was generated by Claude as an original synthesized track (Python/NumPy). No third-party music was used.

**External code and libraries.** The project uses these open-source libraries and tools through their package managers, as declared in `frontend/package.json` and `services/*/pom.xml`:

| Layer | Libraries and tools |
| --- | --- |
| Front end | React and React DOM, React Router, React Icons; built with Vite and TypeScript; tested with Vitest; linted with oxlint |
| Back end | Spring Boot (web MVC, RestClient, test starters), MyBatis Spring Boot Starter, MySQL Connector/J, H2 (tests only) |
| AWS integration | AWS Serverless Java Container for Spring Boot, AWS Lambda Java Core, AWS SDK for Java 2.x (EventBridge client and HTTP clients) |
| Runtime and build | MySQL 8.4 and nginx Docker images, Maven with `maven-compiler-plugin` and `maven-shade-plugin` |
| Docs and demo only (not in the app) | Mermaid (architecture diagrams); Playwright, ffmpeg, marked and github-markdown-css (demo recording) |

**Reused code.** The code base started from the course labs (Labs 5–11), which the student wrote earlier together with two lab teammates; the final project extends that code. In the repository, all commits up to `0ec6d47` (before `a3aca82`, 2026-12-11) are that team lab work, with each commit's author shown in `git log`. Commits from `a3aca82` onward are the work for this final exam, done by the student with the AI tools above.

The student is responsible for the correctness of all AI-assisted work. Section 9 distinguishes my own decisions and checks from the tests Claude ran.

## 9. My own decisions and verification steps

I wanted to be able to look up an order a week later and still know how much the customer paid. Say I bought two green jackets for $68 each and the store changed the price the next day. My order should still say $136. So I asked the backend session to save the unit price on each order line, plus the total and confirmation number on the order. I also asked to drop `CARD_NUM` and `CVV` from the old `PAYMENT_INFO` table. Even though the lab code had stopped using them, I didn't see any reason to leave them there. The order only needs the mock payment reference (prompts 11 and 17 in `docs/prompt-log-draft.md`, migrations 003 and 004).

One mistake I caught was in my own instructions. I told Lin to give all the unfinished work to the frontend and backend sessions. Then I checked the assignments against `docs/roles.md` and realized I had put the developers in charge of reviewing their own work. I corrected this and asked Wang, the separate QA session, to review the tests and record the results (prompts 14, 15 and 23).

For checkout, I asked Wang to save the MySQL results before and after each order. Claude ran the Docker demo and the SQL queries. The number I care about most in Table 7 is the **13 green jackets** left after the second checkout attempt. The customer wanted one green jacket and 14 denim jackets. We had enough green ones, but we were short one denim jacket. If the green jacket count had dropped to 12, we'd have one missing from inventory with no order to explain it. It stayed at 13 and the database still had just the first order (`docs/test-results/integration-demo.txt`).

## 10. Reflection

At first I thought if the stock didn't change, it means the rollback worked. But in the jacket example, what was there to roll back? `OrderService` already knew we were short one jacket before it called `OrderPlacementService.place()`. The test that helped me understand Spring's `@Transactional` was the one in `OrderStockTransactionTest.java` that forces the last database write to fail. By then the service has already deducted stock. When it can't save the confirmation number, both items go back to 10 in stock and no order rows are left. That small difference in when the error happens made a lot more sense to me than just reading the annotation.

One thing I'd do different next time is give both AI sessions the same checkout example from the beginning. I asked the frontend session to add an email box in React, then sent a separate message to the backend session about validation and saving the email in MySQL (prompts 16 and 21). Even for this one field, what does “required” mean? The form won't let me continue with a blank email, but the Java API still accepts an order without it for older clients (`docs/review-findings.md`). Next time I'd include a request with the email left out and say what I expect each side to do.
