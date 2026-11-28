-- ============================================================================
-- Seed Data Awal: Warkop Agam Medan — Cafe Management & POS
-- Seluruh nama kategori dan 61 menu mengikuti katalog referensi PRD v1.1
-- ============================================================================

BEGIN;

-- ============================================================================
-- 1. cafe_settings
-- ============================================================================
INSERT INTO cafe_settings (id, cafe_name, address, phone, receipt_footer) VALUES
(1, 'Warkop Agam Medan', 'Jl. H. Misbah No. 14, Medan Maimun, Kota Medan', '061-4521889',
 'Terima kasih telah berkunjung ke Warkop Agam Medan! Selamat menikmati hidangan.');

-- ============================================================================
-- 2. users (10 baris: akun demo admin/admin123, kasir/kasir123, + staf)
-- Hash menggunakan format salted SHA-256 sesuai com.cafe.util.PasswordUtil
-- ============================================================================
INSERT INTO users (id, full_name, username, password_hash, role, is_active, created_at) VALUES
(1,  'Administrator Utama',   'admin',    'QtP2rlSnFapXiSRdjDEyiw==:nzUh2cZ3/X6xSSvIFqpcHSgg/Iv7gtwvv9qc8a8asBs=', 'ADMIN', TRUE,  CURRENT_TIMESTAMP - INTERVAL '30 days'),
(2,  'Muhammad Izyan',        'izyan',    'JyWC7GFvOAxoeKqS6EIZ3g==:sd8UYcPqdj8FLGWcJD++pQ2ivxdHZxWQoOk5Haa90K0=', 'ADMIN', TRUE,  CURRENT_TIMESTAMP - INTERVAL '25 days'),
(3,  'Kasir Demo',            'kasir',    'iFjMPdIilXzG3hPA7sOBug==:8DJg1gT6AHVCHXgDUH/FrljnADsU2iJl/D3CqjJKTFQ=', 'KASIR', TRUE,  CURRENT_TIMESTAMP - INTERVAL '25 days'),
(4,  'Rizky Pratama',         'kasir1',   'klVsg2DlsOuyUf7Zr/mj3g==:StvA6b64Mhk16mhl4PRoQOi+KSZ52f92ZP6CLc8NIec=', 'KASIR', TRUE,  CURRENT_TIMESTAMP - INTERVAL '20 days'),
(5,  'Nadia Putri',           'kasir2',   'J0hQteQIDUWm/QvKCR87xA==:++FK1YZ7XMitDAfKB0jHeNxq9yvZm2KjovROdDrARaQ=', 'KASIR', TRUE,  CURRENT_TIMESTAMP - INTERVAL '18 days'),
(6,  'Fajar Ramadhan',        'kasir3',   'o1g01J7cGXXrTIzs0kklwQ==:/q9uG4b7pdDx/H9kR8GxJTSpGPQI7gQTLdwbr9FQXEQ=', 'KASIR', TRUE,  CURRENT_TIMESTAMP - INTERVAL '15 days'),
(7,  'Siti Rahma',            'kasir4',   'aKhcDP7mpJeVkOhrR8Gdzg==:lfqdqnNWOdPj553go+QySv3CONo6WefuyIwJ2D6BJYo=', 'KASIR', TRUE,  CURRENT_TIMESTAMP - INTERVAL '12 days'),
(8,  'Andi Gunawan',          'kasir5',   'bi6aO6kmTOjqAcQFKO83Mg==:XrqRd+/31UoIYRENLEOY3uAbOWmnk5jT4yJLXtHBO0Q=', 'KASIR', TRUE,  CURRENT_TIMESTAMP - INTERVAL '10 days'),
(9,  'Dewi Kartika',          'kasir6',   '3+Qg51qh/sqrPp6Am/SJIg==:NV/VrsrKDSmAuvkil85r8Q27poEV+R/zQ2DsCOzsApQ=', 'KASIR', TRUE,  CURRENT_TIMESTAMP - INTERVAL '7 days'),
(10, 'Akun Kasir Nonaktif',   'nonaktif', 'LQYWFVfVkWChxG8I++yqyA==:gV91ogLi0zgX9Z+Haf7oXyksu9nZKHofyMoprVkJiy8=', 'KASIR', FALSE, CURRENT_TIMESTAMP - INTERVAL '5 days');

