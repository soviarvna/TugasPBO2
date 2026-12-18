package model;

import java.time.LocalDateTime;

/**
 * Subclass of Kendaraan for motorcycles.
 */
public class Motor extends Kendaraan {
    private static final double TARIF_PER_JAM = 2000.0;

    public Motor(String platNomor, LocalDateTime waktuMasuk) {
        super(platNomor, waktuMasuk);
    }

    @Override
    public double hitungBiaya(long durasiJam) {
        return Math.max(1L, durasiJam) * TARIF_PER_JAM;
    }

    @Override
    public String getJenis() {
        return "MOTOR";
    }
}
