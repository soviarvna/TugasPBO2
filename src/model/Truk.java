package model;

import java.time.LocalDateTime;

/**
 * Subclass of Kendaraan for trucks.
 */
public class Truk extends Kendaraan {
    private static final double TARIF_PER_JAM = 10000.0;

    public Truk(String platNomor, LocalDateTime waktuMasuk) {
        super(platNomor, waktuMasuk);
    }

    @Override
    public double hitungBiaya(long durasiJam) {
        return Math.max(1L, durasiJam) * TARIF_PER_JAM;
    }

    @Override
    public String getJenis() {
        return "TRUK";
    }
}