-- ============================================================================
-- 3. categories (4 kategori resmi katalog Warkop Agam)
-- ============================================================================
INSERT INTO categories (id, name, description) VALUES
(1, 'Kopi, TST & Racikan Susu',      'Aneka racikan kopi khas Medan, TST, dan minuman susu hangat maupun dingin.'),
(2, 'Es Segar, Teh & Aneka Jus',     'Minuman teh racikan, minuman bersoda/energi, serta aneka jus buah dan sayur segar.'),
(3, 'Mie, Nasi & Lauk Berat',        'Hidangan mie spesial Warkop Agam, nasi goreng, dan aneka lauk berat.'),
(4, 'Roti Cane, Martabak & Camilan', 'Roti cane, martabak khas warkop, pisang coklat, dan gorengan camilan.');

-- ============================================================================
-- 4. products (61 menu lengkap sesuai katalog referensi PRD 3.2.1)
-- ============================================================================
-- Kategori 1: Kopi, TST & Racikan Susu (11 menu)
INSERT INTO products (id, category_id, name, description, price, stock, min_stock, is_available) VALUES
(1,  1, 'Kopi Sanger',              'Kopi saring khas Aceh-Medan dengan susu kental manis seimbang.',      13000.00, 60, 10, TRUE),
(2,  1, 'Kopi Susu',                'Kopi tubruk racikan warkop dipadukan susu kental manis.',            12000.00, 55, 10, TRUE),
(3,  1, 'Kopi Hitam',               'Kopi hitam pekat khas Sidikalang/Aceh tanpa susu.',                  9000.00, 70, 10, TRUE),
(4,  1, 'TST (Teh Susu Telur)',     'Teh pekat kocok telur kampung/ayam dengan susu dan jeruk nipis.',   18000.00, 35,  8, TRUE),
(5,  1, 'Kopi Kocok Telur',         'Kopi panas kocok telur penambah stamina khas warkop Medan.',        20000.00, 30,  8, TRUE),
(6,  1, 'Matcha Chocolatos',        'Perpaduan bubuk matcha creamy dan coklat Chocolatos.',              15000.00, 40,  8, TRUE),
(7,  1, 'Cappucino',                'Minuman kopi cappucino berbusa lembut tersedia panas atau dingin.', 14000.00, 45, 10, TRUE),
(8,  1, 'Chocolatos',               'Minuman coklat kental Chocolatos hangat atau dingin.',              12000.00, 50, 10, TRUE),
(9,  1, 'Susu Putih & Susu Coklat', 'Minuman susu kental manis putih atau coklat.',                      10000.00, 50, 10, TRUE),
(10, 1, 'Bang - Bang Drink',        'Minuman coklat karamel wafer Bang-Bang ala warkop.',                15000.00,  7, 10, TRUE),
(11, 1, 'Wedang Jahe Sereh',        'Minuman hangat jahe geprek, sereh, dan gula aren.',                 12000.00, 32,  8, TRUE);

