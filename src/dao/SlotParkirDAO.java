package dao;

import model.SlotParkir;
import util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for slot_parkir table (CRUD).
 */
public class SlotParkirDAO {

    /**
     * Create: Adds a new parking slot.
     */
    public boolean createSlot(SlotParkir slot) throws SQLException {
        String sql = "INSERT INTO slot_parkir (kode_slot, jenis_slot, status) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, slot.getKodeSlot());
            ps.setString(2, slot.getJenisSlot());
            ps.setString(3, slot.getStatus() != null ? slot.getStatus() : "KOSONG");
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Read: Retrieves all parking slots along with the active license plate if occupied.
     */
    public List<SlotParkir> getAllSlots() throws SQLException {
        String sql = "SELECT s.id_slot, s.kode_slot, s.jenis_slot, s.status, t.plat_nomor " +
                     "FROM slot_parkir s " +
                     "LEFT JOIN tiket_parkir t ON s.id_slot = t.id_slot AND t.status_tiket = 'AKTIF' " +
                     "ORDER BY s.id_slot ASC";
        List<SlotParkir> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                SlotParkir slot = new SlotParkir(
                        rs.getInt("id_slot"),
                        rs.getString("kode_slot"),
                        rs.getString("jenis_slot"),
                        rs.getString("status")
                );
                slot.setPlatNomorAktif(rs.getString("plat_nomor"));
                list.add(slot);
            }
        }
        return list;
    }

    /**
     * Update: Updates the status of a parking slot.
     */
    public boolean updateStatusSlot(int idSlot, String status) throws SQLException {
        String sql = "UPDATE slot_parkir SET status = ? WHERE id_slot = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, idSlot);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Delete: Deletes a parking slot by ID.
     */
    public boolean deleteSlot(int idSlot) throws SQLException {
        String sql = "DELETE FROM slot_parkir WHERE id_slot = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSlot);
            return ps.executeUpdate() > 0;
        }
    }
}
