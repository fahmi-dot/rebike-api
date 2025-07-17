ALTER TABLE trx_transaction ADD COLUMN offered_price NUMERIC(19, 2);
ALTER TABLE trx_transaction ADD COLUMN negotiation_status VARCHAR(50);