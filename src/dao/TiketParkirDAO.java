package dao;

import model.Kendaraan;
import model.TiketParkir;
import util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for tiket_parkir table (CRUD + JDBC Transactions).
 */
public class TiketParkirDAO {

    /**
     * Create (Transaction): Assigns an empty slot matching the vehicle type,
     * inserts a new active ticket, and marks the slot as TERISI.
     */
    public TiketParkir masukParkir(Kendaraan kendaraan) throws SQLException {
        String findSlotSql = "SELECT id_slot, kode_slot FROM slot_parkir " +
                             "WHERE jenis_slot = ? AND status = 'KOSONG' " +
                             "ORDER BY id_slot ASC LIMIT 1 FOR UPDATE";
        String insertTiketSql = "INSERT INTO tiket_parkir " +
                                "(plat_nomor, jenis_kendaraan, id_slot, waktu_masuk, biaya, status_tiket) " +
                                "VALUES (?, ?, ?, ?, 0, 'AKTIF')";
        String updateSlotSql = "UPDATE slot_parkir SET status = 'TERISI' WHERE id_slot = ?";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            int idSlot;
            String kodeSlot;
            try (PreparedStatement psFind = conn.prepareStatement(findSlotSql)) {
                psFind.setString(1, kendaraan.getJenis());
                try (ResultSet rs = psFind.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return null; // No empty slot available for this vehicle type
                    }
                    idSlot = rs.getInt("id_slot");
                    kodeSlot = rs.getString("kode_slot");
                }
            }

            int idTiket = 0;
            try (PreparedStatement psInsert = conn.prepareStatement(insertTiketSql, Statement.RETURN_GENERATED_KEYS)) {
                psInsert.setString(1, kendaraan.getPlatNomor().toUpperCase());
                psInsert.setString(2, kendaraan.getJenis());
                psInsert.setInt(3, idSlot);
                psInsert.setTimestamp(4, Timestamp.valueOf(kendaraan.getWaktuMasuk()));
                psInsert.executeUpdate();
                try (ResultSet keys = psInsert.getGeneratedKeys()) {
                    if (keys.next()) {
                        idTiket = keys.getInt(1);
                    }
                }
            }

            try (PreparedStatement psUpdateSlot = conn.prepareStatement(updateSlotSql)) {
                psUpdateSlot.setInt(1, idSlot);
                psUpdateSlot.executeUpdate();
            }

            conn.commit();

            TiketParkir tiket = new TiketParkir();
            tiket.setIdTiket(idTiket);
            tiket.setPlatNomor(kendaraan.getPlatNomor().toUpperCase());
            tiket.setJenisKendaraan(kendaraan.getJenis());
            tiket.setIdSlot(idSlot);
            tiket.setKodeSlot(kodeSlot);
            tiket.setWaktuMasuk(kendaraan.getWaktuMasuk());
            tiket.setBiaya(0);
            tiket.setStatusTiket("AKTIF");
            return tiket;
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    /**
     * Update (Transaction): Completes an active parking ticket, calculates fee
     * polymorphically via Kendaraan, and frees the slot back to KOSONG.
     */
    public TiketParkir keluarParkir(int idTiket) throws SQLException {
        String findTiketSql = "SELECT t.id_tiket, t.plat_nomor, t.jenis_kendaraan, t.id_slot, " +
                              "s.kode_slot, t.waktu_masuk " +
                              "FROM tiket_parkir t " +
                              "JOIN slot_parkir s ON t.id_slot = s.id_slot " +
                              "WHERE t.id_tiket = ? AND t.status_tiket = 'AKTIF' FOR UPDATE";
        String updateTiketSql = "UPDATE tiket_parkir " +
                                "SET waktu_keluar = ?, biaya = ?, status_tiket = 'SELESAI' " +
                                "WHERE id_tiket = ?";
        String updateSlotSql = "UPDATE slot_parkir SET status = 'KOSONG' WHERE id_slot = ?";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            String platNomor;
            String jenis;
            int idSlot;
            String kodeSlot;
            LocalDateTime waktuMasuk;

            try (PreparedStatement psFind = conn.prepareStatement(findTiketSql)) {
                psFind.setInt(1, idTiket);
                try (ResultSet rs = psFind.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return null;
                    }
                    platNomor = rs.getString("plat_nomor");
                    jenis = rs.getString("jenis_kendaraan");
                    idSlot = rs.getInt("id_slot");
                    kodeSlot = rs.getString("kode_slot");
                    waktuMasuk = rs.getTimestamp("waktu_masuk").toLocalDateTime();
                }
            }

            LocalDateTime waktuKeluar = LocalDateTime.now();
            long menit = Math.max(1L, Duration.between(waktuMasuk, waktuKeluar).toMinutes());
            long durasiJam = (long) Math.ceil(menit / 60.0);

            Kendaraan kendaraan = Kendaraan.create(jenis, platNomor, waktuMasuk);
            double biaya = kendaraan.hitungBiaya(durasiJam);

            try (PreparedStatement psUpdateTiket = conn.prepareStatement(updateTiketSql)) {
                psUpdateTiket.setTimestamp(1, Timestamp.valueOf(waktuKeluar));
                psUpdateTiket.setDouble(2, biaya);
                psUpdateTiket.setInt(3, idTiket);
                psUpdateTiket.executeUpdate();
            }

