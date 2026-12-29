package ui;

import dao.LaporanDAO;
import model.Dosen;
import model.LaporanItem;
import model.Pengguna;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;

/** Ringkasan: jumlah tugas, selesai, terlambat, mendekati deadline, dan tugas yang perlu perhatian. */
public class HalamanDashboard extends Halaman {
    private final Pengguna pengguna;
    private final LaporanDAO laporanDAO = new LaporanDAO();
    private final JLabel total = new JLabel("0");
    private final JLabel selesai = new JLabel("0");
    private final JLabel terlambat = new JLabel("0");
    private final JLabel mendekati = new JLabel("0");
    private final DefaultTableModel model;

    public HalamanDashboard(Pengguna pengguna) {
        this.pengguna = pengguna;
        boolean dosen = pengguna instanceof Dosen;
        model = dosen
                ? modelTabel("Mahasiswa", "Mata Kuliah", "Tugas", "Deadline", "Progres", "Status")
                : modelTabel("Mata Kuliah", "Tugas", "Deadline", "Progres", "Status");

        add(barisAtas("Dashboard", "Halo, " + pengguna.getNama()), BorderLayout.NORTH);

        JPanel tengah = new JPanel(new BorderLayout(0, 14));
        tengah.setOpaque(false);
        JPanel kartuBaris = new JPanel(new GridLayout(1, 4, 14, 0));
        kartuBaris.setOpaque(false);
        kartuBaris.add(kartu(dosen ? "Total Penugasan" : "Total Tugas", total, BIRU));
        kartuBaris.add(kartu("Selesai", selesai, HIJAU));
        kartuBaris.add(kartu("Terlambat", terlambat, MERAH));
        kartuBaris.add(kartu("Mendekati Deadline", mendekati, ORANYE));
        tengah.add(kartuBaris, BorderLayout.NORTH);

        JTable tabel = buatTabel(model);
        tengah.add(bungkus(tabel), BorderLayout.CENTER);
        add(tengah, BorderLayout.CENTER);
    }

    @Override
    public String getJudul() {
        return "Dashboard";
    }

    @Override
    public void muatData() {
        coba(() -> {
            boolean dosen = pengguna instanceof Dosen;
            List<LaporanItem> data = dosen
                    ? laporanDAO.findByDosen(pengguna.getId())
                    : laporanDAO.findByMahasiswa(pengguna.getId());
            int jumlahSelesai = 0;
            int jumlahTerlambat = 0;
            int jumlahMendekati = 0;
            model.setRowCount(0);
            for (LaporanItem item : data) {
                String status = item.getStatus();
                switch (status) {
                    case "Selesai":
                        jumlahSelesai++;
                        break;
                    case "Terlambat":
                        jumlahTerlambat++;
                        break;
                    case "Mendekati Deadline":
                        jumlahMendekati++;
                        break;
                    default:
                        break;
                }
                if (!status.equals("Selesai") && model.getRowCount() < 10) {
                    if (dosen) {
                        model.addRow(new Object[]{item.getNamaMahasiswa(), item.getNamaMk(), item.getJudulTugas(),
                                item.getDeadline().format(TGL), item.getPersentase() + "%", status});
                    } else {
                        model.addRow(new Object[]{item.getNamaMk(), item.getJudulTugas(),
                                item.getDeadline().format(TGL), item.getPersentase() + "%", status});
                    }
                }
            }
            total.setText(String.valueOf(data.size()));
            selesai.setText(String.valueOf(jumlahSelesai));
            terlambat.setText(String.valueOf(jumlahTerlambat));
            mendekati.setText(String.valueOf(jumlahMendekati));
        });
    }
}
