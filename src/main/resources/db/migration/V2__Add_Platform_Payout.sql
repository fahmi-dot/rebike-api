CREATE TABLE trx_platform_payout (
                                     id VARCHAR(255) PRIMARY KEY,
                                     amount NUMERIC(19, 2) NOT NULL,
                                     payout_date TIMESTAMP NOT NULL,
                                     notes TEXT,
                                     admin_id VARCHAR(255) NOT NULL REFERENCES mst_user(id)
);

INSERT INTO system_configuration (config_key, config_value)
VALUES ('platform_fee_percentage', '0.10')
    ON CONFLICT (config_key) DO NOTHING;