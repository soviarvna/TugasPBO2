package view;

import model.Kendaraan;
import model.SlotParkir;
import model.TiketParkir;
import service.ParkirService;
import service.SimulasiParkirService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Main Swing GUI frame for Sistem Monitoring Parkir Otomatis.
 * Follows the pattern: Click Handler -> Disable Button -> Status Label -> DB on Thread -> invokeLater -> Update UI.
 */
public class ParkirFrame extends JFrame {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final Color COLOR_KOSONG_BG = new Color(220, 247, 224);
    private static final Color COLOR_KOSONG_BORDER = new Color(46, 125, 50);
    private static final Color COLOR_TERISI_BG = new Color(255, 224, 224);
    private static final Color COLOR_TERISI_BORDER = new Color(198, 40, 40);

    private final ParkirService parkirService = new ParkirService();
    private final SimulasiParkirService simulasiService;

    // UI Components
    private JPanel slotGridPanel;
    private JTable tiketTable;
    private DefaultTableModel tableModel;

    private JTextField txtPlatNomor;
    private JComboBox<String> cmbJenis;

    private JButton btnMasuk;
    private JButton btnKeluar;
    private JButton btnEditPlat;
    private JButton btnHapus;
    private JButton btnRefresh;
    private JButton btnStartSimulasi;
    private JButton btnStopSimulasi;

    private JLabel lblStatus;
    private JLabel lblSlotSummary;
    private JLabel lblPendapatan;

    public ParkirFrame() {
        this.simulasiService = new SimulasiParkirService(parkirService, message -> {
            lblStatus.setText(message);
            refreshDataAsync("Loading...");
        });

        initUI();
        refreshDataAsync("Loading...");
    }

    private void initUI() {
        setTitle("Sistem Monitoring Parkir Otomatis - PBO / Thread / JDBC MySQL");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 720);
        setMinimumSize(new Dimension(960, 620));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Top Header & Summary Bar
        JPanel topPanel = new JPanel(new BorderLayout(10, 5));
        topPanel.setBorder(new EmptyBorder(10, 12, 4, 12));

