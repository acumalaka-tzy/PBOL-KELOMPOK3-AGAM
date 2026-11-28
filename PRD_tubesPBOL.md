# PRODUCT REQUIREMENTS DOCUMENT (PRD)

# Warkop Agam Medan — Cafe Management & Point of Sale (POS)

**Versi:** 1.1\
**Jenis aplikasi:** Desktop Management System\
**Bahasa:** Java\
**GUI:** Java Swing\
**UI Library:** FlatLaf\
**Database:** PostgreSQL\
**Koneksi database:** JDBC\
**Arsitektur:** View -- Service -- DAO\
**Metode:** Object-Oriented Programming (OOP)

------------------------------------------------------------------------

## 1. Deskripsi Proyek

### 1.1 Nama Proyek

Warkop Agam Medan — Cafe Management & Point of Sale (POS).

### 1.2 Latar Belakang

Kafe memiliki aktivitas operasional berupa pengelolaan produk, kategori,
persediaan, pembelian stok, penjualan, pembayaran, dan pelaporan.
Pencatatan manual dapat menyulitkan pengelola dalam memantau stok,
menghitung pendapatan, dan menelusuri transaksi.

Warkop Agam POS adalah aplikasi desktop berbasis Java untuk mendukung operasional Warkop Agam Medan. Sistem mengintegrasikan pengelolaan katalog menu, kategori, persediaan per produk, pembelian stok, transaksi penjualan, pembayaran tunai, dan laporan operasional. Nama menu dan pengelompokan kategori mengacu pada katalog website Warkop Agam yang digunakan kelompok.

### 1.3 Tujuan

1.  Mempermudah pengelolaan produk, kategori, supplier, dan pengguna.
2.  Mempermudah transaksi penjualan melalui kasir.
3.  Mencatat pembelian dan penambahan stok.
4.  Mengurangi stok secara otomatis setelah penjualan berhasil.
5.  Menghasilkan riwayat dan laporan operasional.
6.  Membatasi fitur berdasarkan role Admin dan Kasir.
7.  Menerapkan materi PBOL pertemuan 01--09 secara nyata.

### 1.4 Ruang Lingkup

-   Login dan manajemen pengguna.
-   Dashboard.
-   CRUD kategori, produk, dan supplier.
-   Pengelolaan stok langsung per produk.
-   Transaksi pembelian stok.
-   POS/penjualan dengan pilihan varian, tingkat manis/pedas, topping, dan tambahan harga sesuai menu.
-   Pelayanan Dine-in dan Takeaway.
-   Pembayaran tunai dan struk.
-   Riwayat transaksi dan status pesanan.
-   Laporan dan ekspor CSV.

### 1.5 Pengguna

  -----------------------------------------------------------------------
  Role                                Tanggung jawab
  ----------------------------------- -----------------------------------
  Admin                               Mengelola data master, stok,
                                      pembelian, pengguna, dan laporan.

  Kasir                               Melayani pesanan, memproses
                                      pembayaran, dan mencetak struk.
  -----------------------------------------------------------------------

### 1.6 Teknologi

  Teknologi         Penggunaan
  ----------------- --------------------------------
  Java              Bahasa pemrograman
  Java Swing        GUI desktop
  FlatLaf           Tampilan Swing
  PostgreSQL        Database
  JDBC              Koneksi database
  Git/GitHub        Version control dan kolaborasi
  GitHub Projects   Task board
  pgAdmin/DBeaver   Pemeriksaan database

## 2. Deskripsi Sistem Manajemen

### 2.1 Konsep

Sistem mengintegrasikan data master, data transaksi, aturan bisnis, dan
laporan. Sistem memiliki dua role: Admin dan Kasir.

### 2.2 Empat Unsur Sistem Manajemen

  -----------------------------------------------------------------------
  Unsur                               Implementasi
  ----------------------------------- -----------------------------------
  Data master                         Users, kategori, produk, supplier

  Data transaksi                      Pembelian stok dan penjualan

  Aturan bisnis                       Stok tidak minus, jumlah jual tidak
                                      melebihi stok, pembayaran harus
                                      cukup, total dihitung sistem

  Laporan/rekap                       Omzet, transaksi, produk terlaris,
                                      pembelian, dan stok menipis
  -----------------------------------------------------------------------

### 2.3 Data Master

Data master yang memiliki CRUD lengkap: 1. Kategori produk. 2. Produk.
3. Supplier. 4. Pengguna (dikelola Admin).

### 2.4 Data Transaksi

**Penjualan:** mencatat kasir, waktu, jenis pelayanan, produk,
kuantitas, harga snapshot, total, dan pembayaran.

**Pembelian stok:** mencatat supplier, Admin yang mencatat, tanggal,
produk, kuantitas, harga beli, dan total pembelian. Pembelian yang
berhasil menambah stok.

### 2.5 Jenis Pelayanan

-   **Dine-in:** pesanan dikonsumsi di tempat; nomor meja dapat dicatat
    jika digunakan.
-   **Takeaway:** pesanan dibawa pulang.

### 2.6 Batasan Pembayaran

