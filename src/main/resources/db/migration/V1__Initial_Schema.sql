CREATE TABLE mst_role (
                          id VARCHAR(255) PRIMARY KEY,
                          name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE mst_user (
                          id VARCHAR(255) PRIMARY KEY,
                          first_name VARCHAR(100) NOT NULL,
                          last_name VARCHAR(100),
                          username VARCHAR(100) NOT NULL UNIQUE,
                          email VARCHAR(255) NOT NULL UNIQUE,
                          password TEXT NOT NULL,
                          phone_number VARCHAR(20) NOT NULL,
                          photo_url VARCHAR(255),
                          created_at TIMESTAMP,
                          updated_at TIMESTAMP,
                          is_account_non_expired BOOLEAN,
                          is_account_non_locked BOOLEAN,
                          is_credentials_non_expired BOOLEAN,
                          is_enabled BOOLEAN NOT NULL DEFAULT FALSE,
                          is_email_verified BOOLEAN NOT NULL DEFAULT FALSE,
                          verification_otp VARCHAR(255),
                          otp_expiry_time TIMESTAMP,
                          reset_password_token VARCHAR(255),
                          reset_password_token_expiry TIMESTAMP,
                          fcm_token TEXT,
                          version BIGINT
);

CREATE TABLE trx_user_role (
                               user_id VARCHAR(255) NOT NULL,
                               role_id VARCHAR(255) NOT NULL,
                               PRIMARY KEY (user_id, role_id),
                               FOREIGN KEY (user_id) REFERENCES mst_user(id) ON DELETE CASCADE,
                               FOREIGN KEY (role_id) REFERENCES mst_role(id) ON DELETE CASCADE
);

CREATE TABLE mst_partner (
                             id VARCHAR(255) PRIMARY KEY,
                             location_name VARCHAR(255),
                             bank_name VARCHAR(100),
                             bank_account_name VARCHAR(255),
                             bank_account_number VARCHAR(50),
                             is_verified BOOLEAN NOT NULL DEFAULT FALSE,
                             FOREIGN KEY (id) REFERENCES mst_user(id) ON DELETE CASCADE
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
                          brand VARCHAR(100) NOT NULL,
                          plate_number VARCHAR(20) NOT NULL UNIQUE,
                          year INT NOT NULL,
                          machine_capacity VARCHAR(50) NOT NULL,
                          transmission_type VARCHAR(50) NOT NULL,
                          weekday_price_per_day NUMERIC(19, 2) NOT NULL,
                          weekend_price_per_day NUMERIC(19, 2) NOT NULL,
                          status VARCHAR(50) NOT NULL,
                          partner_id VARCHAR(255) NOT NULL,
                          version BIGINT,
                          FOREIGN KEY (partner_id) REFERENCES mst_user(id) ON DELETE CASCADE
);

CREATE TABLE trx_bike_usage_policy (
                                       bike_id VARCHAR(255) NOT NULL,
                                       usage_policy_id VARCHAR(255) NOT NULL,
                                       PRIMARY KEY (bike_id, usage_policy_id),
                                       FOREIGN KEY (bike_id) REFERENCES mst_bike(id) ON DELETE CASCADE,
                                       FOREIGN KEY (usage_policy_id) REFERENCES mst_usage_policy(id) ON DELETE CASCADE
);

CREATE TABLE mst_pickup_point (
                                  id VARCHAR(255) PRIMARY KEY,
                                  location_name VARCHAR(255) NOT NULL,
                                  address TEXT NOT NULL
);

CREATE TABLE trx_transaction (
                                 id VARCHAR(255) PRIMARY KEY,
                                 bike_id VARCHAR(255) NOT NULL,
                                 customer_id VARCHAR(255) NOT NULL,
                                 booking_date TIMESTAMP,
                                 start_date TIMESTAMP NOT NULL,
                                 end_date TIMESTAMP NOT NULL,
                                 base_cost NUMERIC(19, 2) NOT NULL,
                                 additional_costs NUMERIC(19, 2) NOT NULL,
                                 total_cost NUMERIC(19, 2) NOT NULL,
                                 booking_status VARCHAR(50) NOT NULL,
                                 payment_status VARCHAR(50) NOT NULL,
                                 payment_proof_url VARCHAR(255),
                                 FOREIGN KEY (bike_id) REFERENCES mst_bike(id),
                                 FOREIGN KEY (customer_id) REFERENCES mst_user(id)
);

CREATE TABLE trx_payment (
                             id VARCHAR(255) PRIMARY KEY,
                             order_id VARCHAR(255) NOT NULL UNIQUE,
                             status VARCHAR(50) NOT NULL,
                             payment_type VARCHAR(100),
                             amount NUMERIC(19, 2) NOT NULL,
                             va_number VARCHAR(100),
                             bank VARCHAR(100),
                             snap_url TEXT,
                             created_at TIMESTAMP NOT NULL,
                             updated_at TIMESTAMP,
                             transaction_id VARCHAR(255) NOT NULL UNIQUE,
                             FOREIGN KEY (transaction_id) REFERENCES trx_transaction(id) ON DELETE CASCADE
);

CREATE TABLE trx_payout (
                            id VARCHAR(255) PRIMARY KEY,
                            partner_id VARCHAR(255) NOT NULL,
                            amount NUMERIC(19, 2) NOT NULL,
                            status VARCHAR(50) NOT NULL,
                            requested_at TIMESTAMP NOT NULL,
                            processed_at TIMESTAMP,
                            bank_details_snapshot TEXT,
                            notes TEXT,
                            FOREIGN KEY (partner_id) REFERENCES mst_user(id) ON DELETE CASCADE
);

CREATE TABLE chat_messages (
                               id VARCHAR(255) PRIMARY KEY,
                               sender_id VARCHAR(255),
                               recipient_id VARCHAR(255),
                               content TEXT,
                               timestamp TIMESTAMP,
                               type VARCHAR(50),
                               FOREIGN KEY (sender_id) REFERENCES mst_user(id),
                               FOREIGN KEY (recipient_id) REFERENCES mst_user(id)
);

CREATE TABLE system_configuration (
                                      config_key VARCHAR(255) PRIMARY KEY,
                                      config_value VARCHAR(255)
);

INSERT INTO system_configuration (config_key, config_value) VALUES ('platform_fee_percentage', '0.10');

INSERT INTO mst_role (id, name) VALUES
                                    ('c1b31581-3f74-4533-851f-2b504c1c92a6', 'ADMIN'),
                                    ('4766b176-a3e9-4e43-8583-e19a6d451316', 'PARTNER'),
                                    ('81b68f68-1a5c-43a9-b141-959c5d7cc3da', 'CUSTOMER');

INSERT INTO mst_pickup_point (id, location_name, address) VALUES
                                                              ('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'Stasiun Malang Kota Baru', 'Jl. Trunojoyo, Kiduldalem, Kec. Klojen, Kota Malang'),
                                                              ('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a12', 'Alun-Alun Tugu Malang', 'Jl. Tugu, Kiduldalem, Kec. Klojen, Kota Malang'),
                                                              ('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a13', 'Universitas Brawijaya (Gerbang Veteran)', 'Jl. Veteran, Ketawanggede, Kec. Lowokwaru, Kota Malang'),
                                                              ('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a14', 'Mall Olympic Garden (MOG)', 'Jl. Kawi No.24, Kauman, Kec. Klojen, Kota Malang');

INSERT INTO mst_usage_policy (id, policy_name, description, is_permitted) VALUES
                                                                              ('b0eebc99-9c0b-4ef8-bb6d-6bb9bd380b11', 'Wajib SIM C', 'Penyewa wajib memiliki dan menunjukkan SIM C yang masih berlaku.', TRUE),
                                                                              ('b0eebc99-9c0b-4ef8-bb6d-6bb9bd380b12', 'Area Penggunaan Malang Raya', 'Motor hanya dapat digunakan di wilayah Malang, Batu, dan Kabupaten Malang.', TRUE),
                                                                              ('b0eebc99-9c0b-4ef8-bb6d-6bb9bd380b13', 'Dilarang Merokok Saat Berkendara', 'Menjaga kebersihan dan keamanan motor.', FALSE),
                                                                              ('b0eebc99-9c0b-4ef8-bb6d-6bb9bd380b14', 'Dilarang Untuk Balap Liar', 'Penggunaan motor untuk aktivitas ilegal akan dilaporkan ke pihak berwajib.', FALSE);