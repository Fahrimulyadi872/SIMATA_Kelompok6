package ui;

import dao.LaporanDAO;
import dao.ProgresDAO;
import model.LaporanItem;
import model.Mahasiswa;
import model.ProgresTugas;

import javax.swing.JComponent;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Progres tugas mahasiswa: pilih tugas, perbarui progres, lihat riwayat. */
public class HalamanProgres extends Halaman {
    private static final DateTimeFormatter WAKTU =
            DateTimeFormatter.ofPattern("d MMM yyyy HH:mm", Locale.forLanguageTag("id-ID"));

    private final Mahasiswa mahasiswa;
    private final LaporanDAO laporanDAO = new LaporanDAO();
    private final ProgresDAO progresDAO = new ProgresDAO();

    private final DefaultTableModel modelTugas =
            modelTabel("Mata Kuliah", "Judul Tugas", "Deadline", "Progres", "Status");
    private final JTable tabelTugas = buatTabel(modelTugas);
    private final DefaultTableModel modelRiwayat = modelTabel("Waktu", "Progres", "Status", "Catatan");
    private final JTable tabelRiwayat = buatTabel(modelRiwayat);
    private List<LaporanItem> data = new ArrayList<>();

    public HalamanProgres(Mahasiswa mahasiswa) {
        this.mahasiswa = mahasiswa;
        tabelTugas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                coba(this::muatRiwayat);
            }
        });
        add(barisAtas("Progres Tugas", "Pilih tugas, lalu perbarui progres Anda",
                tombol("Perbarui Progres", BIRU, e -> perbarui())), BorderLayout.NORTH);

        JSplitPane belah = new JSplitPane(JSplitPane.VERTICAL_SPLIT, bungkus(tabelTugas), bungkus(tabelRiwayat));
        belah.setResizeWeight(0.55);
        belah.setBorder(null);
        belah.setOpaque(false);
        add(belah, BorderLayout.CENTER);
    }

    @Override
    public String getJudul() {
        return "Progres Tugas";
    }

    @Override
    public void muatData() {
        coba(() -> {
            int idTerpilih = terpilih() == null ? -1 : terpilih().getIdTugas();
            data = laporanDAO.findByMahasiswa(mahasiswa.getId());
            modelTugas.setRowCount(0);
            int baruDipilih = -1;
            for (int i = 0; i < data.size(); i++) {
                LaporanItem item = data.get(i);
                modelTugas.addRow(new Object[]{item.getNamaMk(), item.getJudulTugas(),
                        item.getDeadline().format(TGL), item.getPersentase() + "%", item.getStatus()});
                if (item.getIdTugas() == idTerpilih) {
                    baruDipilih = i;
                }
            }
            if (baruDipilih >= 0) {
                tabelTugas.setRowSelectionInterval(baruDipilih, baruDipilih);
            } else {
                modelRiwayat.setRowCount(0);
            }
        });
    }

    private LaporanItem terpilih() {
        int baris = tabelTugas.getSelectedRow();
        return baris < 0 || baris >= data.size() ? null : data.get(baris);
    }

    private void muatRiwayat() throws Exception {
        modelRiwayat.setRowCount(0);
        LaporanItem item = terpilih();
        if (item == null) {
            return;
        }
        for (ProgresTugas p : progresDAO.riwayat(item.getIdTugas(), mahasiswa.getId())) {
            modelRiwayat.addRow(new Object[]{p.getTanggalUpdate().format(WAKTU), p.getPersentase() + "%",
                    p.getStatus(), p.getCatatan()});
        }
    }

    private void perbarui() {
        LaporanItem item = terpilih();
        if (item == null) {
            info("Pilih satu tugas pada tabel terlebih dahulu.");
            return;
        }
        coba(() -> {
            JSpinner persen = new JSpinner(new SpinnerNumberModel(item.getPersentase(), 0, 100, 5));
            JTextArea catatan = new JTextArea(3, 24);
            if (form("Perbarui Progres: " + item.getJudulTugas(),
                    new String[]{"Progres (%)", "Catatan"},
                    new JComponent[]{persen, new JScrollPane(catatan)})) {
                ProgresTugas p = new ProgresTugas();
                p.setIdTugas(item.getIdTugas());
                p.setIdMahasiswa(mahasiswa.getId());
                p.setPersentase((Integer) persen.getValue());
                p.setCatatan(catatan.getText());
                progresDAO.simpan(p);
                muatData();
            }
        });
    }
}