Pembayaran hanya tunai. Tidak ada integrasi QRIS atau payment gateway.

## 3. Kebutuhan Sistem

### 3.1 Integrasi Database

Database menggunakan PostgreSQL. Rencana terdiri dari **14 tabel**, melebihi ketentuan minimal guidebook: - Minimal 6 tabel. - Tabel `users`. -
Minimal 2 tabel transaksi. - Minimal 4 relasi foreign key. - CRUD
lengkap untuk setiap data master. - `database/schema.sql` dan
`database/seed.sql`. - `db.properties` tidak diunggah; sertakan
`db.properties.example`.

#### Daftar Tabel

    No. Tabel              Fungsi
  ----- ------------------ ---------------------------
      1 users              Akun Admin dan Kasir
      2 categories         Kategori produk
      3 products           Produk, harga, dan stok
      4 suppliers          Data pemasok
      5 sales              Header penjualan
      6 sale_details       Detail produk terjual
      7 payments           Pembayaran tunai
      8 purchases          Header pembelian stok
      9 purchase_details   Detail produk yang dibeli
     10 stock_movements    Riwayat perubahan stok
     11 cafe_settings      Informasi kafe dan struk
     12 product_option_groups  Kelompok pilihan/varian menu
     13 product_option_values  Nilai pilihan dan tambahan harga
     14 sale_detail_options    Pilihan yang diambil pada item transaksi

#### Relasi Utama

-   `categories` 1:N `products`.
-   `users` 1:N `sales`.
-   `sales` 1:N `sale_details`.
-   `products` 1:N `sale_details`.
-   `sales` 1:1 `payments` (satu pembayaran berhasil per penjualan).
-   `suppliers` 1:N `purchases`.
-   `users` 1:N `purchases`.
-   `purchases` 1:N `purchase_details`.
-   `products` 1:N `purchase_details`.
-   `products` 1:N `stock_movements`.
-   `users` 1:N `stock_movements`.
-   `products` 1:N `product_option_groups`.
-   `product_option_groups` 1:N `product_option_values`.
-   `sale_details` 1:N `sale_detail_options`.

Relasi foreign key harus dibuat pada schema SQL. Gunakan
`ON DELETE RESTRICT` untuk data yang sudah direferensikan transaksi.
Data transaksi tidak boleh dihapus sembarangan.

#### Rancangan Kolom Inti

-   `users`: id, full_name, username, password_hash, role, is_active,
    created_at.
-   `categories`: id, name, description, created_at.
-   `products`: id, category_id, name, description, price, stock,
    min_stock, is_available, created_at, updated_at.
-   `suppliers`: id, name, phone, address, created_at.
-   `sales`: id, user_id, sale_number, service_type, total_amount,
    status, sale_date.
-   `sale_details`: id, sale_id, product_id, product_name_snapshot,
    quantity, unit_price_snapshot, subtotal.
-   `payments`: id, sale_id, payment_method, amount_paid, change_amount,
    payment_status, payment_date.
-   `purchases`: id, supplier_id, user_id, purchase_number,
    total_amount, purchase_date.
-   `purchase_details`: id, purchase_id, product_id, quantity,
    purchase_price, subtotal.
-   `stock_movements`: id, product_id, user_id, movement_type, quantity,
    reference_type, reference_id, notes, created_at.
-   `cafe_settings`: id, cafe_name, address, phone, receipt_footer.
-   `product_option_groups`: id, product_id, group_name, selection_type, is_required, min_select, max_select.
-   `product_option_values`: id, group_id, option_name, additional_price, is_active.
-   `sale_detail_options`: id, sale_detail_id, option_value_id, option_name_snapshot, additional_price_snapshot.

Tipe data, constraint, unique key, dan indeks final ditetapkan pada
tahap desain database. Harga menggunakan `NUMERIC`, stok menggunakan
integer, dan kolom yang wajib tidak boleh null.

### 3.2 GUI Java

Aplikasi menggunakan Java Swing dengan FlatLaf untuk styling. Antarmuka
mengacu pada identitas visual website Warkop Agam:
https://tubes-msbd-kelompok-3.vercel.app/

**Arah desain (design direction):**
- Mengadaptasi warna dan nuansa visual brand Warkop Agam dari website referensi.
- Gaya modern, sederhana, minimalis, dan profesional.
- Mengutamakan fungsi kasir: produk mudah dicari, pesanan mudah disusun, dan total pembayaran mudah terlihat.
- Tidak menambahkan ikon dekoratif yang tidak memiliki fungsi.
- Menghindari teks penjelasan yang tidak diperlukan, ornamen, shape dekoratif berlebihan, gradient mencolok, dan kartu statistik yang terlalu banyak.
- Menggunakan whitespace, alignment, dan hierarki visual untuk membedakan bagian antarmuka.

