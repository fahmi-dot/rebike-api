CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "postgis";

CREATE TABLE mst_role (
                          id VARCHAR(255) PRIMARY KEY,
                          name VARCHAR(255) NOT NULL
);

CREATE TABLE mst_user (
                          id VARCHAR(255) PRIMARY KEY,
                          first_name VARCHAR(255) NOT NULL,
                          last_name VARCHAR(255),
                          username VARCHAR(255) NOT NULL UNIQUE,
                          email VARCHAR(255) NOT NULL UNIQUE,
                          password VARCHAR(255) NOT NULL,
                          phone_number VARCHAR(255) NOT NULL,
                          photo_url VARCHAR(255),
                          created_at TIMESTAMP,
                          updated_at TIMESTAMP,
                          is_account_non_expired BOOLEAN,
                          is_account_non_locked BOOLEAN,
                          is_credentials_non_expired BOOLEAN,
                          is_enabled BOOLEAN,
                          is_email_verified BOOLEAN,
                          verification_otp VARCHAR(255),
                          otp_expiry_time TIMESTAMP,
                          reset_password_token VARCHAR(255),
                          reset_password_token_expiry TIMESTAMP,
                          fcm_token VARCHAR(255),
                          version BIGINT
);

CREATE TABLE mst_partner (
                             id VARCHAR(255) PRIMARY KEY REFERENCES mst_user(id),
                             location_name VARCHAR(255),
                             bank_name VARCHAR(255),
                             bank_account_name VARCHAR(255),
                             bank_account_number VARCHAR(255),
                             is_verified BOOLEAN NOT NULL,
                             location GEOGRAPHY(Point, 4326),
                             average_rating NUMERIC(2,1) DEFAULT 0.0,
                             review_count INT DEFAULT 0
);

CREATE TABLE mst_usage_policy (
                                  id VARCHAR(255) PRIMARY KEY,
                                  policy_name VARCHAR(255) NOT NULL,
                                  description TEXT,
                                  is_permitted BOOLEAN NOT NULL,
                                  partner_id VARCHAR(255) REFERENCES mst_user(id)
);

CREATE TABLE mst_pickup_point (
                                  id VARCHAR(255) PRIMARY KEY,
                                  location_name VARCHAR(255) NOT NULL,
                                  address TEXT NOT NULL,
                                  location GEOGRAPHY(Point, 4326),
                                  partner_id VARCHAR(255) REFERENCES mst_user(id)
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
                          weekday_price_per_day NUMERIC(19,2) NOT NULL,
                          weekend_price_per_day NUMERIC(19,2) NOT NULL,
                          status VARCHAR(255) NOT NULL,
                          partner_id VARCHAR(255) NOT NULL REFERENCES mst_user(id),
                          average_rating NUMERIC(2,1) DEFAULT 0.0,
                          review_count INT DEFAULT 0,
                          version BIGINT
);

CREATE TABLE trx_transaction (
                                 id VARCHAR(255) PRIMARY KEY,
                                 bike_id VARCHAR(255) NOT NULL REFERENCES mst_bike(id),
                                 customer_id VARCHAR(255) NOT NULL REFERENCES mst_user(id),
                                 pickup_location_point GEOGRAPHY(Point, 4326) NOT NULL,
                                 pickup_location_address TEXT NOT NULL,
                                 start_date TIMESTAMP NOT NULL,
                                 end_date TIMESTAMP NOT NULL,
                                 base_cost NUMERIC(19,2) NOT NULL,
                                 additional_costs NUMERIC(19,2) NOT NULL,
                                 total_cost NUMERIC(19,2) NOT NULL,
                                 booking_status VARCHAR(255) NOT NULL,
                                 payment_status VARCHAR(255) NOT NULL,
                                 booking_date TIMESTAMP,
                                 is_flagged_as_potential_fraud BOOLEAN,
                                 fraud_flag_reason VARCHAR(255),
                                 created_at TIMESTAMP NOT NULL,
                                 updated_at TIMESTAMP
);

CREATE TABLE trx_payment (
                             id VARCHAR(255) PRIMARY KEY,
                             order_id VARCHAR(255) NOT NULL UNIQUE,
                             amount NUMERIC(19,2) NOT NULL,
                             status VARCHAR(255) NOT NULL,
                             snap_url VARCHAR(255),
                             created_at TIMESTAMP NOT NULL,
                             updated_at TIMESTAMP,
                             transaction_id VARCHAR(255) NOT NULL REFERENCES trx_transaction(id)
);

CREATE TABLE trx_review (
                            id VARCHAR(255) PRIMARY KEY,
                            transaction_id VARCHAR(255) NOT NULL UNIQUE REFERENCES trx_transaction(id),
                            reviewer_id VARCHAR(255) NOT NULL REFERENCES mst_user(id),
                            partner_id VARCHAR(255) NOT NULL REFERENCES mst_user(id),
                            rating INT NOT NULL,
                            comment TEXT,
                            created_at TIMESTAMP NOT NULL
);

CREATE TABLE chat_messages (
                               id VARCHAR(255) PRIMARY KEY,
                               content TEXT,
                               timestamp TIMESTAMP,
                               type VARCHAR(255),
                               recipient_id VARCHAR(255) REFERENCES mst_user(id),
                               sender_id VARCHAR(255) REFERENCES mst_user(id)
);

CREATE TABLE system_configuration (
                                      config_key VARCHAR(255) PRIMARY KEY,
                                      config_value VARCHAR(255)
);

