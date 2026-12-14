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