-- Kategori 2: Es Segar, Teh & Aneka Jus (30 menu)
INSERT INTO products (id, category_id, name, description, price, stock, min_stock, is_available) VALUES
(12, 2, 'Teh Tarik',                'Teh susu tarik berbuih lembut khas Medan.',                         13000.00, 50, 10, TRUE),
(13, 2, 'Soda Badak',               'Minuman soda sarsaparilla legendaris khas Pematangsiantar.',        14000.00, 36,  8, TRUE),
(14, 2, 'Milo',                     'Minuman coklat malt Milo hangat atau dingin.',                      14000.00, 48, 10, TRUE),
(15, 2, 'Thai Tea Susu',            'Teh Thailand aromatik berpadu susu evaporasi dan kental manis.',    15000.00, 40,  8, TRUE),
(16, 2, 'Green Tea Latte',          'Minuman teh hijau susu creamy khas Thai green tea.',                16000.00, 38,  8, TRUE),
(17, 2, 'Teh Hijau',                'Seduhan teh hijau segar hangat atau dingin.',                       10000.00, 45,  8, TRUE),
(18, 2, 'Teh Manis & Teh Tawar',    'Teh melati klasik manis atau tawar, panas maupun es.',               6000.00, 90, 15, TRUE),
(19, 2, 'Lemon & Lemon Tea',        'Perasan lemon segar atau lemon tea menyegarkan.',                   12000.00, 42, 10, TRUE),
(20, 2, 'Jeruk Peras',              'Jeruk manis peras asli tanpa pemanis buatan.',                      12000.00, 40, 10, TRUE),
(21, 2, 'Nutrisari Jeruk',          'Minuman jeruk instan Nutrisari dingin segar.',                       8000.00, 60, 10, TRUE),
(22, 2, 'Kukubima',                 'Minuman energi Kukubima dingin.',                                    8000.00, 45, 10, TRUE),
(23, 2, 'Kukubima Susu',            'Racikan Kukubima dingin dengan susu kental manis.',                 12000.00, 40, 10, TRUE),
(24, 2, 'Extra Joss',               'Minuman energi Extra Joss dingin.',                                  8000.00, 45, 10, TRUE),
(25, 2, 'Extra Joss Susu',          'Racikan Extra Joss dengan susu kental manis dingin.',               12000.00, 42, 10, TRUE),
(26, 2, 'Amoz & Es Kosong',         'Air mineral Amoz atau gelas es batu kosong.',                        5000.00, 80, 15, TRUE),
(27, 2, 'Jus Martabe',              'Jus markisa terong belanda khas Sumatera Utara.',                   16000.00,  6, 10, TRUE),
(28, 2, 'Jus Markisah',             'Jus buah markisa Medan segar asam manis.',                          15000.00, 25,  8, TRUE),
(29, 2, 'Jus Guava',                'Jus jambu biji merah segar kental.',                                14000.00, 28,  8, TRUE),
(30, 2, 'Jus Terong Belanda',       'Jus terong belanda khas Medan kaya vitamin.',                       15000.00, 26,  8, TRUE),
(31, 2, 'Jus Alpukat',              'Jus alpukat mentega lembut dengan susu coklat.',                    16000.00, 30,  8, TRUE),
(32, 2, 'Jus Mangga',               'Jus mangga harum manis segar.',                                     15000.00, 28,  8, TRUE),
(33, 2, 'Jus Jeruk',                'Jus jeruk manis peras dingin.',                                     14000.00, 30,  8, TRUE),
(34, 2, 'Jus Sirsak',               'Jus sirsak segar asam manis menyegarkan.',                          14000.00, 24,  8, TRUE),
(35, 2, 'Jus Belimbing',            'Jus buah belimbing segar dingin.',                                  14000.00, 22,  8, TRUE),
(36, 2, 'Jus Naga',                 'Jus buah naga merah segar.',                                        15000.00, 25,  8, TRUE),
(37, 2, 'Jus Semangka',             'Jus semangka merah manis tanpa biji.',                              13000.00, 28,  8, TRUE),
(38, 2, 'Jus Timun & Timun Serut',  'Jus timun atau es timun serut jeruk nipis.',                        12000.00, 30,  8, TRUE),
(39, 2, 'Jus Wortel',               'Jus wortel segar bernutrisi.',                                      13000.00, 24,  8, TRUE),
(40, 2, 'Jus Wortel + Jeruk',       'Kombinasi jus wortel dan jeruk peras segar.',                       15000.00, 22,  8, TRUE),
(41, 2, 'Jus Sawi + Nenas',         'Jus sehat sawi hijau dipadukan nanas manis.',                       15000.00, 20,  8, TRUE);

