# Handoff Log

Every role session appends an entry here when it finishes, or when its context is nearly full. **Append only, newest at the bottom. Do not edit other roles' entries.**

## Template

```markdown
### <YYYY-MM-DD HH:MM UTC> · <Role> <Name> · <DONE | IN PROGRESS>

**What I did**
- ...

**Files changed**
- `path/to/file` – what changed

**Evidence** (commands run and real results, screenshots)
- ...

**Acceptance criteria moved**
- AC-XXX-N: Gap → Met (evidence: ...)

**What is left**
- ...

**Requests for other roles**
- @Qiang: ...

**User prompts received in this session** (verbatim, for the prompt log)
- ...
```

---

### 2026-12-14 04:10 UTC · PM Lin · DONE

**What I did**
- Read the exam (`CSE_5234_Take_Home_Final_Exam_AU2026.docx`, Option 1) and turned every requirement, checklist item and rubric line into testable acceptance criteria.
- Did a quick read-only check of the repo to give each criterion a starting status. These are PM observations, not test results; QA must verify.
- Set up the team roles and this handoff log.

**Files changed**
- `docs/roles.md` – new: roles, owned files, session rules, work order
- `docs/handoff.md` – new: this log and template
- `docs/acceptance.md` – new: Option 1 acceptance criteria with owner and current status

**Evidence**
- Requirement source: exam docx uploaded to the project on 2026-12-12.
- Repo state checked at commit `50e007b` (routes, REST mappings, `services/database/schema.sql`, test files).

**What is left** (see `docs/acceptance.md` for the full list; highest priority first)
1. Missing deliverables: written report, architecture diagram + cloud mapping doc, review findings, test results doc, demo recording/script.
2. No dedicated Home page: `/` and unknown paths redirect to `/purchase` (AC-UI-1).
3. `PAYMENT_INFO` table still has legacy `CARD_NUM` / `CVV` columns; confirm nothing writes raw card data and decide whether to drop them (AC-DATA-4).
4. Integration evidence with DB state (before/after stock, persisted rows) for the success and insufficient-stock cases is not written down yet (AC-INT-1..3).
5. Report must say Option 1, individual or team, and include a task allocation table if a team (AC-REP-1, AC-REP-3).

**Requests for other roles**
- @Qiang: AC-DATA-4 (legacy card columns), confirm AC-BIZ-1..5 response codes.
- @Mei: AC-UI-1 (Home page), confirm footer/navigation on every page and responsive layout.
- @Wang: produce `docs/qa/test-results.md` and `docs/qa/review-findings.md` (AC-TEST-*).
- @David: `docs/architecture/` diagram and cloud mapping; README review (AC-ARCH-*).
- @Lisa: report outline using the section list in AC-REP-2; demo script for AC-DEMO-*.

**User prompts received in this session**
- "lets do this project like a small company, first help me set the roles. roles is: PM Lin (requirement and acceptance criteria), backend Qiang (java services and database), frontend Mei (react pages), QA Wang (unit test, integration test, review), architect David (architecture diagram, cloud mapping, README), writer Lisa (report and video script). each role use a separate session, dont do everything in one session. before start every role read docs/roles.md and docs/handoff.md first, when finish write in handoff.md what you did, which files changed, what is left. if one session is too long and context almost full, update handoff.md first and tell me, i will open new session to continue. now you be PM first, create roles.md and handoff.md, and write option 1 requirement as acceptance criteria in docs/acceptance.md 使用中文回复我"

### 2026-12-14 04:05 UTC · PM Lin · DONE (decisions update)

**What I did**
- Recorded the user's answers to the three open decisions in `docs/acceptance.md` (new "Decisions" section; AC-REP-3, AC-DATA-4, AC-SUB-1 updated).
- Committed `docs/roles.md`, `docs/handoff.md`, `docs/acceptance.md` locally. Not pushed.

**Files changed**
- `docs/acceptance.md` – decisions section, statuses for AC-REP-3, AC-DATA-4, AC-SUB-1
- `docs/handoff.md` – this entry

**Decisions**
1. Solo project, no teammate.
2. Drop `CARD_NUM` and `CVV` from `PAYMENT_INFO`; keep only the mock payment reference.
3. Make the repo public only after a clean full-history secret scan.

**What is left**
- Card column removal: assigned to backend Qiang (separate session).
- Secret scan + making the repo public + pushing: handled in the "Publish final project repo to GitHub" work, not by PM. Do not push until that scan is clean.

**Requests for other roles**
- @Qiang: AC-DATA-4 – update `services/database/schema.sql`, add `services/database/migrations/003_drop_card_columns.sql` (or next number), remove any entity/repository/test use of `CARD_NUM`/`CVV`, run the payment and order-processing tests.
- @Wang: after Qiang's change, verify no raw card/CVV is stored in any DB or log.
- @Lisa: report title page shows one student name and "individual".

**User prompts received in this session**
- "just me, solo, no teammate. 2. yes delete the card number and cvv column in PAYMENT_INFO, the requirement say never store them, only keep the fake payment reference. update schema.sql, add a migration and fix any code or test still use those column. 3. make the repo public, but before that scan whole git history again for secret, password, aws key and .env, if find anything tell me first dont make public. after that commit the docs and tell me what changed"

### 2026-12-14 04:25 UTC · Backend Qiang · DONE

**What I did**
- AC-DATA-4: removed the `CARD_NUM` and `CVV` columns from `PAYMENT_INFO`. Only the mock payment reference (`CUSTOMER_ORDER.PAYMENT_CONFIRMATION_TOKEN`) is kept for new orders.
- Searched every backend service (inventory-management, order-processing, payment, ship, batch-processor), test resources and mappers for `PAYMENT_INFO.CARD_NUM` / `CVV`. No Java code, MyBatis mapper or test reads or writes these columns (order-processing stopped writing `PAYMENT_INFO` in Lab 9), so no code or test change was needed.
- Did not add the drop to `OrderSchemaInitializer`: dropping columns deletes data and cannot be undone, so it stays a manual migration.
- Committed locally at the user's request after re-running `mvn test`; not pushed (roles.md rule 5).

**Files changed**
- `services/database/schema.sql` – `PAYMENT_INFO` no longer has `CARD_NUM` / `CVV`; comment updated
- `services/database/migrations/003_drop_card_columns.sql` – new: drops both columns if they exist (safe to rerun, keeps rows and the `CUSTOMER_ORDER` foreign key)
- `services/database/README.md` – documents migration 003, updated `PAYMENT_INFO` description and the "no card number or CVV stored" note
- `docs/handoff.md` – this entry

