# Acceptance Criteria – CSE 5234 Final, Option 1 (AI-assisted software development)

**Owner:** PM Lin · **Source:** *CSE 5234 Take-home final examination, Autumn 2026*, Option 1 sections 1–5, submission checklist and grading rubric.
**Rule:** a criterion is **Met** only when there is evidence (test output, command output, screenshot, or file) recorded in `docs/handoff.md` or `docs/qa/`. The rubric gives no credit for unsupported claims.

**Status values:** `Met` (verified with evidence) · `Likely` (code looks present, not yet verified) · `Partial` · `Gap` (missing) · `Decide` (needs a user decision)
Statuses below are PM's first read of the repo at commit `50e007b` and must be confirmed by QA Wang.

---

## 1. Presentation tier (rubric: 15 pts)

| ID | Criterion (Given / When / Then) | How to verify | Owner | Status |
| --- | --- | --- | --- | --- |
| AC-UI-1 | The site has a **Home** page reachable from navigation and at `/`. | Open `/`; a home/landing page renders (not just a redirect). | Mei | Gap – `/` redirects to `/purchase` |
| AC-UI-2 | An **About Us** page shows the mission, strategy and **fictional** leadership profiles. | Open `/about`; all three are visible; names are fictional. | Mei | Likely |
| AC-UI-3 | A **Contact Us** page gives customer-support contact information. | Open `/contact`. | Mei | Likely |
| AC-UI-4 | Every page shows the **same navigation bar and footer**. | Visit each route; nav + footer present and links work. | Mei | Likely (verify footer) |
| AC-UI-5 | Layout is **responsive**: usable at 375 px (phone) and 1280 px (desktop) widths without horizontal scrolling or overlapping elements. | Browser dev tools at both widths; screenshots. | Mei | Unverified |
| AC-UI-6 | The catalog shows **at least 5 products from the backend API**, each with **name, price and available quantity**. No product/inventory data is hardcoded in the frontend. | Network tab shows the GET to inventory; `grep` frontend for hardcoded products. | Mei | Likely (20 seeded) |
| AC-UI-7 | The user can **add**, **change quantity** and **remove** items, and **review the cart** with line totals. | Manual test; unit tests for cart/pricing. | Mei | Likely |
| AC-UI-8 | Cart quantity cannot exceed available stock, or the user gets a clear message when it does. | Manual test with a low-stock item. | Mei | Likely |
| AC-UI-9 | Checkout collects **synthetic customer** (name, email), **shipping** (address, city, state, zip) and **simulated payment** (card number, expiry, CVV, holder name). | Walk through checkout. | Mei | Likely |
| AC-UI-10 | Invalid input shows an **understandable, field-level error** and blocks submission (e.g. bad email, zip, card number, expiry in the past, CVV length, empty required field). | `validation.test.ts` + manual screenshot of errors. | Mei / Wang | Likely |
| AC-UI-11 | Before submitting, an **order summary** shows items, quantities, subtotal and **total**. | Open `/purchase/viewOrder`. | Mei | Likely |
| AC-UI-12 | After a successful order, the confirmation page shows a **unique confirmation number** returned by the backend. Two orders get two different numbers. | Place two orders; compare numbers. | Mei | Likely |
| AC-UI-13 | Backend errors are shown in plain language: insufficient stock (409), payment declined (402), invalid request (400), service unavailable (5xx). The cart is kept so the user can fix it. | `order.test.ts` + manual 409 test. | Mei | Likely |

## 2. Business and API tier (rubric: 15 pts)

| ID | Criterion | How to verify | Owner | Status |
| --- | --- | --- | --- | --- |
| AC-BIZ-1 | **Inventory service** exposes JSON REST: list all products. | `GET /inventory-management/inventory/items` → 200, JSON array. | Qiang | Likely |
| AC-BIZ-2 | Inventory lookup **by ID** returns the item, or **404** with a JSON error for an unknown ID. | `GET .../items/{id}` for a valid and an invalid ID. | Qiang | Likely |
| AC-BIZ-3 | Inventory lookup **by name** returns matches, or **404** with a JSON error when none match. | `GET .../items?name=...` | Qiang | Likely |
| AC-BIZ-4 | **Order-processing service** accepts an order as JSON, **checks inventory availability** for every line, and returns a **confirmation number** on success. | `POST /order-processing/order` with valid body → 200 + confirmation. | Qiang | Likely |
| AC-BIZ-5 | Order processing returns a **meaningful error**: 400 invalid request (with which field), 409 insufficient stock (with which item), 402 payment declined, 502/503 when a dependent service is down. | Unit tests in `OrderServiceTest`; curl examples. | Qiang | Likely |
| AC-BIZ-6 | Payment is **simulated**: the service returns a **mock payment reference/token**; no real payment provider is called. | Code review + response sample. | Qiang | Likely |
| AC-BIZ-7 | Services read DB URLs and service URLs from **environment variables**; no secrets in code. `services/.env.example` lists every variable. | `grep` for passwords/keys; compare env vars used vs example. | Qiang | Likely |