-- Kategori 3: Mie, Nasi & Lauk Berat (15 menu)
INSERT INTO products (id, category_id, name, description, price, stock, min_stock, is_available) VALUES
(42, 3, 'Indomie Bangladesh',       'Indomie nyemek racikan bumbu rempah Aceh-Medan dan telur.',         18000.00, 50, 12, TRUE),
(43, 3, 'Mie Aceh',                 'Mie kuning tebal masak rempah kari khas Aceh.',                     22000.00, 35,  8, TRUE),
(44, 3, 'Nasi Goreng',              'Nasi goreng bumbu warkop lengkap dengan telur dan kerupuk.',        20000.00, 40, 10, TRUE),
(45, 3, 'Indomie Goreng & Bumbu Aceh', 'Indomie goreng klasik atau tumis bumbu Aceh.',                   15000.00, 55, 12, TRUE),
(46, 3, 'Indomie Kuah',             'Indomie kuah hangat dengan sawi dan telur.',                        14000.00, 55, 12, TRUE),
(47, 3, 'Ifumie',                   'Mie kering renyah disiram kuah kental sayuran dan ayam/seafood.',   24000.00, 25,  8, TRUE),
(48, 3, 'Miehun (Bihun)',           'Bihun goreng atau kuah racikan bumbu Medan.',                       18000.00, 30,  8, TRUE),
(49, 3, 'Mie Tiaw Goreng',          'Kwetiau goreng kecap khas Medan dengan tauge dan sawi.',            20000.00, 28,  8, TRUE),
(50, 3, 'Ayam Penyet',              'Ayam goreng ungkep penyet dengan sambal terasi dan lalapan.',       22000.00, 25,  8, TRUE),
(51, 3, 'Nasi Ayam Penyet',         'Paket lengkap nasi putih, ayam penyet, tahu tempe, dan sambal.',    26000.00, 25,  8, TRUE),
(52, 3, 'Ikan Lele Goreng',         'Ikan lele goreng garing disajikan dengan sambal pecak/terasi.',     20000.00,  5,  8, TRUE),
(53, 3, 'Udang & Cumi Goreng',      'Olahan udang atau cumi goreng tepung/bumbu gurih.',                 28000.00, 18,  6, TRUE),
(54, 3, 'Tumis Kangkung',           'Tumis kangkung bawang putih dan terasi hangat.',                    14000.00, 22,  6, TRUE),
(55, 3, 'Nasi Putih & Aneka Telur', 'Nasi putih hangat dengan pilihan telur dadar/ceplok/balado.',       12000.00, 50, 10, TRUE),
(56, 3, 'Puding Telur',             'Telur setengah matang ala warkop dengan kecap asin dan merica.',    12000.00, 40, 10, TRUE);

-- Kategori 4: Roti Cane, Martabak & Camilan (5 menu)
INSERT INTO products (id, category_id, name, description, price, stock, min_stock, is_available) VALUES
(57, 4, 'Roti Cane',                'Roti cane panggang renyah dengan kuah kari atau topping manis.',    14000.00, 36,  8, TRUE),
(58, 4, 'Martabak Telur & Mami',    'Martabak telur atau martabak mie khas warkop Medan.',               18000.00, 30,  8, TRUE),
(59, 4, 'Piscok (Pisang Coklat)',   'Pisang coklat goreng renyah isi coklat lumer.',                     12000.00, 35,  8, TRUE),
(60, 4, 'Mix Platter & Gorengan',   'Aneka camilan gorengan, kentang, sosis, dan nugget.',               20000.00, 28,  8, TRUE),
(61, 4, 'Tempe & Tahu Goreng',      'Tempe dan tahu goreng hangat dengan cabe rawit dan kecap.',         10000.00, 40, 10, TRUE);

