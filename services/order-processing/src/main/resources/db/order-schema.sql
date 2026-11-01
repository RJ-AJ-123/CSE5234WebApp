-- Order tables for Lab 8, based on "Lab 8 - Database Scripts.txt".
-- IF NOT EXISTS: tables already created in RDS are left unchanged.
-- Differences from the lab script:
--   * CUSTOMER_ORDER_LINE_ITEM.PRODUCT_ID (varchar) instead of ITEM_NUMBER (int), matching
--     ITEM.PRODUCT_ID (p1..p5) in inventory-management.
--   * PAYMENT_INFO.CVV is varchar(4), since the frontend accepts 3- or 4-digit CVVs.

CREATE TABLE IF NOT EXISTS SHIPPING_INFO (
    ID int auto_increment primary key,
    ADDRESS1 varchar(255),
    ADDRESS2 varchar(255),
    CITY varchar(255),
    STATE varchar(255),
    COUNTRY varchar(255),
    POSTAL_CODE varchar(255),
    EMAIL varchar(255)
);

-- No order ID here: CUSTOMER_ORDER points to its payment, not the other way around.
CREATE TABLE IF NOT EXISTS PAYMENT_INFO (
    ID int auto_increment primary key,
    HOLDER_NAME varchar(255),
    CARD_NUM varchar(255),
    EXP_DATE varchar(255),
    CVV varchar(4)
);

CREATE TABLE IF NOT EXISTS CUSTOMER_ORDER (
    ID int auto_increment primary key,
    CUSTOMER_NAME varchar(255),
    CUSTOMER_EMAIL varchar(255),
    SHIPPING_INFO_ID_FK int,
    PAYMENT_INFO_ID_FK int,
    STATUS varchar(255) default 'New'
);

CREATE TABLE IF NOT EXISTS CUSTOMER_ORDER_LINE_ITEM (
    ID int auto_increment primary key,
    PRODUCT_ID varchar(255),
    ITEM_NAME varchar(255),
    QUANTITY int,
    CUSTOMER_ORDER_ID_FK int
);
