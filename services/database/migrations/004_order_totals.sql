-- Final exam (AC-DATA-3): new orders save their confirmation number, total, customer email and
-- line prices. order-processing now writes CUSTOMER_ORDER.CONFIRMATION_NUMBER, TOTAL_PRICE and
-- CUSTOMER_EMAIL, and
-- CUSTOMER_ORDER_LINE_ITEM.UNIT_PRICE and LINE_TOTAL (unit price snapshot from ITEM at checkout).
-- Run after 001, 002 and 003. schema.sql already has these columns for a fresh database.
--
-- This migration:
--   1. adds each of the five columns (nullable) if it is missing,
--   2. adds the UNIQUE key on CONFIRMATION_NUMBER if it is missing,
--   3. fills CONFIRMATION_NUMBER for existing orders that have none, using the same rule as the
--      service (ID 42 -> CONF-000042), so every order can be looked up by the number its
--      customer was shown.
-- Historical prices are NOT backfilled: today's ITEM.UNIT_PRICE may differ from the price paid,
-- so unknown old prices stay NULL rather than guessed. No rows are deleted.
-- Safe to rerun: every step is skipped when already done.
USE cse5234;

-- 1. Columns.
SET @has_col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'CUSTOMER_ORDER' AND COLUMN_NAME = 'CONFIRMATION_NUMBER');
SET @ddl := IF(@has_col = 0,
    'ALTER TABLE CUSTOMER_ORDER ADD COLUMN CONFIRMATION_NUMBER VARCHAR(64) NULL AFTER ID', 'DO 0');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @has_col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'CUSTOMER_ORDER' AND COLUMN_NAME = 'CUSTOMER_EMAIL');
SET @ddl := IF(@has_col = 0,
    'ALTER TABLE CUSTOMER_ORDER ADD COLUMN CUSTOMER_EMAIL VARCHAR(255) NULL AFTER CUSTOMER_NAME', 'DO 0');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @has_col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'CUSTOMER_ORDER' AND COLUMN_NAME = 'TOTAL_PRICE');
SET @ddl := IF(@has_col = 0,
    'ALTER TABLE CUSTOMER_ORDER ADD COLUMN TOTAL_PRICE DECIMAL(12, 2) NULL AFTER STATUS', 'DO 0');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @has_col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'CUSTOMER_ORDER_LINE_ITEM' AND COLUMN_NAME = 'UNIT_PRICE');
SET @ddl := IF(@has_col = 0,
    'ALTER TABLE CUSTOMER_ORDER_LINE_ITEM ADD COLUMN UNIT_PRICE DECIMAL(12, 2) NULL AFTER ITEM_NAME', 'DO 0');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @has_col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'CUSTOMER_ORDER_LINE_ITEM' AND COLUMN_NAME = 'LINE_TOTAL');
SET @ddl := IF(@has_col = 0,
    'ALTER TABLE CUSTOMER_ORDER_LINE_ITEM ADD COLUMN LINE_TOTAL DECIMAL(12, 2) NULL AFTER QUANTITY', 'DO 0');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 2. Unique confirmation number (NULLs are allowed more than once in a MySQL UNIQUE key).
SET @has_key := (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'CUSTOMER_ORDER' AND COLUMN_NAME = 'CONFIRMATION_NUMBER' AND NON_UNIQUE = 0);
SET @ddl := IF(@has_key = 0,
    'ALTER TABLE CUSTOMER_ORDER ADD CONSTRAINT UK_ORDER_CONFIRMATION UNIQUE (CONFIRMATION_NUMBER)', 'DO 0');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 3. Backfill missing confirmation numbers. Existing (historical) numbers are never overwritten.
-- Matches OrderRepository.confirmationNumber: String.format("CONF-%06d", id).
START TRANSACTION;
UPDATE CUSTOMER_ORDER
SET CONFIRMATION_NUMBER = CONCAT('CONF-', IF(ID < 1000000, LPAD(ID, 6, '0'), CAST(ID AS CHAR)))
WHERE CONFIRMATION_NUMBER IS NULL;
COMMIT;
