-- ============================================================================
-- Schema Database PostgreSQL: Warkop Agam Medan — Cafe Management & POS
-- Terdiri dari 14 tabel sesuai PRD v1.1
-- ============================================================================

-- Bersihkan tabel jika ingin reset skema dari awal (urutan memperhatikan FK)
DROP TABLE IF EXISTS sale_detail_options CASCADE;
DROP TABLE IF EXISTS payments CASCADE;
DROP TABLE IF EXISTS sale_details CASCADE;
DROP TABLE IF EXISTS sales CASCADE;
DROP TABLE IF EXISTS purchase_details CASCADE;
DROP TABLE IF EXISTS purchases CASCADE;
DROP TABLE IF EXISTS stock_movements CASCADE;
DROP TABLE IF EXISTS product_option_values CASCADE;
DROP TABLE IF EXISTS product_option_groups CASCADE;
DROP TABLE IF EXISTS products CASCADE;
DROP TABLE IF EXISTS categories CASCADE;
DROP TABLE IF EXISTS suppliers CASCADE;
DROP TABLE IF EXISTS users CASCADE;
DROP TABLE IF EXISTS cafe_settings CASCADE;

-- ============================================================================
-- 1. Tabel users (Akun Admin dan Kasir)
-- ============================================================================
CREATE TABLE users (
    id              SERIAL PRIMARY KEY,
    full_name       VARCHAR(100) NOT NULL CHECK (LENGTH(TRIM(full_name)) > 0),
    username        VARCHAR(50)  NOT NULL UNIQUE CHECK (LENGTH(TRIM(username)) >= 3),
    password_hash   VARCHAR(255) NOT NULL CHECK (LENGTH(TRIM(password_hash)) > 0),
    role            VARCHAR(20)  NOT NULL CHECK (role IN ('ADMIN', 'KASIR')),
    is_active       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX uq_users_username_lower ON users (LOWER(username));

-- ============================================================================
-- 2. Tabel categories (Kategori Produk)
-- ============================================================================
CREATE TABLE categories (
    id              SERIAL PRIMARY KEY,
    name            VARCHAR(100) NOT NULL UNIQUE CHECK (LENGTH(TRIM(name)) > 0),
    description     TEXT         NOT NULL DEFAULT '',
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX uq_categories_name_lower ON categories (LOWER(name));

-- ============================================================================
-- 3. Tabel products (Katalog Produk, Harga, dan Stok)
-- ============================================================================
CREATE TABLE products (
    id              SERIAL PRIMARY KEY,
    category_id     INTEGER        NOT NULL REFERENCES categories(id) ON DELETE RESTRICT,
    name            VARCHAR(120)   NOT NULL CHECK (LENGTH(TRIM(name)) > 0),
    description     TEXT           NOT NULL DEFAULT '',
    price           NUMERIC(12, 2) NOT NULL CHECK (price >= 0),
    stock           INTEGER        NOT NULL DEFAULT 0 CHECK (stock >= 0),
    min_stock       INTEGER        NOT NULL DEFAULT 0 CHECK (min_stock >= 0),
    is_available    BOOLEAN        NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_products_category_name UNIQUE (category_id, name)
);

CREATE UNIQUE INDEX uq_products_category_name_lower ON products (category_id, LOWER(name));
CREATE INDEX idx_products_category_id ON products (category_id);
CREATE INDEX idx_products_available ON products (is_available);
CREATE INDEX idx_products_low_stock ON products (stock, min_stock);

-- ============================================================================
-- 4. Tabel product_option_groups (Kelompok Pilihan/Varian Menu)
-- ============================================================================
CREATE TABLE product_option_groups (
    id              SERIAL PRIMARY KEY,
    product_id      INTEGER      NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    group_name      VARCHAR(100) NOT NULL CHECK (LENGTH(TRIM(group_name)) > 0),
    selection_type  VARCHAR(20)  NOT NULL DEFAULT 'SINGLE' CHECK (selection_type IN ('SINGLE', 'MULTIPLE')),
    is_required     BOOLEAN      NOT NULL DEFAULT FALSE,
    min_select      INTEGER      NOT NULL DEFAULT 0 CHECK (min_select >= 0),
    max_select      INTEGER      NOT NULL DEFAULT 1 CHECK (max_select >= 1),
    CONSTRAINT uq_option_groups_product_name UNIQUE (product_id, group_name),
    CONSTRAINT chk_option_group_select_bounds CHECK (min_select <= max_select),
    CONSTRAINT chk_option_group_required_min CHECK (NOT is_required OR min_select >= 1),
    CONSTRAINT chk_option_group_single_max CHECK (selection_type <> 'SINGLE' OR max_select = 1)
);

CREATE INDEX idx_product_option_groups_product_id ON product_option_groups (product_id);

-- ============================================================================
-- 5. Tabel product_option_values (Nilai Pilihan & Tambahan Harga)
-- ============================================================================
CREATE TABLE product_option_values (
    id                SERIAL PRIMARY KEY,
    group_id          INTEGER        NOT NULL REFERENCES product_option_groups(id) ON DELETE CASCADE,
    option_name       VARCHAR(100)   NOT NULL CHECK (LENGTH(TRIM(option_name)) > 0),
    additional_price  NUMERIC(12, 2) NOT NULL DEFAULT 0 CHECK (additional_price >= 0),
    is_active         BOOLEAN        NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_option_values_group_name UNIQUE (group_id, option_name)
);

CREATE INDEX idx_product_option_values_group_id ON product_option_values (group_id);

-- ============================================================================
-- 6. Tabel suppliers (Data Pemasok)
-- ============================================================================
CREATE TABLE suppliers (
    id              SERIAL PRIMARY KEY,
    name            VARCHAR(120) NOT NULL UNIQUE CHECK (LENGTH(TRIM(name)) > 0),
    phone           VARCHAR(25)  NOT NULL CHECK (LENGTH(TRIM(phone)) >= 8),
    address         TEXT         NOT NULL CHECK (LENGTH(TRIM(address)) > 0),
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX uq_suppliers_name_lower ON suppliers (LOWER(name));

-- ============================================================================
-- 7. Tabel sales (Header Penjualan POS)
-- ============================================================================
CREATE TABLE sales (
    id              SERIAL PRIMARY KEY,
    user_id         INTEGER        NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    sale_number     VARCHAR(30)    NOT NULL UNIQUE CHECK (LENGTH(TRIM(sale_number)) > 0),
    service_type    VARCHAR(20)    NOT NULL CHECK (service_type IN ('DINE_IN', 'TAKEAWAY')),
    table_number    VARCHAR(20),
    total_amount    NUMERIC(14, 2) NOT NULL CHECK (total_amount >= 0),
    status          VARCHAR(20)    NOT NULL DEFAULT 'COMPLETED' CHECK (status IN ('PENDING', 'COMPLETED', 'CANCELLED')),
    sale_date       TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_sales_user_id ON sales (user_id);
CREATE INDEX idx_sales_sale_date ON sales (sale_date DESC);
CREATE INDEX idx_sales_status ON sales (status);

-- ============================================================================
-- 8. Tabel sale_details (Detail Item Terjual)
-- ============================================================================
CREATE TABLE sale_details (
    id                      SERIAL PRIMARY KEY,
    sale_id                 INTEGER        NOT NULL REFERENCES sales(id) ON DELETE RESTRICT,
    product_id              INTEGER        NOT NULL REFERENCES products(id) ON DELETE RESTRICT,
    product_name_snapshot   VARCHAR(120)   NOT NULL CHECK (LENGTH(TRIM(product_name_snapshot)) > 0),
    quantity                INTEGER        NOT NULL CHECK (quantity > 0),
    unit_price_snapshot     NUMERIC(12, 2) NOT NULL CHECK (unit_price_snapshot >= 0),
    subtotal                NUMERIC(14, 2) NOT NULL CHECK (subtotal >= 0)
);

CREATE INDEX idx_sale_details_sale_id ON sale_details (sale_id);
CREATE INDEX idx_sale_details_product_id ON sale_details (product_id);

-- ============================================================================
-- 9. Tabel sale_detail_options (Snapshot Opsi Menu pada Item Penjualan)
-- ============================================================================
CREATE TABLE sale_detail_options (
    id                          SERIAL PRIMARY KEY,
    sale_detail_id              INTEGER        NOT NULL REFERENCES sale_details(id) ON DELETE RESTRICT,
    option_value_id             INTEGER        REFERENCES product_option_values(id) ON DELETE RESTRICT,
    option_name_snapshot        VARCHAR(100)   NOT NULL CHECK (LENGTH(TRIM(option_name_snapshot)) > 0),
    additional_price_snapshot   NUMERIC(12, 2) NOT NULL DEFAULT 0 CHECK (additional_price_snapshot >= 0)
);

CREATE INDEX idx_sale_detail_options_detail_id ON sale_detail_options (sale_detail_id);

-- ============================================================================
-- 10. Tabel payments (Pembayaran Tunai — 1:1 terhadap sales)
-- ============================================================================
CREATE TABLE payments (
    id              SERIAL PRIMARY KEY,
    sale_id         INTEGER        NOT NULL UNIQUE REFERENCES sales(id) ON DELETE RESTRICT,
    payment_method  VARCHAR(20)    NOT NULL DEFAULT 'TUNAI' CHECK (payment_method IN ('TUNAI')),
    amount_paid     NUMERIC(14, 2) NOT NULL CHECK (amount_paid >= 0),
    change_amount   NUMERIC(14, 2) NOT NULL CHECK (change_amount >= 0),
    payment_status  VARCHAR(20)    NOT NULL DEFAULT 'PAID' CHECK (payment_status IN ('PAID', 'FAILED')),
    payment_date    TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_payments_payment_date ON payments (payment_date DESC);

-- ============================================================================
-- 11. Tabel purchases (Header Pembelian Stok)
-- ============================================================================
CREATE TABLE purchases (
    id              SERIAL PRIMARY KEY,
    supplier_id     INTEGER        NOT NULL REFERENCES suppliers(id) ON DELETE RESTRICT,
    user_id         INTEGER        NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    purchase_number VARCHAR(30)    NOT NULL UNIQUE CHECK (LENGTH(TRIM(purchase_number)) > 0),
    total_amount    NUMERIC(14, 2) NOT NULL CHECK (total_amount >= 0),
    purchase_date   TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_purchases_supplier_id ON purchases (supplier_id);
CREATE INDEX idx_purchases_user_id ON purchases (user_id);
CREATE INDEX idx_purchases_purchase_date ON purchases (purchase_date DESC);

-- ============================================================================
-- 12. Tabel purchase_details (Detail Produk yang Dibeli)
-- ============================================================================
CREATE TABLE purchase_details (
    id              SERIAL PRIMARY KEY,
    purchase_id     INTEGER        NOT NULL REFERENCES purchases(id) ON DELETE RESTRICT,
    product_id      INTEGER        NOT NULL REFERENCES products(id) ON DELETE RESTRICT,
    quantity        INTEGER        NOT NULL CHECK (quantity > 0),
    purchase_price  NUMERIC(12, 2) NOT NULL CHECK (purchase_price >= 0),
    subtotal        NUMERIC(14, 2) NOT NULL CHECK (subtotal >= 0)
);

CREATE INDEX idx_purchase_details_purchase_id ON purchase_details (purchase_id);
CREATE INDEX idx_purchase_details_product_id ON purchase_details (product_id);

-- ============================================================================
-- 13. Tabel stock_movements (Riwayat Perubahan Stok)
-- ============================================================================
CREATE TABLE stock_movements (
    id              SERIAL PRIMARY KEY,
    product_id      INTEGER     NOT NULL REFERENCES products(id) ON DELETE RESTRICT,
    user_id         INTEGER     NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    movement_type   VARCHAR(20) NOT NULL CHECK (movement_type IN ('IN', 'OUT', 'ADJUSTMENT')),
    quantity        INTEGER     NOT NULL CHECK (quantity <> 0),
    reference_type  VARCHAR(30) NOT NULL CHECK (reference_type IN ('SALE', 'PURCHASE', 'ADJUSTMENT', 'INITIAL')),
    reference_id    INTEGER,
    notes           TEXT        NOT NULL DEFAULT '',
    created_at      TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_stock_movements_product_id ON stock_movements (product_id);
CREATE INDEX idx_stock_movements_created_at ON stock_movements (created_at DESC);
CREATE INDEX idx_stock_movements_reference ON stock_movements (reference_type, reference_id);

-- ============================================================================
-- 14. Tabel cafe_settings (Informasi Kafe dan Struk)
-- ============================================================================
CREATE TABLE cafe_settings (
    id              SERIAL PRIMARY KEY,
    cafe_name       VARCHAR(120) NOT NULL CHECK (LENGTH(TRIM(cafe_name)) > 0),
    address         TEXT         NOT NULL CHECK (LENGTH(TRIM(address)) > 0),
    phone           VARCHAR(25)  NOT NULL CHECK (LENGTH(TRIM(phone)) >= 8),
    receipt_footer  TEXT         NOT NULL DEFAULT ''
);
