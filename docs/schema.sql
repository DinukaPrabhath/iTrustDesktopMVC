-- Reference schema matching the app. Run the ALTERs on an existing DB.
-- Hashes are ~100 chars, so password must be wide:
ALTER TABLE users MODIFY password VARCHAR(255) NOT NULL;
-- Billing records the cashier; add if missing:
ALTER TABLE bills ADD COLUMN cashier_id INT NULL;

ALTER TABLE users MODIFY id INT NOT NULL AUTO_INCREMENT;
