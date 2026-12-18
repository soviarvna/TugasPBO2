package model;

import java.time.LocalDateTime;

/**
 * Abstract base class representing a vehicle entering the parking area.
 */
public abstract class Kendaraan {
    private String platNomor;
    private LocalDateTime waktuMasuk;

    public Kendaraan(String platNomor, LocalDateTime waktuMasuk) {
        this.platNomor = platNomor;
        this.waktuMasuk = waktuMasuk;
    }

    public String getPlatNomor() {
        return platNomor;
    }

    public void setPlatNomor(String platNomor) {
        this.platNomor = platNomor;
    }

    public LocalDateTime getWaktuMasuk() {
        return waktuMasuk;
    }

    public void setWaktuMasuk(LocalDateTime waktuMasuk) {
        this.waktuMasuk = waktuMasuk;
    }

    /**
     * Calculates parking fee based on parking duration in hours.
     *
     * @param durasiJam duration in hours
     * @return calculated fee in IDR
     */
    public abstract double hitungBiaya(long durasiJam);

    /**
     * Returns the vehicle type matching database ENUM ('MOTOR', 'MOBIL', 'TRUK').
     */
    public abstract String getJenis();

    /**
     * Factory method to instantiate the concrete Kendaraan subclass polymorphically.
     */
    public static Kendaraan create(String jenis, String platNomor, LocalDateTime waktuMasuk) {
        if (jenis == null) {
            throw new IllegalArgumentException("Jenis kendaraan tidak boleh kosong.");
        }
        switch (jenis.toUpperCase()) {
            case "MOTOR":
                return new Motor(platNomor, waktuMasuk);
            case "MOBIL":
                return new Mobil(platNomor, waktuMasuk);
            case "TRUK":
                return new Truk(platNomor, waktuMasuk);
            default:
                throw new IllegalArgumentException("Jenis kendaraan tidak dikenal: " + jenis);
        }
    }
}