**Aturan visual:**
- Warna utama diambil dengan mencocokkan warna brand pada website Warkop Agam; jangan membuat palet baru yang tidak berhubungan dengan identitas website.
- Gunakan latar netral yang nyaman dibaca, warna teks gelap dengan kontras memadai, dan satu warna aksen untuk aksi utama/status penting.
- Gunakan warna status secara konsisten: berhasil, peringatan, dan gagal.
- Batasi jumlah warna dominan; hindari penggunaan banyak warna aksen sekaligus.
- Gunakan satu keluarga font yang mudah dibaca dan ukuran tipografi yang konsisten.
- Gunakan radius, border, spacing, dan tinggi komponen secara konsisten. Hindari rounded shape berlebihan.
- Ikon hanya digunakan jika membantu mengenali aksi atau navigasi; label teks tetap jelas untuk fungsi penting.
- Foto produk digunakan seperlunya pada katalog POS; jangan memenuhi halaman dengan gambar dekoratif.

**Struktur layout:**
- Login: form sederhana, fokus pada identitas Warkop Agam dan autentikasi.
- MainFrame: sidebar navigasi ringkas, header seperlunya, dan area konten utama.
- Dashboard: ringkasan operasional yang benar-benar dibutuhkan, bukan kumpulan kartu dekoratif.
- Data Master: tabel sebagai fokus utama, dilengkapi pencarian, filter, dan aksi CRUD.
- POS: area katalog produk dan keranjang/pembayaran ditata agar kasir dapat bekerja cepat.
- Pembelian: form pemilihan supplier dan produk serta ringkasan total.
- Laporan: tabel/rekap yang mudah dibaca dengan filter tanggal dan ekspor.

**Komponen dan layout:**
- Gunakan komponen Swing yang relevan seperti JFrame, JPanel, JButton, JLabel, JTextField, JPasswordField, JTable, JScrollPane, JComboBox, dan JOptionPane.
- Gunakan BorderLayout, FlowLayout, GridLayout, GridBagLayout, dan CardLayout sesuai kebutuhan.
- Hindari `setLayout(null)`; layout harus tetap rapi ketika ukuran jendela berubah.
- Buat reusable component hanya untuk elemen yang benar-benar berulang.

Halaman minimal sesuai guidebook:
1. Login.
2. Dashboard.
3. Data Master: kategori, produk, supplier, dan pengguna.
4. Transaksi.
5. Laporan/Riwayat dengan filter dan ekspor CSV/TXT.

Halaman/modul tambahan: manajemen stok, pembelian stok, riwayat penjualan, detail transaksi, dan struk.

### 3.2.1 Acuan Katalog Menu Warkop Agam

Data katalog aplikasi mengikuti nama menu dan kategori pada website referensi. Website menampilkan 61 menu dalam empat kategori:
1. Kopi, TST & Racikan Susu — 11 menu.
2. Es Segar, Teh & Aneka Jus — 30 menu.
3. Mie, Nasi & Lauk Berat — 15 menu.
4. Roti Cane, Martabak & Camilan — 5 menu.

Daftar menu awal yang harus dimasukkan ke seed database:

**Kopi, TST & Racikan Susu (11):**
- Kopi Sanger
- Kopi Susu
- Kopi Hitam
- TST (Teh Susu Telur)
- Kopi Kocok Telur
- Matcha Chocolatos
- Cappucino
- Chocolatos
- Susu Putih & Susu Coklat
- Bang - Bang Drink
- Wedang Jahe Sereh

**Es Segar, Teh & Aneka Jus (30):**
- Teh Tarik
- Soda Badak
- Milo
- Thai Tea Susu
- Green Tea Latte
- Teh Hijau
- Teh Manis & Teh Tawar
- Lemon & Lemon Tea
- Jeruk Peras
- Nutrisari Jeruk
- Kukubima
- Kukubima Susu
- Extra Joss
- Extra Joss Susu
- Amoz & Es Kosong
- Jus Martabe
- Jus Markisah
- Jus Guava
- Jus Terong Belanda
- Jus Alpukat
- Jus Mangga
- Jus Jeruk
- Jus Sirsak
- Jus Belimbing
- Jus Naga
- Jus Semangka
- Jus Timun & Timun Serut
- Jus Wortel
- Jus Wortel + Jeruk
- Jus Sawi + Nenas

**Mie, Nasi & Lauk Berat (15):**
- Indomie Bangladesh
- Mie Aceh
- Nasi Goreng
- Indomie Goreng & Bumbu Aceh
- Indomie Kuah
- Ifumie
- Miehun (Bihun)
- Mie Tiaw Goreng
- Ayam Penyet
- Nasi Ayam Penyet
- Ikan Lele Goreng
- Udang & Cumi Goreng
- Tumis Kangkung
- Nasi Putih & Aneka Telur
- Puding Telur

**Roti Cane, Martabak & Camilan (5):**
- Roti Cane
- Martabak Telur & Mami
- Piscok (Pisang Coklat)
- Mix Platter & Gorengan
- Tempe & Tahu Goreng

Nama kategori dan menu harus dipertahankan sesuai katalog referensi. Harga, deskripsi, status ketersediaan, dan stok awal dimasukkan berdasarkan data yang dikonfirmasi kelompok/pengelola Warkop Agam. Harga atau stok pada website dapat berubah, sehingga seed final harus diverifikasi sebelum demo.

