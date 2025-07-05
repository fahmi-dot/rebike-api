CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

INSERT INTO mst_role (id, name) VALUES
    (CAST(uuid_generate_v4() AS VARCHAR), 'ADMIN')
    ON CONFLICT (name) DO NOTHING;

INSERT INTO mst_role (id, name) VALUES
    (CAST(uuid_generate_v4() AS VARCHAR), 'PARTNER')
    ON CONFLICT (name) DO NOTHING;

INSERT INTO mst_role (id, name) VALUES
    (CAST(uuid_generate_v4() AS VARCHAR), 'CUSTOMER')
    ON CONFLICT (name) DO NOTHING;

DO $$
DECLARE
admin_role_id VARCHAR;
    partner_role_id VARCHAR;
    customer_role_id VARCHAR;
    policy_no_smoking_id VARCHAR;
    policy_helmet_id VARCHAR;
    policy_fuel_id VARCHAR;
    mitra1_user_id VARCHAR;
    mitra2_user_id VARCHAR;
    customer1_user_id VARCHAR;
    customer2_user_id VARCHAR;
    customer3_user_id VARCHAR;
    all_policy_ids UUID[];
BEGIN
SELECT id INTO admin_role_id FROM mst_role WHERE name = 'ADMIN';
SELECT id INTO partner_role_id FROM mst_role WHERE name = 'PARTNER';
SELECT id INTO customer_role_id FROM mst_role WHERE name = 'CUSTOMER';

INSERT INTO mst_user (id, first_name, last_name, username, email, password, phone_number, photo_url, created_at, is_account_non_expired, is_account_non_locked, is_credentials_non_expired, is_enabled, is_email_verified)
SELECT CAST(uuid_generate_v4() AS VARCHAR), 'Admin', 'Rebike', 'admin', 'admin@example.com', '$2a$10$f361gH5tV.2sJ2x.gJ9n.e2c4N.m0Y.d9w.m0Y.d9w', '081234567890', 'https://res.cloudinary.com/dpqk0grzl/image/upload/default-photo-profile_pqodkq.png', NOW(), TRUE, TRUE, TRUE, TRUE, TRUE
    WHERE NOT EXISTS (SELECT 1 FROM mst_user WHERE email = 'admin@example.com');

INSERT INTO trx_user_role (user_id, role_id)
SELECT u.id, admin_role_id
FROM mst_user u WHERE u.email = 'admin@example.com'
    ON CONFLICT (user_id, role_id) DO NOTHING;

INSERT INTO mst_user (id, first_name, last_name, username, email, password, phone_number, photo_url, created_at, is_account_non_expired, is_account_non_locked, is_credentials_non_expired, is_enabled, is_email_verified)
SELECT CAST(uuid_generate_v4() AS VARCHAR), 'Mitra', 'Satu', 'mitra1', 'mitra1@example.com', '$2a$10$vY3P.Y9b.jK0L.m0N.e2c4N.m0Y.d9w.m0Y.d9w', '089876543210', 'https://res.cloudinary.com/dpqk0grzl/image/upload/default-photo-profile_pqodkq.png', NOW(), TRUE, TRUE, TRUE, TRUE, TRUE
    WHERE NOT EXISTS (SELECT 1 FROM mst_user WHERE email = 'mitra1@example.com');

INSERT INTO trx_user_role (user_id, role_id)
SELECT u.id, partner_role_id
FROM mst_user u WHERE u.email = 'mitra1@example.com'
    ON CONFLICT (user_id, role_id) DO NOTHING;

INSERT INTO mst_partner (id, location_name, bank_account_name, bank_account_number, bank_name, is_verified)
SELECT u.id, 'Rental Barokah Jaya', 'Mitra Satu', '1234567890', 'BCA', TRUE
FROM mst_user u WHERE u.email = 'mitra1@example.com'
    ON CONFLICT (id) DO NOTHING;

