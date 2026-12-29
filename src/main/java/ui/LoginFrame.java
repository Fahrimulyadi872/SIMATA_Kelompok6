package ui;

import dao.AkunDAO;
import model.Pengguna;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

/** Jendela login. Satu form untuk mahasiswa (NIM/email) dan dosen (NIDN/email). */
public class LoginFrame extends JFrame {
    private final JTextField isianIdentitas = new JTextField();
    private final JPasswordField isianSandi = new JPasswordField();
    private final AkunDAO akunDAO = new AkunDAO();

    public LoginFrame() {
        super("SIMATA - Masuk");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(860, 520);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel isi = new JPanel(new GridLayout(1, 2));
        isi.add(panelMerek());
        isi.add(panelForm());
        setContentPane(isi);
        getRootPane().setDefaultButton(tombolMasuk);
    }

    private JButton tombolMasuk;

    private JPanel panelMerek() {
        JPanel p = new JPanel();
        p.setBackground(Halaman.NAVY);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(130, 40, 40, 40));
        JLabel nama = new JLabel("SIMATA");
        nama.setFont(nama.getFont().deriveFont(Font.BOLD, 44f));
        nama.setForeground(Color.WHITE);
        JLabel deskripsi = new JLabel("<html>Sistem Manajemen Tugas dan Jadwal<br>Mata Kuliah Mahasiswa</html>");
        deskripsi.setForeground(new Color(0xC7D2EA));
        deskripsi.setFont(deskripsi.getFont().deriveFont(16f));
        JLabel kelompok = new JLabel("Kelompok 6 - Final Project PBO");
        kelompok.setForeground(new Color(0x8FA0C6));
        p.add(nama);
        p.add(Box.createVerticalStrut(14));
        p.add(deskripsi);
        p.add(Box.createVerticalGlue());
        p.add(kelompok);
        return p;
    }

    private JPanel panelForm() {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(110, 50, 40, 50));

        JLabel judul = new JLabel("Masuk ke akun Anda");
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 24f));
        judul.setForeground(Halaman.NAVY);
        judul.setAlignmentX(LEFT_ALIGNMENT);

        p.add(judul);
        p.add(Box.createVerticalStrut(24));
        p.add(rata("NIM / NIDN / Email"));
        p.add(Box.createVerticalStrut(4));
        p.add(rata(isianIdentitas));
        p.add(Box.createVerticalStrut(14));
        p.add(rata("Kata sandi"));
        p.add(Box.createVerticalStrut(4));
        p.add(rata(isianSandi));
        p.add(Box.createVerticalStrut(22));

        tombolMasuk = new JButton("Masuk");
        tombolMasuk.setUI(new BasicButtonUI());
        tombolMasuk.setBackground(Halaman.BIRU);
        tombolMasuk.setForeground(Color.WHITE);
        tombolMasuk.setFont(tombolMasuk.getFont().deriveFont(Font.BOLD, 14f));
        tombolMasuk.setFocusPainted(false);
        tombolMasuk.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tombolMasuk.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        tombolMasuk.setAlignmentX(LEFT_ALIGNMENT);
        tombolMasuk.addActionListener(e -> masuk());
        p.add(tombolMasuk);

        p.add(Box.createVerticalStrut(20));
        JLabel petunjuk = new JLabel("<html>Contoh mahasiswa: 230411100042<br>"
                + "Contoh dosen: budi@dosen.ac.id<br>Kata sandi contoh: password123</html>");
        petunjuk.setForeground(Halaman.TEKS_ABU);
        petunjuk.setAlignmentX(LEFT_ALIGNMENT);
        p.add(petunjuk);
        return p;
    }

    private JLabel rata(String teks) {
        JLabel l = new JLabel(teks);
        l.setForeground(Halaman.NAVY);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private javax.swing.JComponent rata(javax.swing.JComponent c) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        c.setPreferredSize(new Dimension(200, 36));
        return c;
    }

    private void masuk() {
        String identitas = isianIdentitas.getText().trim();
        String sandi = new String(isianSandi.getPassword());
        if (identitas.isEmpty() || sandi.isEmpty()) {
            JOptionPane.showMessageDialog(this, "NIM/NIDN/email dan kata sandi wajib diisi.",
                    "Data Belum Lengkap", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Pengguna pengguna = akunDAO.login(identitas, sandi);
            if (pengguna == null) {
                JOptionPane.showMessageDialog(this, "NIM/NIDN/email atau kata sandi salah.",
                        "Login Gagal", JOptionPane.ERROR_MESSAGE);
                return;
            }
            new MainFrame(pengguna).setVisible(true);
            dispose();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, Halaman.pesanError(e), "Terjadi Kesalahan",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
