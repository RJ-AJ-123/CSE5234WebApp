# Acceptance Status – CSE 5234 Final, Option 1

**Owner:** PM Lin · **Checked:** 2026-12-14 04:35 UTC · **Repo state:** `main` at `3e89c72` (3 local commits ahead of `personal/main`, not pushed)
**Method:** read-only check of the repository against each criterion in `docs/acceptance.md`. No code was changed and no app or test was run in this pass. Test runs quoted below come from earlier `docs/handoff.md` entries.

## How to read this table

- **Done** – what the criterion asks for is in the repo (code, file or document), checked by reading it.
- **Partial** – some of it is in the repo, something specific is missing (listed in the notes).
- **Not done** – missing from the repo.
- **QA evidence** – the rubric only credits claims backed by recorded evidence. `Yes` means a command and its real output are already recorded in `docs/handoff.md`; `Needed` means QA Wang still has to record it in `docs/qa/` before the criterion counts as `Met` in `acceptance.md`.

## Summary

`docs/acceptance.md` lists **57** criteria (the request said 54; the file has 13 UI, 7 BIZ, 6 DATA, 4 INT, 5 TEST, 6 ARCH, 4 PROC, 4 REP, 5 DEMO, 3 SUB). All 57 are checked below.

| Status | Count |
| --- | --- |
| Done | 25 |
| Partial | 12 |
| Not done | 20 |
| **Total** | **57** |

## 1. Presentation tier

| ID | Status | Evidence in repo / what is missing | QA evidence |
| --- | --- | --- | --- |
| AC-UI-1 | Not done | `frontend/src/router/AppRoutes.tsx` has no Home route; `path="*"` (including `/`) redirects to `/purchase`. Brand logo also links to `/purchase`. | Needed |
| AC-UI-2 | Partial | `pages/AboutUsPage.tsx` has "OUR MISSION" and "OUR STRATEGY". Leadership profiles in `data/executives.ts` are **real students** (real names, university emails, a real photo), not fictional. | Needed |
| AC-UI-3 | Done | `pages/ContactUsPage.tsx`: support email (`example.com`), phone (`555` number), FAQ. Marked as sample details. | Needed |
| AC-UI-4 | Done | `App.tsx` wraps every route in `AppLayout`, which renders the header nav (Shop, About us, Contact us, cart) and `Footer.tsx` on every page. | Needed |
| AC-UI-5 | Partial | 22 stylesheets in `src/styles/` have `@media` rules. No screenshots at 375 px / 1280 px exist. | Needed |
| AC-UI-6 | Done | `api/inventory.ts` → `GET /inventory-management/inventory`; `ProductCard.tsx` shows name, price and stock ("Only N left" / "N in stock"). No product, price or stock literals in `frontend/src`. Seed has 20 items. Note: `data/sellers.ts` hard-codes which product IDs each fictional seller lists (not inventory data). | Needed |
| AC-UI-7 | Done | `CheckoutContext.tsx`: `addToCart`, `setCartQuantity`, `removeCartItem`; `CartLineItem.tsx` shows line subtotal and Remove. Pricing tested in `utils/orderPricing.test.ts` (3 tests). | Needed |
| AC-UI-8 | Done | Met by the "clear message" branch: on 409 `ViewOrderPage.tsx` shows "Only N left of <item>…" and offers a one-click fix. Note: `QuantityInput.tsx` has no upper limit, so the cart itself can exceed stock until checkout. | Needed |
| AC-UI-9 | Partial | Shipping (name, address, city, state, zip) and payment (card number, expiry, CVV, holder) are collected. **No customer email field** in `models/types.ts` `ShippingInfo` or the forms. | Needed |
| AC-UI-10 | Partial | `utils/validation.ts` gives field-level messages for every shipping/payment field (card length, MM/YY not in the past, CVV 3–4, ZIP format, required); 8 tests in `validation.test.ts`. Missing: email validation (no email field) and error screenshots. | Needed |
| AC-UI-11 | Done | `ViewOrderPage.tsx` + `OrderSummaryPanel.tsx`: lines, quantities, subtotal, total before "place order". | Needed |
| AC-UI-12 | Done | Number comes from the backend (`api/order.ts` → `confirmationNumber`), shown by `ConfirmationSummary.tsx`. Backend builds it from the auto-increment order ID (`CONF-%06d`), so two orders get different numbers. | Needed (two-order run) |
| AC-UI-13 | Done | `api/order.ts` maps 409 / 402 / 400 / other; `ViewOrderPage.tsx` shows plain messages and keeps the cart. 5xx shows a generic "could not place your order, please try again". 5 tests in `api/order.test.ts`. | Needed |

## 2. Business and API tier

