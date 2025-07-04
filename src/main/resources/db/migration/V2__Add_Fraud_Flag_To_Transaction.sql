ALTER TABLE trx_transaction
    ADD COLUMN is_flagged_as_potential_fraud BOOLEAN DEFAULT FALSE,
    ADD COLUMN fraud_flag_reason VARCHAR(255);