**Evidence**
- `grep -rniE "card_?num|cvv" services` – remaining hits are only the payment service request DTO/validation (card data is validated in memory, never persisted), `PAYMENT_TRANSACTION.CARD_NUM` in the payment DB (masked, e.g. `************1111`, allowed by AC-DATA-4), and migration 001 (historical).
- `mvn -f services/order-processing/pom.xml test` (JDK 21) – BUILD SUCCESS: OrderServiceTest 11, OrderStockTransactionTest 7, ShippingEventPublisherTest 1; 0 failures, 0 errors.
- `mvn -f services/payment/pom.xml test` (JDK 21) – BUILD SUCCESS: PaymentServiceTest 6; 0 failures, 0 errors.
- MySQL 8.0.46 (throwaway local instance):
  - Fresh DB: `schema.sql` + `seed.sql` OK; `PAYMENT_INFO` columns = `ID,CARD_HOLDER_NAME,CARD_LAST_FOUR,EXPIRATION_DATE,HOLDER_NAME,EXP_DATE`; 20 items seeded.
  - Old layout with one historical payment + order: before = `...,HOLDER_NAME,CARD_NUM,EXP_DATE,CVV`; ran 001, 002, 003 → all OK; after = `ID,CARD_HOLDER_NAME,CARD_LAST_FOUR,EXPIRATION_DATE,HOLDER_NAME,EXP_DATE`; historical row and its order FK kept.
  - Rerun of 003 → OK, no change.
  - Insert shaped like the current `OrderMapper.insertOrder` → row saved with `PAYMENT_INFO_ID_FK = NULL`, `PAYMENT_CONFIRMATION_TOKEN = 'PAY-TEST'`.

**Acceptance criteria moved**
- AC-DATA-4: Gap → Partial (schema + migration done and verified locally). Needs: migration 003 run on the RDS `cse5234` database, and Wang's check of DB rows and logs after a real order.

**What is left**
- Run `services/database/migrations/003_drop_card_columns.sql` on RDS by hand (back up `PAYMENT_INFO` first; dropped values cannot be recovered). Do not rerun 001 afterwards, because 001 fills `CARD_NUM`.

**Requests for other roles**
- @Wang: verify AC-DATA-4 end to end (place an order, `SELECT * FROM PAYMENT_INFO` and payment DB `PAYMENT_TRANSACTION`, check logs for card/CVV).
- @Lin: update the AC-DATA-4 status in `acceptance.md`.
- @David: no README change needed outside `services/database/`.