-- ============================================================================
-- 5. suppliers (10 pemasok)
-- ============================================================================
INSERT INTO suppliers (id, name, phone, address) VALUES
(1,  'Toko Kopi Sidikalang Jaya',      '081260112233', 'Jl. Sutomo No. 45, Medan Timur'),
(2,  'Agen Susu & Gula Medan Makmur',  '081370223344', 'Jl. Krakatau No. 112, Medan Perjuangan'),
(3,  'Distributor Mie & Sembako Deli', '081161334455', 'Jl. KL Yos Sudarso Km 6, Medan Deli'),
(4,  'Pasar Induk Sayur & Buah Brayan','082165445566', 'Jl. Pertempuran No. 88, Pulo Brayan'),
(5,  'Pemasok Ayam & Ikan Segar Marelan','085270556677','Jl. Marelan Raya Pasar 2, Medan Marelan'),
(6,  'Agen Es Kristal Nusantara',      '081264667788', 'Jl. Sisingamangaraja No. 210, Medan Amplas'),
(7,  'Distributor Teh & Sirup Sumatera','081362778899','Jl. Gatot Subroto No. 95, Medan Petisah'),
(8,  'Toko Roti & Bahan Kue Iskandar', '081265889900', 'Jl. Iskandar Muda No. 54, Medan Baru'),
(9,  'Pemasok Telur Ayam Ras Binjai',  '085361990011', 'Jl. Soekarno Hatta Km 18, Binjai Timur'),
(10, 'Agen Minyak & Bumbu Dapur Polonia','081160001122','Jl. Monginsidi No. 19, Medan Polonia');

-- ============================================================================
-- 6. product_option_groups & product_option_values
-- Konfigurasi pilihan panas/dingin, tingkat manis, pedas, cara masak, & topping
-- ============================================================================
INSERT INTO product_option_groups (id, product_id, group_name, selection_type, is_required, min_select, max_select) VALUES
(1,  1,  'Penyajian',       'SINGLE',   TRUE,  1, 1),
(2,  1,  'Tingkat Manis',   'SINGLE',   FALSE, 0, 1),
(3,  2,  'Penyajian',       'SINGLE',   TRUE,  1, 1),
(4,  3,  'Penyajian',       'SINGLE',   TRUE,  1, 1),
(5,  4,  'Tambahan',        'MULTIPLE', FALSE, 0, 2),
(6,  12, 'Penyajian',       'SINGLE',   TRUE,  1, 1),
(7,  18, 'Varian Teh',      'SINGLE',   TRUE,  1, 1),
(8,  18, 'Penyajian',       'SINGLE',   TRUE,  1, 1),
(9,  42, 'Tingkat Pedas',   'SINGLE',   TRUE,  1, 1),
(10, 42, 'Topping Tambahan','MULTIPLE', FALSE, 0, 3),
(11, 43, 'Cara Masak',      'SINGLE',   TRUE,  1, 1),
(12, 43, 'Tingkat Pedas',   'SINGLE',   TRUE,  1, 1),
(13, 44, 'Tingkat Pedas',   'SINGLE',   TRUE,  1, 1),
(14, 44, 'Tambahan Lauk',   'MULTIPLE', FALSE, 0, 2),
(15, 57, 'Topping Cane',    'MULTIPLE', FALSE, 0, 3);

