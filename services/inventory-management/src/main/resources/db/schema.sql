-- ITEM table as created in the team's RDS database. Based on "Lab 8 - Database Scripts.txt",
-- with PRODUCT_ID (the API id, p1..p5) instead of ITEM_NUMBER, plus three columns the frontend uses.
CREATE TABLE ITEM (
    ID int auto_increment primary key,
    PRODUCT_ID varchar(255),
    NAME varchar(255),
    DESCRIPTION varchar(255),
    AVAILABLE_QUANTITY int,
    UNIT_PRICE double,
    IMAGE_URL varchar(255),
    CATEGORY_ID varchar(255),
    CATEGORY varchar(255)
);