## 3. Data tier (rubric: 15 pts)

| ID | Criterion | How to verify | Owner | Status |
| --- | --- | --- | --- | --- |
| AC-DATA-1 | A **relational database** (MySQL locally, RDS in AWS) with a schema script in the repo. | `services/database/schema.sql` | Qiang | Met (file exists) |
| AC-DATA-2 | A **seed script** inserts **at least 5 products**. | `services/database/seed.sql`; `SELECT COUNT(*) FROM ITEM` ≥ 5. | Qiang | Likely (20) |
| AC-DATA-3 | A successful order **persists**: the order (customer, total, status, confirmation number), **line items**, **shipping information** and the **simulated payment reference**. | After an order, `SELECT` from `CUSTOMER_ORDER`, `CUSTOMER_ORDER_LINE_ITEM`, `SHIPPING_INFO` and check `PAYMENT_CONFIRMATION_TOKEN`. | Qiang / Wang | Likely |
| AC-DATA-4 | **Raw card numbers and CVVs are never stored** anywhere (any DB, any log). Only a masked number / mock reference is kept. | `grep` code for writes; `SELECT` from `PAYMENT_INFO` and payment DB after an order; check logs. | Qiang / Wang | Gap – decided 2026-12-14: drop `CARD_NUM` and `CVV` from `PAYMENT_INFO` (schema.sql + new migration + any code/tests using them); keep only the mock payment reference |
| AC-DATA-5 | **No hardcoded inventory or order data** in frontend or services; all comes from the database. | `grep` frontend and services. | Qiang / Mei | Likely |
| AC-DATA-6 | Schema has keys and constraints that protect consistency (PKs, FKs, unique confirmation number, quantity > 0, price ≥ 0, stock ≥ 0). | Read `schema.sql`. | Qiang | Likely (check stock ≥ 0) |

## 4. Integration (rubric: part of Business/Data tiers)

| ID | Criterion | How to verify | Owner | Status |
| --- | --- | --- | --- | --- |
| AC-INT-1 | **Success path:** Given item X has stock S, when an order for q ≤ S units is placed through the UI, then the order is saved and X's stock becomes **S − q** in the database. | Record `SELECT` of stock before and after, plus the order rows. | Wang | Likely (seen in earlier run, not documented) |
| AC-INT-2 | **Insufficient stock:** Given an order where at least one line exceeds stock, then the whole order is **rejected (409)**, **no** order/line/shipping/payment rows are created, and **no** item's stock changes (including lines that had enough stock). | `SELECT` before and after; row counts unchanged. | Wang | Likely |
| AC-INT-3 | Stock update and order insert happen in **one transaction**; a failure part-way (e.g. payment decline) leaves no partial update. | `OrderStockTransactionTest` + 402 manual test with DB check. | Qiang / Wang | Likely |
| AC-INT-4 | UI, services and database run together as **three distinct tiers** (not a static mockup). | `docker compose up --build` then full order at `http://localhost:8000`. | Wang | Likely |

## 5. Testing and human oversight (rubric: 15 pts)

| ID | Criterion | How to verify | Owner | Status |
| --- | --- | --- | --- | --- |
| AC-TEST-1 | **Automated unit tests** cover core business logic: inventory validation, order totals, order handling (success, stock rejection, payment decline, bad input). | Test files list; coverage of each topic. | Wang | Likely (21 frontend + 48 backend) |
| AC-TEST-2 | **Actual test execution results** are saved in the repo (command, date, pass/fail counts, raw output excerpt). | `docs/qa/test-results.md` | Wang | Gap |
| AC-TEST-3 | **Integration checks** for AC-INT-1 and AC-INT-2 are documented with **database state** before and after. | `docs/qa/test-results.md` | Wang | Gap |
| AC-TEST-4 | At least **one review finding or test-driven correction** is documented: what was found, how, the fix, and re-verification. If none, the checks performed are listed. | `docs/qa/review-findings.md` | Wang | Gap (candidates: seed encoding bug fixed earlier; AC-DATA-4) |
| AC-TEST-5 | The student's **own decisions and verification steps** are identified (what the human checked, not only the AI). | Section in report. | Lisa / Wang | Gap |

## 6. Architecture, setup and security (rubric: 10 pts, shared)

| ID | Criterion | How to verify | Owner | Status |
| --- | --- | --- | --- | --- |
| AC-ARCH-1 | A **labeled architecture diagram** shows the presentation, service/API and data tiers and how they talk (local and AWS). | `docs/architecture/` image + source. | David | Gap |
| AC-ARCH-2 | A **cloud mapping** table maps each local component to a cloud-native service (React → Amplify/S3+CloudFront, nginx `/api` → **API Gateway**, services → **Lambda**, MySQL → **RDS**, shipping events → EventBridge/SNS). | `docs/architecture/cloud-mapping.md` | David | Gap |
| AC-ARCH-3 | **Security choices** are explained: no card/CVV storage, secrets in env vars / GitHub secrets, input validation, private DB, least-privilege IAM. | Architecture doc / report section. | David | Gap |
| AC-ARCH-4 | **Reproducible setup**: README gives exact commands to run the app and all tests on a clean machine; a fresh clone following it works. | Fresh clone + follow README. | David / Wang | Likely |
| AC-ARCH-5 | Repo contains **dependency/configuration examples** (`package.json`, `pom.xml`, `.env.example` files), **schema and seed scripts**. | File check. | David | Met |
| AC-ARCH-6 | No secrets, real customer data, AWS keys or account IDs in the repo. | Secret scan; review `infra/README.md`. | David | Partial – `infra/README.md` names AWS account/resource IDs |

