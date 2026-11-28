# Entity Relationship Diagram (ERD) — Warkop Agam Medan POS

Dokumen ini menjelaskan rancangan struktur basis data PostgreSQL untuk aplikasi **Warkop Agam Medan — Cafe Management & Point of Sale (POS)** yang terdiri atas **14 tabel** beserta relasi, primary key, foreign key, constraint, dan indeks.

## 1. Diagram ERD

```mermaid
erDiagram
    users {
        SERIAL id PK
        VARCHAR full_name
        VARCHAR username UK
        VARCHAR password_hash
        VARCHAR role
        BOOLEAN is_active
        TIMESTAMP created_at
    }

    categories {
        SERIAL id PK
        VARCHAR name UK
        TEXT description
        TIMESTAMP created_at
    }

    products {
        SERIAL id PK
        INTEGER category_id FK
        VARCHAR name
        TEXT description
        NUMERIC price
        INTEGER stock
        INTEGER min_stock
        BOOLEAN is_available
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    product_option_groups {
        SERIAL id PK
        INTEGER product_id FK
        VARCHAR group_name
        VARCHAR selection_type
        BOOLEAN is_required
        INTEGER min_select
        INTEGER max_select
    }

    product_option_values {
        SERIAL id PK
        INTEGER group_id FK
        VARCHAR option_name
        NUMERIC additional_price
        BOOLEAN is_active
    }

    suppliers {
        SERIAL id PK
        VARCHAR name UK
        VARCHAR phone
        TEXT address
        TIMESTAMP created_at
    }

    sales {
        SERIAL id PK
        INTEGER user_id FK
        VARCHAR sale_number UK
        VARCHAR service_type
        VARCHAR table_number
        NUMERIC total_amount
        VARCHAR status
        TIMESTAMP sale_date
    }

    sale_details {
        SERIAL id PK
        INTEGER sale_id FK
        INTEGER product_id FK
        VARCHAR product_name_snapshot
        INTEGER quantity
        NUMERIC unit_price_snapshot
        NUMERIC subtotal
    }

    sale_detail_options {
        SERIAL id PK
        INTEGER sale_detail_id FK
        INTEGER option_value_id FK
        VARCHAR option_name_snapshot
        NUMERIC additional_price_snapshot
    }

    payments {
        SERIAL id PK
        INTEGER sale_id FK "UK"
        VARCHAR payment_method
        NUMERIC amount_paid
        NUMERIC change_amount
        VARCHAR payment_status
        TIMESTAMP payment_date
    }

    purchases {
        SERIAL id PK
        INTEGER supplier_id FK
        INTEGER user_id FK
        VARCHAR purchase_number UK
        NUMERIC total_amount
        TIMESTAMP purchase_date
    }

    purchase_details {
        SERIAL id PK
        INTEGER purchase_id FK
        INTEGER product_id FK
        INTEGER quantity
        NUMERIC purchase_price
        NUMERIC subtotal
    }

    stock_movements {
        SERIAL id PK
        INTEGER product_id FK
        INTEGER user_id FK
        VARCHAR movement_type
        INTEGER quantity
        VARCHAR reference_type
        INTEGER reference_id
        TEXT notes
        TIMESTAMP created_at
    }

    cafe_settings {
        SERIAL id PK
        VARCHAR cafe_name
        TEXT address
        VARCHAR phone
        TEXT receipt_footer
    }

    categories ||--o{ products : "mengelompokkan"
    products ||--o{ product_option_groups : "memiliki"
    product_option_groups ||--o{ product_option_values : "berisi"

    users ||--o{ sales : "melayani"
    sales ||--|{ sale_details : "memuat"
    products ||--o{ sale_details : "terjual pada"
    sale_details ||--o{ sale_detail_options : "memilih opsi"
    product_option_values ||--o{ sale_detail_options : "direferensikan"
    sales ||--|| payments : "dibayar melalui"

    suppliers ||--o{ purchases : "memasok"
    users ||--o{ purchases : "mencatat"
    purchases ||--|{ purchase_details : "memuat"
    products ||--o{ purchase_details : "dibeli pada"

    products ||--o{ stock_movements : "mengalami perubahan"
    users ||--o{ stock_movements : "mencatat"
```

## 2. Ringkasan Tabel dan Fungsi

