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


INSERT INTO mst_usage_policy (id, policy_name, description, is_permitted)
SELECT CAST(uuid_generate_v4() AS VARCHAR), 'No Smoking', 'No smoking on the bike', FALSE
    WHERE NOT EXISTS (SELECT 1 FROM mst_usage_policy WHERE policy_name = 'No Smoking');

INSERT INTO mst_usage_policy (id, policy_name, description, is_permitted)
SELECT CAST(uuid_generate_v4() AS VARCHAR), 'Helmet Required', 'Helmet must be worn at all times', TRUE
    WHERE NOT EXISTS (SELECT 1 FROM mst_usage_policy WHERE policy_name = 'Helmet Required');

INSERT INTO mst_usage_policy (id, policy_name, description, is_permitted)
SELECT CAST(uuid_generate_v4() AS VARCHAR), 'Fuel Full Tank', 'Return with full tank', TRUE
    WHERE NOT EXISTS (SELECT 1 FROM mst_usage_policy WHERE policy_name = 'Fuel Full Tank');


INSERT INTO mst_pickup_point (id, location_name, address)
SELECT CAST(uuid_generate_v4() AS VARCHAR), 'Kantor Pusat Rebike', 'Jl. Raya Contoh No. 123, Kota Malang'
    WHERE NOT EXISTS (SELECT 1 FROM mst_pickup_point WHERE location_name = 'Kantor Pusat Rebike');

INSERT INTO mst_pickup_point (id, location_name, address)
SELECT CAST(uuid_generate_v4() AS VARCHAR), 'Bandara Abdul Rachman Saleh', 'Jl. Raya Bandara, Pakis, Malang'
    WHERE NOT EXISTS (SELECT 1 FROM mst_pickup_point WHERE location_name = 'Bandara Abdul Rachman Saleh');

INSERT INTO mst_pickup_point (id, location_name, address)
SELECT CAST(uuid_generate_v4() AS VARCHAR), 'Stasiun Malang Kota Baru', 'Jl. Trunojoyo No.10, Klojen, Malang'
    WHERE NOT EXISTS (SELECT 1 FROM mst_pickup_point WHERE location_name = 'Stasiun Malang Kota Baru');

INSERT INTO system_configuration(config_key, config_value)
SELECT 'platform_fee_percentage', '0.10' -- Mewakili 10%
    WHERE NOT EXISTS (SELECT 1 FROM system_configuration WHERE config_key = 'platform_fee_percentage');