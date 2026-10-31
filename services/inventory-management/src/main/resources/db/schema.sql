-- ITEM table from "Lab 8 - Database Scripts.txt", plus three columns the frontend already uses.
-- For a fresh database. If ITEM already exists, run alter-item-table.sql instead.
CREATE TABLE ITEM (
    ID int auto_increment primary key,
    ITEM_NUMBER int,
    NAME varchar(255),
    DESCRIPTION varchar(255),
    AVAILABLE_QUANTITY int,
    UNIT_PRICE double,
    IMAGE_URL varchar(255),
    CATEGORY_ID varchar(255),
    CATEGORY varchar(255)
);
