package model;

import java.time.LocalDateTime;

/**
 * Subclass of Kendaraan for cars.
 */
public class Mobil extends Kendaraan {
    private static final double TARIF_PER_JAM = 5000.0;

    public Mobil(String platNomor, LocalDateTime waktuMasuk) {
        super(platNomor, waktuMasuk);
    }

    @Override
    public double hitungBiaya(long durasiJam) {
        return Math.max(1L, durasiJam) * TARIF_PER_JAM;
    }

    @Override
    public String getJenis() {
        return "MOBIL";
    }
}