            try (PreparedStatement psUpdateSlot = conn.prepareStatement(updateSlotSql)) {
                psUpdateSlot.setInt(1, idSlot);
                psUpdateSlot.executeUpdate();
            }

            conn.commit();

            TiketParkir tiket = new TiketParkir();
            tiket.setIdTiket(idTiket);
            tiket.setPlatNomor(platNomor);
            tiket.setJenisKendaraan(jenis);
            tiket.setIdSlot(idSlot);
            tiket.setKodeSlot(kodeSlot);
            tiket.setWaktuMasuk(waktuMasuk);
            tiket.setWaktuKeluar(waktuKeluar);
            tiket.setBiaya(biaya);
            tiket.setStatusTiket("SELESAI");
            return tiket;
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    /**
     * Read: Retrieves all parking tickets (newest first) joined with slot code.
     */
    public List<TiketParkir> getAllTiket() throws SQLException {
        String sql = "SELECT t.id_tiket, t.plat_nomor, t.jenis_kendaraan, t.id_slot, s.kode_slot, " +
                     "t.waktu_masuk, t.waktu_keluar, t.biaya, t.status_tiket " +
                     "FROM tiket_parkir t " +
                     "JOIN slot_parkir s ON t.id_slot = s.id_slot " +
                     "ORDER BY t.id_tiket DESC";
        List<TiketParkir> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    /**
     * Read: Retrieves only active parking tickets.
     */
    public List<TiketParkir> getTiketAktif() throws SQLException {
        String sql = "SELECT t.id_tiket, t.plat_nomor, t.jenis_kendaraan, t.id_slot, s.kode_slot, " +
                     "t.waktu_masuk, t.waktu_keluar, t.biaya, t.status_tiket " +
                     "FROM tiket_parkir t " +
                     "JOIN slot_parkir s ON t.id_slot = s.id_slot " +
                     "WHERE t.status_tiket = 'AKTIF' " +
                     "ORDER BY t.id_tiket ASC";
        List<TiketParkir> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    /**
     * Update: Edits the license plate number of an existing ticket.
     */
    public boolean updatePlatNomor(int idTiket, String platBaru) throws SQLException {
        String sql = "UPDATE tiket_parkir SET plat_nomor = ? WHERE id_tiket = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, platBaru.toUpperCase());
            ps.setInt(2, idTiket);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Delete (Transaction): Deletes a ticket record. If the ticket was AKTIF,
     * its slot is automatically freed back to KOSONG.
     */
    public boolean deleteTiket(int idTiket) throws SQLException {
        String findSql = "SELECT id_slot, status_tiket FROM tiket_parkir WHERE id_tiket = ? FOR UPDATE";
        String freeSlotSql = "UPDATE slot_parkir SET status = 'KOSONG' WHERE id_slot = ?";
        String deleteSql = "DELETE FROM tiket_parkir WHERE id_tiket = ?";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            int idSlot = -1;
            String statusTiket = null;
            try (PreparedStatement psFind = conn.prepareStatement(findSql)) {
                psFind.setInt(1, idTiket);
                try (ResultSet rs = psFind.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return false;
                    }
                    idSlot = rs.getInt("id_slot");
                    statusTiket = rs.getString("status_tiket");
                }
            }

            if ("AKTIF".equals(statusTiket)) {
                try (PreparedStatement psFree = conn.prepareStatement(freeSlotSql)) {
                    psFree.setInt(1, idSlot);
                    psFree.executeUpdate();
                }
            }

            int affected;
            try (PreparedStatement psDelete = conn.prepareStatement(deleteSql)) {
                psDelete.setInt(1, idTiket);
                affected = psDelete.executeUpdate();
            }

            conn.commit();
            return affected > 0;
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    /**
     * Read: Calculates total revenue from completed tickets.
     */
    public double getTotalPendapatan() throws SQLException {
        String sql = "SELECT COALESCE(SUM(biaya), 0) AS total FROM tiket_parkir WHERE status_tiket = 'SELESAI'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble("total");
            }
        }
        return 0.0;
    }

    private TiketParkir mapRow(ResultSet rs) throws SQLException {
        TiketParkir tiket = new TiketParkir();
        tiket.setIdTiket(rs.getInt("id_tiket"));
        tiket.setPlatNomor(rs.getString("plat_nomor"));
        tiket.setJenisKendaraan(rs.getString("jenis_kendaraan"));
        tiket.setIdSlot(rs.getInt("id_slot"));
        tiket.setKodeSlot(rs.getString("kode_slot"));

        Timestamp masuk = rs.getTimestamp("waktu_masuk");
        if (masuk != null) {
            tiket.setWaktuMasuk(masuk.toLocalDateTime());
        }
        Timestamp keluar = rs.getTimestamp("waktu_keluar");
        if (keluar != null) {
            tiket.setWaktuKeluar(keluar.toLocalDateTime());
        }

        tiket.setBiaya(rs.getDouble("biaya"));
        tiket.setStatusTiket(rs.getString("status_tiket"));
        return tiket;
    }

    private void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
        }
    }

    private void closeQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }
}