**User prompts received in this session**
- (none directly; task came from the user's prompt already listed in the PM Lin decisions entry above)
- "you are backend Qiang. commit your PAYMENT_INFO change and your handoff part now, run mvn test before commit, dont push"

### 2026-12-14 04:20 UTC · Repo hygiene (Claude, repo thread) · DONE

**What I did**
- Scanned all 108 commits (all local and remote branches) for AWS keys, private keys, tokens, passwords and `.env` files. No real secret found; only `.env.example` files are tracked.
- Removed personal and account details from the current files (history is unchanged):
  - Local MySQL password moved out of `compose.yaml` into a git-ignored `.env`; added root `.env.example` with a placeholder.
  - AWS account ID and API Gateway ID replaced with placeholders or environment variables in every file.
  - Prompt log uses `<student name>` and `<github-user>` instead of real values.
- Committed locally, not pushed. The repo stays private.

**Files changed**
- `compose.yaml` – `MYSQL_ROOT_PASSWORD` is now required from `.env` (no default)
- `.env.example` – new, placeholder for `MYSQL_ROOT_PASSWORD`
- `README.md` – quick start copies `.env.example` to `.env`; layout lists `compose.yaml`
- `frontend/.env.example` – API URL uses `<api-id>`
- `.github/workflows/deploy-frontend.yml` – `VITE_API_URL` reads the repository variable `vars.VITE_API_URL`
- `infra/teardown.sh`, `infra/README.md` – account ID and REST API ID come from `AWS_ACCOUNT_ID` / `API_GATEWAY_ID`
- `services/database/tools/import_tessera_catalog.py`, `services/database/catalog/README.md` – account check uses `AWS_ACCOUNT_ID`
- `docs/prompt-log-draft.md` – new, final-exam prompts only, names redacted

**Evidence**
- `git grep` for the account ID, API ID and old local password: no hits in the working tree.
- `docker compose config -q`: OK. `bash -n infra/teardown.sh`: OK. `python -m py_compile` on the import tool: OK.

**What is left (decide before making the repo public)**
- **Teammate emails in commit history.** Commit author metadata contains two former teammates' personal emails (53 and 40 commits). Rewriting history to remove them needs a force push and cannot be undone. Decide before switching the repo to public: ask the teammates, or rewrite history.
- **Old values still in history.** The AWS account ID, API Gateway ID and old local DB password are still in earlier commits. Only a history rewrite removes them.
- **Real people on the About Us page.** `frontend/src/data/executives.ts` lists three real student names with their university emails and a real photo. The exam asks for fictional leadership profiles, and these are personal details.
- **Other AWS resource IDs** still in `infra/` and the frontend workflow: Amplify app ID, VPC ID. Not secrets; replace them too if wanted.
- Before the frontend workflow runs again, set the repository variable `VITE_API_URL` in GitHub.

**User prompts received in this session**
- "dont make public for now, keep it private, i decide when i submit. but hide all personal info first: move the db password in compose.yaml to .env and add a .env.example with placeholder, replace aws account id and api gateway id with placeholder in all files. for teammate emails in commit author, dont rewrite history now, just write down in handoff.md that need decide before public. also check docs and prompt log dont have any real name email or account id. commit it but dont push, tell me what changed"

### 2026-12-14 04:35 UTC · PM Lin · DONE (acceptance status pass)

**What I did**
- Checked every criterion in `docs/acceptance.md` against the repo (read-only, no code changed, nothing run) and recorded Done / Partial / Not done with file-level evidence in the new `docs/acceptance-status.md`.
- `acceptance.md` has **57** criteria, not 54; all 57 are covered. Result: **25 Done, 12 Partial, 20 Not done**.
- "Done" means the repo contains what the criterion asks for. Most Done rows still need QA evidence recorded in `docs/qa/` before they count as `Met` (column "QA evidence" in the status file).
- Assigned the Not-done items below to Qiang or Mei, as the user asked. Note: `roles.md` gives several of these (tests evidence, architecture, report, demo, prompt log) to Wang, David or Lisa; the user's instruction for this pass overrides that.

**Files changed**
- `docs/acceptance-status.md` – new: status table for all 57 criteria
- `docs/handoff.md` – this entry

**Evidence**
- Repo at `3e89c72`. Checked: `frontend/src/router/AppRoutes.tsx`, `App.tsx`, `components/layout/*`, `pages/*`, `api/*.ts`, `utils/validation.ts`, `data/*.ts`; `services/*/controller`, `OrderService`, `OrderPlacementService`, `OrderMapper.xml`, `PaymentService`, `PaymentMapper.xml`, `services/database/schema.sql`, `seed.sql`, `services/.env.example` vs every `${VAR}` in `application.yaml`; test counts (21 frontend, 48 backend `@Test`); `docs/` contents.
- Tests were not re-run in this pass. Frontend tests could not be run from the session's Linux shell (the local `node_modules` holds Windows-only native packages). Backend test results quoted come from Qiang's 04:25 entry.

**Acceptance criteria moved** (from `acceptance.md` first-read status)
- AC-UI-2: Likely → Partial (leadership profiles are real people, not fictional)
- AC-UI-9: Likely → Partial (no customer email field)
- AC-UI-10: Likely → Partial (no email validation, no screenshots)
- AC-BIZ-5: Likely → Partial (unknown product ID gives 502; 400 does not name the field)
- AC-DATA-3: Likely → Partial (confirmation number, total, email, line prices not saved)
- AC-DATA-4: Gap → Partial (per Qiang's entry)
- AC-SUB-3: Likely → Partial (real people on About Us page)

**Assignments – Not done items**

| AC ID | Assigned to | What to deliver |
| --- | --- | --- |
| AC-UI-1 | Mei | Home page at `/` (and in the nav); stop redirecting `/` to `/purchase` |
| AC-TEST-2 | Qiang | `docs/qa/test-results.md`: run `npm test` and `mvn test` for all services; command, date, pass/fail counts, raw output excerpt |
| AC-TEST-3 | Qiang | Same file: MySQL `SELECT` before/after for a successful order (AC-INT-1) and an insufficient-stock order (AC-INT-2), with row counts |
| AC-TEST-4 | Qiang | `docs/qa/review-findings.md`: at least one finding → fix → re-verification (AC-DATA-4 card columns is ready to write up) |
| AC-TEST-5 | Mei | Section listing the user's own decisions and checks (source: "Decisions" in `acceptance.md`, user prompts in this log) |
| AC-ARCH-1 | Qiang | `docs/architecture/` labeled diagram (local and AWS, three tiers) |
| AC-ARCH-2 | Qiang | `docs/architecture/cloud-mapping.md` |
| AC-ARCH-3 | Qiang | Security choices write-up (no card/CVV storage, env vars/secrets, validation, private DB, IAM) |
| AC-PROC-4 | Mei | AI-use disclosure and citations section for the report |
| AC-REP-1 | Mei | Report title page: one student name, "Option 1" |
| AC-REP-2 | Mei | Report with the numbered sections listed in `acceptance.md` |
| AC-REP-3 | Mei | Report states the work is individual (solo) |
| AC-REP-4 | Mei | Cross-check each report claim against `docs/qa/` and this log |
| AC-DEMO-1 | Mei | `docs/demo-script.md`, 5–8 minute plan |
| AC-DEMO-2 | Mei | Script scenes: home, catalog, about, contact, cart |
| AC-DEMO-3 | Mei | Script scene: successful order with confirmation number |
| AC-DEMO-4 | Mei | Script scene: insufficient-stock rejection |
| AC-DEMO-5 | Qiang | SQL queries to run on screen (stock before/after, new rows, unchanged after rejection) |
| AC-SUB-1 | User | Repo visibility / instructor access; stays private until the user decides at submission |
| AC-SUB-2 | PM Lin | Final submission checklist pass |

**Partial items still open** (suggested owner)
- @Mei: AC-UI-2 and AC-SUB-3 (replace real people in `data/executives.ts` with fictional profiles), AC-UI-5 (375/1280 px screenshots), AC-UI-9 / AC-UI-10 (customer email field + validation), AC-PROC-1, AC-PROC-3 (prompt log must use the actual prompt text, not translations).
- @Qiang: AC-BIZ-5 (unknown product → 400/404, field-specific 400), AC-DATA-3 (save confirmation number, total, email, line prices), AC-DATA-4 (run migration 003 on RDS), AC-ARCH-6 (VPC / Amplify IDs in `infra/`).
- @Lin: AC-PROC-2 (fill evidence links once `docs/qa/` exists).

**What is left**
- Update the status column in `acceptance.md` once QA evidence exists.

**User prompts received in this session**
- "start a new thread for PM Lin. read docs/roles.md, docs/handoff.md, docs/acceptance.md first. check the 54 acceptance criteria one by one with the repo, mark done / not done / partial, make a table in docs/acceptance-status.md. dont change code. assign not done items to Qiang or Mei in handoff.md and commit"

### 2026-12-14 04:30 UTC · PM Lin · DONE (reassignment by roles.md)

**What I did**
- At the user's request, reassigned the open items from the previous PM Lin entry (04:35 UTC, acceptance status pass) according to `docs/roles.md`. **This table replaces the assignment table in that entry.** Qiang and Mei now only get code work.
- No status changed; `docs/acceptance-status.md` still reads 25 Done, 12 Partial, 20 Not done.

**Files changed**
- `docs/handoff.md` – this entry
- `docs/acceptance-status.md` – "Assignments" note now points to this entry

**Assignments – Not done items**

| AC ID | Assigned to | What to deliver |
| --- | --- | --- |
| AC-UI-1 | Mei | Home page at `/` (and in the nav); stop redirecting `/` to `/purchase` |
| AC-TEST-2 | Wang | `docs/qa/test-results.md`: run `npm test` and `mvn test` for all services; command, date, pass/fail counts, raw output excerpt |
| AC-TEST-3 | Wang | Same file: MySQL `SELECT` before/after for a successful order (AC-INT-1) and an insufficient-stock order (AC-INT-2), with row counts |
| AC-TEST-4 | Wang | `docs/qa/review-findings.md`: at least one finding → fix → re-verification (AC-DATA-4 card columns is ready to write up) |
| AC-TEST-5 | Lisa | Report section on the user's own decisions and checks (Wang supplies the verification steps he recorded) |
| AC-ARCH-1 | David | `docs/architecture/` labeled diagram (local and AWS, three tiers) |
| AC-ARCH-2 | David | `docs/architecture/cloud-mapping.md` |
| AC-ARCH-3 | David | Security choices write-up (no card/CVV storage, env vars/secrets, validation, private DB, IAM) |
| AC-PROC-4 | Lisa | AI-use disclosure and citations section for the report |
| AC-REP-1 | Lisa | Report title page: one student name, "Option 1" |
| AC-REP-2 | Lisa | Report with the numbered sections listed in `acceptance.md` |
| AC-REP-3 | Lisa | Report states the work is individual (solo) |
| AC-REP-4 | Lisa | Cross-check each report claim against `docs/qa/` and this log |
| AC-DEMO-1 | Lisa | `docs/demo-script.md`, 5–8 minute plan |
| AC-DEMO-2 | Lisa | Script scenes: home, catalog, about, contact, cart |
| AC-DEMO-3 | Lisa | Script scene: successful order with confirmation number |
| AC-DEMO-4 | Lisa | Script scene: insufficient-stock rejection |
| AC-DEMO-5 | Lisa | Script scene with the SQL queries to run on screen (Wang's AC-TEST-3 queries can be reused) |
| AC-SUB-1 | User | Repo visibility / instructor access; stays private until the user decides at submission |
| AC-SUB-2 | PM Lin | Final submission checklist pass |

**Partial items still open**
- @Mei (code): AC-UI-2 and AC-SUB-3 (replace the real people in `frontend/src/data/executives.ts` with fictional profiles), AC-UI-9 / AC-UI-10 (customer email field and its validation).
- @Qiang (code): AC-BIZ-5 (unknown product ID → 400/404 instead of 502, field-specific 400 messages), AC-DATA-3 (save confirmation number, total, email, line prices; the email depends on Mei's AC-UI-9), AC-DATA-4 (run migration 003 on RDS).
- @Wang: AC-UI-5 (screenshots at 375 px and 1280 px), QA evidence for every Done row marked "Needed" in `acceptance-status.md`, AC-DATA-4 end-to-end check after Qiang's RDS migration.
- @David: AC-ARCH-6 (VPC and Amplify IDs in `infra/README.md`; if `infra/teardown.sh` needs them from env vars, request that change from Qiang), AC-ARCH-4 (README fresh-clone check with Wang).
- @Lisa: AC-PROC-1 (development approach section), AC-PROC-3 (prompt log must use the actual prompt text, not translations; merge the prompts listed in each handoff entry).
- @Lin: AC-PROC-2 (fill evidence links once `docs/qa/` exists).

**User prompts received in this session**
- "Lin, my mistake, reassign by roles.md: test result and review findings to Wang, architecture and README to David, report and demo script to Lisa. Qiang and Mei only do code. update handoff.md and commit"

### 2026-12-14 04:35 UTC · PM Lin · DONE (push status)

**Push status**
- Commits `0a17736`, `a7b42f6`, `3e89c72`, `ea76753`, `4215815` are on `personal/main`. The user pushed them from their own machine (`git push personal 4215815:refs/heads/main`). Nothing was pushed to `team`.
- The Claude sessions cannot push: SSH to github.com is blocked from the session's shell, and the cloud session has no GitHub access to the repo.
- Pre-push checks (PM Lin, 04:30 UTC): `git status` clean; no `.env` in any of the 5 commits (`.env` is git-ignored and untracked); only `.env.example` and `frontend/.env.example`, both placeholders.
- Later commits: the user has connected GitHub to Claude and asked the sessions to help push them to `personal` (never `team`). Push only when the user asks, only already-committed work, after a clean `git status` and a `.env` check; push by commit (`git push personal <sha>:refs/heads/main`) so other roles' later commits are not sent by accident.
- How to push from a Claude session: the device shell cannot reach github.com over SSH, so push from the cloud session's HTTPS clone of `RJ-AJ-123/CSE5234WebApp` (verified 04:36 UTC: its `main` is at `4215815`). Bring the commits over with `git bundle create .git/<name>.bundle main ^personal/main`, fetch the bundle in the clone, and push the exact commit.
- Leftover helper file `.git/pmlin-push.bundle` (not tracked) can be deleted.

**Files changed**
- `docs/handoff.md` – this entry

**User prompts received in this session**
- "Lin, push all local commits to my personal repo now, it stay private. before push check git status is clean and no .env is in the commit. dont push to the team remote. tell me the commit list after push"
- "i pushed 4215815 to personal myself. update handoff.md push status. later commits you guys help me push. i connect github with claude" (edited from: "... later commits i will push myself too")

### 2026-12-14 04:40 UTC · Frontend Mei · DONE

**What I did**
- AC-UI-1: new Home page at `/` (`pages/HomePage.tsx`). It shows the store hero, four in-stock products from the live inventory API, "Shop by category" links and About/Contact cards. "Home" is in the header nav and the footer; the brand logo links to `/`; unknown paths now go to `/` instead of `/purchase`. Commit `9b243ab`.
- AC-UI-2 / AC-SUB-3: About Us leadership replaced with three fictional people (Rowan Hale, Mara Quill, Theo Marsh) with `example.com` emails and store mascot sprites as avatars, plus a note on the page that the profiles are fictional. The three real photos are deleted from the repo. Commit `1681244`.
- AC-UI-9 / AC-UI-10: required customer **Email** field on the shipping step (`type="email"`, `autoComplete="email"`). Empty → "Email is required."; malformed (e.g. `ada@example`, `ada@`, spaces, two `@`) → "Enter a valid email address (e.g. name@example.com)." The order review shows the email. Sent to the backend as `shipping.email`. Commit `354ab33`.
- Each item committed separately with explicit paths; not pushed.

**Files changed**
- `frontend/src/pages/HomePage.tsx`, `frontend/src/styles/home-page.css` – new
- `frontend/src/router/paths.ts`, `router/AppRoutes.tsx` – `home: '/'` route, fallback to Home
- `frontend/src/components/layout/AppLayout.tsx`, `layout/Footer.tsx` – Home links
- `frontend/src/components/purchase/StoreHero.tsx`, `models/componentProps.ts` – optional `shopLink` prop
- `frontend/src/data/executives.ts`, `pages/AboutUsPage.tsx`, `styles/about-page.css` – fictional profiles
- deleted: `frontend/src/assets/static_image/personal_img1.png`, `yuhan-zhou.jpg`, `yujie-yang-avatar.svg`
- `frontend/src/models/types.ts`, `context/CheckoutContext.tsx`, `components/shipping/ShippingForm.tsx`, `components/order/OrderInformation.tsx`, `utils/validation.ts` – email field and validation
- `frontend/src/utils/validation.test.ts`, `frontend/src/api/order.test.ts` – **one-line fixture change only** (added `email` so `ShippingInfo` fixtures still type-check). No test logic changed; new email tests are left to Wang.

**Evidence**
- The Windows `node_modules` cannot run in the Linux shell, so tests ran on a Linux copy of the committed `frontend/` (`git archive HEAD frontend`, fresh `npm ci`) at `354ab33`:
  - `npm test` → `Test Files 5 passed (5)`, `Tests 21 passed (21)`
  - `npx tsc -b` → no errors; `npx oxlint src` → exit 0; `npx vite build` → built OK
- Screenshots (inventory API stubbed with synthetic items, `vite preview`): Home at 1280 px and 375 px, About Us at 1280 px, shipping step with the email error at 1280 px. Saved in the project files under `mei-screenshots/` (not committed).
- Regex check: `ada@example.com`, `a.b+c@mail.co.uk` accepted; `ada`, `ada@`, `ada@example`, `ada@ex ample.com`, `@example.com`, `ada@example.c`, `a@b@c.com` rejected.

**Acceptance criteria moved**
- AC-UI-1: Not done → Done (QA evidence needed)
- AC-UI-2: Partial → Done (QA evidence needed)
- AC-UI-9: Partial → Done on the frontend; the email is not saved until Qiang's change below
- AC-UI-10: Partial → Done in code; Wang still needs email tests and error screenshots
- AC-SUB-3: Partial → Done for the About Us page (old photos/names remain in git history)

**What is left**
- The real names, emails and photos are still in git history; only a history rewrite removes them (same decision as the teammate emails above).

**Requests for other roles**
- @Qiang: the order request now carries `shipping.email`. Add `String email` to `OrderRequest.ShippingRequest` and save it to `CUSTOMER_ORDER.CUSTOMER_EMAIL` (AC-DATA-3). Until then, check that order-processing ignores the unknown `email` field (Spring Boot's default) so orders are not rejected with 400.
- @Wang: add email cases to `validation.test.ts` (empty, malformed, valid); screenshots for AC-UI-1, AC-UI-2, AC-UI-10 at 375/1280 px; verify Home at `/` and that unknown paths land on Home.
- @Lin: update AC-UI-1, AC-UI-2, AC-UI-9, AC-UI-10, AC-SUB-3 status.

**User prompts received in this session** (verbatim)
- "start a new thread for frontend Mei. read roles.md, handoff.md, acceptance-status.md first. do your items: make a real home page at / not redirect, change about us to fictional people and remove real name email photo, add customer email to checkout with validation. run npm test, commit after each item, dont push"

### 2026-12-14 04:45 UTC · Backend Qiang · DONE (order persistence, error codes, transaction)

**What I did**
- AC-DATA-3: every new order now saves `CUSTOMER_ORDER.CONFIRMATION_NUMBER` (`CONF-` + zero-padded order ID, written in the checkout transaction), `TOTAL_PRICE` and `CUSTOMER_EMAIL`; every line saves `UNIT_PRICE` (catalog price at checkout) and `LINE_TOTAL`. New migration `004_order_totals.sql`.
- AC-DATA-3 / Mei's request: `ShippingRequest` accepts `shipping.email` (sent by the frontend since `354ab33`). Malformed email → 400, same rule as the frontend form. Optional, so older clients still work.
- AC-BIZ-5: an unknown product ID in an order now returns **400** `{"message": "Product not found: <id>", "productId": "<id>"}` before any stock change or payment, instead of 502. Only an unreachable or failing inventory service still gives 502.
- AC-INT-3: confirmed the checkout is one transaction (`OrderPlacementService.place`, `@Transactional`: stock deduction, payment call, `SHIPPING_INFO`, `CUSTOMER_ORDER`, confirmation number, line items) and added two tests that pin it down. Both tests fail when `@Transactional` is removed (checked locally, then restored).
- Commits (local, not pushed): `f3c72f2` (save number/total/prices + migration 004), `3dd859b` (unknown product → 400), `c2e09b4` (line-ending fix for two files in `3dd859b`, no content change), `64c2d69` (transaction tests), `b8987c2` (customer email).

**Files changed**
- `services/database/migrations/004_order_totals.sql` – new: adds `CONFIRMATION_NUMBER`, `CUSTOMER_EMAIL`, `TOTAL_PRICE`, `UNIT_PRICE`, `LINE_TOTAL` and `UK_ORDER_CONFIRMATION` if missing; backfills missing confirmation numbers (`CONF-000001` …); never overwrites existing numbers; does not guess old prices (they stay NULL). Safe to rerun.
- `services/database/README.md` – documents 004 and the new saved columns
- `services/order-processing/src/main/...`: `OrderRepository` (priced `OrderLine`, total, email, confirmation number), `OrderMapper.java/.xml` (new columns, `setConfirmationNumber`), `OrderPlacementService`, `OrderService` (400 for unknown product, email check), `InventoryClient` (404 → `ProductNotFoundException`), `OrderRequest` (`ShippingRequest.email`)
- `services/order-processing/README.md` – error codes and transaction boundary
- Tests (user asked for them in this session; `roles.md` gives test files to Wang): `OrderStockTransactionTest` (+3: saved number/total/prices/email, one-transaction visibility, last-write failure rollback), `OrderServiceTest` (+2: unknown product 400, email), new `InventoryClientTest` (3: 200 / 404 / 500 mapping), `ShippingEventPublisherTest` and `checkout-schema.sql` updated for the new fields.

**Evidence**
- `mvn -B test` in `services/order-processing`, JDK 21.0.13, Maven 3.9.11: before my changes 19 tests, BUILD SUCCESS. After each commit: 20 → 24 → 26 → 27 tests, 0 failures, 0 errors, BUILD SUCCESS (OrderStockTransactionTest 10, OrderServiceTest 13, InventoryClientTest 3, ShippingEventPublisherTest 1).
- Mutation check: with `@Transactional` commented out in `OrderPlacementService` and `OrderRepository`, `stockPaymentAndOrderRowsRunInOneTransactionThatOthersCannotSeeUntilCommit` and `failureOnTheLastWriteRollsBackStockShippingOrderAndLines` both FAIL (2 of 2). Restored afterwards.
- MySQL 8.0.46, throwaway local instance (not the compose DB, not RDS):
  - `schema.sql` + `seed.sql`, 2 orders without number + 1 legacy order `LEGACY-77`; ran 004 twice → OK; result `CONF-000001`, `CONF-000002`, `LEGACY-77` kept; totals stay NULL.
  - Insert shaped like the new mapper → `CONF-000004`, `TOTAL_PRICE 44.50`; line `UNIT_PRICE 12.00`, `LINE_TOTAL 36.00`.
  - Old layout without the five columns → 004 twice OK; columns and `UK_ORDER_CONFIRMATION` added; old order got `CONF-000001`, `CUSTOMER_EMAIL` NULL.

**Where to run migration 004 / 003**
- Could not check whether the AWS RDS database still exists: this session has no working AWS credentials (`aws rds describe-db-instances` → `InvalidClientTokenId`). Nothing was changed on AWS.
- Per the user's instruction: if RDS was torn down, run everything locally. The local Docker DB is built from `schema.sql`, which already has all these columns, so a fresh `docker compose up` needs no migration. For an existing local volume with old orders, 004 only backfills confirmation numbers (optional): `docker compose exec -T db sh -c 'mysql -uroot -p"$MYSQL_ROOT_PASSWORD"' < services/database/migrations/004_order_totals.sql`.
- If RDS still exists: run 003 then 004 by hand, only after the user says so.

**Acceptance criteria moved**
- AC-DATA-3: Partial → Done (code + migration + tests; needs Wang's real-DB check)
- AC-BIZ-5: Partial → Partial (unknown product fixed; still open: 400 messages per field instead of per group, a payment-service 400 reported as 402, no 503 path)
- AC-INT-3: Done, now with explicit transaction tests
- AC-DATA-6: the `UNIQUE(CONFIRMATION_NUMBER)` column is now filled for new orders

**What is left**
- AC-BIZ-5 remaining gaps listed above.
- AC-DATA-4 / 004 on RDS: only if RDS still exists and the user approves.

**Requests for other roles**
- @Wang: real MySQL check after one order: `SELECT CONFIRMATION_NUMBER, CUSTOMER_EMAIL, TOTAL_PRICE FROM CUSTOMER_ORDER ORDER BY ID DESC LIMIT 1;` and the line rows; POST an order with an unknown product ID and expect 400. Review the test files I changed.
- @Mei: a 400 for an unknown product has `message` "Product not found: <id>" and `productId`; `api/order.ts` already shows `message` for 400.
- @Lin: update AC-DATA-3 / AC-BIZ-5 status.

**User prompts received in this session**
- "start a new thread for backend Qiang. read roles.md, handoff.md, acceptance-status.md first. do your items: save confirmation number, total and unit price into database with a migration, return 400 or 404 not 502 when product id not exist, and make sure order is one transaction with a test. run mvn test, commit after each item, dont push"
- "那条"在 RDS 上执行 migration 003"要先确认 AWS 上的数据库还在不在。如果已经 teardown 了，只在本地 Docker 跑就行，作业允许全部本地运行" (written in the earlier Qiang thread, passed on to this session)

### 2026-12-14 05:00 UTC · QA Wang · DONE

**What I did**
- Reviewed Qiang's new tests (`f3c72f2`, `3dd859b`, `64c2d69`, `b8987c2`): all sound; verdict per test in `docs/review-findings.md`.
- Added 15 customer-email cases to `frontend/src/utils/validation.test.ts` (empty, blank, 8 malformed, 3 valid, trimming, >254 chars, only `email` flagged). Commit `c502922`.
- Ran every frontend and service test suite natively on the Windows machine and saved the raw output to `docs/test-results/`. Commit `ff2b966`.
- Started the stack with `docker compose -p cse5234qa up -d --build` (fresh DB volume; the older `cse5234webapp_db-data` volume was not touched) and ran a successful order, an insufficient-stock order and an unknown-product order through the nginx gateway, with `ITEM`, `CUSTOMER_ORDER`, line item and shipping rows before and after. Also checked AC-DATA-4 on the live DB and logs. Commit `87605e4`.
- Wrote `docs/review-findings.md`: F-1 (unknown product 502 → 400), F-2 (`CARD_NUM`/`CVV`), F-3, F-4, and the test review. Commit `9772250`.
- Path note: the user asked for `docs/test-results/` and `docs/review-findings.md`; `roles.md` names `docs/qa/test-results.md` and `docs/qa/review-findings.md`. I used the user's paths.

**Files changed**
- `frontend/src/utils/validation.test.ts` – 15 email test cases
- `docs/test-results/README.md` – summary of all runs, integration table
- `docs/test-results/*.txt` – raw output: `npm-test-frontend`, `mvn-<service>` ×5, `mvn-batch-processor-maven39-jdk21`, `compose-up`, `integration-demo`
- `docs/review-findings.md` – new
- `docs/handoff.md` – this entry

**Evidence**
- `npm test` (Node v24.3.0): Test Files 5 passed, **Tests 36 passed**.
- `mvn -B test` (JDK 25.0.2, Maven 3.8.1): inventory-management **11**, order-processing **27**, payment **6**, ship **12**; all 0 failures, BUILD SUCCESS.
- batch-processor: **BUILD FAILURE** with Maven 3.8.1 ("Source option 5 is no longer supported"); BUILD SUCCESS with Maven 3.9.16 / JDK 21 in `maven:3.9-eclipse-temurin-21`; no tests in the module (F-3).
- Integration (`docs/test-results/integration-demo.txt`):
  - before: tessera-01 stock 15, tessera-02 13; 0 orders / 0 lines / 0 shipping rows
  - success (tessera-01 × 2) → 200 `CONF-000001`; tessera-01 15 → 13; 1 / 1 / 1 rows; order has email `buyer@example.com`, total 136.00, token `PAY-…`; line unit 68.00, total 136.00
  - insufficient (tessera-01 × 1 + tessera-02 × 14) → 409 `{"availableQuantity":13,"productId":"tessera-02"}`; stock and row counts unchanged
  - unknown product → 400 `{"productId":"no-such-item","message":"Product not found: no-such-item"}`
  - `PAYMENT_INFO` has no `CARD_NUM`/`CVV`, 0 rows; `PAYMENT_TRANSACTION.CARD_NUM = ************1111`; `docker compose logs` has 0 matches for the card number or `cvvCode`

**Acceptance criteria moved**
- AC-TEST-2: Not done → Met (`docs/test-results/`)
- AC-TEST-3: Not done → Met (`integration-demo.txt`)
- AC-TEST-4: Not done → Met (`docs/review-findings.md`, F-1 and F-2 with fix and re-verification)
- AC-INT-1, AC-INT-2: Done → Met (real MySQL before/after)
- AC-INT-4: Done → Met (`compose-up.txt`, stack served the demo)
- AC-BIZ-5: unknown-product part verified (400); remaining gaps from Qiang's entry still open, plus F-4
- AC-DATA-3: Done → Met locally (number, total, email, unit price, line total saved)
- AC-DATA-4: Partial → Met for local; RDS still open (migration 003)
- AC-UI-9 / AC-UI-10: email tests added; screenshots still missing
- AC-UI-12: one order only; the two-order uniqueness run is still needed

**What is left**
- Screenshots at 375 px / 1280 px (AC-UI-5, AC-UI-1, AC-UI-2, AC-UI-10) and a two-order run for AC-UI-12.
- Re-verify F-3 / F-4 after Qiang's fix.
- The QA stack `cse5234qa` is still running on ports 8000 and 3307; stop it with `docker compose -p cse5234qa down` (add `-v` to drop its DB volume).

**Requests for other roles**
- @Qiang: F-3 (pin `maven-compiler-plugin` in `services/batch-processor/pom.xml`), F-4 (optional `message` in the 409 body).
- @Lin: update AC-TEST-2/3/4, AC-INT-1/2/4, AC-DATA-3/4 in `acceptance.md` / `acceptance-status.md`; decide whether the QA paths should move to `docs/qa/` to match `roles.md`.
- @Lisa: reuse the `SELECT`s in `integration-demo.txt` for the demo script (AC-DEMO-5); F-1 and F-2 are the "review finding and correction" examples for the report.

**User prompts received in this session** (verbatim)
- "start a new thread for QA Wang with remote control on my computer, folder D:\workspace\CSE5234WebApp. read roles.md, handoff.md, acceptance-status.md first. 1) review Qiang new tests and add email test case for frontend 2) run all frontend and service tests, save real output to docs/test-results 3) docker compose up, demo success order and out of stock order, save ITEM and order table before and after 4) write docs/review-findings.md, include the 502 bug and the CARD_NUM CVV issue. commit each, tell me if anything fail"

### 2026-12-14 05:05 UTC · Architect David · DONE

**What I did**
- AC-ARCH-1/2/3: wrote `docs/architecture.md` (the user asked for this path; `roles.md` suggests `docs/architecture/`). Three Mermaid diagrams: local Docker Compose (three tiers), AWS (Amplify → API Gateway `cse5234-api` → 5 Lambdas → RDS `database-1`, EventBridge → SNS → shipping, Scheduler → batch-processor, GitHub Actions deploys) and the checkout sequence. Cloud mapping table (local component → AWS service → how it is deployed), API route table (nginx `/api/...` ↔ API Gateway ↔ Lambda), data tier with migrations 001–004, security choices and known limits. Resource **names** only; no account, API, Amplify, VPC or security-group IDs. Commit `237ad6a`.
- AC-ARCH-4: followed the root `README.md` on a clean clone (cloud Linux container, no `node_modules`, no `.env`, no local Maven repo) and fixed what a new user would hit. Commit `f0c2690`.
- Both committed with explicit paths only; not pushed.

**Files changed**
- `docs/architecture.md` – new
- `README.md` – Node 22.12+ (was 20+; Vitest 5 needs 22.12+), Maven 3.9+ note (3.8 breaks batch-processor, QA F-3), `npm ci` before `npm test`, clone + PowerShell copy commands, how to verify (curl + MySQL shell), schema/seed only on an empty volume, migrations 003/004 for old databases, manual run with per-service `DB_URL` and no shared `PORT`, note that one `VITE_API_URL` cannot reach four local ports, batch-processor row (no tests), `VITE_API_URL` repository variable, links to `docs/architecture.md` and `docs/test-results/`
- `docs/handoff.md` – this entry

**Evidence** (cloud container, Docker 29.9.3, Node v22.23.5, JDK 21, Maven 3.9, clean clone of `main` at `237ad6a`)
- Mermaid: all three diagrams rendered without errors with `@mermaid-js/mermaid-cli` (`mmdc`).
- `cd frontend && npm test` before `npm ci` → `sh: 1: vitest: not found` (README fix). After `npm ci` → `Test Files 5 passed (5)`, `Tests 36 passed (36)`.
- `mvn -B -q test` per service → exit 0; surefire: inventory-management 11, order-processing 27, payment 6, ship 12, batch-processor 0 tests; 0 failures, 0 errors.
- `cp .env.example .env` (placeholder left as is) → `docker compose config -q` OK → `docker compose up --build -d` → EXIT 0, `db` healthy, 6 containers up. Sandbox-only change: the container's HTTPS proxy needed its CA certificate added to the two Dockerfiles in the throwaway clone; nothing in the repo was changed for this.
  - `GET /` 200, `GET /about` 200 (SPA fallback), `GET /api/inventory-management/inventory` → 20 items; `SHOW TABLES FROM cse5234` → 5 tables; databases `cse5234_payment`, `cse5234_shipping` created by the services.
  - `POST /api/order-processing/order` 2 × `tessera-01` → `{"confirmationNumber":"CONF-000001"}` HTTP 200; stock 15 → 13; row `CONF-000001 | buyer@example.com | 136.00 | Processed`; `PAYMENT_TRANSACTION.CARD_NUM` = `************1111`; 1 row in `SHIPMENT`.
  - Same order with quantity 999 → `{"productId":"tessera-01","availableQuantity":13}` HTTP 409; stock still 13; order count still 1.
  - `docker compose down -v` OK.
- Manual setup (README step 2 commands as written, MySQL 8.4 container on 3306): all four services started on 8081/8082/8083/8080; `curl :8081/inventory-management/inventory` OK; `POST :8080/order-processing/order` → HTTP 200 `CONF-000001`, shipping posted directly (`SHIP-…`), 1 payment row, 1 shipment row.

**Acceptance criteria moved**
- AC-ARCH-1: Not done → Done (`docs/architecture.md` §2; Mermaid source renders on GitHub)
- AC-ARCH-2: Not done → Done (`docs/architecture.md` §3, §4)
- AC-ARCH-3: Not done → Done (`docs/architecture.md` §6, with known limits)
- AC-ARCH-4: Done → Done with evidence (fresh-clone run above)

**What is left**
- AC-ARCH-6: `infra/README.md` and `infra/teardown.sh` still contain the Amplify app ID and VPC / security-group IDs; `.github/workflows/deploy-frontend.yml` has the Amplify app ID. Not changed in this session (not asked; teardown needs them as env vars first).
- `services/order-processing/README.md` still says "The confirmation number is the `CUSTOMER_ORDER.ID`" and "No new database columns ... are required" in the Lab 10 rollout section, which contradicts migration 004 above it. Docs-only; I can fix it if asked.
- Not checked (no AWS access, no IaC in repo): IAM policies, RDS public-access setting, API Gateway throttling. `docs/architecture.md` says so.

**Requests for other roles**
- @Mei: the manual (non-Docker) frontend cannot call the local services because `VITE_API_URL` is one base URL and the services are on four ports. Optional: add a `server.proxy` in `frontend/vite.config.ts` (`/api/inventory-management` → `:8081`, `/api/order-processing` → `:8080`, like `nginx.local.conf`) so `VITE_API_URL=/api` works with `npm run dev`. README now documents the limit instead.
- @Qiang: `services/.env.example` sets one `DB_URL` and `PORT=8080` for every service; anyone who exports it as-is starts payment/ship on the wrong database and all four services on port 8080. Suggest per-service comments or removing `PORT`. Low priority: order-processing logs Jackson Afterburner `IllegalAccessError` warnings for `PaymentClient$PaymentCall` on each order (harmless, noisy).
- @Lin: update AC-ARCH-1..4 in `acceptance.md` / `acceptance-status.md`.
- @Lisa: the report's architecture section can reuse the diagrams and the cloud mapping table from `docs/architecture.md`.

**User prompts received in this session** (verbatim)
- "start a new thread for architect David. read roles.md, handoff.md, acceptance-status.md first. write docs/architecture.md with mermaid 3 tier diagram and how local map to api gateway, lambda, rds, amplify. then check README like a new computer, setup, .env, schema and seed, test command. commit each, dont push"

### 2026-12-14 05:08 UTC · Frontend Mei · DONE (dev proxy)

**What I did**
- `npm run dev` can now reach the four local services: `frontend/vite.config.ts` proxies `/api/inventory-management` → `localhost:8081`, `/api/order-processing` → `8080`, `/api/payment` → `8082`, `/api/shipping` → `8083` (the same `/api/*` routes as `nginx.local.conf`). `VITE_API_URL` defaults to `/api` in dev; `DEV_INVENTORY_URL` / `DEV_ORDER_URL` / `DEV_PAYMENT_URL` / `DEV_SHIPPING_URL` in `.env.local` override targets. A down service logs `[dev proxy] ... failed`. Commit `ebdf769`, not pushed.
- Updated root `README.md` manual setup step 3 (David's section, at the user's request), `frontend/README.md` and `frontend/.env.example`.

**Evidence**
- Linux copy of the working `frontend/` (Windows `node_modules` cannot run here): `npm test` → `Test Files 5 passed (5)`, `Tests 36 passed (36)`; `tsc -b` OK; `oxlint` exit 0; `vite build` OK.
- `npx vite` with four stub HTTP servers on 8081/8080/8082/8083: `GET /api/inventory-management/inventory` → inventory stub got `/inventory-management/inventory`; `POST /api/order-processing/order` → order stub got `/order-processing/order`; `POST /api/payment` → `/payment`; `POST /api/shipping` → `/shipping`. With the stubs stopped: HTTP 502 and the `[dev proxy]` log line.
- Not run against the real Spring Boot services in this session.

**Requests for other roles**
- @David: please re-check README "Manual setup" step 3 against the fresh-clone flow.
- @Wang: confirm the dev proxy with the real services (`curl http://localhost:5173/api/inventory-management/inventory`).

**User prompts received in this session** (verbatim)
- "Mei, add vite dev proxy so npm run dev can reach the 4 local services, update README part David wrote, npm test, commit"

### 2026-12-14 05:10 UTC · Architect David · DONE (AC-ARCH-6)

**What I did**
- Replaced the Amplify app ID and VPC ID in `infra/README.md` with environment-variable placeholders (`6ae3e4e`). Asked Qiang for the matching script change, which he made in `9058418` (`teardown.sh` requires `AMPLIFY_APP_ID` / `VPC_ID`, finds security groups by name in the VPC; `deploy-frontend.yml` reads `vars.AMPLIFY_APP_ID`).
- Aligned the docs with his change (`5d6e4a3`): `infra/README.md` describes the duplicate-name STOP case; root `README.md` lists the `AMPLIFY_APP_ID` repository variable and drops the "Maven 3.8 fails" note (fixed in `0676470`); `docs/architecture.md` security table says AWS IDs live in repository / environment variables only.

**Files changed**
- `infra/README.md`, `README.md`, `docs/architecture.md`, `docs/handoff.md`

**Evidence**
- `git grep -nE "de0zay|vpc-0|sg-0[0-9a-f]{8}" -- . ':!docs/handoff.md'` at `5d6e4a3` → no matches (the only remaining hits are older handoff entries that quote the old IDs; history also still has them).
- `bash -n infra/teardown.sh` → OK. Nothing run against AWS.

**Acceptance criteria moved**
- AC-ARCH-6: Partial → Done for the current files. Old IDs, teammate emails and the removed real names remain in git history (needs the user's history-rewrite decision before the repo goes public).

**Requests for other roles**
- @Lin: update AC-ARCH-6. Before going public, set repository variables `VITE_API_URL` and `AMPLIFY_APP_ID` in GitHub.

**User prompts received in this session** (verbatim)
- "yes David, do AC-ARCH-6, replace Amplify and VPC id in infra with env variable or placeholder, ask Qiang if script need change. commit"

### 2026-12-14 08:40 UTC · Writer Lisa · DONE

**What I did**
- Read `roles.md`, `handoff.md`, `acceptance.md`, `acceptance-status.md`, `docs/test-results/`, `review-findings.md`, `architecture.md`.
- `docs/report.md` (user's path; `roles.md` suggests `docs/report/`): English draft with numbered sections (business context, requirements, architecture with two Mermaid figures and cloud mapping, technology choices, development approach with the role sessions, review findings F-1..F-4, test results, AI tools). Sections 9 "My own decisions and verification steps" and 10 "Reflection" are empty for the student, as asked. Commit `5530c48`.
- `docs/demo-script.md`: 7-minute plan in 8 timed scenes on the local Docker stack, with the SQL to run on screen before/after a successful order and an insufficient-stock order. UI labels checked against the code (checkout order is payment → shipping → review; buttons "Go to Checkout", "Place Order", "Change to N"). Commit `67caff1`.
- `docs/prompt-log-draft.md`: rebuilt from the project's message history. 29 prompts (2026-12-12 00:55 to 2026-12-14 05:10), exact text, Chinese kept with an English translation, where each was sent and which thread handled it, edits and quoted replies noted. Earlier labs left out (user's 03:42 request). Commit `c7645d4`.

**Files changed**
- `docs/report.md` – new
- `docs/demo-script.md` – new
- `docs/prompt-log-draft.md` – rewritten
- `docs/handoff.md` – this entry

**Evidence**
- Prompt text copied from the project chat and the threads "Publish final project repo to GitHub", "Set up team roles and acceptance criteria", "Qiang", "Lin", "Mei", "qiang", "wang", "david" and this thread. Every student message in that period is in the log.
- `grep` of the three files for emails, 12-digit IDs and the student's name: no hits besides `example.com`.
- Nothing was run against the app; numbers in the report and demo script come from `docs/test-results/`.

**Acceptance criteria moved**
- AC-REP-1, AC-REP-2, AC-REP-3: Not done → Draft (title page uses `<student name>`, says Option 1 and individual)
- AC-REP-4: claims in the draft point to repo files; Lin to cross-check
- AC-PROC-1: Partial → Draft (report §5)
- AC-PROC-3: Partial → Done for prompts sent in this Claude project
- AC-PROC-4: Not done → Draft (report §8, student to complete)
- AC-DEMO-1..5: Not done → Script ready; recording is the user's
- AC-TEST-5: section left empty for the student, as asked

**What is left**
- Student: write report §9 and §10, fill title page placeholders, complete §8 (image tool, external code), record the video.
- Not checked: prompts typed into tools outside this Claude project.
- The browser path of the demo was never recorded by any session; rehearse once before recording.
- `.git/stale-*-lisa1..3`: git lock files renamed because this session cannot delete files; safe to delete.

**Requests for other roles**
- @Wang: optional screenshots at 375/1280 px and a two-order run (AC-UI-5, AC-UI-12) would let the report drop its "not yet recorded" line.
- @Lin: update AC-REP-*, AC-PROC-*, AC-DEMO-* status; final cross-check of report claims (AC-REP-4).

**User prompts received in this session** (verbatim)
- "start a new thread for writer Lisa. read roles.md, handoff.md, acceptance-status.md, test-results, review-findings.md, architecture.md first. write english report draft in docs/report.md: business background, architecture, tech choice, dev method (spec first then build then verify by acceptance criteria, role threads), review findings, test result. leave reflection and my own decisions section empty for me. also write 5-8 min demo script in docs/demo-script.md. then fix prompt-log so every prompt is the original text i really sent, chinese ones keep chinese and add english translation, mark which thread each prompt was sent. commit each"

### 2026-12-14 21:50 UTC · Final check (Claude, thread "Final check and package submission") · DONE

**What I did**
- Checked all 57 criteria and the exam's Option 1 checklist and rubric against the repo; rewrote `docs/acceptance-status.md` (52 met, 2 partial, 3 student-only).
- Re-ran every unit test: frontend 36, inventory 11, order-processing 27, payment 6, ship 12 passed; batch-processor builds (`docs/test-results/final-check-2026-12-14.txt`).
- Found and fixed **F-5**: on a fresh volume, payment and ship exited before MySQL accepted TCP connections (socket health check passed during the init scripts), so orders got 502. `compose.yaml` now pings `127.0.0.1` and the services restart on failure. Re-verified with two orders `CONF-000001` / `CONF-000002` (`docs/test-results/two-orders.txt`).
- Screenshots of the running stack at 375 / 1280 px and the shipping-form errors (`docs/test-results/screenshots/`).
- Prompt log: added prompts 30–41 (incl. the demo-video project).
- Report: committed the student's own Sections 9–10; authorship note, reused-code citation (team lab work = commits up to `0ec6d47`), F-5, final-check results.
- Built the submission package on the student's Desktop (`CSE5234_Final_Submission/` and `.zip`): report and prompt log as PDF (name and repo link filled in only there; repo files keep placeholders), video, evidence docs, source zip from `git archive HEAD`.
- Committed locally; **not pushed**. The compose stack `cse5234final` was stopped with `down -v`.

**What is left (student only)**
- Give the instructor access to the private repo (collaborator or public; history still has old AWS IDs and teammates' emails).
- Push `main` (3 local commits ahead of `personal/main`) so the repo matches the package.
- Upload to Carmen: report PDF, prompt log, repo link, video.

**User prompts received in this session** (verbatim)
- "帮我检查是否任务全部完美完成，以及我最后要提交什么？你帮我打包给我"
