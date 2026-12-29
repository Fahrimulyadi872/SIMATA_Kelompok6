package ui;

import dao.LaporanDAO;
import dao.MataKuliahDAO;
import dao.TugasDAO;
import model.Dosen;
import model.LaporanItem;
import model.MataKuliah;
import model.Pengguna;
import model.Tugas;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Dosen: kelola tugas (tambah, ubah, hapus) untuk mata kuliah yang diampunya.
 * Mahasiswa: daftar tugas dari mata kuliah yang diambil, dengan filter status.
 */
public class HalamanTugas extends Halaman {
    private final Pengguna pengguna;
    private final boolean dosen;
    private final TugasDAO tugasDAO = new TugasDAO();
    private final MataKuliahDAO mkDAO = new MataKuliahDAO();
    private final LaporanDAO laporanDAO = new LaporanDAO();

    private final DefaultTableModel model;
    private final JTable tabel;
    private final JComboBox<String> filterStatus = new JComboBox<>(new String[]{
            "Semua Status", "Belum Dimulai", "Sedang Dikerjakan", "Mendekati Deadline", "Terlambat", "Selesai"});

    private List<Tugas> dataDosen = new ArrayList<>();
    private List<LaporanItem> semuaMahasiswa = new ArrayList<>();

    public HalamanTugas(Pengguna pengguna) {
        this.pengguna = pengguna;
        this.dosen = pengguna instanceof Dosen;
        if (dosen) {
            model = modelTabel("Mata Kuliah", "Judul Tugas", "Diberikan", "Deadline");
            tabel = buatTabel(model);
            add(barisAtas("Kelola Tugas", "Tugas untuk mata kuliah yang Anda ampu",
                    tombol("Tambah", BIRU, e -> tambah()),
                    tombol("Ubah", NAVY, e -> ubah()),
                    tombol("Hapus", MERAH, e -> hapus())), BorderLayout.NORTH);
        } else {
            model = modelTabel("Mata Kuliah", "Judul Tugas", "Deadline", "Sisa", "Progres", "Status");
            tabel = buatTabel(model);
            filterStatus.addActionListener(e -> saringMahasiswa());
            add(barisAtas("Daftar Tugas", "Semua tugas dari mata kuliah yang Anda ambil", filterStatus),
                    BorderLayout.NORTH);
        }
        add(bungkus(tabel), BorderLayout.CENTER);
    }

    @Override
    public String getJudul() {
        return dosen ? "Kelola Tugas" : "Daftar Tugas";
    }

    @Override
    public void muatData() {
        coba(() -> {
            if (dosen) {
                dataDosen = tugasDAO.findByDosen(pengguna.getId());
                model.setRowCount(0);
                for (Tugas t : dataDosen) {
                    model.addRow(new Object[]{t.getNamaMk(), t.getJudul(),
                            t.getTanggalDiberikan().format(TGL), t.getDeadline().format(TGL)});
                }
            } else {
                semuaMahasiswa = laporanDAO.findByMahasiswa(pengguna.getId());
                saringMahasiswa();
            }
        });
    }

    private void saringMahasiswa() {
        String pilih = (String) filterStatus.getSelectedItem();
        model.setRowCount(0);
        for (LaporanItem item : semuaMahasiswa) {
            String status = item.getStatus();
            if (!"Semua Status".equals(pilih) && !status.equals(pilih)) {
                continue;
            }
            long sisa = item.getSisaHari();
            String teksSisa = item.getPersentase() >= 100 ? "-" : (sisa < 0 ? (-sisa) + " hari lewat" : sisa + " hari");
            model.addRow(new Object[]{item.getNamaMk(), item.getJudulTugas(), item.getDeadline().format(TGL),
                    teksSisa, item.getPersentase() + "%", status});
        }
    }

    private Tugas terpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            info("Pilih satu tugas pada tabel terlebih dahulu.");
            return null;
        }
        return dataDosen.get(baris);
    }

    private void tambah() {
        coba(() -> {
            List<MataKuliah> daftarMk = mkDAO.findByDosen(pengguna.getId());
            if (daftarMk.isEmpty()) {
                info("Anda belum mengampu mata kuliah. Tambahkan mata kuliah terlebih dahulu.");
                return;
            }
            JComboBox<MataKuliah> mk = new JComboBox<>(daftarMk.toArray(new MataKuliah[0]));
            JTextField judul = new JTextField(24);
            JTextArea deskripsi = new JTextArea(3, 24);
            JTextField diberikan = new JTextField(LocalDate.now().toString());
            JTextField deadline = new JTextField(LocalDate.now().plusDays(7).toString());
            if (form("Tambah Tugas", new String[]{"Mata kuliah", "Judul", "Deskripsi", "Tanggal diberikan", "Deadline"},
                    new JComponent[]{mk, judul, new JScrollPane(deskripsi), diberikan, deadline})) {
                Tugas t = new Tugas();
                t.setIdMk(((MataKuliah) mk.getSelectedItem()).getId());
                t.setJudul(judul.getText());
                t.setDeskripsi(deskripsi.getText());
                t.setTanggalDiberikan(tanggal(diberikan.getText()));
                t.setDeadline(tanggal(deadline.getText()));
                tugasDAO.insert(t);
                muatData();
            }
        });
    }

    private void ubah() {
        Tugas t = terpilih();
        if (t == null) {
            return;
        }
        coba(() -> {
            JTextField judul = new JTextField(t.getJudul(), 24);
            JTextArea deskripsi = new JTextArea(t.getDeskripsi(), 3, 24);
            JTextField diberikan = new JTextField(t.getTanggalDiberikan().toString());
            JTextField deadline = new JTextField(t.getDeadline().toString());
            if (form("Ubah Tugas", new String[]{"Judul", "Deskripsi", "Tanggal diberikan", "Deadline"},
                    new JComponent[]{judul, new JScrollPane(deskripsi), diberikan, deadline})) {
                t.setJudul(judul.getText());
                t.setDeskripsi(deskripsi.getText());
                t.setTanggalDiberikan(tanggal(diberikan.getText()));
                t.setDeadline(tanggal(deadline.getText()));
                tugasDAO.update(t);
                muatData();
            }
        });
    }

    private void hapus() {
        Tugas t = terpilih();
        if (t == null) {
            return;
        }
        if (konfirmasi("Hapus tugas \"" + t.getJudul() + "\" beserta seluruh riwayat progresnya?")) {
            coba(() -> {
                tugasDAO.delete(t.getId());
                muatData();
            });
        }
    }
}
