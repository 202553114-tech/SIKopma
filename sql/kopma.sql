-- =====================================================================
-- SIKopma - Sistem Informasi Kasir Koperasi Mahasiswa (UAS PBO, varian NIM akhir 4)
-- DDL 5 tabel + data contoh. Jalankan di MySQL 8 / MariaDB (engine InnoDB).
-- =====================================================================
DROP DATABASE IF EXISTS db_kopma;
CREATE DATABASE db_kopma CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE db_kopma;

-- 1. Petugas kasir (diisi lewat script; password disimpan sebagai SHA-256)
CREATE TABLE kasir (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    username  VARCHAR(30)  NOT NULL UNIQUE,
    password  CHAR(64)     NOT NULL,
    nama      VARCHAR(80)  NOT NULL
) ENGINE=InnoDB;

-- 2. Master pelanggan (kolom jenis: UMUM / ANGGOTA)
CREATE TABLE pelanggan (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    nama    VARCHAR(80)  NOT NULL,
    no_hp   VARCHAR(15)  NOT NULL,
    jenis   ENUM('UMUM','ANGGOTA') NOT NULL,
    alamat  VARCHAR(150) NULL,
    nim     VARCHAR(20)  NULL UNIQUE,
    prodi   VARCHAR(60)  NULL
) ENGINE=InnoDB;

-- 3. Master produk (kolom jenis: SATUAN / TIMBANG)
CREATE TABLE produk (
    kode    VARCHAR(10)  PRIMARY KEY,
    nama    VARCHAR(80)  NOT NULL,
    jenis   ENUM('SATUAN','TIMBANG') NOT NULL,
    harga   BIGINT       NOT NULL CHECK (harga > 0),
    stok    DECIMAL(10,2) NOT NULL CHECK (stok >= 0)
) ENGINE=InnoDB;

-- 4. Header nota penjualan
CREATE TABLE penjualan (
    no_nota       VARCHAR(20) PRIMARY KEY,
    tanggal       DATETIME    NOT NULL,
    id_pelanggan  INT         NOT NULL,
    id_kasir      INT         NOT NULL,
    total_bruto   BIGINT      NOT NULL,
    diskon        BIGINT      NOT NULL,
    total_bayar   BIGINT      NOT NULL,
    status        ENUM('SELESAI','BATAL') NOT NULL DEFAULT 'SELESAI',
    CONSTRAINT fk_penjualan_pelanggan FOREIGN KEY (id_pelanggan) REFERENCES pelanggan(id),
    CONSTRAINT fk_penjualan_kasir     FOREIGN KEY (id_kasir)     REFERENCES kasir(id)
) ENGINE=InnoDB;

-- 5. Detail nota penjualan
CREATE TABLE detail_penjualan (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    no_nota       VARCHAR(20)   NOT NULL,
    kode_produk   VARCHAR(10)   NOT NULL,
    jumlah        DECIMAL(10,2) NOT NULL,
    harga_satuan  BIGINT        NOT NULL,
    subtotal      BIGINT        NOT NULL,
    CONSTRAINT fk_detail_nota   FOREIGN KEY (no_nota)     REFERENCES penjualan(no_nota) ON DELETE CASCADE,
    CONSTRAINT fk_detail_produk FOREIGN KEY (kode_produk) REFERENCES produk(kode)
) ENGINE=InnoDB;

-- ---------------------- DATA CONTOH ----------------------
INSERT INTO kasir (username, password, nama) VALUES
 ('admin',  SHA2('admin123', 256),  'Galih Kusuma Wardana'),
 ('kasir1', SHA2('kasir123', 256),  'Petugas Kasir Satu');

INSERT INTO pelanggan (nama, no_hp, jenis, alamat, nim, prodi) VALUES
 ('Siti Aminah',          '081234567801', 'UMUM',    'Jl. Sunan Muria No. 12, Kudus', NULL, NULL),
 ('Agus Prasetyo',        '081234567802', 'UMUM',    'Jl. Ahmad Yani No. 5, Kudus',   NULL, NULL),
 ('Rina Wulandari',       '081234567803', 'UMUM',    'Desa Gondosari, Gebog',         NULL, NULL),
 ('Budi Santoso',         '081234567804', 'ANGGOTA', NULL, '202553101', 'Sistem Informasi'),
 ('Dewi Lestari',         '081234567805', 'ANGGOTA', NULL, '202553102', 'Teknik Informatika'),
 ('Galih Kusuma Wardana', '081234567806', 'ANGGOTA', NULL, '202553114', 'Sistem Informasi');

-- stok sudah dikurangi 3 transaksi contoh di bawah
INSERT INTO produk (kode, nama, jenis, harga, stok) VALUES
 ('P001', 'Buku Tulis 38 Lembar',  'SATUAN',  4500,   97),
 ('P002', 'Pulpen Standard',       'SATUAN',  3000,  150),
 ('P003', 'Air Mineral 600 ml',    'SATUAN',  3500,  196),
 ('P004', 'Mie Instan Goreng',     'SATUAN',  3200,  115),
 ('P005', 'Roti Tawar',            'SATUAN', 15000,   28),
 ('T001', 'Beras Premium',         'TIMBANG',14000,   77.5),
 ('T002', 'Gula Pasir',            'TIMBANG',17000,   48),
 ('T003', 'Telur Ayam',            'TIMBANG',28000,   38.5),
 ('T004', 'Minyak Goreng Curah',   'TIMBANG',16000,   60);

INSERT INTO penjualan (no_nota, tanggal, id_pelanggan, id_kasir, total_bruto, diskon, total_bayar, status) VALUES
 ('NJ20261215-0001', '2026-12-15 10:15:00', 4, 1,  48500,  4850,  43650, 'SELESAI'),
 ('NJ20261216-0001', '2026-12-16 13:40:00', 1, 2,  30000,     0,  30000, 'SELESAI'),
 ('NJ20261217-0001', '2026-12-17 09:05:00', 5, 1, 106000, 10600,  95400, 'SELESAI');

INSERT INTO detail_penjualan (no_nota, kode_produk, jumlah, harga_satuan, subtotal) VALUES
 ('NJ20261215-0001', 'P001', 3,   4500, 13500),
 ('NJ20261215-0001', 'T001', 2.5, 14000, 35000),
 ('NJ20261216-0001', 'P003', 4,   3500, 14000),
 ('NJ20261216-0001', 'P004', 5,   3200, 16000),
 ('NJ20261217-0001', 'T003', 1.5, 28000, 42000),
 ('NJ20261217-0001', 'T002', 2,   17000, 34000),
 ('NJ20261217-0001', 'P005', 2,   15000, 30000);