| ID | Status | Evidence in repo / what is missing | QA evidence |
| --- | --- | --- | --- |
| AC-BIZ-1 | Done | `InventoryController.java`: `GET /inventory-management/inventory` and `/inventory/items` → JSON list. `InventoryControllerTest` (6 tests). | Needed |
| AC-BIZ-2 | Done | `GET .../items/{id}` → item, or 404 `{"error":"Item not found: …"}`. | Needed |
| AC-BIZ-3 | Done | `GET .../items?name=…` → matches, or 404 `{"error":"No items match name: …"}`. `InventoryServiceTest` covers case and LIKE escaping. | Needed |
| AC-BIZ-4 | Done | `OrderController` `POST /order-processing/order`; `OrderService.processOrder` checks every line against inventory and returns `{"confirmationNumber": …}`. | Partly (`OrderServiceTest` 11 passed, handoff Qiang 04:25) |
| AC-BIZ-5 | Partial | 409 names the item (`productId`, `availableQuantity`); 402 on decline; 502 when inventory or payment is unreachable. Gaps: (1) 400 messages are per group ("All payment fields are required."), not the specific field; (2) an **unknown product ID** in an order becomes **502** (inventory 404 → `RestClientException`) instead of 400/404; (3) no 503 path; (4) a payment-service 400 (bad card format) is reported as 402 "declined". | Partly |
| AC-BIZ-6 | Done | `payment/PaymentService.java` returns `PAY-<UUID>`; no external provider call. | Partly (`PaymentServiceTest` 6 passed) |
| AC-BIZ-7 | Done | Every `${VAR}` in `services/*/application.yaml` plus `BATCH_SIZE` appears in `services/.env.example`; DB password only from env. | Needed (secret scan recorded by repo-hygiene entry) |

## 3. Data tier