**Pilihan/varian menu:**
- Sistem harus mendukung pilihan yang berbeda untuk setiap produk, misalnya panas/dingin, tingkat manis, tingkat pedas, cara masak, ukuran/porsi, topping, lauk, dan tambahan.
- Pilihan tertentu dapat memiliki biaya tambahan.
- Tidak semua produk memiliki kelompok pilihan yang sama; pilihan harus dapat dikonfigurasi per produk.
- Kasir harus dapat memilih opsi sebelum memasukkan produk ke keranjang.
- Harga akhir item dihitung dari harga dasar ditambah seluruh biaya tambahan pilihan.
- Pilihan yang dipilih dan harga tambahannya disimpan sebagai snapshot pada detail transaksi agar struk dan riwayat tidak berubah ketika konfigurasi menu diperbarui.

### 3.3 Hak Akses

  Fitur                   Admin            Kasir
  ---------------------- ------- -------------------------
  Dashboard                Ya               Ya
  CRUD kategori            Ya              Tidak
  CRUD produk              Ya              Tidak
  CRUD supplier            Ya              Tidak
  Manajemen pengguna       Ya              Tidak
  Pembelian stok           Ya              Tidak
  Penyesuaian stok         Ya              Tidak
  POS/penjualan            Ya               Ya
  Pembayaran dan struk     Ya               Ya
  Riwayat transaksi        Ya     Sesuai kebijakan sistem
  Laporan dan ekspor       Ya              Tidak

Validasi role dilakukan pada alur aplikasi/service, bukan hanya dengan
menyembunyikan menu.

### 3.4 Modul Fungsional

#### A. Login

-   Input username dan password.
-   Validasi akun dan status aktif.
-   Password disimpan dalam bentuk hash.
-   Arahkan ke dashboard sesuai role.
-   Logout.

#### B. Dashboard

-   Total penjualan hari ini.
-   Jumlah transaksi hari ini.
-   Jumlah produk.
-   Produk dengan stok menipis.
-   Transaksi terbaru. Semua angka harus berasal dari database.

#### C. Kategori

-   Tambah, lihat, ubah, hapus, cari.
-   Nama kategori wajib dan unik.
-   Kategori yang masih digunakan produk tidak dapat dihapus.

#### D. Produk

-   Tambah, lihat, ubah, hapus, cari, dan filter.
-   Data: nama, kategori, deskripsi, harga, stok, stok minimum, status
    ketersediaan.
-   Harga dan stok tidak boleh negatif.
-   Produk yang sudah direferensikan transaksi tidak dihapus secara
    fisik.

#### E. Supplier

-   Tambah, lihat, ubah, hapus, dan cari.
-   Data: nama, nomor telepon, dan alamat.
-   Supplier yang sudah memiliki transaksi pembelian tidak dihapus
    secara fisik.

#### F. Manajemen Stok

-   Lihat stok produk.
-   Catat stok masuk melalui pembelian.
-   Catat penyesuaian stok dengan alasan.
-   Lihat riwayat pergerakan stok.
-   Tampilkan peringatan stok minimum.
-   Setiap perubahan stok harus menghasilkan catatan `stock_movements`.

#### G. Pembelian Stok

-   Pilih supplier.
-   Pilih satu atau beberapa produk.
-   Masukkan kuantitas dan harga beli.
-   Hitung subtotal dan total.
-   Simpan header dan detail pembelian.
-   Tambah stok produk setelah pembelian berhasil.

#### H. POS/Penjualan

-   Tampilkan katalog produk dan kategori.
-   Cari produk.
-   Pilih varian/opsi produk dan tambahan sesuai konfigurasi menu.
-   Tambah produk beserta opsi yang dipilih ke keranjang.
-   Ubah kuantitas dan hapus item.
-   Pilih Dine-in atau Takeaway.
-   Hitung subtotal dan total.
-   Validasi ketersediaan dan stok.
-   Proses pembayaran tunai.

#### I. Pembayaran Tunai

-   Tampilkan total tagihan.
-   Input uang diterima.
-   Validasi uang diterima minimal sebesar tagihan.
-   Hitung kembalian.
-   Simpan pembayaran berstatus berhasil.
-   Satu penjualan memiliki satu pembayaran berhasil.

#### J. Struk

Menampilkan nama kafe, nomor transaksi, tanggal, kasir, jenis pelayanan,
item, kuantitas, harga, subtotal, total, uang diterima, dan kembalian.
Sediakan pratinjau dan fungsi cetak.

#### K. Riwayat dan Laporan

-   Riwayat penjualan dan pembelian.
-   Filter tanggal dan kategori bila relevan.
-   Detail transaksi.
-   Omzet harian/bulanan.
-   Jumlah transaksi.
-   Produk terlaris.
-   Rekap pembelian.
-   Daftar stok menipis.
-   Ekspor CSV/TXT.

