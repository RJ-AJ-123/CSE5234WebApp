# Lab 8 database scripts

These scripts prepare the `cse5234` database on the existing RDS MySQL 8.4 instance. They do not change the Java services, tests, Lambda configuration, or API routes.

## Run in order

Connect a MySQL administration client to RDS through a reachable network, then execute:

1. `schema.sql` — creates the database and all five tables.
2. `seed.sql` — inserts 20 Tessera demo products across Vintage Clothing, Accessories, Retro Electronics, and Cards & Collectibles. Existing prices and stock are preserved on reruns.

In an interactive MySQL client started from this directory:

```sql
SOURCE schema.sql;
SOURCE seed.sql;

SHOW TABLES;
SELECT PRODUCT_ID, NAME, AVAILABLE_QUANTITY, UNIT_PRICE FROM ITEM ORDER BY ID;
```

You can also open and run each script in MySQL Workbench. `database-1` is the RDS instance identifier; `cse5234` is the database name to use in the JDBC connection URL.

The scripts can be rerun: existing tables are retained, and existing products are not overwritten. `CREATE TABLE IF NOT EXISTS` does not migrate an existing table when its definition changes.

## Existing RDS database

`migrations/001_align_order_repository.sql` aligns the existing mixed old/new column layout with the current `OrderRepository`. It requires both sets of columns to exist, fills missing current values from legacy values, and makes legacy fields omitted by current inserts nullable. It never deletes rows or overwrites existing current values. Run this migration on the existing database instead of dropping its tables. MySQL DDL commits independently; the migration can be rerun if interrupted.

`migrations/002_payment_token.sql` (Lab 9) adds `CUSTOMER_ORDER.PAYMENT_CONFIRMATION_TOKEN` and makes `PAYMENT_INFO_ID_FK` nullable: new orders store the payment service's token instead of card details. It is safe to rerun and keeps all existing rows. order-processing applies the same change itself at startup (`OrderSchemaInitializer`), so running it by hand is optional.

`migrations/003_drop_card_columns.sql` (final exam, AC-DATA-4) drops `PAYMENT_INFO.CARD_NUM` and `PAYMENT_INFO.CVV`, so no card number or CVV is stored anywhere in this database; orders keep only the mock payment reference in `CUSTOMER_ORDER.PAYMENT_CONFIRMATION_TOKEN`. It keeps all rows and foreign keys and is safe to rerun, but the dropped values cannot be recovered. Run it after 001 and 002; 001 fills `CARD_NUM`, so do not rerun 001 after 003. No service applies this change at startup; run it by hand.

`migrations/004_order_totals.sql` (final exam, AC-DATA-3) makes sure `CUSTOMER_ORDER.CONFIRMATION_NUMBER` (with its `UNIQUE` key), `CUSTOMER_ORDER.TOTAL_PRICE`, `CUSTOMER_ORDER.CUSTOMER_EMAIL`, `CUSTOMER_ORDER_LINE_ITEM.UNIT_PRICE` and `LINE_TOTAL` exist, then fills `CONFIRMATION_NUMBER` for older orders that have none (`CONF-` plus the zero-padded order ID, the same rule as the service). Existing confirmation numbers are kept, and old prices are not guessed: rows saved before this change keep `NULL` prices and totals. It is safe to rerun. Run it after 003. No service applies it at startup; run it by hand.

`schema.sql` describes the resulting layout for a fresh database.

The Lab 9 payment and shipping services use their own databases; both services create their database and tables at startup; standalone scripts are in `../payment/db/` and `../ship/db/`.

Migration 001 was applied to `database-1` / `cse5234` on 2026-11-03. Verification retained 5 products, 2 shipping rows, 2 payment rows, 2 orders and 3 order lines; historical values and product data were unchanged. The current Repository INSERT statements succeeded in a transaction that was rolled back, leaving no test records. Existing business Lambda functions were not redeployed.

## Tables and application mapping

| Table | Stored data |
| --- | --- |
| `ITEM` | Product ID, name, description, stock, unit price, image URL/path, category ID and category name |
| `SHIPPING_INFO` | Current address fields (`ADDRESS1`, `ADDRESS2`, `POSTAL_CODE`), city/state/country/email, plus retained legacy name/address fields |
| `PAYMENT_INFO` | Historical rows only: `HOLDER_NAME`, `EXP_DATE` and retained legacy payment-summary fields. No card number or CVV column |
| `CUSTOMER_ORDER` | Customer name/email, shipping/payment references, status, creation time and retained historical confirmation/total |
| `CUSTOMER_ORDER_LINE_ITEM` | Order reference, current `PRODUCT_ID`, name/quantity and retained historical item ID/prices |

- Every table has a numeric, auto-incrementing `ID`, as recommended by Lab 8.
- `ITEM.PRODUCT_ID` keeps public IDs (`tessera-01` through `tessera-20` in the current catalog) separate from the database's numeric primary key. Order-line `PRODUCT_ID` stores that public product ID.
- The order references shipping and payment rows through foreign keys. Line items reference the order. Payment and shipping tables do not reference the order.
- Line items retain the name at purchase time. Their product ID is a snapshot rather than a foreign key to the current catalog.
- Each new order saves its `CONFIRMATION_NUMBER` (derived from `CUSTOMER_ORDER.ID`, for example `CONF-000042`, written in the same transaction as the order) and its `TOTAL_PRICE`. Each line saves `UNIT_PRICE` (a snapshot of `ITEM.UNIT_PRICE` at checkout) and `LINE_TOTAL` (unit price x quantity). The columns stay nullable because orders saved before migration 004 have no prices; historical values are retained.
- `CUSTOMER_EMAIL` holds the email entered at checkout (`shipping.email` in the order request; validated by the frontend and again by order-processing). It is nullable for older orders and for clients that do not send it. `ADDRESS2` is also optional. Order status defaults to `New`.
- No card number or CVV is stored in this database. New orders store only the payment service's mock confirmation token (`PAYMENT_CONFIRMATION_TOKEN`); `PAYMENT_INFO` receives no new rows. This is a course checkout demo, not a payment processor.
- `IMAGE_URL` accepts the existing image filenames or a future HTTPS image URL; image binaries are not stored in MySQL.

## Current scope

Both services use MyBatis XML mappers over the existing JDBC datasource: `InventoryMapper.xml` reads ITEM, and `OrderMapper.xml` inserts into the four order tables. These scripts are administered separately; neither service runs them at startup. Existing RDS tables must be inspected and migrated or, if empty, rebuilt before using a revised schema. Running `schema.sql` alone will not update existing tables.

The RDS Lambda-connection wizard configures networking/security groups. Java database access, Secrets Manager read permissions, and routes to Secrets Manager and the inventory API still need to be verified separately.
