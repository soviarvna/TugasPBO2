# Sistem Monitoring Parkir Otomatis

Aplikasi desktop berbasis **Java Swing (GUI)** untuk memantau ketersediaan slot parkir dan mengelola transaksi keluar-masuk kendaraan secara real-time menggunakan **Pemrograman Berorientasi Objek (PBO/OOP)**, **Multithreading**, dan **JDBC MySQL** (tanpa Maven/Gradle).

## Identitas Mahasiswa
- **Nama:** SOVIA ROVANA FIKRI
- **NIM:** F1D02510027
- **Kelas:** B

---

## Fitur Utama

1. **Peta Slot Parkir Visual (Real-Time)**
   - Grid kotak berwarna: **Hijau (`KOSONG`)** dan **Merah (`TERISI`)**.
   - Menampilkan kode slot (`M1`, `A1`, `T1`, dll.), jenis slot (`MOTOR`, `MOBIL`, `TRUK`), status, serta plat nomor kendaraan yang sedang terparkir.
2. **Kontrol Manual (CRUD Lengkap)**
   - **Parkir Masuk (Create + Transaction):** Memasukkan kendaraan baru dan otomatis menempati slot kosong sesuai jenisnya.
   - **Parkir Keluar (Update + Transaction):** Menyelesaikan tiket aktif, menghitung biaya parkir secara polimorfik, dan mengosongkan kembali slot.
   - **Edit Plat Nomor (Update):** Mengubah plat nomor pada tiket yang dipilih di tabel.
   - **Hapus Tiket (Delete + Transaction):** Menghapus riwayat tiket (jika tiket masih `AKTIF`, slot otomatis dikembalikan menjadi `KOSONG`).
3. **Simulasi Parkir Otomatis (Multithreading)**
   - Tombol **Start Simulasi** dan **Stop Simulasi** menjalankan thread latar belakang yang mensimulasikan kendaraan masuk dan keluar secara berkala dengan sinkronisasi (`synchronized` + `SELECT ... FOR UPDATE`).
4. **Tabel Log/Tiket Parkir & Ringkasan**
   - `JTable` menampilkan riwayat tiket (`AKTIF` dan `SELESAI`), lengkap dengan informasi jumlah **Slot Tersedia** dan **Total Pendapatan**.

---

## Arsitektur & Konsep yang Diterapkan

### 1. Penerapan PBO (OOP) — Package `model`
- **Abstract Class & Inheritance:** `Kendaraan` adalah abstract class dengan atribut `platNomor`, `waktuMasuk`, serta abstract method `hitungBiaya(long durasiJam)` dan `getJenis()`.
- **Polymorphism:** Class `Motor` (Rp 2.000/jam), `Mobil` (Rp 5.000/jam), dan `Truk` (Rp 10.000/jam) meng-override `hitungBiaya(long durasiJam)` dengan tarif berbeda.
- **Model Tabel:** `SlotParkir` dan `TiketParkir` merepresentasikan entitas tabel database.

### 2. DAO & JDBC Transaction — Package `util` & `dao`
- `DatabaseConnection` mengelola koneksi JDBC ke MySQL (`db_parkir_otomatis`).
- `SlotParkirDAO` dan `TiketParkirDAO` mengimplementasikan operasi **CRUD** menggunakan `Connection`, `PreparedStatement`, dan `ResultSet`.
- **Transaction (`conn.setAutoCommit(false)`, `conn.commit()`, `conn.rollback()`):**
  - **Kendaraan Masuk:** Mencari & mengunci slot kosong (`FOR UPDATE`) -> `INSERT` ke `tiket_parkir` -> `UPDATE` `slot_parkir` menjadi `'TERISI'`.
  - **Kendaraan Keluar:** Membaca tiket aktif -> menghitung biaya -> `UPDATE` `tiket_parkir` (`waktu_keluar`, `biaya`, `status_tiket = 'SELESAI'`) -> `UPDATE` `slot_parkir` menjadi `'KOSONG'`.

### 3. Pola Thread & GUI (`DB on Thread -> invokeLater -> UI`) — Package `service` & `view`
- Seluruh operasi database dijalankan pada background `Thread` agar **Event Dispatch Thread (EDT)** tetap responsif dan tidak macet.
- Alur interaksi UI:
  1. **Click Handler** menonaktifkan tombol aksi dan mengubah label status menjadi `"Saving..."` / `"Loading..."`.
  2. **Background Thread** mengeksekusi query JDBC melalui `ParkirService`.
  3. **`SwingUtilities.invokeLater(...)`** memperbarui grid slot parkir, `JTable`, ringkasan pendapatan, mengaktifkan kembali tombol, dan mengubah status menjadi `"Saved!"` / `"Ready"`.
- **Sinkronisasi:** `ParkirService` menggunakan `synchronized (parkingLock)` agar aksi manual dan `SimulasiParkirService` tidak mengalami *race condition*.

---

## Struktur Folder Proyek

```text
TUGAS_PIA/
├── database.sql
├── README.md
├── lib/
│   └── mysql-connector-j-26.10.0.jar
└── src/
    ├── Main.java
    ├── model/
    │   ├── Kendaraan.java
    │   ├── Motor.java
    │   ├── Mobil.java
    │   ├── Truk.java
    │   ├── SlotParkir.java
    │   └── TiketParkir.java
    ├── util/
    │   └── DatabaseConnection.java
    ├── dao/
    │   ├── SlotParkirDAO.java
    │   └── TiketParkirDAO.java
    ├── service/
    │   ├── ParkirService.java
    │   └── SimulasiParkirService.java
    └── view/
        └── ParkirFrame.java
```

---

## Cara Import `database.sql` ke MySQL

1. Pastikan layanan **MySQL** (XAMPP / Laragon / MySQL Server) sudah berjalan.
2. **Opsi A — Via phpMyAdmin:**
   - Buka `http://localhost/phpmyadmin`.
   - Klik tab **Import**, pilih file `database.sql`, lalu klik **Go / Kirim**.
3. **Opsi B — Via Terminal / Command Prompt:**
   ```bash
   mysql -u root -p < database.sql
   ```
   *(Tekan Enter jika password root kosong).*
4. Jika MySQL Anda menggunakan username/password selain `root` tanpa password, sesuaikan konstanta `USER` dan `PASSWORD` di [DatabaseConnection.java](src/util/DatabaseConnection.java).

---

## Panduan Setup `mysql-connector-j.jar` di VS Code & Menjalankan Program

1. Pastikan file `mysql-connector-j-26.10.0.jar` sudah berada di dalam folder `lib/` pada root proyek.
2. Buka folder proyek `TUGAS_PIA` di **Visual Studio Code** (pastikan ekstensi **Extension Pack for Java** sudah terpasang).
3. Pada panel **Explorer** di sebelah kiri, buka bagian **JAVA PROJECTS**.
4. Expand proyek Anda, lalu cari bagian **Referenced Libraries**.
5. Klik ikon **`+` (Add)** di sebelah **Referenced Libraries**, lalu pilih file `lib/mysql-connector-j-26.10.0.jar`.
6. Buka file `src/Main.java`, lalu klik tombol **Run** di atas method `main` (atau tekan `F5`).

### Menjalankan via Terminal (PowerShell)

```powershell
# Kompilasi
$files = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -cp "lib/mysql-connector-j-26.10.0.jar" -d bin $files

# Jalankan aplikasi
java -cp "bin;lib/mysql-connector-j-26.10.0.jar" Main
```