INSERT INTO mst_user (id, first_name, last_name, username, email, password, phone_number, photo_url, created_at, is_account_non_expired, is_account_non_locked, is_credentials_non_expired, is_enabled, is_email_verified)
SELECT CAST(uuid_generate_v4() AS VARCHAR), 'Imam', 'Baehaqi', 'iambaehaqi', 'mitra2@example.com', '$2a$10$xW5Q.Y9b.jK0L.m0N.e2c4N.m0Y.d9w.m0Y.d9w', '081222333444', 'https://res.cloudinary.com/dpqk0grzl/image/upload/default-photo-profile_pqodkq.png', NOW(), TRUE, TRUE, TRUE, TRUE, TRUE
    WHERE NOT EXISTS (SELECT 1 FROM mst_user WHERE email = 'mitra2@example.com');

INSERT INTO trx_user_role (user_id, role_id)
SELECT u.id, partner_role_id
FROM mst_user u WHERE u.email = 'mitra2@example.com'
    ON CONFLICT (user_id, role_id) DO NOTHING;

INSERT INTO mst_partner (id, location_name, bank_account_name, bank_account_number, bank_name, is_verified)
SELECT u.id, 'Baehaqi Motor', 'Imam Baehaqi', '0987654321', 'Mandiri', TRUE
FROM mst_user u WHERE u.email = 'mitra2@example.com'
    ON CONFLICT (id) DO NOTHING;

INSERT INTO mst_user (id, first_name, last_name, username, email, password, phone_number, photo_url, created_at, is_account_non_expired, is_account_non_locked, is_credentials_non_expired, is_enabled, is_email_verified)
SELECT CAST(uuid_generate_v4() AS VARCHAR), 'Budi', 'Santoso', 'budi', 'customer1@example.com', '$2a$10$rT6P.Y9b.jK0L.m0N.e2c4N.m0Y.d9w.m0Y.d9w', '085611112222', 'https://res.cloudinary.com/dpqk0grzl/image/upload/default-photo-profile_pqodkq.png', NOW(), TRUE, TRUE, TRUE, TRUE, TRUE
    WHERE NOT EXISTS (SELECT 1 FROM mst_user WHERE email = 'customer1@example.com');

INSERT INTO trx_user_role (user_id, role_id)
SELECT u.id, customer_role_id
FROM mst_user u WHERE u.email = 'customer1@example.com'
    ON CONFLICT (user_id, role_id) DO NOTHING;

INSERT INTO mst_user (id, first_name, last_name, username, email, password, phone_number, photo_url, created_at, is_account_non_expired, is_account_non_locked, is_credentials_non_expired, is_enabled, is_email_verified)
SELECT CAST(uuid_generate_v4() AS VARCHAR), 'Citra', 'Lestari', 'citra', 'customer2@example.com', '$2a$10$uV7P.Y9b.jK0L.m0N.e2c4N.m0Y.d9w.m0Y.d9w', '085733334444', 'https://res.cloudinary.com/dpqk0grzl/image/upload/default-photo-profile_pqodkq.png', NOW(), TRUE, TRUE, TRUE, TRUE, TRUE
    WHERE NOT EXISTS (SELECT 1 FROM mst_user WHERE email = 'customer2@example.com');

INSERT INTO trx_user_role (user_id, role_id)
SELECT u.id, customer_role_id
FROM mst_user u WHERE u.email = 'customer2@example.com'
    ON CONFLICT (user_id, role_id) DO NOTHING;

INSERT INTO mst_user (id, first_name, last_name, username, email, password, phone_number, photo_url, created_at, is_account_non_expired, is_account_non_locked, is_credentials_non_expired, is_enabled, is_email_verified)
SELECT CAST(uuid_generate_v4() AS VARCHAR), 'Dewi', 'Anggraini', 'dewi', 'customer3@example.com', '$2a$10$wX8Q.Y9b.jK0L.m0N.e2c4N.m0Y.d9w.m0Y.d9w', '081355556666', 'https://res.cloudinary.com/dpqk0grzl/image/upload/default-photo-profile_pqodkq.png', NOW(), TRUE, TRUE, TRUE, TRUE, TRUE
    WHERE NOT EXISTS (SELECT 1 FROM mst_user WHERE email = 'customer3@example.com');

