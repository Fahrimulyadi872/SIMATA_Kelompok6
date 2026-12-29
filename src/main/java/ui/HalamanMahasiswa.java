package ui;

import dao.MahasiswaDAO;
import model.Mahasiswa;

import javax.swing.JComponent;
import javax.swing.JPasswordField;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;

/** Data mahasiswa (hanya untuk dosen): tambah, ubah, hapus, dan cari. */
public class HalamanMahasiswa extends Halaman {
    private final MahasiswaDAO dao = new MahasiswaDAO();
    private final DefaultTableModel model = modelTabel("NIM", "Nama", "Email");
    private final JTable tabel = buatTabel(model);
    private final JTextField cari = new JTextField(16);
    private List<Mahasiswa> semua = new ArrayList<>();
    private List<Mahasiswa> tampil = new ArrayList<>();

    public HalamanMahasiswa() {
        cari.setToolTipText("Cari NIM, nama, atau email");
        cari.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                saring();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                saring();
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                saring();
            }
        });
        add(barisAtas("Data Mahasiswa", "Kelola akun mahasiswa",
                cari,
                tombol("Tambah", BIRU, e -> tambah()),
                tombol("Ubah", NAVY, e -> ubah()),
                tombol("Hapus", MERAH, e -> hapus())), BorderLayout.NORTH);
        add(bungkus(tabel), BorderLayout.CENTER);
    }

    @Override
    public String getJudul() {
        return "Data Mahasiswa";
    }

    @Override
    public void muatData() {
        coba(() -> {
            semua = dao.findAll();
            saring();
        });
    }

    private void saring() {
        String kata = cari.getText().trim().toLowerCase();
        tampil = new ArrayList<>();
        model.setRowCount(0);
        for (Mahasiswa m : semua) {
            if (kata.isEmpty() || m.getNim().toLowerCase().contains(kata)
                    || m.getNama().toLowerCase().contains(kata) || m.getEmail().toLowerCase().contains(kata)) {
                tampil.add(m);
                model.addRow(new Object[]{m.getNim(), m.getNama(), m.getEmail()});
            }
        }
    }

    private Mahasiswa terpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            info("Pilih satu mahasiswa pada tabel terlebih dahulu.");
            return null;
        }
        return tampil.get(baris);
    }

    private void tambah() {
        coba(() -> {
            JTextField nim = new JTextField(20);
            JTextField nama = new JTextField(20);
            JTextField email = new JTextField(20);
            JPasswordField sandi = new JPasswordField(20);
            if (form("Tambah Mahasiswa", new String[]{"NIM", "Nama", "Email", "Kata sandi"},
                    new JComponent[]{nim, nama, email, sandi})) {
                Mahasiswa m = new Mahasiswa();
                m.setNim(nim.getText());
                m.setNama(nama.getText());
                m.setEmail(email.getText());
                m.setPassword(new String(sandi.getPassword()));
                dao.insert(m);
                muatData();
            }
        });
    }

    private void ubah() {
        Mahasiswa m = terpilih();
        if (m == null) {
            return;
        }
        coba(() -> {
            JTextField nim = new JTextField(m.getNim(), 20);
            JTextField nama = new JTextField(m.getNama(), 20);
            JTextField email = new JTextField(m.getEmail(), 20);
            if (form("Ubah Mahasiswa", new String[]{"NIM", "Nama", "Email"},
                    new JComponent[]{nim, nama, email})) {
                m.setNim(nim.getText());
                m.setNama(nama.getText());
                m.setEmail(email.getText());
                dao.update(m);
                muatData();
            }
        });
    }

    private void hapus() {
        Mahasiswa m = terpilih();
        if (m == null) {
            return;
        }
        if (konfirmasi("Hapus mahasiswa " + m.getNama() + "?")) {
            coba(() -> {
                dao.delete(m.getId());
                muatData();
            });
        }
    }
}
