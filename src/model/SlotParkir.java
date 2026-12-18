package model;

/**
 * Model class representing a row in table slot_parkir.
 */
public class SlotParkir {
    private int idSlot;
    private String kodeSlot;
    private String jenisSlot;
    private String status;
    private String platNomorAktif;

    public SlotParkir() {
    }

    public SlotParkir(int idSlot, String kodeSlot, String jenisSlot, String status) {
        this.idSlot = idSlot;
        this.kodeSlot = kodeSlot;
        this.jenisSlot = jenisSlot;
        this.status = status;
    }

    public int getIdSlot() {
        return idSlot;
    }

    public void setIdSlot(int idSlot) {
        this.idSlot = idSlot;
    }

    public String getKodeSlot() {
        return kodeSlot;
    }

    public void setKodeSlot(String kodeSlot) {
        this.kodeSlot = kodeSlot;
    }

    public String getJenisSlot() {
        return jenisSlot;
    }

    public void setJenisSlot(String jenisSlot) {
        this.jenisSlot = jenisSlot;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPlatNomorAktif() {
        return platNomorAktif;
    }

    public void setPlatNomorAktif(String platNomorAktif) {
        this.platNomorAktif = platNomorAktif;
    }

    @Override
    public String toString() {
        return kodeSlot + " (" + jenisSlot + ") - " + status;
    }
}
