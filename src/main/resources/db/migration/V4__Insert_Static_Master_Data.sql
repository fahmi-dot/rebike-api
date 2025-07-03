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