### 3.5 Aturan Bisnis

  -----------------------------------------------------------------------
  Kode                                Aturan
  ----------------------------------- -----------------------------------
  BR-01                               Pengguna harus login sebelum
                                      mengakses fitur aplikasi.

  BR-02                               Hak akses mengikuti role.

  BR-03                               Username harus unik.

  BR-04                               Produk harus memiliki kategori.

  BR-05                               Harga dan stok tidak boleh negatif.

  BR-06                               Produk tidak tersedia atau stok nol
                                      tidak dapat dijual.

  BR-07                               Kuantitas penjualan harus positif
                                      dan tidak melebihi stok.

  BR-08                               Keranjang tidak boleh kosong.

  BR-09                               Total dihitung dari harga snapshot
                                      dikali kuantitas.

  BR-10                               Pembayaran tunai harus mencukupi
                                      total.

  BR-11                               Kembalian dihitung otomatis.

  BR-12                               Stok berkurang hanya setelah
                                      penjualan berhasil.

  BR-13                               Stok bertambah hanya setelah
                                      pembelian berhasil.

  BR-14                               Semua perubahan stok dicatat.

  BR-15                               Transaksi gagal tidak boleh
                                      mengubah stok.

  BR-16                               Data yang direferensikan transaksi
                                      tidak boleh dihapus secara fisik.

  BR-17                               Data transaksi dan detailnya harus
                                      konsisten.

  BR-18                               Opsi menu yang dipilih harus sesuai
                                      konfigurasi produk.

  BR-19                               Harga akhir item memperhitungkan
                                      harga dasar dan biaya tambahan opsi.

  BR-20                               Pilihan dan harga tambahan disimpan
                                      sebagai snapshot transaksi.
  -----------------------------------------------------------------------

### 3.6 Konsistensi Transaksi

Penjualan dan pembelian menggunakan JDBC transaction
(`commit`/`rollback`).

**Penjualan:** 1. Mulai transaksi database. 2. Validasi ulang stok. 3.
Simpan header penjualan. 4. Simpan detail penjualan. 5. Simpan
pembayaran. 6. Kurangi stok. 7. Simpan stock movement. 8. Commit jika
seluruh langkah berhasil; rollback jika ada kegagalan.

**Pembelian:** 1. Mulai transaksi database. 2. Validasi supplier dan
detail. 3. Simpan header pembelian. 4. Simpan detail pembelian. 5.
Tambah stok. 6. Simpan stock movement. 7. Commit jika seluruh langkah
berhasil; rollback jika ada kegagalan.

### 3.7 Kebutuhan Non-Fungsional

-   **Performa:** tabel dan pencarian responsif; query efisien.
-   **Keamanan:** password hash, PreparedStatement, validasi role,
    kredensial tidak di-commit.
-   **Usability:** navigasi jelas, validasi form, feedback
    berhasil/gagal.
-   **Maintainability:** package berlapis, nama konsisten, tidak ada
    duplikasi.
-   **Kompatibilitas:** berjalan pada lingkungan desktop yang mendukung
    Java dan PostgreSQL.

## 4. Penerapan Materi PBOL Pertemuan 01--09

Setiap konsep harus dipakai untuk fungsi nyata, bukan dibuat sebagai
contoh yang tidak terkait sistem.

  --------------------------------------------------------------------------------
  Pertemuan               Materi wajib            Penerapan pada proyek
  ----------------------- ----------------------- --------------------------------
  01                      Class, object, package, Model User, Product, Sale;
                          static/instance         package; formatter/utilitas

  02                      Constructor,            Constructor model dan
                          overloading, `this()`,  getter/setter
                          access modifier,        
                          encapsulation           

  03                      Array, String,          Array pilihan pelayanan;
                          StringBuilder,          pencarian String; ArrayList
                          List/ArrayList          keranjang; StringBuilder struk

  04                      try-catch,              InsufficientStockException,
                          throw/throws, custom    InvalidPaymentException, JDBC
                          exception,              resource handling
                          try-with-resources      

  05                      extends, super,         Admin dan Cashier mewarisi User;
                          overriding, overloading override perilaku role; overload
                                                  constructor/method

  06                      Polymorphism, abstract  Abstract User; referensi User
                          class, interface        untuk Admin/Cashier; interface
                                                  Printable/Exportable

  07                      JDBC, CRUD, relasi,     DAO, PostgreSQL, JTable,
                          Swing dan event         JTextField, JComboBox, JButton,
                          listener                listeners

  08                      JFrame, styling, layout LoginFrame/MainFrame;
                          manager                 BorderLayout, GridLayout,
                                                  GridBagLayout, CardLayout

  09                      Menu dan mouse events   JMenuBar/JMenuItem/JPopupMenu;
                                                  MouseListener/MouseAdapter pada
                                                  tabel
  --------------------------------------------------------------------------------

Rincian penerapan harus terlihat dalam kode dan dapat dijelaskan saat
demo.

## 5. Standar Kode Rapi dan Scalable

### 5.1 Arsitektur

Alur wajib: **View → Service → DAO → PostgreSQL**.

-   **View:** menampilkan GUI dan menerima input; tidak berisi SQL.
-   **Service:** menjalankan validasi dan aturan bisnis.
-   **DAO:** menjalankan query database; tidak menampilkan JOptionPane.
-   **Model:** merepresentasikan entitas.
-   **Util:** fungsi umum yang digunakan lintas modul.

### 5.2 Struktur Package yang Diusulkan

