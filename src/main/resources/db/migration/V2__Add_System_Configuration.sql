CREATE TABLE system_configuration (
                                      config_key VARCHAR(255) PRIMARY KEY,
                                      config_value VARCHAR(255)
);

INSERT INTO system_configuration (config_key, config_value) VALUES ('platform_fee_percentage', '0.10');