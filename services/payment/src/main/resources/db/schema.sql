-- Run automatically at startup (spring.sql.init); safe to rerun.
-- Payment service database. It is independent of the storefront's cse5234 database:
-- the payment provider (a bank) owns these records, not the store.

-- CARD_NUM holds a masked number such as ************1111. The CVV is never stored.
CREATE TABLE IF NOT EXISTS PAYMENT_TRANSACTION (
    ID BIGINT AUTO_INCREMENT PRIMARY KEY,
    CONFIRMATION_TOKEN VARCHAR(64) NOT NULL,
    HOLDER_NAME VARCHAR(255) NOT NULL,
    CARD_NUM VARCHAR(32) NOT NULL,
    EXP_DATE VARCHAR(16) NOT NULL,
    AMOUNT DECIMAL(12, 2),
    STATUS VARCHAR(32) NOT NULL DEFAULT 'APPROVED',
    CREATED_AT TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT UK_PAYMENT_TOKEN UNIQUE (CONFIRMATION_TOKEN),
    CONSTRAINT CK_PAYMENT_AMOUNT CHECK (AMOUNT >= 0)
) ENGINE = InnoDB;