| ID | Status | Evidence in repo / what is missing | QA evidence |
| --- | --- | --- | --- |
| AC-DATA-1 | Done | `services/database/schema.sql` (MySQL; RDS in AWS). | Yes (Qiang ran it on MySQL 8.0.46) |
| AC-DATA-2 | Done | `services/database/seed.sql` inserts 20 items. | Yes (Qiang: "20 items seeded") |
| AC-DATA-3 | Partial | `OrderMapper.xml` saves `CUSTOMER_NAME`, `STATUS='Processed'`, shipping FK, `PAYMENT_CONFIRMATION_TOKEN`, line items (product, name, qty) and shipping address. **Not saved:** `CONFIRMATION_NUMBER` (left NULL, only derived from ID), `TOTAL_PRICE`, `CUSTOMER_EMAIL`, line `UNIT_PRICE` / `LINE_TOTAL`. | Needed |
| AC-DATA-4 | Partial | `CARD_NUM`/`CVV` dropped from `PAYMENT_INFO` (`schema.sql`, migration `003`); payment DB keeps only a masked number; `OrderRequest.PaymentRequest.toString()` is redacted. Left: run migration 003 on RDS; end-to-end DB + log check after a real order. | Partly (local MySQL run in Qiang's entry) |
| AC-DATA-5 | Done | Products, prices and stock come from the `ITEM` table via the API; orders are built from the cart. See AC-UI-6 note on `sellers.ts`. | Needed |
| AC-DATA-6 | Done | PKs on all tables; FKs order→shipping, order→payment, line→order; `UNIQUE(PRODUCT_ID)`, `UNIQUE(CONFIRMATION_NUMBER)`; checks stock ≥ 0, price ≥ 0, quantity > 0, totals ≥ 0. Note: the unique confirmation column is NULL for new orders (see AC-DATA-3); uniqueness currently comes from the PK. | Needed |

## 4. Integration

| ID | Status | Evidence in repo / what is missing | QA evidence |
| --- | --- | --- | --- |
| AC-INT-1 | Done | `OrderPlacementService.place` deducts stock with a conditional `UPDATE … WHERE AVAILABLE_QUANTITY >= q` and saves the order in one `@Transactional` call. `OrderStockTransactionTest.successCommitsStock…` (H2). | Needed (real MySQL before/after `SELECT`) |
| AC-INT-2 | Done | `OrderService` returns 409 before any write; `OrderStockTransactionTest.staleInventoryResponseReturns409…RollsBackOtherItems`; `OrderServiceTest.oneShortItemRejectsTheWholeOrder…`. | Needed (row counts before/after) |
| AC-INT-3 | Done | Same transaction for stock + order; tests for declined payment, payment transport failure and line-insert failure all roll back. Known limit (commented in code): a remote payment charge itself is not rolled back. | Partly (7 tests passed, Qiang 04:25) |
| AC-INT-4 | Done | `compose.yaml` runs MySQL + 4 services + nginx/React; README quick start. | Needed (no recorded `docker compose up` run) |

## 5. Testing and human oversight

| ID | Status | Evidence in repo / what is missing | QA evidence |
| --- | --- | --- | --- |
| AC-TEST-1 | Done | 21 frontend tests (5 files) and 48 backend tests (8 classes) cover validation, totals, stock rejection, payment decline, bad input, transactions. | Partly (order-processing + payment runs recorded) |
| AC-TEST-2 | Not done | `docs/qa/test-results.md` does not exist. | — |
| AC-TEST-3 | Not done | No documented DB before/after for AC-INT-1 / AC-INT-2. | — |
| AC-TEST-4 | Not done | `docs/qa/review-findings.md` does not exist (candidate: the AC-DATA-4 card-column fix). | — |
| AC-TEST-5 | Not done | No write-up of the student's own decisions and checks. Raw material: "Decisions" in `acceptance.md`, user prompts in `handoff.md`. | — |

## 6. Architecture, setup and security

| ID | Status | Evidence in repo / what is missing | QA evidence |
| --- | --- | --- | --- |
| AC-ARCH-1 | Not done | No `docs/architecture/` folder or diagram. | — |
| AC-ARCH-2 | Not done | No cloud mapping document. | — |
| AC-ARCH-3 | Not done | No security-choices write-up (README only mentions Actions secrets). | — |
| AC-ARCH-4 | Done | `README.md` gives Docker quick start, manual setup and a test command per module. | Needed (fresh-clone run) |
| AC-ARCH-5 | Done | `package.json`, every `pom.xml`, `.env.example` (root, `frontend/`, `services/`), `schema.sql`, `seed.sql`, migrations. | Yes (file check) |
| AC-ARCH-6 | Partial | Account ID / API Gateway ID / DB password removed from current files. Still present: VPC ID `vpc-…` in `infra/teardown.sh` and `infra/README.md` (plus Amplify app ID per repo-hygiene entry); real student names, emails and photo in `frontend/src/data/executives.ts`; old values remain in git history. | Needed |

## 7. Development process and prompt log

| ID | Status | Evidence in repo / what is missing | QA evidence |
| --- | --- | --- | --- |
| AC-PROC-1 | Partial | `docs/roles.md`, `acceptance.md`, `handoff.md` show the approach; no report section yet. | — |
| AC-PROC-2 | Partial | This file links each criterion to code/tests; recorded evidence still missing for most rows. | — |
| AC-PROC-3 | Partial | `docs/prompt-log-draft.md` exists (68 lines), but its header says the prompts are **English translations** of Chinese originals. The exam asks for the actual prompt text; `roles.md` rule 8 says not to rewrite prompts. Prompts from the role sessions are not merged in yet. | — |
| AC-PROC-4 | Not done | No AI-use disclosure or citations section. | — |

## 8. Written report

| ID | Status | Evidence in repo / what is missing | QA evidence |
| --- | --- | --- | --- |
| AC-REP-1 | Not done | No report (`docs/report/` missing). | — |
| AC-REP-2 | Not done | No report. | — |
| AC-REP-3 | Not done | Decision made (solo), but no report states it yet. | — |
| AC-REP-4 | Not done | No report. | — |

## 9. Demonstration recording

| ID | Status | Evidence in repo / what is missing | QA evidence |
| --- | --- | --- | --- |
| AC-DEMO-1 | Not done | No `docs/demo-script.md`, no recording. | — |
| AC-DEMO-2 | Not done | Same. | — |
| AC-DEMO-3 | Not done | Same. | — |
| AC-DEMO-4 | Not done | Same. | — |
| AC-DEMO-5 | Not done | Same; also needs the SQL queries to show on screen. | — |

## 10. Submission

| ID | Status | Evidence in repo / what is missing | QA evidence |
| --- | --- | --- | --- |
| AC-SUB-1 | Not done | Repo is private and `main` is 3 commits ahead of `personal/main`. User decision: stays private for now; the user decides at submission time. | — |
| AC-SUB-2 | Not done | Report, final prompt log and recording do not exist yet. | — |
| AC-SUB-3 | Partial | Seed products, contact details and sellers are synthetic. The About Us page uses real people's names, emails and photo (see AC-UI-2). | Needed |

## Assignments

Not-done and partial items are assigned by role (`docs/roles.md`) in the PM Lin reassignment entry of `docs/handoff.md` (2026-12-14 04:30 UTC), which replaces the earlier 04:35 assignment table. Qiang and Mei only get code work. AC-SUB-1 (repo visibility) is the user's decision and AC-SUB-2 is PM Lin's final pass.
