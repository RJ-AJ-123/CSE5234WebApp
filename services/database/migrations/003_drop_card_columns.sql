-- Final exam (AC-DATA-4): never store the card number or CVV.
-- Drops PAYMENT_INFO.CARD_NUM and PAYMENT_INFO.CVV. Since Lab 9 PAYMENT_INFO receives no
-- new rows; orders keep only the mock payment reference in
-- CUSTOMER_ORDER.PAYMENT_CONFIRMATION_TOKEN (see 002_payment_token.sql).
-- Run after 001 and 002. Existing PAYMENT_INFO rows, IDs and the CUSTOMER_ORDER foreign key
-- are kept; only the two columns and their values are removed. This cannot be undone, so
-- back up PAYMENT_INFO first if the old masked values are still needed.
-- Safe to rerun: each column is only dropped when it still exists.
USE cse5234;

SET @has_card_num := (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'PAYMENT_INFO'
      AND COLUMN_NAME = 'CARD_NUM');
SET @ddl := IF(@has_card_num > 0,
    'ALTER TABLE PAYMENT_INFO DROP COLUMN CARD_NUM',
    'DO 0');
PREPARE drop_card_num FROM @ddl;
EXECUTE drop_card_num;
DEALLOCATE PREPARE drop_card_num;

SET @has_cvv := (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'PAYMENT_INFO'
      AND COLUMN_NAME = 'CVV');
SET @ddl := IF(@has_cvv > 0,
    'ALTER TABLE PAYMENT_INFO DROP COLUMN CVV',
    'DO 0');
PREPARE drop_cvv FROM @ddl;
EXECUTE drop_cvv;
DEALLOCATE PREPARE drop_cvv;
