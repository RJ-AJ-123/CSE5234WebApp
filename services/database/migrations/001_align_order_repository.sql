-- For the existing cse5234 RDS schema inspected on 2026-11-03.
-- Prerequisite: both legacy columns and the current Repository columns already exist.
-- Preserve all records, IDs, historical values, indexes and foreign keys.
-- Use schema.sql for a new database; neither script is run by the Java service.
USE cse5234;

-- Only fill missing current fields. Never overwrite an existing current value.
START TRANSACTION;
UPDATE SHIPPING_INFO
SET ADDRESS1 = COALESCE(ADDRESS1, ADDRESS_LINE_1),
    ADDRESS2 = COALESCE(ADDRESS2, ADDRESS_LINE_2),
    POSTAL_CODE = COALESCE(POSTAL_CODE, ZIP);

UPDATE PAYMENT_INFO
SET HOLDER_NAME = COALESCE(HOLDER_NAME, CARD_HOLDER_NAME),
    CARD_NUM = COALESCE(CARD_NUM, CONCAT('************', CARD_LAST_FOUR)),
    EXP_DATE = COALESCE(EXP_DATE, EXPIRATION_DATE);

UPDATE CUSTOMER_ORDER_LINE_ITEM
SET PRODUCT_ID = COALESCE(PRODUCT_ID, ITEM_ID);
COMMIT;

-- Current Repository inserts do not supply these legacy fields.
-- Keep old values, but permit NULL for future orders. Unknown prices are not zero.
-- MySQL DDL commits independently; this migration is safe to rerun after interruption.
ALTER TABLE SHIPPING_INFO
    MODIFY COLUMN NAME VARCHAR(255) NULL,
    MODIFY COLUMN ADDRESS_LINE_1 VARCHAR(255) NULL,
    MODIFY COLUMN ZIP VARCHAR(32) NULL;

ALTER TABLE PAYMENT_INFO
    MODIFY COLUMN CARD_HOLDER_NAME VARCHAR(255) NULL,
    MODIFY COLUMN CARD_LAST_FOUR VARCHAR(4) NULL,
    MODIFY COLUMN EXPIRATION_DATE VARCHAR(7) NULL;

ALTER TABLE CUSTOMER_ORDER
    MODIFY COLUMN CONFIRMATION_NUMBER VARCHAR(64) NULL,
    MODIFY COLUMN TOTAL_PRICE DECIMAL(12, 2) NULL;

ALTER TABLE CUSTOMER_ORDER_LINE_ITEM
    MODIFY COLUMN ITEM_ID VARCHAR(64) NULL,
    MODIFY COLUMN UNIT_PRICE DECIMAL(12, 2) NULL,
    MODIFY COLUMN LINE_TOTAL DECIMAL(12, 2) NULL;