INSERT INTO product_option_values (id, group_id, option_name, additional_price, is_active) VALUES
-- Group 1: Kopi Sanger - Penyajian
(1,  1,  'Panas',             0.00,    TRUE),
(2,  1,  'Dingin (Es)',       2000.00, TRUE),
-- Group 2: Kopi Sanger - Tingkat Manis
(3,  2,  'Normal',            0.00,    TRUE),
(4,  2,  'Less Sugar',        0.00,    TRUE),
(5,  2,  'Extra Manis',       0.00,    TRUE),
-- Group 3: Kopi Susu - Penyajian
(6,  3,  'Panas',             0.00,    TRUE),
(7,  3,  'Dingin (Es)',       2000.00, TRUE),
-- Group 4: Kopi Hitam - Penyajian
(8,  4,  'Panas',             0.00,    TRUE),
(9,  4,  'Dingin (Es)',       2000.00, TRUE),
-- Group 5: TST - Tambahan
(10, 5,  'Extra Telur',       4000.00, TRUE),
(11, 5,  'Extra Susu',        2000.00, TRUE),
-- Group 6: Teh Tarik - Penyajian
(12, 6,  'Panas',             0.00,    TRUE),
(13, 6,  'Dingin (Es)',       2000.00, TRUE),
-- Group 7: Teh Manis & Tawar - Varian
(14, 7,  'Teh Manis',         0.00,    TRUE),
(15, 7,  'Teh Tawar',         0.00,    TRUE),
-- Group 8: Teh Manis & Tawar - Penyajian
(16, 8,  'Panas',             0.00,    TRUE),
(17, 8,  'Dingin (Es)',       1000.00, TRUE),
-- Group 9: Indomie Bangladesh - Tingkat Pedas
(18, 9,  'Tidak Pedas',       0.00,    TRUE),
(19, 9,  'Pedas Sedang',      0.00,    TRUE),
(20, 9,  'Pedas Mantap',      0.00,    TRUE),
-- Group 10: Indomie Bangladesh - Topping
(21, 10, 'Telur Mata Sapi',   4000.00, TRUE),
(22, 10, 'Telur Orak Arik',   4000.00, TRUE),
(23, 10, 'Keju Parut',        4000.00, TRUE),
(24, 10, 'Sosis Iris',        5000.00, TRUE),
-- Group 11: Mie Aceh - Cara Masak
(25, 11, 'Goreng',            0.00,    TRUE),
(26, 11, 'Tumis (Nyemek)',    0.00,    TRUE),
(27, 11, 'Kuah',              0.00,    TRUE),
-- Group 12: Mie Aceh - Tingkat Pedas
(28, 12, 'Sedang',            0.00,    TRUE),
(29, 12, 'Pedas',             0.00,    TRUE),
(30, 12, 'Ekstra Pedas',      0.00,    TRUE),
-- Group 13: Nasi Goreng - Tingkat Pedas
(31, 13, 'Tidak Pedas',       0.00,    TRUE),
(32, 13, 'Sedang',            0.00,    TRUE),
(33, 13, 'Pedas',             0.00,    TRUE),
-- Group 14: Nasi Goreng - Tambahan Lauk
(34, 14, 'Telur Dadar',       5000.00, TRUE),
(35, 14, 'Ayam Suwir',        7000.00, TRUE),
-- Group 15: Roti Cane - Topping
(36, 15, 'Kuah Kari',         3000.00, TRUE),
(37, 15, 'Coklat Keju',       5000.00, TRUE),
(38, 15, 'Susu Gula',         2000.00, TRUE);

-- ============================================================================
-- 7. Data Contoh Pembelian Stok (purchases & purchase_details)
-- ============================================================================
INSERT INTO purchases (id, supplier_id, user_id, purchase_number, total_amount, purchase_date) VALUES
(1, 1, 1, 'PUR-20261126-0001', 900000.00, CURRENT_TIMESTAMP - INTERVAL '2 days'),
(2, 3, 2, 'PUR-20261127-0001', 720000.00, CURRENT_TIMESTAMP - INTERVAL '1 day');

INSERT INTO purchase_details (id, purchase_id, product_id, quantity, purchase_price, subtotal) VALUES
(1, 1, 1,  30, 8000.00,  240000.00),
(2, 1, 2,  30, 7500.00,  225000.00),
(3, 1, 3,  40, 5500.00,  220000.00),
(4, 1, 4,  20, 10750.00, 215000.00),
(5, 2, 42, 30, 12000.00, 360000.00),
(6, 2, 45, 30, 8000.00,  240000.00),
(7, 2, 46, 15, 8000.00,  120000.00);

-- ============================================================================
-- 8. Data Contoh Penjualan POS (sales, sale_details, sale_detail_options, payments)
-- Mencakup transaksi hari ini agar ringkasan dashboard & laporan langsung tampil
-- ============================================================================
INSERT INTO sales (id, user_id, sale_number, service_type, table_number, total_amount, status, sale_date) VALUES
(1, 3, 'TRX-20261127-0001', 'DINE_IN',  'Meja 03', 59000.00, 'COMPLETED', CURRENT_TIMESTAMP - INTERVAL '1 day'),
(2, 3, 'TRX-20261128-0001', 'DINE_IN',  'Meja 01', 51000.00, 'COMPLETED', CURRENT_TIMESTAMP - INTERVAL '2 hours'),
(3, 4, 'TRX-20261128-0002', 'TAKEAWAY', NULL,      39000.00, 'COMPLETED', CURRENT_TIMESTAMP - INTERVAL '45 minutes');

