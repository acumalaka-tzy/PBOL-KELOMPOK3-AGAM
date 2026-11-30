# Warkop Agam Medan — Cafe Management & Point of Sale (POS)

Aplikasi desktop berbasis **Java Swing**, **FlatLaf**, dan **PostgreSQL (JDBC)** untuk mendukung operasional **Warkop Agam Medan** (pengelolaan data master, stok, pembelian, transaksi POS kasir dengan varian/opsi menu, pembayaran tunai, struk, dan laporan operasional).

## Fitur Utama

- **Autentikasi & Hak Akses Berbasis Role (`Admin` & `Kasir`)**
- **Dashboard Operasional Real-Time** (omzet hari ini, jumlah transaksi, total produk, peringatan stok menipis, transaksi terbaru)
- **Manajemen Data Master**: Kategori, Produk & Menu (beserta varian/opsi), Supplier, dan Pengguna
- **Point of Sale (POS) Kasir**: pencarian & filter menu, dialog pilihan varian/topping, layanan `Dine-in` & `Takeaway`, perhitungan kembalian otomatis, dan pratinjau/cetak struk
- **Pembelian & Manajemen Stok**: transaksi pembelian dari supplier, penyesuaian stok dengan alasan, serta riwayat pergerakan stok (`stock_movements`)
- **Laporan & Ekspor**: riwayat transaksi, omzet harian/bulanan, produk terlaris, rekap pembelian, daftar stok menipis, serta ekspor ke `.csv` dan `.txt`

## Teknologi

- **Bahasa:** Java (JDK 21+)
- **GUI & Tema:** Java Swing + FlatLaf (`lib/flatlaf-3.5.4.jar`)
- **Database:** PostgreSQL + JDBC (`lib/postgresql-jdbc.jar`)
- **Arsitektur:** `View → Service → DAO → PostgreSQL`

## Prasyarat & Konfigurasi Database

1. Pastikan **PostgreSQL** sudah berjalan dan buat database baru bernama `warkop_agam_pos`.
2. Jalankan file SQL secara berurutan pada database `warkop_agam_pos`:
   - `database/schema.sql` (membuat 14 tabel dan relasi foreign key)
   - `database/seed.sql` (mengisi data awal: 10 user demo, 4 kategori, 61 menu Warkop Agam, supplier, dan opsi varian)
3. Salin `db.properties.example` menjadi `db.properties` di root proyek dan sesuaikan kredensial PostgreSQL Anda:
   ```properties
   db.url=jdbc:postgresql://localhost:5432/warkop_agam_pos
   db.username=postgres
   db.password=PASSWORD_POSTGRES_ANDA
   ```

## Cara Menjalankan Aplikasi

Kompilasi seluruh source code dan jalankan `com.cafe.Main` (Windows PowerShell):

```powershell
mkdir out -Force | Out-Null
$files = (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName })
javac -encoding UTF-8 -cp "lib/*" -d out $files
java -cp "out;lib/*" com.cafe.Main
```

## Akun Demo

| Role | Username | Password |
| :--- | :--- | :--- |
| **Admin** | `admin` | `admin123` |
| **Kasir** | `kasir` | `kasir123` |

## Struktur Repository

```text
├── src/com/cafe/
│   ├── Main.java
│   ├── config/          # Koneksi JDBC & manajemen transaksi
│   ├── model/           # Model domain (contract, master, report, transaction, user)
│   ├── exception/       # Custom exception bisnis & akses data
│   ├── dao/             # Kontrak DAO & implementasi JDBC PostgreSQL
│   ├── service/         # Logika bisnis (auth, master, transaction, report)
│   ├── util/            # Utilitas format, password, transaksi, validasi
│   └── view/            # GUI Swing + FlatLaf (theme, component, frame, panel, dialog)
├── test/                # Pengujian integrasi DAO & Service
├── database/            # schema.sql & seed.sql
├── docs/                # Dokumentasi ERD
├── lib/                 # postgresql-jdbc.jar & flatlaf-3.5.4.jar
├── db.properties.example
└── PRD_tubesPBOL.md
```