        JLabel titleLabel = new JLabel("Sistem Monitoring Parkir Otomatis");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        topPanel.add(titleLabel, BorderLayout.WEST);

        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 4));
        lblSlotSummary = new JLabel("Slot Tersedia: - / -");
        lblSlotSummary.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblPendapatan = new JLabel("Total Pendapatan: Rp 0");
        lblPendapatan.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblPendapatan.setForeground(new Color(0, 102, 51));
        summaryPanel.add(lblSlotSummary);
        summaryPanel.add(lblPendapatan);
        topPanel.add(summaryPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Center: Left = Slot Grid Map, Right = Ticket Table
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 12, 10));
        centerPanel.setBorder(new EmptyBorder(0, 12, 0, 12));

        slotGridPanel = new JPanel(new GridLayout(0, 3, 10, 10));
        slotGridPanel.setBorder(new EmptyBorder(8, 8, 8, 8));
        JScrollPane slotScrollPane = new JScrollPane(slotGridPanel);
        slotScrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(),
                "Peta Slot Parkir (Hijau = KOSONG, Merah = TERISI)",
                TitledBorder.LEFT, TitledBorder.TOP
        ));
        centerPanel.add(slotScrollPane);

        String[] columns = {"ID", "Plat Nomor", "Jenis", "Slot", "Waktu Masuk", "Waktu Keluar", "Biaya (Rp)", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tiketTable = new JTable(tableModel);
        tiketTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tiketTable.setRowHeight(24);
        tiketTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        tiketTable.getColumnModel().getColumn(3).setPreferredWidth(50);

        JScrollPane tableScrollPane = new JScrollPane(tiketTable);
        tableScrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(),
                "Log & Riwayat Tiket Parkir",
                TitledBorder.LEFT, TitledBorder.TOP
        ));
        centerPanel.add(tableScrollPane);

        add(centerPanel, BorderLayout.CENTER);

        // Bottom: Control Panel + Simulation + Status Bar
        JPanel bottomContainer = new JPanel(new BorderLayout(8, 6));
        bottomContainer.setBorder(new EmptyBorder(4, 12, 10, 12));

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        controlPanel.setBorder(BorderFactory.createTitledBorder("Kontrol Manual (CRUD) & Simulasi Otomatis"));

        controlPanel.add(new JLabel("Plat Nomor:"));
        txtPlatNomor = new JTextField(11);
        controlPanel.add(txtPlatNomor);

        controlPanel.add(new JLabel("Jenis:"));
        cmbJenis = new JComboBox<>(new String[]{"MOTOR", "MOBIL", "TRUK"});
        controlPanel.add(cmbJenis);

        btnMasuk = new JButton("Parkir Masuk");
        btnKeluar = new JButton("Parkir Keluar");
        btnEditPlat = new JButton("Edit Plat");
        btnHapus = new JButton("Hapus Tiket");
        btnRefresh = new JButton("Refresh");

        btnStartSimulasi = new JButton("Start Simulasi");
        btnStopSimulasi = new JButton("Stop Simulasi");
        btnStopSimulasi.setEnabled(false);

        controlPanel.add(btnMasuk);
        controlPanel.add(btnKeluar);
        controlPanel.add(btnEditPlat);
        controlPanel.add(btnHapus);
        controlPanel.add(btnRefresh);
        controlPanel.add(btnStartSimulasi);
        controlPanel.add(btnStopSimulasi);

        bottomContainer.add(controlPanel, BorderLayout.CENTER);

        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createEtchedBorder());
        lblStatus = new JLabel(" Status: Ready");
        lblStatus.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblStatus.setBorder(new EmptyBorder(4, 6, 4, 6));
        statusPanel.add(lblStatus, BorderLayout.WEST);

        bottomContainer.add(statusPanel, BorderLayout.SOUTH);
        add(bottomContainer, BorderLayout.SOUTH);

        attachListeners();
    }

    private void attachListeners() {
        btnMasuk.addActionListener(e -> handleParkirMasuk());
        btnKeluar.addActionListener(e -> handleParkirKeluar());
        btnEditPlat.addActionListener(e -> handleEditPlat());
        btnHapus.addActionListener(e -> handleHapusTiket());
        btnRefresh.addActionListener(e -> refreshDataAsync("Loading..."));

        btnStartSimulasi.addActionListener(e -> {
            simulasiService.start();
            btnStartSimulasi.setEnabled(false);
            btnStopSimulasi.setEnabled(true);
            lblStatus.setText(" Status: Simulasi otomatis dimulai...");
        });

        btnStopSimulasi.addActionListener(e -> {
            simulasiService.stop();
            btnStartSimulasi.setEnabled(true);
            btnStopSimulasi.setEnabled(false);
            lblStatus.setText(" Status: Menghentikan simulasi...");
        });
    }

    private void handleParkirMasuk() {
        String plat = txtPlatNomor.getText().trim().toUpperCase();
        String jenis = (String) cmbJenis.getSelectedItem();

        if (plat.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Plat nomor harus diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Click handler -> Disable buttons -> Show "Saving..." -> DB on Thread -> invokeLater -> UI
        setActionButtonsEnabled(false);
        lblStatus.setText(" Status: Saving...");

        new Thread(() -> {
            try {
                Kendaraan kendaraan = Kendaraan.create(jenis, plat, LocalDateTime.now());
                TiketParkir tiket = parkirService.masukParkir(kendaraan);
                List<SlotParkir> slots = parkirService.getAllSlots();
                List<TiketParkir> tikets = parkirService.getAllTiket();
                double pendapatan = parkirService.getTotalPendapatan();

                SwingUtilities.invokeLater(() -> {
                    updateUIComponents(slots, tikets, pendapatan);
                    if (tiket != null) {
                        txtPlatNomor.setText("");
                        lblStatus.setText(" Status: Saved! (" + tiket.getPlatNomor() + " masuk ke Slot " + tiket.getKodeSlot() + ")");
                    } else {
                        lblStatus.setText(" Status: Ready");
                        JOptionPane.showMessageDialog(this,
                                "Slot parkir untuk jenis " + jenis + " sedang penuh!",
                                "Slot Penuh", JOptionPane.WARNING_MESSAGE);
                    }
                    setActionButtonsEnabled(true);
                });
            } catch (Exception ex) {
                handleErrorOnEDT(ex);
            }
        }, "Thread-Parkir-Masuk").start();
    }

    private void handleParkirKeluar() {
        int selectedRow = tiketTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih tiket AKTIF pada tabel terlebih dahulu.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int idTiket = (int) tableModel.getValueAt(selectedRow, 0);
        String statusTiket = (String) tableModel.getValueAt(selectedRow, 7);
        if (!"AKTIF".equals(statusTiket)) {
            JOptionPane.showMessageDialog(this, "Tiket yang dipilih sudah SELESAI.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        setActionButtonsEnabled(false);
        lblStatus.setText(" Status: Saving...");

        new Thread(() -> {
            try {
                TiketParkir selesai = parkirService.keluarParkir(idTiket);
                List<SlotParkir> slots = parkirService.getAllSlots();
                List<TiketParkir> tikets = parkirService.getAllTiket();
                double pendapatan = parkirService.getTotalPendapatan();

                SwingUtilities.invokeLater(() -> {
                    updateUIComponents(slots, tikets, pendapatan);
                    if (selesai != null) {
                        lblStatus.setText(String.format(" Status: Saved! (%s keluar, Biaya: Rp %,.0f)",
                                selesai.getPlatNomor(), selesai.getBiaya()));
                    } else {
                        lblStatus.setText(" Status: Ready");
                    }
                    setActionButtonsEnabled(true);
                });
            } catch (Exception ex) {
                handleErrorOnEDT(ex);
            }
        }, "Thread-Parkir-Keluar").start();
    }

    private void handleEditPlat() {
        int selectedRow = tiketTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih tiket pada tabel yang ingin diubah plat nomornya.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int idTiket = (int) tableModel.getValueAt(selectedRow, 0);
        String platLama = (String) tableModel.getValueAt(selectedRow, 1);
        String platBaru = JOptionPane.showInputDialog(this, "Masukkan plat nomor baru:", platLama);
        if (platBaru == null || platBaru.trim().isEmpty()) {
            return;
        }

        setActionButtonsEnabled(false);
        lblStatus.setText(" Status: Saving...");

        new Thread(() -> {
            try {
                boolean updated = parkirService.updatePlatNomor(idTiket, platBaru.trim().toUpperCase());
                List<SlotParkir> slots = parkirService.getAllSlots();
                List<TiketParkir> tikets = parkirService.getAllTiket();
                double pendapatan = parkirService.getTotalPendapatan();

                SwingUtilities.invokeLater(() -> {
                    updateUIComponents(slots, tikets, pendapatan);
                    lblStatus.setText(updated ? " Status: Saved! Plat nomor diperbarui." : " Status: Ready");
                    setActionButtonsEnabled(true);
                });
            } catch (Exception ex) {
                handleErrorOnEDT(ex);
            }
        }, "Thread-Edit-Plat").start();
    }

    private void handleHapusTiket() {
        int selectedRow = tiketTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih tiket pada tabel yang ingin dihapus.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int idTiket = (int) tableModel.getValueAt(selectedRow, 0);
        String plat = (String) tableModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Hapus tiket #" + idTiket + " (" + plat + ")?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        setActionButtonsEnabled(false);
        lblStatus.setText(" Status: Deleting...");

        new Thread(() -> {
            try {
                boolean deleted = parkirService.deleteTiket(idTiket);
                List<SlotParkir> slots = parkirService.getAllSlots();
                List<TiketParkir> tikets = parkirService.getAllTiket();
                double pendapatan = parkirService.getTotalPendapatan();

                SwingUtilities.invokeLater(() -> {
                    updateUIComponents(slots, tikets, pendapatan);
                    lblStatus.setText(deleted ? " Status: Saved! Tiket dihapus." : " Status: Ready");
                    setActionButtonsEnabled(true);
                });
            } catch (Exception ex) {
                handleErrorOnEDT(ex);
            }
        }, "Thread-Hapus-Tiket").start();
    }

    private void refreshDataAsync(String statusText) {
        setActionButtonsEnabled(false);
        lblStatus.setText(" Status: " + statusText);

        new Thread(() -> {
            try {
                List<SlotParkir> slots = parkirService.getAllSlots();
                List<TiketParkir> tikets = parkirService.getAllTiket();
                double pendapatan = parkirService.getTotalPendapatan();

                SwingUtilities.invokeLater(() -> {
                    updateUIComponents(slots, tikets, pendapatan);
                    lblStatus.setText(" Status: Ready");
                    setActionButtonsEnabled(true);
                });
            } catch (Exception ex) {
                handleErrorOnEDT(ex);
            }
        }, "Thread-Refresh-Data").start();
    }

    private void updateUIComponents(List<SlotParkir> slots, List<TiketParkir> tikets, double pendapatan) {
        // 1. Rebuild Slot Grid
        slotGridPanel.removeAll();
        long tersedia = 0;
        for (SlotParkir slot : slots) {
            boolean isKosong = "KOSONG".equalsIgnoreCase(slot.getStatus());
            if (isKosong) {
                tersedia++;
            }

            JPanel card = new JPanel(new GridLayout(3, 1, 2, 2));
            card.setBackground(isKosong ? COLOR_KOSONG_BG : COLOR_TERISI_BG);
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(isKosong ? COLOR_KOSONG_BORDER : COLOR_TERISI_BORDER, 2),
                    new EmptyBorder(8, 8, 8, 8)
            ));

            JLabel lblKode = new JLabel(slot.getKodeSlot() + " [" + slot.getJenisSlot() + "]", SwingConstants.CENTER);
            lblKode.setFont(new Font("SansSerif", Font.BOLD, 13));

            JLabel lblStatusSlot = new JLabel(slot.getStatus(), SwingConstants.CENTER);
            lblStatusSlot.setFont(new Font("SansSerif", Font.BOLD, 11));
            lblStatusSlot.setForeground(isKosong ? COLOR_KOSONG_BORDER : COLOR_TERISI_BORDER);

            String platText = (!isKosong && slot.getPlatNomorAktif() != null) ? slot.getPlatNomorAktif() : "-";
            JLabel lblPlat = new JLabel(platText, SwingConstants.CENTER);
            lblPlat.setFont(new Font("Monospaced", Font.BOLD, 12));

            card.add(lblKode);
            card.add(lblStatusSlot);
            card.add(lblPlat);
            slotGridPanel.add(card);
        }
        slotGridPanel.revalidate();
        slotGridPanel.repaint();

        // 2. Update Ticket Table
        tableModel.setRowCount(0);
        for (TiketParkir t : tikets) {
            tableModel.addRow(new Object[]{
                    t.getIdTiket(),
                    t.getPlatNomor(),
                    t.getJenisKendaraan(),
                    t.getKodeSlot(),
                    t.getWaktuMasuk() != null ? t.getWaktuMasuk().format(TIME_FMT) : "-",
                    t.getWaktuKeluar() != null ? t.getWaktuKeluar().format(TIME_FMT) : "-",
                    String.format("%,.0f", t.getBiaya()),
                    t.getStatusTiket()
            });
        }

        // 3. Update Summary
        lblSlotSummary.setText("Slot Tersedia: " + tersedia + " / " + slots.size());
        lblPendapatan.setText(String.format("Total Pendapatan: Rp %,.0f", pendapatan));
    }

    private void setActionButtonsEnabled(boolean enabled) {
        btnMasuk.setEnabled(enabled);
        btnKeluar.setEnabled(enabled);
        btnEditPlat.setEnabled(enabled);
        btnHapus.setEnabled(enabled);
        btnRefresh.setEnabled(enabled);
    }

    private void handleErrorOnEDT(Exception ex) {
        SwingUtilities.invokeLater(() -> {
            lblStatus.setText(" Status: Error - " + ex.getMessage());
            setActionButtonsEnabled(true);
            JOptionPane.showMessageDialog(this,
                    "Terjadi kesalahan database:\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        });
    }
}
