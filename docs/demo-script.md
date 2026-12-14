# Demo Recording Script (target 7 minutes, allowed 5–8)

**Covers:** AC-DEMO-1 (length), AC-DEMO-2 (storefront), AC-DEMO-3 (successful order), AC-DEMO-4 (insufficient-stock rejection), AC-DEMO-5 (database changes on screen).
**Runs on:** the local Docker stack (`docker compose up --build`). The AWS deployment is shown only as the diagram in `docs/architecture.md`, because the state of the AWS resources could not be checked (see `docs/handoff.md`, Backend Qiang 04:45 entry).

Narration lines are suggestions in plain English. Say them in your own words.

---

## Before you hit record (not part of the video)

1. Start from an **empty database**, so stock numbers match this script (tessera-01 = 15, tessera-02 = 13):
   ```powershell
   cd D:\workspace\CSE5234WebApp
   docker compose -p cse5234qa down          # stop the QA stack if it is still running on 8000/3307
   docker compose down -v                    # deletes the local demo DB volume, re-created from schema.sql + seed.sql
   docker compose up --build -d
   docker compose ps                         # db should be "healthy", 6 containers up
   ```
2. Open two windows side by side:
   - **Browser** at `http://localhost:8000` (zoom 110–125 % so text is readable in the recording).
   - **Terminal** with a MySQL shell on the store database:
     ```powershell
     docker compose exec db sh -c 'mysql -uroot -p"$MYSQL_ROOT_PASSWORD" cse5234'
     ```
     The password is read inside the container from `.env`; it never appears on screen.
3. Paste these queries into a text file so you can copy them during the recording:
   ```sql
   -- Q1: stock of the two demo items
   SELECT PRODUCT_ID, NAME, AVAILABLE_QUANTITY, UNIT_PRICE
   FROM ITEM WHERE PRODUCT_ID IN ('tessera-01','tessera-02');

   -- Q2: row counts
   SELECT (SELECT COUNT(*) FROM CUSTOMER_ORDER)           AS orders,
          (SELECT COUNT(*) FROM CUSTOMER_ORDER_LINE_ITEM) AS line_items,
          (SELECT COUNT(*) FROM SHIPPING_INFO)            AS shipping_rows;

   -- Q3: the saved order and its lines
   SELECT ID, CONFIRMATION_NUMBER, CUSTOMER_EMAIL, STATUS, TOTAL_PRICE, PAYMENT_CONFIRMATION_TOKEN
   FROM CUSTOMER_ORDER ORDER BY ID DESC LIMIT 1;
   SELECT PRODUCT_ID, ITEM_NAME, QUANTITY, UNIT_PRICE, LINE_TOTAL
   FROM CUSTOMER_ORDER_LINE_ITEM ORDER BY ID DESC LIMIT 3;

   -- Q4: no card number or CVV column in the store database
   SHOW COLUMNS FROM PAYMENT_INFO;
   ```
4. Use only synthetic data in the forms: name "Test Buyer", email `buyer@example.com`, any street address, ZIP `43210`, test card `4111 1111 1111 1111`, a future expiry such as `12/29`, CVV `123`.
5. Do one full rehearsal, then reset the database again with step 1.

---

## Scene list

| # | Time | Scene | Criteria |
| --- | --- | --- | --- |
| 1 | 0:00–0:40 | Intro and architecture | context |
| 2 | 0:40–2:10 | Storefront tour | AC-DEMO-2 |
| 3 | 2:10–2:40 | Database before | AC-DEMO-5 |
| 4 | 2:40–4:20 | Successful order | AC-DEMO-3 |
| 5 | 4:20–4:50 | Database after success | AC-DEMO-5 |
| 6 | 4:50–6:00 | Insufficient-stock rejection | AC-DEMO-4 |
| 7 | 6:00–6:30 | Database unchanged after rejection | AC-DEMO-5 |
| 8 | 6:30–7:00 | Tests and wrap-up | context |

---

### Scene 1 · Intro and architecture (0:00–0:40)

**Show:** `docs/architecture.md` on GitHub (or your report), Figure "Local: docker compose up --build", then briefly the AWS diagram.

**Say:**
> "This is Tessera, a secondhand and vintage store I built for the CSE 5234 final, Option 1, individually. It has three tiers: a React front end, Java Spring Boot services for inventory, orders, payment and shipping, and a MySQL database. Locally everything runs in Docker; on AWS the same services map to Amplify, API Gateway, Lambda and RDS. Today I'm running the local version."

### Scene 2 · Storefront tour (0:40–2:10)