``` text
CafeManagementPOS/
├── src/
│   └── com/cafe/
│       ├── Main.java
│       ├── config/
│       │   └── DatabaseConnection.java
│       ├── model/
│       │   ├── User.java
│       │   ├── Admin.java
│       │   ├── Cashier.java
│       │   ├── Category.java
│       │   ├── Product.java
│       │   ├── Supplier.java
│       │   ├── Sale.java
│       │   ├── SaleDetail.java
│       │   ├── Payment.java
│       │   ├── Purchase.java
│       │   └── StockMovement.java
│       ├── dao/
│       ├── service/
│       ├── exception/
│       ├── view/
│       │   ├── theme/
│       │   │   └── Theme.java
│       │   ├── component/
│       │   │   ├── base/
│       │   │   │   ├── BaseButton.java
│       │   │   │   ├── BaseField.java
│       │   │   │   └── BasePanel.java
│       │   │   ├── PrimaryButton.java
│       │   │   ├── SecondaryButton.java
│       │   │   ├── DangerButton.java
│       │   │   ├── SearchField.java
│       │   │   └── RupiahField.java
│       │   ├── frame/
│       │   ├── panel/
│       │   └── dialog/
│       └── util/
├── database/
│   ├── schema.sql
│   └── seed.sql
├── lib/
│   └── postgresql-jdbc.jar
├── resources/
│   ├── icons/
│   └── images/
├── db.properties.example
├── .gitignore
└── README.md
```

Struktur ini merupakan rancangan awal yang dapat disesuaikan selama pemisahan View, Service, DAO, Model, dan Util tetap jelas. Package dan class final boleh
disesuaikan selama tanggung jawab tetap jelas.

### 5.3 Reusable UI

-   `BaseButton` menjadi kerangka abstract tombol; turunan Primary,
    Secondary, Danger.
-   `BaseField` menjadi kerangka input; turunan SearchField dan
    RupiahField.
-   `BasePanel` menjadi kerangka halaman bila terdapat perilaku bersama
    yang nyata.
-   `Theme` menyimpan warna, font, radius, dan spacing. Jangan membuat
    komponen abstrak jika tidak ada perilaku bersama yang benar-benar
    diperlukan.

### 5.4 Standar Kode

-   Class PascalCase; method/variabel camelCase; konstanta
    UPPER_SNAKE_CASE; tabel/kolom snake_case.
-   Hindari angka ajaib; gunakan konstanta.
-   Hindari duplikasi.
-   Satu method satu tanggung jawab; pecah method yang terlalu panjang.
-   Gunakan try-with-resources dan PreparedStatement.
-   Jangan gunakan `setLayout(null)`.
-   Jangan commit file build atau konfigurasi IDE pribadi.

## 6. Role Anggota dan Pembagian Empat Orang

Pembagian proyek menggunakan komposisi **1 Database Engineer, 1 Frontend Developer + UI/UX Designer, dan 2 Backend Developer**. Tidak ada anggota yang ditetapkan sebagai Project Manager, System Analyst, atau QA khusus. Koordinasi, analisis kebutuhan, pengujian, dan review dilakukan bersama.

Ketentuan pembagian:
- Maksimal dua role untuk setiap anggota.
- Setiap anggota memiliki minimal satu role yang mengerjakan kode.
- Pembagian backend dipisahkan berdasarkan domain agar tidak tumpang tindih.

### 6.1 Pembagian Role

| Anggota | Role | Fokus tanggung jawab |
|---|---|---|
| Anggota 1 | Database Engineer | ERD, PostgreSQL, schema, seed, JDBC, seluruh DAO, relasi, constraint, dan query |
| Anggota 2 | Frontend Developer + UI/UX Designer | Design system, Java Swing, seluruh halaman, navigasi, reusable components, dan integrasi GUI |
| Anggota 3 | Backend Developer 1 | Model pengguna dan data master, autentikasi, hak akses, kategori, produk, supplier, dan validasi |
| Anggota 4 | Backend Developer 2 | Model transaksi, penjualan, keranjang, pembayaran, pembelian, stok, struk, laporan, dan ekspor |

### 6.2 Rincian Tugas per Anggota

**Anggota 1 — Database Engineer**
- Merancang ERD dan struktur tabel PostgreSQL.
- Membuat `schema.sql`, `seed.sql`, dan `db.properties.example`.
- Mengimplementasikan koneksi database menggunakan JDBC.
- Mengembangkan seluruh DAO untuk data master, transaksi, pembayaran, stok, pengaturan, dan opsi menu.
- Menentukan relasi, constraint, dan query yang dibutuhkan aplikasi.
- Menyediakan kontrak method DAO dan berkoordinasi dengan Backend Developer.
- Menguji CRUD, query relasi, dan konsistensi data.

**Anggota 2 — Frontend Developer + UI/UX Designer**
- Menetapkan panduan visual yang mengikuti identitas website Warkop Agam dengan gaya modern, sederhana, dan minimalis.
- Mengembangkan Theme dan komponen GUI reusable yang benar-benar diperlukan.
- Membuat Login, MainFrame, Dashboard, Data Master, POS, Pembelian, Laporan, dan halaman pendukung.
- Mengimplementasikan navigasi, tabel, form, dialog, menu, serta mouse event.
- Mengintegrasikan halaman dengan Service dari Backend Developer.
- Menjaga konsistensi warna, tipografi, spacing, dan perilaku antarmuka.

