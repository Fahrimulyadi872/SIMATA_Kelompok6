package ui;

import dao.MataKuliahDAO;
import model.Dosen;
import model.MataKuliah;
import model.Pengguna;

import javax.swing.JComponent;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * Mata kuliah. Dosen: tambah, ubah, hapus mata kuliah yang diampunya (CRUD).
 * Mahasiswa: hanya melihat mata kuliah yang diambilnya (dari KRS).
 */
public class HalamanMataKuliah extends Halaman {
    private final Pengguna pengguna;
    private final boolean dosen;
    private final MataKuliahDAO dao = new MataKuliahDAO();
    private final DefaultTableModel model =
            modelTabel("Kode", "Mata Kuliah", "SKS", "Semester", "Dosen Pengampu");
    private final JTable tabel = buatTabel(model);
    private List<MataKuliah> data = new ArrayList<>();

    public HalamanMataKuliah(Pengguna pengguna) {
        this.pengguna = pengguna;
        this.dosen = pengguna instanceof Dosen;

        JComponent[] aksi = dosen
                ? new JComponent[]{
                tombol("Tambah", BIRU, e -> tambah()),
                tombol("Ubah", NAVY, e -> ubah()),
                tombol("Hapus", MERAH, e -> hapus())}
                : new JComponent[0];
        add(barisAtas("Mata Kuliah", dosen ? "Mata kuliah yang Anda ampu" : "Mata kuliah yang Anda ambil", aksi),
                BorderLayout.NORTH);
        add(bungkus(tabel), BorderLayout.CENTER);
    }

    @Override
    public String getJudul() {
        return "Mata Kuliah";
    }

    @Override
    public void muatData() {
        coba(() -> {
            data = dosen ? dao.findByDosen(pengguna.getId()) : dao.findByMahasiswa(pengguna.getId());
            model.setRowCount(0);
            for (MataKuliah mk : data) {
                model.addRow(new Object[]{mk.getKode(), mk.getNama(), mk.getSks(), mk.getSemester(),
                        mk.getNamaDosen()});
            }
        });
    }

    private MataKuliah terpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            info("Pilih satu mata kuliah pada tabel terlebih dahulu.");
            return null;
        }
        return data.get(baris);
    }

    private void tambah() {
        coba(() -> {
            JTextField kode = new JTextField(20);
            JTextField nama = new JTextField(20);
            JSpinner sks = new JSpinner(new SpinnerNumberModel(3, 1, 6, 1));
            JSpinner semester = new JSpinner(new SpinnerNumberModel(1, 1, 8, 1));
            if (form("Tambah Mata Kuliah", new String[]{"Kode", "Nama", "SKS", "Semester"},
                    new JComponent[]{kode, nama, sks, semester})) {
                MataKuliah mk = new MataKuliah();
                mk.setKode(kode.getText());
                mk.setNama(nama.getText());
                mk.setSks((Integer) sks.getValue());
                mk.setSemester((Integer) semester.getValue());
                mk.setIdDosen(pengguna.getId());
                dao.insert(mk);
                muatData();
            }
        });
    }

    private void ubah() {
        MataKuliah mk = terpilih();
        if (mk == null) {
            return;
        }
        coba(() -> {
            JTextField kode = new JTextField(mk.getKode(), 20);
            JTextField nama = new JTextField(mk.getNama(), 20);
            JSpinner sks = new JSpinner(new SpinnerNumberModel(mk.getSks(), 1, 6, 1));
            JSpinner semester = new JSpinner(new SpinnerNumberModel(mk.getSemester(), 1, 8, 1));
            if (form("Ubah Mata Kuliah", new String[]{"Kode", "Nama", "SKS", "Semester"},
                    new JComponent[]{kode, nama, sks, semester})) {
                mk.setKode(kode.getText());
                mk.setNama(nama.getText());
                mk.setSks((Integer) sks.getValue());
                mk.setSemester((Integer) semester.getValue());
                dao.update(mk);
                muatData();
            }
        });
    }

    private void hapus() {
        MataKuliah mk = terpilih();
        if (mk == null) {
            return;
        }
        if (konfirmasi("Hapus mata kuliah " + mk + "?")) {
            coba(() -> {
                dao.delete(mk.getId());
                muatData();
            });
        }
    }
}
