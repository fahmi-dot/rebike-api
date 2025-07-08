ALTER TABLE trx_transaction
    ADD COLUMN pickup_point_id VARCHAR(255);

ALTER TABLE trx_transaction
    ADD CONSTRAINT FK_transaction_pickup_point
        FOREIGN KEY (pickup_point_id)
            REFERENCES mst_pickup_point (id);