**Anggota 3 — Backend Developer 1**
- Mengembangkan model User, Admin, Kasir, Category, Product, dan Supplier.
- Mengembangkan AuthService untuk login, logout, dan pemeriksaan role.
- Mengembangkan UserService untuk pengelolaan pengguna.
- Mengembangkan CategoryService, ProductService, dan SupplierService.
- Mengimplementasikan validasi data master dan aturan akses.
- Menerapkan konsep OOP, inheritance, polymorphism, interface, dan exception handling pada modul yang dikerjakan.
- Menyediakan method Service yang digunakan oleh Frontend.

**Anggota 4 — Backend Developer 2**
- Mengembangkan model Sale, SaleDetail, Payment, Purchase, PurchaseDetail, dan StockMovement.
- Mengembangkan SalesService dan pengelolaan keranjang.
- Mengembangkan PaymentService untuk pembayaran tunai dan kembalian.
- Mengembangkan PurchaseService untuk pembelian stok.
- Mengembangkan StockService untuk perubahan dan riwayat stok.
- Mengembangkan ReportService untuk laporan dan ekspor.
- Mengimplementasikan pembuatan struk serta penyimpanan pilihan menu pada detail transaksi.
- Menangani konsistensi transaksi database menggunakan commit dan rollback.
- Menerapkan validasi dan exception handling pada proses transaksi.

### 6.3 Tanggung Jawab Bersama

- Analisis kebutuhan dan penentuan alur sistem.
- Integrasi antar modul.
- Pengujian fitur dan perbaikan bug.
- Code review dan pengelolaan Git.
- Dokumentasi dan persiapan demonstrasi.
- Setiap anggota memahami dan mampu menjelaskan kode yang menjadi tanggung jawabnya.

## 7. Manajemen dan Tracking Kerja Tim

### 7.1 Task Board

Gunakan GitHub Projects, Notion, ClickUp, atau Trello. Board harus
memiliki empat status: - **To Do:** belum dikerjakan. - **In Progress:**
sedang dikerjakan. - **Review:** selesai dan menunggu pemeriksaan. -
**Done:** disetujui dan digabung ke main.

Setiap task harus memiliki PIC, deadline, dan deskripsi singkat. Pecah
task menjadi pekerjaan kecil, misalnya "Form tambah kategori", bukan
"Membuat GUI". Task board harus dapat diakses asisten.

### 7.2 Git Workflow

-   `main` hanya berisi kode yang berjalan.
-   Setiap fitur dikerjakan pada branch tersendiri.
-   Buat Pull Request setelah fitur selesai.
-   Minimal satu anggota lain melakukan review.
-   Gunakan awalan commit `feat:`, `fix:`, `refactor:`, dan `docs:`.
-   Hindari satu commit besar di akhir.
-   Setiap anggota melakukan commit dan push dari akun GitHub sendiri.

Contoh branch:

``` text
main
├── feature/database-schema
├── feature/authentication
├── feature/product-management
├── feature/stock-purchase
├── feature/cashier-pos
├── feature/payment-receipt
└── feature/sales-report
```

## 8. Repository dan Pengumpulan

### 8.1 Struktur Repository

Sesuai guidebook, repository tidak menggunakan Maven/Gradle dan
menyertakan driver JDBC pada folder `lib`.

``` text
PBOL_KelompokX_CafeManagementPOS/
├── src/
├── database/
│   ├── schema.sql
│   └── seed.sql
├── lib/
│   └── postgresql-jdbc.jar
├── db.properties.example
├── .gitignore
└── README.md
```

Aset aplikasi dapat ditempatkan dalam package/resources yang sesuai.
Jangan mengunggah `db.properties` yang berisi kredensial asli.

### 8.2 Seed Data

`seed.sql` menyediakan data contoh minimal 10 baris untuk **setiap tabel
master**, sesuai ketentuan guidebook. Pastikan relasi data contoh valid.
Akun demo Admin dan Kasir harus disediakan dengan password hash yang
sesuai.

### 8.3 README

README memuat deskripsi proyek, fitur, teknologi, prasyarat, cara
membuat database, menjalankan schema dan seed, konfigurasi koneksi, cara
menjalankan aplikasi, akun demo, serta struktur repository.

### 8.4 Pengumpulan

-   Repository GitHub bersifat public.
-   Semua anggota menjadi collaborator.
-   Link repository dikumpulkan melalui Google Form.
-   Batas pada guidebook: **Selasa, 1 Desember 2026 pukul 09.00 WIB**.
-   Push pada atau setelah batas tersebut dianggap terlambat sesuai
    ketentuan guidebook.

## 9. Pengujian dan Presentasi

### 9.1 Pengujian Fungsional

**Login:** Admin berhasil, Kasir berhasil, password salah, username
tidak ditemukan, akun nonaktif, dan pembatasan akses.

