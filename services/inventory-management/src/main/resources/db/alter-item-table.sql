-- Run once on RDS if ITEM was created with the original lab script (6 columns).
ALTER TABLE ITEM ADD COLUMN IMAGE_URL varchar(255);
ALTER TABLE ITEM ADD COLUMN CATEGORY_ID varchar(255);
ALTER TABLE ITEM ADD COLUMN CATEGORY varchar(255);