INSERT INTO trx_user_role (user_id, role_id)
SELECT u.id, customer_role_id
FROM mst_user u WHERE u.email = 'customer3@example.com'
    ON CONFLICT (user_id, role_id) DO NOTHING;


INSERT INTO mst_usage_policy (id, policy_name, description, is_permitted)
SELECT CAST(uuid_generate_v4() AS VARCHAR), 'No Smoking', 'No smoking on the bike', FALSE
    WHERE NOT EXISTS (SELECT 1 FROM mst_usage_policy WHERE policy_name = 'No Smoking');

INSERT INTO mst_usage_policy (id, policy_name, description, is_permitted)
SELECT CAST(uuid_generate_v4() AS VARCHAR), 'Helmet Required', 'Helmet must be worn at all times', TRUE
    WHERE NOT EXISTS (SELECT 1 FROM mst_usage_policy WHERE policy_name = 'Helmet Required');

INSERT INTO mst_usage_policy (id, policy_name, description, is_permitted)
SELECT CAST(uuid_generate_v4() AS VARCHAR), 'Fuel Full Tank', 'Return with full tank', TRUE
    WHERE NOT EXISTS (SELECT 1 FROM mst_usage_policy WHERE policy_name = 'Fuel Full Tank');

SELECT id INTO policy_no_smoking_id FROM mst_usage_policy WHERE policy_name = 'No Smoking';
SELECT id INTO policy_helmet_id FROM mst_usage_policy WHERE policy_name = 'Helmet Required';
SELECT id INTO policy_fuel_id FROM mst_usage_policy WHERE policy_name = 'Fuel Full Tank';

SELECT ARRAY_AGG(id) FROM mst_usage_policy INTO all_policy_ids;

INSERT INTO mst_pickup_point (id, location_name, address)
SELECT CAST(uuid_generate_v4() AS VARCHAR), 'Kantor Pusat Rebike', 'Jl. Raya Contoh No. 123, Kota Malang'
    WHERE NOT EXISTS (SELECT 1 FROM mst_pickup_point WHERE location_name = 'Kantor Pusat Rebike');

INSERT INTO mst_pickup_point (id, location_name, address)
SELECT CAST(uuid_generate_v4() AS VARCHAR), 'Bandara Abdul Rachman Saleh', 'Jl. Raya Bandara, Pakis, Malang'
    WHERE NOT EXISTS (SELECT 1 FROM mst_pickup_point WHERE location_name = 'Bandara Abdul Rachman Saleh');

INSERT INTO mst_pickup_point (id, location_name, address)
SELECT CAST(uuid_generate_v4() AS VARCHAR), 'Stasiun Malang Kota Baru', 'Jl. Trunojoyo No.10, Klojen, Malang'
    WHERE NOT EXISTS (SELECT 1 FROM mst_pickup_point WHERE location_name = 'Stasiun Malang Kota Baru');

INSERT INTO mst_pickup_point (id, location_name, address)
SELECT CAST(uuid_generate_v4() AS VARCHAR), 'Terminal Arjosari', 'Jl. Raya Arjosari No.1, Malang'
    WHERE NOT EXISTS (SELECT 1 FROM mst_pickup_point WHERE location_name = 'Terminal Arjosari');

INSERT INTO mst_pickup_point (id, location_name, address)
SELECT CAST(uuid_generate_v4() AS VARCHAR), 'Universitas Brawijaya', 'Jl. Veteran, Malang'
    WHERE NOT EXISTS (SELECT 1 FROM mst_pickup_point WHERE location_name = 'Universitas Brawijaya');

DECLARE
mitra1_bike_id VARCHAR;
        mitra2_bike_id_nmax VARCHAR;
        mitra2_bike_id_pcx VARCHAR;
BEGIN
SELECT id INTO mitra1_user_id FROM mst_user WHERE email = 'mitra1@example.com';
SELECT id INTO mitra2_user_id FROM mst_user WHERE email = 'mitra2@example.com';