| No | Nama Tabel | Jenis | Deskripsi |
|---:|---|---|---|
| 1 | `users` | Master | Akun pengguna sistem (`ADMIN` dan `KASIR`) beserta status aktif dan hash password. |
| 2 | `categories` | Master | Kategori menu Warkop Agam (4 kategori utama). |
| 3 | `products` | Master | Katalog menu/produk, harga dasar, stok, stok minimum, dan status ketersediaan. |
| 4 | `product_option_groups` | Konfigurasi | Kelompok varian/pilihan menu per produk (misalnya Penyajian, Tingkat Pedas, Topping). |
| 5 | `product_option_values` | Konfigurasi | Nilai opsi dalam kelompok varian beserta biaya tambahannya. |
| 6 | `suppliers` | Master | Data pemasok bahan/stok kafe. |
| 7 | `sales` | Transaksi | Header transaksi penjualan POS (`DINE_IN` / `TAKEAWAY`, nomor nota, total, status). |
| 8 | `sale_details` | Transaksi | Detail item penjualan beserta snapshot nama produk, harga satuan akhir, dan subtotal. |
| 9 | `sale_detail_options` | Transaksi | Snapshot pilihan varian dan biaya tambahan yang dipilih pada setiap item penjualan. |
| 10 | `payments` | Transaksi | Pembayaran tunai (relasi 1:1 dengan `sales`), nominal bayar, dan kembalian. |
| 11 | `purchases` | Transaksi | Header transaksi pembelian stok dari supplier. |
| 12 | `purchase_details` | Transaksi | Detail produk yang dibeli beserta kuantitas dan harga beli. |
| 13 | `stock_movements` | Log/Audit | Riwayat seluruh pergerakan stok (`IN`, `OUT`, `ADJUSTMENT`) beserta referensi. |
| 14 | `cafe_settings` | Pengaturan | Identitas kafe dan teks footer untuk pencetakan struk. |

## 3. Aturan Relasi dan Integritas Data

1. **Integritas Referensial (`ON DELETE RESTRICT`)**:
   - `categories -> products`, `users -> sales`, `sales -> sale_details`, `products -> sale_details`, `sales -> payments`, `suppliers -> purchases`, `users -> purchases`, `purchases -> purchase_details`, `products -> purchase_details`, `products -> stock_movements`, `users -> stock_movements`, `sale_details -> sale_detail_options`, dan `product_option_values -> sale_detail_options` menggunakan `ON DELETE RESTRICT` agar data yang sudah terlibat transaksi tidak dapat dihapus secara fisik (BR-16).
   - `products -> product_option_groups` dan `product_option_groups -> product_option_values` menggunakan `ON DELETE CASCADE` untuk produk yang belum pernah dipakai dalam transaksi.
2. **Constraint Nilai (`CHECK`)**:
   - Harga, biaya tambahan, total transaksi, nominal bayar, dan kembalian bernilai non-negatif (`>= 0`).
   - Stok dan stok minimum produk bernilai non-negatif (`>= 0`, sesuai BR-05).
   - Kuantitas item pada `sale_details` dan `purchase_details` bernilai positif (`> 0`, sesuai BR-07).
   - `payments.amount_paid >= 0` dan satu transaksi penjualan hanya dapat memiliki satu pembayaran (`UNIQUE (sale_id)`).
   - Enum domain tervalidasi pada level DB: `role` (`ADMIN`, `KASIR`), `selection_type` (`SINGLE`, `MULTIPLE`), `service_type` (`DINE_IN`, `TAKEAWAY`), `status` (`PENDING`, `COMPLETED`, `CANCELLED`), `payment_method` (`TUNAI`), `payment_status` (`PAID`, `FAILED`), `movement_type` (`IN`, `OUT`, `ADJUSTMENT`), dan `reference_type` (`SALE`, `PURCHASE`, `ADJUSTMENT`, `INITIAL`).
3. **Unik & Indeks Case-Insensitive**:
   - Indeks unik case-insensitive pada `LOWER(users.username)`, `LOWER(categories.name)`, `LOWER(suppliers.name)`, dan `(products.category_id, LOWER(products.name))`.
   - Indeks pencarian dan laporan pada tanggal transaksi (`sales.sale_date`, `purchases.purchase_date`, `payments.payment_date`, `stock_movements.created_at`) serta foreign key terkait.
