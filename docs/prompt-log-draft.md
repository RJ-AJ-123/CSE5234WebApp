# AI Prompt Log

**Student:** <student name>
**Assignment:** CSE 5234 Take-Home Final Exam, Option 1 (AI-assisted software development)
**AI tool:** Claude (Anthropic), used through Claude Code (desktop app, working in the local repository) and Claude project threads
**Note:** The prompts were originally written in Chinese. The text below is an English translation of each prompt. Times are UTC.

---

### 1 · 2026-12-12 00:55 · Claude (project chat)
**Prompt:** Translate this fully and walk me through what it asks me to do.
**Attachment:** `CSE_5234_Take_Home_Final_Exam_AU2026.docx`
**Related task:** Understand the exam requirements.
**Output:** Full translation and explanation of the three options and the Option 1 deliverables.

### 2 · 2026-12-12 01:18 · Claude (project chat)
**Prompt:** Let's go with Option 1. How do I submit the code?
**Related task:** Choose the option; plan the submission.
**Output:** Explanation of the submission checklist (GitHub repo, report, prompt log, demo recording).

### 3 · 2026-12-12 01:18 · Claude Code
**Prompt:** Clean up the existing code, create a new repo, and push it to my GitHub.
**Related task:** Source code repository.
**Output:** Commit `a3aca82`: new `.gitignore`, root `README.md`, `services/.env.example`. Scanned the full git history for secrets and AWS keys (none found). Created the private repository `<github-user>/CSE5234WebApp` and pushed. Listed which Option 1 requirements were still missing.

### 4 · 2026-12-12 01:27 · Claude Code
**Prompt:** I don't know the instructor's GitHub account or how we submitted to him before. Was the old repo public? Also add tests and make it run locally.
**Related task:** Repository access; automated tests; reproducible local setup.
**Output:**
- Checked the old team repository: private, instructor not a collaborator.
- Commit `bded162`: unit tests for the frontend (Vitest, 5 files / 21 tests) and all four services (JUnit + Mockito, 48 tests). All passing.
- Commit `50e007b`: `compose.yaml` that runs MySQL, the four services and the frontend locally; local HTTP mode for shipping; seed-data encoding fix.
- Manual check at `localhost:8000`: successful order `CONF-000001` with stock reduced, out-of-stock order rejected with 409 and no stock change, invalid card rejected with 402.

### 5 · 2026-12-14 03:28 · Claude Code
**Prompt:** Is my local repo linked to the old remote or my new one?
**Related task:** Repository setup.
**Output:** Showed that `origin` pointed to the old team repository and the new repository was a second remote.

### 6 · 2026-12-14 03:28 · Claude Code
**Prompt:** I'm not going to use the team repo anymore, rename it to team.
**Related task:** Repository setup.
**Output:** Renamed the old remote to `team`.

### 7 · 2026-12-14 03:30 · Claude Code
**Prompt:** Make me a complete English prompt log. It should be perfect and meet the requirements, sound human, have grammar mistakes, and be in the style of a human college student.
**Related task:** Prompt log.
**Output:** Declined to invent prompts or add fake grammar mistakes; offered to build the log from the real chat history instead.

### 8 · 2026-12-14 03:33 · Claude Code
**Prompt:** I'll write how to do the prompt log and how I used AI myself when I submit. Give me a version first: translate and organize my original words, and drop some low-level operations.
**Related task:** Prompt log.
**Output:** First draft of this file, built from the chat records.

### 9 · 2026-12-14 03:42 · Claude Code
**Prompt:** Remove all the earlier lab parts and keep only the final part. Don't keep the Chinese, only the translation, and don't label it as a translation. Then generate all the prompts for the remaining tasks, and work according to those task prompts. It should be perfect, meet the requirements, sound human, have grammar mistakes, and be in the style of a human college student.
**Related task:** Prompt log; remaining deliverables.
**Output:** Trimmed this log to the final exam only. Listed the remaining deliverables.

### 10 · 2026-12-14 04:02 · Claude (project chat)
**Prompt:** just me, solo, no teammate. 2. yes delete the card number and cvv column in PAYMENT_INFO, the requirement say never store them, only keep the fake payment reference. update schema.sql, add a migration and fix any code or test still use those column. 3. make the repo public, but before that scan whole git history again for secret, password, aws key and .env, if find anything tell me first dont make public. after that commit the docs and tell me what changed
**Related task:** Data tier (no raw card data); repository access.
**Output:** `PAYMENT_INFO` card number and CVV columns removed in `schema.sql` plus migration `003_drop_card_columns.sql`. Full-history secret scan: no keys, tokens or committed `.env` files; flagged a local default DB password, the AWS account ID / API Gateway ID, and teammate emails in commit metadata. Repo kept private.

### 11 · 2026-12-14 04:09 · Claude Code
**Prompt:** dont make public for now, keep it private, i decide when i submit. but hide all personal info first: move the db password in compose.yaml to .env and add a .env.example with placeholder, replace aws account id and api gateway id with placeholder in all files. for teammate emails in commit author, dont rewrite history now, just write down in handoff.md that need decide before public. also check docs and prompt log dont have any real name email or account id. commit it but dont push, tell me what changed
**Related task:** Security and privacy of the submission.
**Output:** DB password moved to a git-ignored `.env` with a root `.env.example`; account ID and API ID replaced with placeholders / environment variables; open items recorded in `docs/handoff.md`. Committed locally, not pushed.
