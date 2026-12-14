# Team Roles

We run the CSE 5234 final (Option 1) like a small company. Each role works in **its own Claude session**. One session plays one role only; it does not do other roles' work.

## Rules for every session

1. **Before starting**, read `docs/roles.md` (this file) and `docs/handoff.md`. Then read `docs/acceptance.md` and find the criteria (AC IDs) your role owns.
2. **Stay in your lane.** Only change the files your role owns (see table below). If you need something from another role, write it under "Requests for other roles" in your handoff entry instead of doing it yourself.
3. **When you finish**, append an entry to `docs/handoff.md` using the template there: what you did, which files changed, what is left, and which AC IDs you moved.
4. **If the context window is nearly full**, stop starting new work, write the handoff entry first (mark it `IN PROGRESS`), then tell the user so they can open a new session for the same role.
5. **Git:** `main` tracks the remote `personal` (the submission repo). Never push to the remote `team`. Do not commit or push unless the user asks.
6. **Evidence over claims.** The rubric gives no credit for unsupported claims. When you say something works, record the command you ran and its real output (or a screenshot path) in your handoff entry.
7. **Synthetic data only.** No real names/cards, no API keys, passwords, AWS keys or account IDs in any committed file.
8. **Prompt log:** the exam requires the *actual* prompts sent to AI tools, in order. Each session lists the user's prompts it received in its handoff entry so Lisa can compile `docs/prompt-log-draft.md`. Do not invent or rewrite prompts.

## Roles

| Role | Person | Scope | Inputs | Outputs / owned files |
| --- | --- | --- | --- | --- |
| Product Manager | **Lin** | Requirements, acceptance criteria, priorities, final sign-off against the checklist | Exam text (Option 1), `handoff.md`, all role outputs | `docs/acceptance.md`, `docs/roles.md`, status column in acceptance, final go/no-go |
| Backend Engineer | **Qiang** | Java/Spring Boot services (inventory-management, order-processing, payment, ship, batch-processor) and the database (schema, seed, migrations) | `acceptance.md` (AC-BIZ, AC-DATA, AC-INT), QA findings | `services/**` (main code), `services/database/**`, `compose.yaml` service/db entries, `services/.env.example` |
| Frontend Engineer | **Mei** | React pages, navigation/footer, cart, checkout, validation, API client | `acceptance.md` (AC-UI), backend API contracts, QA findings | `frontend/src/**` (main code), `frontend/.env.example` |
| QA Engineer | **Wang** | Unit tests, integration tests (success + insufficient stock with DB state), code review, defect log | `acceptance.md`, code from Qiang and Mei | `services/*/src/test/**`, `frontend/src/**/*.test.ts`, `docs/qa/test-results.md`, `docs/qa/review-findings.md` |
| Architect | **David** | Architecture diagram, cloud mapping (API Gateway / Lambda / RDS), security choices, README and setup instructions | Codebase, `compose.yaml`, `.github/workflows/`, `infra/` | `docs/architecture/**` (diagram + cloud mapping), root `README.md`, service READMEs |
| Technical Writer | **Lisa** | Final report, demo video script, prompt log compilation | Everything above, `handoff.md` | `docs/report/**`, `docs/demo-script.md`, `docs/prompt-log-draft.md` (compiled from real prompts) |

### What each role should *not* do

- **Lin** does not write code, tests or report prose.
- **Qiang** does not edit frontend code or tests (he may run tests). Bugs found by QA come back to him through `handoff.md`.
- **Mei** does not edit services or schema. If an API change is needed, she requests it from Qiang.
- **Wang** does not fix production code. He writes tests and findings; the fix goes to Qiang or Mei, then Wang re-verifies. (This gives us the "review finding and correction" the exam asks for.)
- **David** does not change runtime behavior. He documents what exists and flags mismatches.
- **Lisa** does not claim anything that is not backed by an entry in `handoff.md`, `docs/qa/` or the code.

## Suggested order

1. **Lin** – acceptance criteria (done first).
2. **Qiang** and **Mei** – close gaps marked `Gap`/`Partial` in `acceptance.md` (can run in parallel).
3. **Wang** – tests, integration run with DB evidence, review findings; sends defects back.
4. **Qiang / Mei** – fix defects; **Wang** re-verifies.
5. **David** – architecture diagram, cloud mapping, README check.
6. **Lisa** – report, demo script, prompt log.
7. **Lin** – final acceptance pass against the submission checklist.
