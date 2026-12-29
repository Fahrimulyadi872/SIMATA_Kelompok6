package ui;

import model.Dosen;
import model.Mahasiswa;
import model.Pengguna;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

/**
 * Jendela utama: sidebar menu di kiri, halaman di kanan (CardLayout).
 * Menu dibedakan menurut peran. Semua halaman diperlakukan sebagai tipe Halaman.
 */
public class MainFrame extends JFrame {
    private final Pengguna pengguna;
    private final CardLayout kartu = new CardLayout();
    private final JPanel isi = new JPanel(kartu);
    private final List<Halaman> daftarHalaman = new ArrayList<>();
    private final List<JButton> daftarMenu = new ArrayList<>();

    public MainFrame(Pengguna pengguna) {
        super("SIMATA - " + pengguna.getRole());
        this.pengguna = pengguna;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 740);
        setMinimumSize(new Dimension(1000, 620));
        setLocationRelativeTo(null);

        JPanel sidebar = buatSidebar();
        getContentPane().add(sidebar, BorderLayout.WEST);
        getContentPane().add(isi, BorderLayout.CENTER);

        // Menu berbeda untuk dosen dan mahasiswa
        tambah(new HalamanDashboard(pengguna));
        tambah(new HalamanMataKuliah(pengguna));
        if (pengguna instanceof Dosen) {
            tambah(new HalamanTugas(pengguna));
            tambah(new HalamanMahasiswa());
        } else {
            tambah(new HalamanTugas(pengguna));
            tambah(new HalamanProgres((Mahasiswa) pengguna));
        }
        tambah(new HalamanLaporan(pengguna));

        tampil(0);
    }

    private JPanel buatSidebar() {
        JPanel s = new JPanel();
        s.setBackground(Halaman.NAVY);
        s.setPreferredSize(new Dimension(230, 100));
        s.setLayout(new BoxLayout(s, BoxLayout.Y_AXIS));
        s.setBorder(BorderFactory.createEmptyBorder(24, 14, 18, 14));

        JLabel logo = new JLabel("SIMATA");
        logo.setFont(logo.getFont().deriveFont(Font.BOLD, 26f));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(LEFT_ALIGNMENT);

        JLabel nama = new JLabel("<html>" + pengguna.getNama() + "</html>");
        nama.setForeground(Color.WHITE);
        nama.setFont(nama.getFont().deriveFont(Font.BOLD, 13f));
        nama.setAlignmentX(LEFT_ALIGNMENT);
        JLabel peran = new JLabel(pengguna.getRole() + " - " + pengguna.getNomorInduk());
        peran.setForeground(new Color(0x8FA0C6));
        peran.setAlignmentX(LEFT_ALIGNMENT);

        s.add(logo);
        s.add(Box.createVerticalStrut(18));
        s.add(nama);
        s.add(Box.createVerticalStrut(2));
        s.add(peran);
        s.add(Box.createVerticalStrut(24));
        return s;
    }

    private void tambah(Halaman halaman) {
        int indeks = daftarHalaman.size();
        daftarHalaman.add(halaman);
        isi.add(halaman, halaman.getJudul());

        JButton menu = new JButton(halaman.getJudul());
        menu.setUI(new BasicButtonUI());
        menu.setHorizontalAlignment(JButton.LEFT);
        menu.setForeground(Color.WHITE);
        menu.setBackground(Halaman.NAVY);
        menu.setFocusPainted(false);
        menu.setBorder(BorderFactory.createEmptyBorder(11, 14, 11, 14));
        menu.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        menu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        menu.setAlignmentX(LEFT_ALIGNMENT);
        menu.addActionListener(e -> tampil(indeks));
        daftarMenu.add(menu);

        JPanel sidebar = (JPanel) getContentPane().getComponent(0);
        sidebar.add(menu);
        sidebar.add(Box.createVerticalStrut(4));
        if (indeks == 4) {
            // tombol keluar di bagian bawah, setelah menu terakhir
            sidebar.add(Box.createVerticalGlue());
            JButton keluar = new JButton("Keluar");
            keluar.setUI(new BasicButtonUI());
            keluar.setHorizontalAlignment(JButton.LEFT);
            keluar.setForeground(new Color(0xFCA5A5));
            keluar.setBackground(Halaman.NAVY);
            keluar.setFocusPainted(false);
            keluar.setBorder(BorderFactory.createEmptyBorder(11, 14, 11, 14));
            keluar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            keluar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            keluar.setAlignmentX(LEFT_ALIGNMENT);
            keluar.addActionListener(e -> {
                new LoginFrame().setVisible(true);
                dispose();
            });
            sidebar.add(keluar);
        }
    }

    /** Menampilkan halaman ke-n dan memuat ulang datanya dari database. */
    private void tampil(int indeks) {
        for (int i = 0; i < daftarMenu.size(); i++) {
            daftarMenu.get(i).setBackground(i == indeks ? Halaman.BIRU : Halaman.NAVY);
        }
        Halaman halaman = daftarHalaman.get(indeks);
        kartu.show(isi, halaman.getJudul());
        halaman.muatData();
    }
}