-- Detail Sale 1: 2x Kopi Sanger Dingin (13000+2000=15000 -> 30000), 1x Mie Aceh Tumis Pedas (22000), 1x Roti Cane Susu Gula? Wait: 30000 + 22000 + 7000? Let's make exact math!
-- Sale 1 exact math:
--   Item 1: Kopi Sanger (13000 + Dingin 2000 = 15000) x 2 = 30000
--   Item 2: Indomie Bangladesh (18000 + Telur Mata Sapi 4000 = 22000) x 1 = 22000
--   Item 3: Teh Manis (6000 + Dingin 1000 = 7000) x 1 = 7000
--   Total = 59000
INSERT INTO sale_details (id, sale_id, product_id, product_name_snapshot, quantity, unit_price_snapshot, subtotal) VALUES
(1, 1, 1,  'Kopi Sanger',            2, 15000.00, 30000.00),
(2, 1, 42, 'Indomie Bangladesh',     1, 22000.00, 22000.00),
(3, 1, 18, 'Teh Manis & Teh Tawar',  1, 7000.00,  7000.00),

-- Sale 2 exact math (51000):
--   Item 4: TST (18000 + 0 = 18000) x 1 = 18000
--   Item 5: Roti Cane (14000 + Coklat Keju 5000 = 19000) x 1 = 19000
--   Item 6: Teh Tarik (13000 + Dingin 2000 = 15000)? Wait 18000+19000+14000=51000 -> Mie Aceh? No, Cappucino (14000) x 1 = 14000 -> 18000+19000+14000 = 51000!
(4, 2, 4,  'TST (Teh Susu Telur)',   1, 18000.00, 18000.00),
(5, 2, 57, 'Roti Cane',              1, 19000.00, 19000.00),
(6, 2, 7,  'Cappucino',              1, 14000.00, 14000.00),

-- Sale 3 exact math (39000):
--   Item 7: Nasi Goreng (20000 + Telur Dadar 5000 = 25000) x 1 = 25000
--   Item 8: Jus Guava (14000) x 1 = 14000
--   Total = 39000
(7, 3, 44, 'Nasi Goreng',            1, 25000.00, 25000.00),
(8, 3, 29, 'Jus Guava',              1, 14000.00, 14000.00);

INSERT INTO sale_detail_options (id, sale_detail_id, option_value_id, option_name_snapshot, additional_price_snapshot) VALUES
(1, 1, 2,  'Dingin (Es)',     2000.00),
(2, 1, 3,  'Normal',          0.00),
(3, 2, 19, 'Pedas Sedang',    0.00),
(4, 2, 21, 'Telur Mata Sapi', 4000.00),
(5, 3, 14, 'Teh Manis',       0.00),
(6, 3, 17, 'Dingin (Es)',     1000.00),
(7, 5, 37, 'Coklat Keju',     5000.00),
(8, 7, 32, 'Sedang',          0.00),
(9, 7, 34, 'Telur Dadar',     5000.00);

INSERT INTO payments (id, sale_id, payment_method, amount_paid, change_amount, payment_status, payment_date) VALUES
(1, 1, 'TUNAI', 100000.00, 41000.00, 'PAID', CURRENT_TIMESTAMP - INTERVAL '1 day'),
(2, 2, 'TUNAI', 60000.00,  9000.00,  'PAID', CURRENT_TIMESTAMP - INTERVAL '2 hours'),
(3, 3, 'TUNAI', 50000.00,  11000.00, 'PAID', CURRENT_TIMESTAMP - INTERVAL '45 minutes');

