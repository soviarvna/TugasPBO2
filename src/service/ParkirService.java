package service;

import dao.SlotParkirDAO;
import dao.TiketParkirDAO;
import model.Kendaraan;
import model.SlotParkir;
import model.TiketParkir;

import java.sql.SQLException;
import java.util.List;

/**
 * Thread-safe service layer coordinating SlotParkirDAO and TiketParkirDAO.
 * Synchronization prevents race conditions between manual UI actions and the simulation thread.
 */
public class ParkirService {
    private final SlotParkirDAO slotDAO = new SlotParkirDAO();
    private final TiketParkirDAO tiketDAO = new TiketParkirDAO();
    private final Object parkingLock = new Object();

    public TiketParkir masukParkir(Kendaraan kendaraan) throws SQLException {
        synchronized (parkingLock) {
            return tiketDAO.masukParkir(kendaraan);
        }
    }

    public TiketParkir keluarParkir(int idTiket) throws SQLException {
        synchronized (parkingLock) {
            return tiketDAO.keluarParkir(idTiket);
        }
    }

    public boolean updatePlatNomor(int idTiket, String platBaru) throws SQLException {
        synchronized (parkingLock) {
            return tiketDAO.updatePlatNomor(idTiket, platBaru);
        }
    }

    public boolean deleteTiket(int idTiket) throws SQLException {
        synchronized (parkingLock) {
            return tiketDAO.deleteTiket(idTiket);
        }
    }

    public List<SlotParkir> getAllSlots() throws SQLException {
        synchronized (parkingLock) {
            return slotDAO.getAllSlots();
        }
    }

    public List<TiketParkir> getAllTiket() throws SQLException {
        synchronized (parkingLock) {
            return tiketDAO.getAllTiket();
        }
    }

    public List<TiketParkir> getTiketAktif() throws SQLException {
        synchronized (parkingLock) {
            return tiketDAO.getTiketAktif();
        }
    }

    public double getTotalPendapatan() throws SQLException {
        synchronized (parkingLock) {
            return tiketDAO.getTotalPendapatan();
        }
    }
}
