-- Adds the three frontend columns to an ITEM table that lacks them. The team's RDS table already has them.
ALTER TABLE ITEM ADD COLUMN IMAGE_URL varchar(255);
ALTER TABLE ITEM ADD COLUMN CATEGORY_ID varchar(255);
ALTER TABLE ITEM ADD COLUMN CATEGORY varchar(255);
