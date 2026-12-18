package service;

import model.Kendaraan;
import model.TiketParkir;

import javax.swing.SwingUtilities;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

/**
 * Background thread service that simulates vehicles automatically entering and exiting.
 * Uses ParkirService synchronization and notifies the UI via SwingUtilities.invokeLater.
 */
public class SimulasiParkirService {
    private static final String[] JENIS_KENDARAAN = {"MOTOR", "MOBIL", "TRUK"};
    private static final String[] KODE_WILAYAH = {"B", "D", "F", "L", "N", "AB"};

    private final ParkirService parkirService;
    private final Consumer<String> onEventCallback;
    private final Random random = new Random();

    private volatile boolean running = false;
    private Thread workerThread;

    public SimulasiParkirService(ParkirService parkirService, Consumer<String> onEventCallback) {
        this.parkirService = parkirService;
        this.onEventCallback = onEventCallback;
    }

    public synchronized void start() {
        if (running) {
            return;
        }
        running = true;
        workerThread = new Thread(this::runSimulationLoop, "Simulasi-Parkir-Thread");
        workerThread.setDaemon(true);
        workerThread.start();
    }

    public synchronized void stop() {
        running = false;
        if (workerThread != null) {
            workerThread.interrupt();
        }
    }

    public boolean isRunning() {
        return running;
    }

    private void runSimulationLoop() {
        notifyUI("Simulasi otomatis berjalan...");
        while (running) {
            try {
                Thread.sleep(2500 + random.nextInt(1500));
                if (!running) {
                    break;
                }

                List<TiketParkir> aktifList = parkirService.getTiketAktif();
                boolean shouldEnter = aktifList.isEmpty() || (aktifList.size() < 8 && random.nextInt(100) < 60);

                if (shouldEnter) {
                    String jenis = JENIS_KENDARAAN[random.nextInt(JENIS_KENDARAAN.length)];
                    String plat = generateRandomPlate();
                    Kendaraan kendaraan = Kendaraan.create(jenis, plat, LocalDateTime.now());
                    TiketParkir tiket = parkirService.masukParkir(kendaraan);
                    if (tiket != null) {
                        notifyUI("Simulasi MASUK: " + tiket.getPlatNomor() + " (" + tiket.getJenisKendaraan() + ") -> Slot " + tiket.getKodeSlot());
                    } else {
                        notifyUI("Simulasi: Slot " + jenis + " penuh.");
                    }
                } else {
                    TiketParkir target = aktifList.get(random.nextInt(aktifList.size()));
                    TiketParkir selesai = parkirService.keluarParkir(target.getIdTiket());
                    if (selesai != null) {
                        notifyUI(String.format("Simulasi KELUAR: %s dari Slot %s (Biaya: Rp %,.0f)",
                                selesai.getPlatNomor(), selesai.getKodeSlot(), selesai.getBiaya()));
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (SQLException e) {
                notifyUI("Simulasi Error DB: " + e.getMessage());
            }
        }
        notifyUI("Simulasi dihentikan.");
    }

    private void notifyUI(String message) {
        if (onEventCallback != null) {
            SwingUtilities.invokeLater(() -> onEventCallback.accept(message));
        }
    }

    private String generateRandomPlate() {
        String prefix = KODE_WILAYAH[random.nextInt(KODE_WILAYAH.length)];
        int angka = 1000 + random.nextInt(9000);
        char c1 = (char) ('A' + random.nextInt(26));
        char c2 = (char) ('A' + random.nextInt(26));
        return prefix + " " + angka + " " + c1 + c2;
    }
}