**Do, in this order:**
1. **Home** (`/`): point at the hero, the featured products and the navigation bar and footer.
   > "The home page and every other page share the same navigation and footer."
2. **Shop** (click "Shop"): scroll the catalog. Point at a product's **name, price and "N in stock" / "Only N left"**.
   > "The products, prices and stock all come from the inventory service, which reads the ITEM table. Nothing is hard-coded in the front end."
3. Optional, 5 seconds: open DevTools → Network, reload, show the `inventory-management/inventory` request. Close DevTools.
4. **About us**: mission, strategy, leadership.
   > "The leadership profiles are fictional; the page says so."
5. **Contact us**: support email, phone, FAQ.
6. Open **Forest Green Varsity Jacket** (tessera-01), set quantity **2**, click **Add to Cart**. Open the cart: show line total, change quantity to 3 and back to 2, add one other item and **remove** it again.
   > "I can add, change and remove items, and the cart shows line totals."

### Scene 3 · Database before (2:10–2:40)

**Switch to the terminal.** Run **Q1** and **Q2**.

**Expected:** tessera-01 = **15**, tessera-02 = **13**; orders / line_items / shipping_rows = **0 / 0 / 0**.

> "Before ordering: 15 varsity jackets in stock and no orders."

### Scene 4 · Successful order (2:40–4:20)

1. Cart → **Go to Checkout**. The checkout runs payment → shipping → review.
2. **Payment step:** first click **Next** with the form empty to show the field errors, then enter an expiry in the past to show that error, then fix it and enter the test card.
   > "This is a simulated payment. Every field is checked with a clear message, and the card number is never stored."
3. **Shipping step:** type a bad email such as `buyer@example` and click **Next** to show the email error, then fill in the synthetic details and continue.
4. **Review step:** point at the items, quantities, subtotal and **total**, and the shipping details including the email.
5. Click **Place Order**. On the confirmation page, point at the **confirmation number** (expected `CONF-000001` on a fresh database).
   > "The confirmation number comes from the backend after the order is saved."

### Scene 5 · Database after success (4:20–4:50)

Run **Q1**, **Q2** and **Q3**.

**Expected:** tessera-01 **15 → 13**; counts **1 / 1 / 1**; the order row shows `CONF-000001`, `buyer@example.com`, status `Processed`, total `136.00` for 2 × 68.00, and a `PAY-…` token.

> "Stock went from 15 to 13, and the order, its line item and the shipping row were saved in one transaction. The order only keeps a payment token."

Optional, 10 seconds: run **Q4** and point out there is no card number or CVV column.

### Scene 6 · Insufficient-stock rejection (4:50–6:00)

1. Back in the browser, open **Faded Indigo Denim Jacket** (tessera-02, 13 in stock). Add it to the cart and set the quantity to **14**. Also add **1** varsity jacket, so the order has one line that is fine and one that is not.
   > "Now I order 14 denim jackets when only 13 are in stock, plus one varsity jacket that is in stock."
2. Go through checkout to the review step and click **Place Order**.
3. **Expected:** an alert "Only 13 left of Faded Indigo Denim Jacket. Please lower the quantity and try again." and no confirmation page. The cart is kept.
   > "The server rejects the whole order with HTTP 409 and names the item. My cart is still here, and the **Change to 13** button sets the quantity to what is available."
4. Do **not** click **Change to 13** yet; go to the database first.

### Scene 7 · Database unchanged after rejection (6:00–6:30)

Run **Q1** and **Q2** again.

**Expected:** tessera-01 still **13**, tessera-02 still **13**; counts still **1 / 1 / 1**.

> "Nothing changed, not even the varsity jacket, which had enough stock. The whole order was rejected."

### Scene 8 · Tests and wrap-up (6:30–7:00)

**Show:** `docs/test-results/README.md` in the browser (the results table), then `docs/review-findings.md` table for 5 seconds.

> "The front end has 36 tests and the four services 56, all passing; the raw output is saved in the repo. QA review found issues like an unknown product returning 502 instead of 400, and card columns left in the schema; both were fixed and re-verified. Thanks for watching."

---

## After recording

- Check the length is between 5 and 8 minutes.
- Check that no real name, email, password, AWS ID or real card number is visible anywhere in the video (terminal prompts, browser bookmarks, tabs, notifications).
- Stop the stack: `docker compose down`.

## Notes for the student

- The expected values come from QA's recorded API run (`docs/test-results/integration-demo.txt`), which used the same seed data. The UI path through the browser was not recorded by any session, so the rehearsal in step 5 is the first real check of the exact on-screen text.
- If you only have time for one database query per scene, Q1 and Q2 are the ones that prove AC-DEMO-5.