INSERT INTO mst_bike (id, partner_id, name, brand, plate_number, year, machine_capacity, transmission_type, weekday_price_per_day, weekend_price_per_day, status, photo_url)
SELECT CAST(uuid_generate_v4() AS VARCHAR), mitra1_user_id, 'Honda Vario 125 CBS', 'Honda', 'N 1234 ABC', 2022, '125cc', 'AUTOMATIC', 70000, 85000, 'AVAILABLE', 'https://i.ibb.co/6y4Yc6Z/honda-vario-125.png'
    WHERE NOT EXISTS (SELECT 1 FROM mst_bike WHERE plate_number = 'N 1234 ABC');

SELECT id INTO mitra1_bike_id FROM mst_bike WHERE plate_number = 'N 1234 ABC';
INSERT INTO trx_bike_usage_policy (bike_id, usage_policy_id)
SELECT mitra1_bike_id, unnest(all_policy_ids)
    ON CONFLICT (bike_id, usage_policy_id) DO NOTHING;

INSERT INTO mst_bike (id, partner_id, name, brand, plate_number, year, machine_capacity, transmission_type, weekday_price_per_day, weekend_price_per_day, status, photo_url)
SELECT CAST(uuid_generate_v4() AS VARCHAR), mitra1_user_id, 'Honda Scoopy Stylish', 'Honda', 'N 5678 DEF', 2023, '110cc', 'AUTOMATIC', 75000, 90000, 'AVAILABLE', 'https://i.ibb.co/3sY3jYx/honda-scoopy.png'
    WHERE NOT EXISTS (SELECT 1 FROM mst_bike WHERE plate_number = 'N 5678 DEF');

SELECT id INTO mitra1_bike_id FROM mst_bike WHERE plate_number = 'N 5678 DEF';
INSERT INTO trx_bike_usage_policy (bike_id, usage_policy_id)
SELECT mitra1_bike_id, unnest(all_policy_ids)
    ON CONFLICT (bike_id, usage_policy_id) DO NOTHING;

INSERT INTO mst_bike (id, partner_id, name, brand, plate_number, year, machine_capacity, transmission_type, weekday_price_per_day, weekend_price_per_day, status, photo_url)
SELECT CAST(uuid_generate_v4() AS VARCHAR), mitra2_user_id, 'Yamaha NMAX Connected', 'Yamaha', 'N 9101 GHI', 2022, '155cc', 'AUTOMATIC', 120000, 150000, 'AVAILABLE', 'https://i.ibb.co/WcWzWB9/yamaha-nmax.png'
    WHERE NOT EXISTS (SELECT 1 FROM mst_bike WHERE plate_number = 'N 9101 GHI');

SELECT id INTO mitra2_bike_id_nmax FROM mst_bike WHERE plate_number = 'N 9101 GHI';
INSERT INTO trx_bike_usage_policy (bike_id, usage_policy_id)
SELECT mitra2_bike_id_nmax, unnest(all_policy_ids)
    ON CONFLICT (bike_id, usage_policy_id) DO NOTHING;

INSERT INTO mst_bike (id, partner_id, name, brand, plate_number, year, machine_capacity, transmission_type, weekday_price_per_day, weekend_price_per_day, status, photo_url)
SELECT CAST(uuid_generate_v4() AS VARCHAR), mitra2_user_id, 'Honda PCX 160 ABS', 'Honda', 'N 1121 JKL', 2023, '160cc', 'AUTOMATIC', 130000, 160000, 'RENTED', 'https://i.ibb.co/QjgpT3M/honda-pcx-160.png'
    WHERE NOT EXISTS (SELECT 1 FROM mst_bike WHERE plate_number = 'N 1121 JKL');

SELECT id INTO mitra2_bike_id_pcx FROM mst_bike WHERE plate_number = 'N 1121 JKL';
INSERT INTO trx_bike_usage_policy (bike_id, usage_policy_id)
SELECT mitra2_bike_id_pcx, unnest(all_policy_ids)
    ON CONFLICT (bike_id, usage_policy_id) DO NOTHING;
END;
END $$;