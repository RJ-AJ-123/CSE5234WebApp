# Acceptance Status – CSE 5234 Final, Option 1

**Checked:** 2026-12-14 21:45 UTC, final check before submission (replaces the 04:35 UTC PM Lin pass, whose "Not done" items were fixed later the same day).
**Repo state:** `main` after `5e4b86d` plus the final-check commits listed in `docs/handoff.md`.
**Method:** each criterion in `docs/acceptance.md` checked against the files in the repository and the recorded evidence. All unit tests were re-run in this pass (raw output: `docs/test-results/final-check-2026-12-14.txt`).

## Summary

| Status | Count | Meaning |
| --- | --- | --- |
| Met | 56 | Done, with evidence recorded in the repo |
| Partial | 1 | AC-BIZ-5 (stricter than the exam text) |
| Student only | 0 | the student uploads the files to Carmen |
| **Total** | **57** | |

## Test re-run (2026-12-14, this pass)

| Module | Command | Result |
| --- | --- | --- |
| frontend | `npm test` (Vitest 5.1.2, Node 24.3.0, Windows) | 5 files, **36 passed** |
| inventory-management | `mvn -B test` (Docker `maven:3.9-eclipse-temurin-21`) | **11 passed**, BUILD SUCCESS |
| order-processing | same | **27 passed**, BUILD SUCCESS |
| payment | same | **6 passed**, BUILD SUCCESS |
| ship | same | **12 passed**, BUILD SUCCESS |
| batch-processor | same | BUILD SUCCESS, module has no tests |

## 1. Presentation tier

| ID | Status | Evidence |
| --- | --- | --- |
| AC-UI-1 | Met | `pages/HomePage.tsx`, route `/` in `router/AppRoutes.tsx`; screenshot `docs/test-results/screenshots/home-1280.png` |
| AC-UI-2 | Met | `pages/AboutUsPage.tsx` (mission, vision, strategy); fictional leaders in `data/executives.ts` (`example.com` emails, mascot avatars); `screenshots/about-1280.png` |
| AC-UI-3 | Met | `pages/ContactUsPage.tsx` (example.com email, 555 phone, FAQ) |
| AC-UI-4 | Met | `AppLayout` header nav + `Footer.tsx` on every route |
| AC-UI-5 | Met | `@media` rules in `src/styles/`; screenshots at 375 px and 1280 px in `docs/test-results/screenshots/` |
| AC-UI-6 | Met | catalog from `GET /inventory-management/inventory`; 20 seeded items; shown in the demo video |
| AC-UI-7 | Met | add / change / remove in `CheckoutContext.tsx`, `CartLineItem.tsx`; `orderPricing.test.ts` |
| AC-UI-8 | Met | 409 message "Only N left of …" with one-click fix in `ViewOrderPage.tsx` |
| AC-UI-9 | Met | name, email, address, city, state, zip, card, expiry, CVV, holder (`models/types.ts`, forms) |
| AC-UI-10 | Met | `utils/validation.ts`, 23 tests in `validation.test.ts`; `screenshots/shipping-validation-errors-1280.png` |
| AC-UI-11 | Met | `ViewOrderPage.tsx` + `OrderSummaryPanel.tsx` |
| AC-UI-12 | Met | backend `CONF-%06d` from the order ID; two-order run in `docs/test-results/two-orders.txt` |
| AC-UI-13 | Met | `api/order.ts` maps 409 / 402 / 400 / 5xx; 5 tests in `api/order.test.ts`; cart kept |

## 2. Business and API tier

| ID | Status | Evidence |
| --- | --- | --- |
| AC-BIZ-1 | Met | `InventoryController`; `InventoryControllerTest` (6) |
| AC-BIZ-2 | Met | `GET …/items/{id}` → item or 404 JSON |
| AC-BIZ-3 | Met | `GET …/items?name=` → matches or 404 JSON; `InventoryServiceTest` |
| AC-BIZ-4 | Met | `POST /order-processing/order`; integration case 1 (`docs/test-results/integration-demo.txt`) |
| AC-BIZ-5 | Partial | 409 names the item, 402 on decline, 400 for unknown product (F-1 fixed), 502 when a dependency is down. Gaps against our own stricter criterion: 400 messages name the field group rather than the single field, no separate 503, 409 body has no `message` (F-4, optional). The exam's "meaningful error" requirement is met. |
| AC-BIZ-6 | Met | `PaymentService` returns `PAY-<uuid>`; no external provider |
| AC-BIZ-7 | Met | all `${VAR}` in `application.yaml` listed in `services/.env.example`; no secrets in tracked files |

## 3. Data tier

