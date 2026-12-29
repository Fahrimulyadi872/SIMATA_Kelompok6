package ui;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/**
 * Abstract class: kerangka semua halaman. Setiap halaman wajib mengisi
 * getJudul() dan muatData(); MainFrame memanggil keduanya tanpa tahu halaman apa itu
 * (polymorphism). Di sini juga ada alat bantu tampilan dan penerjemah pesan error.
 */
public abstract class Halaman extends JPanel {
    public static final Color NAVY = new Color(0x1B2A4E);
    public static final Color BIRU = new Color(0x2F6FED);
    public static final Color LATAR = new Color(0xF4F6FA);
    public static final Color GARIS = new Color(0xE2E6EE);
    public static final Color TEKS_ABU = new Color(0x6B7280);
    public static final Color MERAH = new Color(0xDC2626);
    public static final Color HIJAU = new Color(0x16A34A);
    public static final Color ORANYE = new Color(0xD97706);

    public static final DateTimeFormatter TGL =
            DateTimeFormatter.ofPattern("d MMM yyyy", Locale.forLanguageTag("id-ID"));

    /** Aksi yang boleh melempar exception (misalnya SQLException). */
    @FunctionalInterface
    protected interface Aksi {
        void jalan() throws Exception;
    }

    protected Halaman() {
        setLayout(new BorderLayout(0, 14));
        setBackground(LATAR);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
    }

    /** Judul yang tampil di menu dan header. */
    public abstract String getJudul();

    /** Membaca ulang data dari database dan menampilkannya. */
    public abstract void muatData();

    // ------------------------------------------------------------ penanganan error