-- ============================================================================
-- 9. stock_movements (Riwayat Pergerakan Stok)
-- ============================================================================
INSERT INTO stock_movements (id, product_id, user_id, movement_type, quantity, reference_type, reference_id, notes, created_at) VALUES
(1,  1,  1, 'IN',  30, 'PURCHASE', 1, 'Pembelian stok awal dari Toko Kopi Sidikalang Jaya', CURRENT_TIMESTAMP - INTERVAL '2 days'),
(2,  42, 2, 'IN',  30, 'PURCHASE', 2, 'Pembelian stok Indomie Bangladesh',                  CURRENT_TIMESTAMP - INTERVAL '1 day'),
(3,  1,  3, 'OUT', 2,  'SALE',     1, 'Penjualan TRX-20261127-0001',                         CURRENT_TIMESTAMP - INTERVAL '1 day'),
(4,  42, 3, 'OUT', 1,  'SALE',     1, 'Penjualan TRX-20261127-0001',                         CURRENT_TIMESTAMP - INTERVAL '1 day'),
(5,  18, 3, 'OUT', 1,  'SALE',     1, 'Penjualan TRX-20261127-0001',                         CURRENT_TIMESTAMP - INTERVAL '1 day'),
(6,  4,  3, 'OUT', 1,  'SALE',     2, 'Penjualan TRX-20261128-0001',                         CURRENT_TIMESTAMP - INTERVAL '2 hours'),
(7,  57, 3, 'OUT', 1,  'SALE',     2, 'Penjualan TRX-20261128-0001',                         CURRENT_TIMESTAMP - INTERVAL '2 hours'),
(8,  7,  3, 'OUT', 1,  'SALE',     2, 'Penjualan TRX-20261128-0001',                         CURRENT_TIMESTAMP - INTERVAL '2 hours'),
(9,  44, 4, 'OUT', 1,  'SALE',     3, 'Penjualan TRX-20261128-0002',                         CURRENT_TIMESTAMP - INTERVAL '45 minutes'),
(10, 29, 4, 'OUT', 1,  'SALE',     3, 'Penjualan TRX-20261128-0002',                         CURRENT_TIMESTAMP - INTERVAL '45 minutes');

-- ============================================================================
-- Sinkronisasi ulang SERIAL sequences agar INSERT berikutnya tidak bentrok
-- ============================================================================
SELECT setval(pg_get_serial_sequence('cafe_settings',         'id'), COALESCE((SELECT MAX(id) FROM cafe_settings), 1));
SELECT setval(pg_get_serial_sequence('users',                 'id'), COALESCE((SELECT MAX(id) FROM users), 1));
SELECT setval(pg_get_serial_sequence('categories',            'id'), COALESCE((SELECT MAX(id) FROM categories), 1));
SELECT setval(pg_get_serial_sequence('products',              'id'), COALESCE((SELECT MAX(id) FROM products), 1));
SELECT setval(pg_get_serial_sequence('suppliers',             'id'), COALESCE((SELECT MAX(id) FROM suppliers), 1));
SELECT setval(pg_get_serial_sequence('product_option_groups', 'id'), COALESCE((SELECT MAX(id) FROM product_option_groups), 1));
SELECT setval(pg_get_serial_sequence('product_option_values', 'id'), COALESCE((SELECT MAX(id) FROM product_option_values), 1));
SELECT setval(pg_get_serial_sequence('purchases',             'id'), COALESCE((SELECT MAX(id) FROM purchases), 1));
SELECT setval(pg_get_serial_sequence('purchase_details',      'id'), COALESCE((SELECT MAX(id) FROM purchase_details), 1));
SELECT setval(pg_get_serial_sequence('sales',                 'id'), COALESCE((SELECT MAX(id) FROM sales), 1));
SELECT setval(pg_get_serial_sequence('sale_details',          'id'), COALESCE((SELECT MAX(id) FROM sale_details), 1));
SELECT setval(pg_get_serial_sequence('sale_detail_options',   'id'), COALESCE((SELECT MAX(id) FROM sale_detail_options), 1));
SELECT setval(pg_get_serial_sequence('payments',              'id'), COALESCE((SELECT MAX(id) FROM payments), 1));
SELECT setval(pg_get_serial_sequence('stock_movements',       'id'), COALESCE((SELECT MAX(id) FROM stock_movements), 1));

COMMIT;
