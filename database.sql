-- ============================================================
-- Database: Sistem Monitoring Parkir Otomatis
-- ============================================================

DROP DATABASE IF EXISTS db_parkir_otomatis;
CREATE DATABASE db_parkir_otomatis;
USE db_parkir_otomatis;

-- ------------------------------------------------------------
-- Tabel 1: slot_parkir
-- ------------------------------------------------------------
CREATE TABLE slot_parkir (
    id_slot INT PRIMARY KEY AUTO_INCREMENT,
    kode_slot VARCHAR(10) UNIQUE NOT NULL,
    jenis_slot ENUM('MOTOR', 'MOBIL', 'TRUK') NOT NULL,
    status ENUM('KOSONG', 'TERISI') DEFAULT 'KOSONG'
);

-- ------------------------------------------------------------
-- Tabel 2: tiket_parkir
-- ------------------------------------------------------------
CREATE TABLE tiket_parkir (
    id_tiket INT PRIMARY KEY AUTO_INCREMENT,
    plat_nomor VARCHAR(15) NOT NULL,
    jenis_kendaraan ENUM('MOTOR', 'MOBIL', 'TRUK') NOT NULL,
    id_slot INT NOT NULL,
    waktu_masuk DATETIME NOT NULL,
    waktu_keluar DATETIME NULL,
    biaya DOUBLE DEFAULT 0,
    status_tiket ENUM('AKTIF', 'SELESAI') DEFAULT 'AKTIF',
    CONSTRAINT fk_tiket_slot FOREIGN KEY (id_slot)
        REFERENCES slot_parkir(id_slot)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

-- ------------------------------------------------------------
-- Data Awal: 12 Slot Parkir (Campuran MOTOR, MOBIL, TRUK)
-- ------------------------------------------------------------
INSERT INTO slot_parkir (kode_slot, jenis_slot, status) VALUES
('M1', 'MOTOR', 'KOSONG'),
('M2', 'MOTOR', 'KOSONG'),
('M3', 'MOTOR', 'KOSONG'),
('M4', 'MOTOR', 'KOSONG'),
('A1', 'MOBIL', 'KOSONG'),
('A2', 'MOBIL', 'KOSONG'),
('A3', 'MOBIL', 'KOSONG'),
('A4', 'MOBIL', 'KOSONG'),
('B1', 'MOBIL', 'KOSONG'),
('T1', 'TRUK', 'KOSONG'),
('T2', 'TRUK', 'KOSONG'),
('T3', 'TRUK', 'KOSONG');

-- ------------------------------------------------------------
-- Query Verifikasi
-- ------------------------------------------------------------
SHOW TABLES;
SELECT * FROM slot_parkir ORDER BY id_slot;
SELECT * FROM tiket_parkir ORDER BY id_tiket DESC;
SELECT jenis_slot, status, COUNT(*) AS jumlah FROM slot_parkir GROUP BY jenis_slot, status;