    /** Menjalankan aksi; jika gagal, tampilkan pesan yang mudah dipahami (bukan stack trace). */
    protected void coba(Aksi aksi) {
        try {
            aksi.jalan();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, pesanError(e), "Terjadi Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static String pesanError(Exception e) {
        if (e instanceof IllegalArgumentException) {
            return e.getMessage();
        }
        if (e instanceof SQLException) {
            String kode = ((SQLException) e).getSQLState();
            kode = kode == null ? "" : kode;
            if (kode.equals("23505")) {
                return "Data sudah ada. NIM, email, atau kode yang sama sudah dipakai.";
            }
            if (kode.equals("23503")) {
                return "Data tidak bisa dihapus atau diubah karena masih dipakai data lain.";
            }
            if (kode.equals("23514")) {
                return "Isian melanggar aturan data (misalnya SKS, persentase, atau tanggal).";
            }
            if (kode.equals("28P01") || kode.equals("28000")) {
                return "Username atau password PostgreSQL salah. Periksa file db.properties.";
            }
            if (kode.equals("3D000")) {
                return "Database db_manajemen_tugas belum dibuat. Jalankan file SQL terlebih dahulu.";
            }
            if (kode.startsWith("08")) {
                return "Tidak bisa terhubung ke PostgreSQL. Pastikan server PostgreSQL menyala.";
            }
            if (kode.equals("42P01")) {
                return "Tabel belum ada. Jalankan file db_manajemen_tugas.sql terlebih dahulu.";
            }
            return "Kesalahan database: " + e.getMessage();
        }
        return "Terjadi kesalahan: " + e.getMessage();
    }

    // ------------------------------------------------------------ alat bantu tampilan

    /** Baris judul halaman: judul dan sub judul di kiri, tombol di kanan. */
    protected JPanel barisAtas(String judul, String sub, JComponent... aksi) {
        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        JLabel j = new JLabel(judul);
        j.setFont(j.getFont().deriveFont(Font.BOLD, 22f));
        j.setForeground(NAVY);
        JLabel s = new JLabel(sub);
        s.setForeground(TEKS_ABU);
        JPanel kiri = new JPanel();
        kiri.setOpaque(false);
        kiri.setLayout(new javax.swing.BoxLayout(kiri, javax.swing.BoxLayout.Y_AXIS));
        kiri.add(j);
        kiri.add(Box.createVerticalStrut(2));
        kiri.add(s);
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.setOpaque(false);
        for (JComponent c : aksi) {
            kanan.add(c);
        }
        atas.add(kiri, BorderLayout.WEST);
        atas.add(kanan, BorderLayout.EAST);
        return atas;
    }

    protected JButton tombol(String teks, Color warna, ActionListener aksi) {
        JButton b = new JButton(teks);
        b.setUI(new BasicButtonUI());
        b.setBackground(warna);
        b.setForeground(Color.WHITE);
        b.setFont(b.getFont().deriveFont(Font.BOLD, 12.5f));
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(aksi);
        return b;
    }

    protected static DefaultTableModel modelTabel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int baris, int kolomKe) {
                return false;
            }
        };
    }

    /** JTable berwarna: status diberi warna (Terlambat merah, Selesai hijau, dst). */
    protected JTable buatTabel(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setRowHeight(34);
        t.setShowVerticalLines(false);
        t.setGridColor(GARIS);
        t.setSelectionBackground(new Color(0xDCE8FF));
        t.setSelectionForeground(NAVY);
        t.setFillsViewportHeight(true);
        t.setDefaultRenderer(Object.class, new SelDataRenderer());
        DefaultTableCellRenderer header = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(tb, v, false, false, r, c);
                setBackground(NAVY);
                setForeground(Color.WHITE);
                setFont(getFont().deriveFont(Font.BOLD, 12f));
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return this;
            }
        };
        t.getTableHeader().setDefaultRenderer(header);
        t.getTableHeader().setPreferredSize(new Dimension(100, 36));
        t.getTableHeader().setReorderingAllowed(false);
        // kolom teks panjang diberi lebar lebih besar
        for (int i = 0; i < t.getColumnCount(); i++) {
            String nama = t.getColumnName(i);
            boolean panjang = nama.equals("Mata Kuliah") || nama.equals("Judul Tugas") || nama.equals("Tugas")
                    || nama.equals("Catatan") || nama.equals("Nama") || nama.equals("Mahasiswa")
                    || nama.equals("Email") || nama.equals("Dosen Pengampu");
            int lebar = panjang ? 220 : 100;
            if (nama.equals("Status")) {
                lebar = 175;
            } else if (nama.equals("NIM")) {
                lebar = 130;
            } else if (nama.equals("Progres")) {
                lebar = 85;
            } else if (nama.equals("Deadline") || nama.equals("Diberikan") || nama.equals("Waktu")) {
                lebar = 130;
            }
            t.getColumnModel().getColumn(i).setPreferredWidth(lebar);
        }
        return t;
    }

    protected JScrollPane bungkus(JTable t) {
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createLineBorder(GARIS));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    /** Kartu angka ringkasan (dipakai dashboard). */
    protected JPanel kartu(String judul, JLabel nilai, Color aksen) {
        JPanel k = new JPanel(new BorderLayout(0, 4));
        k.setBackground(Color.WHITE);
        k.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, aksen),
                BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(GARIS),
                        BorderFactory.createEmptyBorder(12, 14, 12, 14))));
        JLabel j = new JLabel(judul);
        j.setForeground(TEKS_ABU);
        nilai.setFont(nilai.getFont().deriveFont(Font.BOLD, 28f));
        nilai.setForeground(aksen);
        k.add(j, BorderLayout.NORTH);
        k.add(nilai, BorderLayout.CENTER);
        return k;
    }

    /** Dialog isian sederhana. Mengembalikan true jika pengguna menekan OK. */
    protected boolean form(String judul, String[] label, JComponent[] isi) {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 4, 5, 8);
        g.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < label.length; i++) {
            g.gridx = 0;
            g.gridy = i;
            g.fill = GridBagConstraints.NONE;
            g.weightx = 0;
            p.add(new JLabel(label[i]), g);
            g.gridx = 1;
            g.fill = GridBagConstraints.HORIZONTAL;
            g.weightx = 1;
            p.add(isi[i], g);
        }
        return JOptionPane.showConfirmDialog(this, p, judul,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }

    protected boolean konfirmasi(String pesan) {
        return JOptionPane.showConfirmDialog(this, pesan, "Konfirmasi",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    protected void info(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    protected static LocalDate tanggal(String teks) {
        try {
            return LocalDate.parse(teks.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Tanggal harus berformat tttt-bb-hh, contoh 2026-12-31.");
        }
    }

    // ------------------------------------------------------------ renderer sel tabel

    private static class SelDataRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean pilih, boolean fokus,
                                                       int baris, int kolom) {
            super.getTableCellRendererComponent(t, v, pilih, false, baris, kolom);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            setHorizontalAlignment(SwingConstants.LEFT);
            String teks = v == null ? "" : v.toString();
            Color warna = null;
            switch (teks) {
                case "Terlambat":
                    warna = MERAH;
                    break;
                case "Selesai":
                    warna = HIJAU;
                    break;
                case "Mendekati Deadline":
                    warna = ORANYE;
                    break;
                case "Sedang Dikerjakan":
                    warna = BIRU;
                    break;
                default:
                    break;
            }
            if (!pilih) {
                setBackground(baris % 2 == 0 ? Color.WHITE : new Color(0xFAFBFD));
            }
            setForeground(warna != null ? warna : NAVY);
            setFont(getFont().deriveFont(warna != null ? Font.BOLD : Font.PLAIN, 12.5f));
            return this;
        }
    }
}