**CRUD:** tambah, ubah, cari, hapus kategori/produk/supplier; validasi
input kosong; penolakan penghapusan data yang direferensikan.

**Stok:** pembelian menambah stok, penjualan mengurangi stok,
penyesuaian tercatat, stok minimum muncul, stok tidak dapat negatif.

**Penjualan:** Dine-in, Takeaway, banyak item, ubah kuantitas, hapus
item, keranjang kosong ditolak, stok tidak cukup ditolak.

**Pembayaran:** uang pas, uang lebih, uang kurang ditolak, kembalian
benar, stok tidak berubah saat transaksi gagal.

**Laporan:** filter tanggal, omzet, produk terlaris, ekspor CSV/TXT,
hasil sesuai database.

**Database:** data bertahan setelah aplikasi ditutup, foreign key
berjalan, commit/rollback konsisten.

### 9.2 Skenario Demo

1.  Jelaskan latar belakang dan pengguna.
2.  Login dengan dua role dan tunjukkan perbedaan akses.
3.  Tambah, ubah, cari, dan hapus data master.
4.  Catat pembelian stok dan tunjukkan stok bertambah.
5.  Lakukan penjualan Dine-in atau Takeaway.
6.  Tunjukkan pembayaran tunai, kembalian, dan struk.
7.  Tunjukkan data tersimpan di PostgreSQL.
8.  Uji kasus gagal seperti stok tidak cukup atau pembayaran kurang.
9.  Tampilkan laporan dan ekspor file.
10. Setiap anggota menjelaskan kode sesuai role.
11. Siapkan sesi tanya jawab.

### 9.3 Penilaian dan Kontribusi

Guidebook membagi penilaian kelompok dan individu. Kontribusi anggota
terlihat melalui task board dan commit history. Setiap anggota harus
mampu menjelaskan alur, logika, dan alasan penulisan kode pada bagian
yang dipegang.

## 10. Batasan Pengembangan

Tidak termasuk ruang lingkup: 1. Pemesanan melalui website atau aplikasi
mobile. 2. QR ordering. 3. Integrasi QRIS atau payment gateway. 4.
Integrasi GoFood/GrabFood. 5. Banyak cabang. 6. Stok berdasarkan resep
bahan baku. 7. Membership dan loyalty point. 8. Penggajian karyawan.

Stok dikelola langsung per produk. Jika ada varian yang memiliki harga
atau stok berbeda, varian tersebut dapat direpresentasikan sebagai
produk terpisah agar model stok tetap sederhana.

## 11. Kriteria Keberhasilan

Aplikasi dianggap memenuhi kebutuhan proyek apabila: 1. Login dan role
berjalan. 2. Minimal tiga data master memiliki CRUD lengkap. 3. Data
tersimpan permanen di PostgreSQL. 4. Jumlah tabel dan relasi memenuhi
ketentuan minimal guidebook. 5. Penjualan dan pembelian stok berjalan.
6. Pembayaran tunai dan kembalian dihitung benar. 7. Stok
bertambah/berkurang sesuai transaksi. 8. Laporan dan ekspor tersedia. 9.
Materi pertemuan 01--09 diterapkan secara fungsional. 10. Arsitektur
View--Service--DAO diterapkan. 11. GUI mudah digunakan dan konsisten.
12. Task board, Git workflow, dan kontribusi anggota dapat diperiksa.
13. Seluruh anggota mampu menjelaskan kode sesuai tanggung jawabnya.

------------------------------------------------------------------------

## Catatan Kepatuhan terhadap Guidebook

PRD ini menggunakan ketentuan yang tertulis pada *Praktikum Pemrograman
Berorientasi Objek Lanjutan -- Tugas Besar*: - Standar database dan GUI:
Bagian 3, halaman 6--7. - Materi wajib 01--09: Bagian 4, halaman 8. -
Kode rapi dan scalable: Bagian 5, halaman 9. - Role anggota: Bagian 6,
halaman 9--10. - Task board dan Git: Bagian 7, halaman 10--11. -
Repository dan pengumpulan: Bagian 8, halaman 11. - Presentasi/demo:
Bagian 9, halaman 11--12.

Pedoman UI/UX dan katalog menu pada PRD ini merupakan penyesuaian terhadap website referensi Warkop Agam, bukan persyaratan tambahan dari guidebook.


## 12. Referensi Produk dan UI

Website acuan identitas dan katalog:
- Warkop Agam — https://tubes-msbd-kelompok-3.vercel.app/
- Katalog menu — https://tubes-msbd-kelompok-3.vercel.app/menu

Website digunakan sebagai acuan nama brand, kelompok kategori, nama menu, dan gambaran pilihan menu. Aplikasi desktop tidak menyalin seluruh alur website pemesanan pelanggan karena ruang lingkup proyek ini adalah aplikasi manajemen internal dan POS kasir.

**Catatan verifikasi:** daftar 61 nama menu mengikuti katalog yang terlihat pada website saat penyusunan PRD. Harga, deskripsi, ketersediaan, dan stok awal wajib dikonfirmasi kembali oleh kelompok/pengelola sebelum dimasukkan sebagai data final.