CREATE TABLE trx_payout (
                            id VARCHAR(255) PRIMARY KEY,
                            amount NUMERIC(19, 2) NOT NULL,
                            notes TEXT,
                            processed_at TIMESTAMP,
                            requested_at TIMESTAMP NOT NULL,
                            status VARCHAR(255) NOT NULL,
                            partner_id VARCHAR(255) NOT NULL REFERENCES mst_user(id)
);

CREATE TABLE trx_user_role (
                               user_id VARCHAR(255) NOT NULL REFERENCES mst_user(id),
                               role_id VARCHAR(255) NOT NULL REFERENCES mst_role(id),
                               PRIMARY KEY (user_id, role_id)
);

CREATE TABLE trx_bike_usage_policy (
                                       bike_id VARCHAR(255) NOT NULL REFERENCES mst_bike(id),
                                       usage_policy_id VARCHAR(255) NOT NULL REFERENCES mst_usage_policy(id),
                                       PRIMARY KEY (bike_id, usage_policy_id)
);


-- INSERT INTO mst_role (id, name) VALUES ('role-admin-uuid', 'ADMIN');
-- INSERT INTO mst_role (id, name) VALUES ('role-partner-uuid', 'PARTNER');
-- INSERT INTO mst_role (id, name) VALUES ('role-customer-uuid', 'CUSTOMER');
--
-- INSERT INTO mst_usage_policy (id, policy_name, description, is_permitted, partner_id) VALUES (uuid_generate_v4(), 'No Smoking', 'No smoking on the bike', false, NULL);
-- INSERT INTO mst_usage_policy (id, policy_name, description, is_permitted, partner_id) VALUES (uuid_generate_v4(), 'Helmet Required', 'Helmet must be worn at all times', true, NULL);
-- INSERT INTO mst_usage_policy (id, policy_name, description, is_permitted, partner_id) VALUES (uuid_generate_v4(), 'Fuel Full Tank', 'Return with full tank', true, NULL);
--
-- INSERT INTO mst_pickup_point (id, location_name, address, location, partner_id) VALUES (uuid_generate_v4(), 'Kantor Pusat Rebike', 'Jl. Raya Contoh No. 123, Kota Malang', ST_SetSRID(ST_MakePoint(112.6326, -7.9666), 4326), NULL);
-- INSERT INTO mst_pickup_point (id, location_name, address, location, partner_id) VALUES (uuid_generate_v4(), 'Bandara Abdul Rachman Saleh', 'Jl. Raya Bandara, Pakis, Malang', ST_SetSRID(ST_MakePoint(112.7145, -7.9262), 4326), NULL);
-- INSERT INTO mst_pickup_point (id, location_name, address, location, partner_id) VALUES (uuid_generate_v4(), 'Stasiun Malang Kota Baru', 'Jl. Trunojoyo No.10, Klojen, Malang', ST_SetSRID(ST_MakePoint(112.6332, -7.9772), 4326), NULL);
--
-- INSERT INTO mst_user (id, first_name, last_name, username, email, password, phone_number, photo_url, created_at, is_account_non_expired, is_account_non_locked, is_credentials_non_expired, is_enabled, is_email_verified, version) VALUES ('user-admin-uuid', 'Admin', 'Rebike', 'admin', 'admin@rebike.com', '$2a$10$t..5nAU.xO8zRzQx3xQy4.e6KxVyA4a9bAOWGARO5H6a/WugtS8C.', '081234567890', 'https://res.cloudinary.com/dpqk0grzl/image/upload/default-photo-profile_pqodkq.png', NOW(), true, true, true, true, true, 0);
-- INSERT INTO mst_user (id, first_name, last_name, username, email, password, phone_number, photo_url, created_at, is_account_non_expired, is_account_non_locked, is_credentials_non_expired, is_enabled, is_email_verified, version) VALUES ('user-partner-uuid', 'Mitra', 'Utama', 'partner', 'partner@rebike.com', '$2a$10$t..5nAU.xO8zRzQx3xQy4.e6KxVyA4a9bAOWGARO5H6a/WugtS8C.', '089876543210', 'https://res.cloudinary.com/dpqk0grzl/image/upload/default-photo-profile_pqodkq.png', NOW(), true, true, true, true, true, 0);
-- INSERT INTO mst_user (id, first_name, last_name, username, email, password, phone_number, photo_url, created_at, is_account_non_expired, is_account_non_locked, is_credentials_non_expired, is_enabled, is_email_verified, version) VALUES ('user-customer-uuid', 'Pelanggan', 'Setia', 'customer', 'customer@rebike.com', '$2a$10$t..5nAU.xO8zRzQx3xQy4.e6KxVyA4a9bAOWGARO5H6a/WugtS8C.', '081122334455', 'https://res.cloudinary.com/dpqk0grzl/image/upload/default-photo-profile_pqodkq.png', NOW(), true, true, true, true, true, 0);
--
-- INSERT INTO mst_partner (id, location_name, bank_name, bank_account_name, bank_account_number, is_verified, location, average_rating, review_count) VALUES ('user-partner-uuid', 'Rental Mitra Utama Stasiun', 'BCA', 'Mitra Utama', '1234567890', true, ST_SetSRID(ST_MakePoint(112.6332, -7.9772), 4326), 0.0, 0);
--
-- INSERT INTO trx_user_role (user_id, role_id) VALUES ('user-admin-uuid', 'role-admin-uuid');
-- INSERT INTO trx_user_role (user_id, role_id) VALUES ('user-partner-uuid', 'role-partner-uuid');
-- INSERT INTO trx_user_role (user_id, role_id) VALUES ('user-customer-uuid', 'role-customer-uuid');