| ID | Status | Evidence |
| --- | --- | --- |
| AC-DATA-1 | Met | `services/database/schema.sql` (MySQL 8.4) |
| AC-DATA-2 | Met | `seed.sql`, 20 items |
| AC-DATA-3 | Met | number, total, email, status, shipping, `PAY-` token, line unit price and total saved (`integration-demo.txt`, migration `004`) |
| AC-DATA-4 | Met (local) | card columns dropped (`schema.sql`, migration `003`); payment DB keeps `************1111`; logs clean (F-2). AWS RDS not checked: the AWS deployment is not part of this submission. |
| AC-DATA-5 | Met | no product, price or stock literals in `frontend/src` or services |
| AC-DATA-6 | Met | PKs, FKs, `UNIQUE(PRODUCT_ID)`, `UNIQUE(CONFIRMATION_NUMBER)`, checks on stock, price, quantity, totals |

## 4. Integration

| ID | Status | Evidence |
| --- | --- | --- |
| AC-INT-1 | Met | case 1: stock 15 → 13, order rows written (`integration-demo.txt`, demo video) |
| AC-INT-2 | Met | case 2: 409, no rows, no stock change on either item |
| AC-INT-3 | Met | `@Transactional` checkout; `OrderStockTransactionTest` rollback tests; mutation check in Qiang's handoff entry |
| AC-INT-4 | Met | `docker compose up --build` (`compose-up.txt`, demo video); fresh-volume start-up race found and fixed in this pass (F-5, `two-orders.txt`) |

## 5. Testing and human oversight

| ID | Status | Evidence |
| --- | --- | --- |
| AC-TEST-1 | Met | 36 frontend + 56 backend unit tests |
| AC-TEST-2 | Met | `docs/test-results/` raw output, plus this pass's re-run |
| AC-TEST-3 | Met | `integration-demo.txt` (DB before/after), `two-orders.txt` |
| AC-TEST-4 | Met | `docs/review-findings.md` F-1..F-5 with fixes and re-verification (F-4 open, optional) |
| AC-TEST-5 | Met | report Section 9 |

## 6. Architecture, setup and security

| ID | Status | Evidence |
| --- | --- | --- |
| AC-ARCH-1 | Met | `docs/architecture.md` §2 (Mermaid), report Figures 1–2 |
| AC-ARCH-2 | Met | `docs/architecture.md` §3, report Table 2 |
| AC-ARCH-3 | Met | `docs/architecture.md` §6, report Section 3 |
| AC-ARCH-4 | Met | README; fresh-clone run in Architect David's handoff entry |
| AC-ARCH-5 | Met | `package.json`, `pom.xml`, `.env.example` files, schema, seed, migrations |
| AC-ARCH-6 | Met | no AWS keys, account IDs or real people in tracked files. Git history still holds old resource IDs (no keys or passwords) and teammates' commit emails; the student made the repo public and reports that the teammates agreed to their emails being public. |

## 7. Development process and prompt log

| ID | Status | Evidence |
| --- | --- | --- |
| AC-PROC-1 | Met | report Section 5; `roles.md`, `acceptance.md`, `handoff.md` |
| AC-PROC-2 | Met | this file |
| AC-PROC-3 | Met | `docs/prompt-log-draft.md`: all 41 prompts to AI tools for the final exam, in order, original text |
| AC-PROC-4 | Met | report Section 8 (Claude, Codex image_gen for lab images, AI product photos, AI-made video and music, libraries, reused team lab code) |

## 8. Written report

| ID | Status | Evidence |
| --- | --- | --- |
| AC-REP-1 | Met in the submission PDF | `docs/report.md` keeps `<student name>` placeholders (public-repo safety); the packaged PDF has the name and links filled in |
| AC-REP-2 | Met | numbered Sections 1–10, Tables 1–7, Figures 1–2 |
| AC-REP-3 | Met | title page says individual; no allocation table needed |
| AC-REP-4 | Met | claims point to repo files; re-checked in this pass |

## 9. Demonstration recording

| ID | Status | Evidence |
| --- | --- | --- |
| AC-DEMO-1 | Met (student uploads) | `recordings/tessera-demo-final.mp4`, 7:22, kept out of git |
| AC-DEMO-2..5 | Met | storefront, success order, 409 rejection and SQL before/after are in the video (`recordings/scene-times.txt`) |

## 10. Submission

| ID | Status | Evidence |
| --- | --- | --- |
| AC-SUB-1 | Met | repo `RJ-AJ-123/CSE5234WebApp` made **public** by the student on 2026-12-14; anonymous request to the repo page returns HTTP 200 and the GitHub API reports `visibility: public` (checked 21:50 UTC) |
| AC-SUB-2 | Met | package built (see `docs/handoff.md`, final check): report, prompt log, repo link, video |
| AC-SUB-3 | Met | seed, contact page, leaders, screenshots and video use synthetic data only |
