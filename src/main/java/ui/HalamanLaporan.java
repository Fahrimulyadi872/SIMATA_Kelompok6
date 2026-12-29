package ui;

import dao.LaporanDAO;
import model.Dosen;
import model.LaporanItem;
import model.Pengguna;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Laporan akademik hasil JOIN 6 tabel, dengan filter mata kuliah, status, dan pencarian. */
public class HalamanLaporan extends Halaman {
    private static final String SEMUA_MK = "Semua Mata Kuliah";
    private static final String SEMUA_STATUS = "Semua Status";

    private final Pengguna pengguna;
    private final LaporanDAO dao = new LaporanDAO();
    private final DefaultTableModel model =
            modelTabel("NIM", "Mahasiswa", "Kode MK", "Tugas", "Deadline", "Progres", "Status");
    private final JComboBox<String> filterMk = new JComboBox<>(new String[]{SEMUA_MK});
    private final JComboBox<String> filterStatus = new JComboBox<>(new String[]{
            SEMUA_STATUS, "Belum Dimulai", "Sedang Dikerjakan", "Mendekati Deadline", "Terlambat", "Selesai"});
    private final JTextField cari = new JTextField(14);
    private final JLabel jumlah = new JLabel(" ");
    private List<LaporanItem> semua = new ArrayList<>();
    private boolean sedangMengisiFilter;

    public HalamanLaporan(Pengguna pengguna) {
        this.pengguna = pengguna;
        add(barisAtas("Laporan Akademik",
                pengguna instanceof Dosen ? "Progres tugas seluruh mahasiswa pada mata kuliah Anda"
                        : "Rekap semua tugas Anda"), BorderLayout.NORTH);

        JPanel tengah = new JPanel(new BorderLayout(0, 10));
        tengah.setOpaque(false);
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filter.setOpaque(false);
        filter.add(filterMk);
        filter.add(filterStatus);
        filter.add(new JLabel("Cari:"));
        filter.add(cari);
        filter.add(jumlah);
        tengah.add(filter, BorderLayout.NORTH);

        JTable tabel = buatTabel(model);
        tengah.add(bungkus(tabel), BorderLayout.CENTER);
        add(tengah, BorderLayout.CENTER);

        filterMk.addActionListener(e -> saring());
        filterStatus.addActionListener(e -> saring());
        cari.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                saring();
            }

            public void removeUpdate(DocumentEvent e) {
                saring();
            }

            public void changedUpdate(DocumentEvent e) {
                saring();
            }
        });
    }

    @Override
    public String getJudul() {
        return "Laporan";
    }

    @Override
    public void muatData() {
        coba(() -> {
            semua = pengguna instanceof Dosen ? dao.findByDosen(pengguna.getId())
                    : dao.findByMahasiswa(pengguna.getId());
            isiFilterMk();
            saring();
        });
    }

    private void isiFilterMk() {
        Object pilihan = filterMk.getSelectedItem();
        Set<String> nama = new LinkedHashSet<>();
        for (LaporanItem item : semua) {
            nama.add(item.getNamaMk());
        }
        sedangMengisiFilter = true;
        filterMk.removeAllItems();
        filterMk.addItem(SEMUA_MK);
        for (String n : nama) {
            filterMk.addItem(n);
        }
        filterMk.setSelectedItem(pilihan != null && nama.contains(pilihan.toString()) ? pilihan : SEMUA_MK);
        sedangMengisiFilter = false;
    }

    private void saring() {
        if (sedangMengisiFilter) {
            return;
        }
        String mk = (String) filterMk.getSelectedItem();
        String status = (String) filterStatus.getSelectedItem();
        String kata = cari.getText().trim().toLowerCase();
        model.setRowCount(0);
        int tampil = 0;
        for (LaporanItem item : semua) {
            boolean cocok = (mk == null || SEMUA_MK.equals(mk) || item.getNamaMk().equals(mk))
                    && (SEMUA_STATUS.equals(status) || item.getStatus().equals(status))
                    && (kata.isEmpty() || item.getNamaMahasiswa().toLowerCase().contains(kata)
                    || item.getNim().contains(kata) || item.getJudulTugas().toLowerCase().contains(kata));
            if (cocok) {
                model.addRow(new Object[]{item.getNim(), item.getNamaMahasiswa(), item.getKodeMk(),
                        item.getJudulTugas(), item.getDeadline().format(TGL),
                        item.getPersentase() + "%", item.getStatus()});
                tampil++;
            }
        }
        jumlah.setText("  " + tampil + " dari " + semua.size() + " baris");
    }
}
