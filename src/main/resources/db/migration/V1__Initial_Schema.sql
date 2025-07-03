CREATE TABLE mst_role (
                          id VARCHAR(255) PRIMARY KEY,
                          name VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE mst_user (
                          id VARCHAR(255) PRIMARY KEY,
                          first_name VARCHAR(255) NOT NULL,
                          last_name VARCHAR(255),
                          username VARCHAR(255) NOT NULL UNIQUE,
                          email VARCHAR(255) NOT NULL UNIQUE,
                          password VARCHAR(255) NOT NULL,
                          phone_number VARCHAR(255) NOT NULL,
                          created_at TIMESTAMP,
                          created_by VARCHAR(255),
                          updated_at TIMESTAMP,
                          updated_by VARCHAR(255),
                          is_account_non_expired BOOLEAN,
                          is_account_non_locked BOOLEAN,
                          is_credentials_non_expired BOOLEAN,
                          is_enabled BOOLEAN NOT NULL DEFAULT FALSE,
                          is_email_verified BOOLEAN NOT NULL DEFAULT FALSE,
                          verification_otp VARCHAR(255),
                          otp_expiry_time TIMESTAMP,
                          reset_password_token VARCHAR(255),
                          reset_password_token_expiry TIMESTAMP,
                          version BIGINT
);

CREATE TABLE trx_user_role (
                               user_id VARCHAR(255) NOT NULL,
                               role_id VARCHAR(255) NOT NULL,
                               PRIMARY KEY (user_id, role_id),
                               FOREIGN KEY (user_id) REFERENCES mst_user(id),
                               FOREIGN KEY (role_id) REFERENCES mst_role(id)
);

CREATE TABLE mst_partner (
                             id VARCHAR(255) PRIMARY KEY,
                             location_name VARCHAR(255),
                             bank_name VARCHAR(255),
                             bank_account_name VARCHAR(255),
                             bank_account_number VARCHAR(255),
                             is_verified BOOLEAN NOT NULL DEFAULT FALSE,
                             FOREIGN KEY (id) REFERENCES mst_user(id)
);

CREATE TABLE mst_usage_policy (
                                  id VARCHAR(255) PRIMARY KEY,
                                  policy_name VARCHAR(255) NOT NULL,
                                  description TEXT,
                                  is_permitted BOOLEAN NOT NULL
);

CREATE TABLE mst_bike (
                          id VARCHAR(255) PRIMARY KEY,
                          name VARCHAR(255) NOT NULL,
                          photo_url VARCHAR(255) NOT NULL,
                          brand VARCHAR(255) NOT NULL,
                          plate_number VARCHAR(255) NOT NULL UNIQUE,
                          year INT NOT NULL,
                          machine_capacity VARCHAR(255) NOT NULL,
                          transmission_type VARCHAR(255) NOT NULL,
                          weekday_price_per_day NUMERIC(19, 2) NOT NULL,
                          weekend_price_per_day NUMERIC(19, 2) NOT NULL,
                          status VARCHAR(255) NOT NULL,
                          partner_id VARCHAR(255) NOT NULL,
                          version BIGINT,
                          FOREIGN KEY (partner_id) REFERENCES mst_user(id)
);

CREATE TABLE trx_bike_usage_policy (
                                       bike_id VARCHAR(255) NOT NULL,
                                       usage_policy_id VARCHAR(255) NOT NULL,
                                       PRIMARY KEY (bike_id, usage_policy_id),
                                       FOREIGN KEY (bike_id) REFERENCES mst_bike(id),
                                       FOREIGN KEY (usage_policy_id) REFERENCES mst_usage_policy(id)
);

CREATE TABLE trx_transaction (
                                 id VARCHAR(255) PRIMARY KEY,
                                 bike_id VARCHAR(255) NOT NULL,
                                 customer_id VARCHAR(255) NOT NULL,
                                 start_date DATE NOT NULL,
                                 end_date DATE NOT NULL,
                                 base_cost NUMERIC(19, 2) NOT NULL,
                                 additional_costs NUMERIC(19, 2) NOT NULL,
                                 total_cost NUMERIC(19, 2) NOT NULL,
                                 booking_status VARCHAR(255) NOT NULL,
                                 payment_status VARCHAR(255) NOT NULL,
                                 payment_proof_url VARCHAR(255),
                                 FOREIGN KEY (bike_id) REFERENCES mst_bike(id),
                                 FOREIGN KEY (customer_id) REFERENCES mst_user(id)
);

CREATE TABLE trx_payment (
                             id VARCHAR(255) PRIMARY KEY,
                             order_id VARCHAR(255) NOT NULL UNIQUE,
                             status VARCHAR(255) NOT NULL,
                             payment_type VARCHAR(255),
                             amount NUMERIC(19, 2) NOT NULL,
                             va_number VARCHAR(255),
                             bank VARCHAR(255),
                             snap_url TEXT,
                             created_at TIMESTAMP NOT NULL,
                             updated_at TIMESTAMP,
                             transaction_id VARCHAR(255) NOT NULL,
                             FOREIGN KEY (transaction_id) REFERENCES trx_transaction(id)
);

CREATE TABLE trx_payout (
                            id VARCHAR(255) PRIMARY KEY,
                            partner_id VARCHAR(255) NOT NULL,
                            amount NUMERIC(19, 2) NOT NULL,
                            status VARCHAR(255) NOT NULL,
                            requested_at TIMESTAMP NOT NULL,
                            processed_at TIMESTAMP,
                            bank_details_snapshot TEXT,
                            notes TEXT,
                            FOREIGN KEY (partner_id) REFERENCES mst_user(id)
);

CREATE TABLE mst_pickup_point (
                                  id VARCHAR(255) PRIMARY KEY,
                                  location_name VARCHAR(255) NOT NULL,
                                  address TEXT NOT NULL
);