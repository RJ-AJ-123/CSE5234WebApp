-- Lab 9: orders store the payment service's confirmation token instead of card details.
-- Existing PAYMENT_INFO rows and references are kept for historical orders; new orders
-- leave PAYMENT_INFO_ID_FK NULL and set PAYMENT_CONFIRMATION_TOKEN.
-- Safe to rerun: the column is only added when it is missing.
USE cse5234;

SET @has_token := (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'CUSTOMER_ORDER'
      AND COLUMN_NAME = 'PAYMENT_CONFIRMATION_TOKEN');
SET @ddl := IF(@has_token = 0,
    'ALTER TABLE CUSTOMER_ORDER ADD COLUMN PAYMENT_CONFIRMATION_TOKEN VARCHAR(64) NULL AFTER PAYMENT_INFO_ID_FK',
    'DO 0');
PREPARE add_token FROM @ddl;
EXECUTE add_token;
DEALLOCATE PREPARE add_token;

ALTER TABLE CUSTOMER_ORDER
    MODIFY COLUMN PAYMENT_INFO_ID_FK BIGINT NULL;