## 7. Development process and prompt log (rubric: 20 pts)

| ID | Criterion | How to verify | Owner | Status |
| --- | --- | --- | --- | --- |
| AC-PROC-1 | The development approach is described (spec-driven: acceptance criteria → plan → build → verify, with role sessions) and the key decisions are explained. | Report section; `docs/acceptance.md`, `docs/handoff.md` as evidence. | Lisa | Partial (this file and handoff exist) |
| AC-PROC-2 | **Traceability:** each criterion can be traced to code/tests/evidence. | Status column here filled with evidence links. | Lin | Partial |
| AC-PROC-3 | A **chronological prompt log** of **all** prompts to AI tools: sequence/timestamp, tool, **full actual prompt text** (secrets redacted only), related task, output summary or artifact reference. | `docs/prompt-log-draft.md` → final log. | Lisa | Partial (draft exists) |
| AC-PROC-4 | AI tools used and their contribution are **disclosed**; external resources and reused code are cited. | Report section. | Lisa | Gap |

## 8. Written report (rubric: Requirements 10 pts + parts of others)

| ID | Criterion | How to verify | Owner | Status |
| --- | --- | --- | --- | --- |
| AC-REP-1 | Report shows **student name(s)** and **"Option 1"**. | Title page. | Lisa | Gap |
| AC-REP-2 | Report has **numbered sections**: business context, requirements understanding, architecture diagram, technology choices, development approach, review findings, test results, brief reflection; diagrams and tables are **labeled**. | Table of contents. | Lisa | Gap |
| AC-REP-3 | If a team of two: both names and a **task allocation table** (task / student(s) / work completed). If individual: state that. | Report. | Lisa | Decided 2026-12-14: **individual (solo)**. Report states this; no task allocation table needed. |
| AC-REP-4 | Every claim in the report is backed by evidence in the repo (tests, screenshots, docs). | Cross-check with `docs/qa/`. | Lisa / Lin | Gap |

## 9. Demonstration recording (rubric: part of Architecture & submission)

| ID | Criterion | How to verify | Owner | Status |
| --- | --- | --- | --- | --- |
| AC-DEMO-1 | Recording is about **5–8 minutes**. | Video length. | Lisa (script) / user (records) | Gap |
| AC-DEMO-2 | Shows the **storefront** (home, catalog, about, contact, cart). | Script scene list. | Lisa | Gap |
| AC-DEMO-3 | Shows a **successful order** end to end with the confirmation number. | Script. | Lisa | Gap |
| AC-DEMO-4 | Shows an **insufficient-stock rejection** with the error message. | Script. | Lisa | Gap |
| AC-DEMO-5 | Shows **persistent database changes** (stock before/after, new order rows; unchanged after rejection). | Script includes SQL queries to run on screen. | Lisa | Gap |

## 10. Submission

| ID | Criterion | How to verify | Owner | Status |
| --- | --- | --- | --- | --- |
| AC-SUB-1 | Complete source code is on GitHub in the submission repo (`personal` remote) and the **instructor can access it**. | Repo visibility / collaborator added. | User | Decided 2026-12-14: make the repo **public**, only after a full git-history secret scan comes back clean |
| AC-SUB-2 | Submitted together: report, prompt log, repo link, demo recording. | Final checklist. | Lin | Gap |
| AC-SUB-3 | Only synthetic data anywhere in the submission. | Review seed data, screenshots, video. | Wang / Lin | Likely |

---

## Decisions (answered by the user, 2026-12-14)

1. **Individual or team?** Solo, no teammate. Report shows one name and says the work is individual (AC-REP-1, AC-REP-3).
2. **Legacy card columns (AC-DATA-4):** delete `CARD_NUM` and `CVV` from `PAYMENT_INFO`. Update `schema.sql`, add a migration, fix any code or test that still uses them. Only the fake payment reference is kept. Owner: backend Qiang.
3. **Instructor access (AC-SUB-1):** make the repo public, but first rescan the whole git history for secrets, passwords, AWS keys and `.env` files. If anything is found, tell the user and do not make it public.

## Priority for the next sessions

1. Wang: AC-TEST-2, AC-TEST-3, AC-TEST-4 (evidence is worth the most points right now).
2. Mei: AC-UI-1 Home page. Qiang: AC-DATA-4 (drop card columns, as decided).
3. David: AC-ARCH-1, AC-ARCH-2, AC-ARCH-3, AC-ARCH-6.
4. Lisa: AC-REP-*, AC-DEMO-* script, AC-PROC-3/4.
