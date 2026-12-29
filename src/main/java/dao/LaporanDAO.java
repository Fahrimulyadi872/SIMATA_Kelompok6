package dao;

import model.LaporanItem;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Laporan akademik: JOIN enam tabel (mahasiswa, krs, mata_kuliah, dosen, tugas, progres_tugas).
 * Progres terbaru diambil dengan LEFT JOIN LATERAL (baris dengan id_progres terbesar).
 */
public class LaporanDAO extends BaseDAO<LaporanItem> {
    private static final String SELECT =
            "SELECT t.id_tugas, m.nim, m.nama AS nama_mahasiswa, mk.kode_mk, mk.nama_mk, "
                    + "d.nama AS nama_dosen, t.judul_tugas, t.deadline, "
                    + "COALESCE(p.status_progres, 'Belum Dimulai') AS status_progres, "
                    + "COALESCE(p.persentase_progres, 0) AS persentase_progres "
                    + "FROM krs k "
                    + "JOIN mahasiswa m ON m.id_mahasiswa = k.id_mahasiswa "
                    + "JOIN mata_kuliah mk ON mk.id_mk = k.id_mk "
                    + "JOIN dosen d ON d.id_dosen = mk.id_dosen "
                    + "JOIN tugas t ON t.id_mk = mk.id_mk "
                    + "LEFT JOIN LATERAL ( "
                    + "    SELECT status_progres, persentase_progres FROM progres_tugas pt "
                    + "    WHERE pt.id_tugas = t.id_tugas AND pt.id_mahasiswa = m.id_mahasiswa "
                    + "    ORDER BY pt.id_progres DESC LIMIT 1) p ON TRUE ";
    private static final String URUT = "ORDER BY t.deadline, m.nim";

    @Override
    protected LaporanItem petakan(ResultSet rs) throws SQLException {
        return new LaporanItem(rs.getInt("id_tugas"), rs.getString("nim"), rs.getString("nama_mahasiswa"),
                rs.getString("kode_mk"), rs.getString("nama_mk"), rs.getString("nama_dosen"),
                rs.getString("judul_tugas"), rs.getObject("deadline", java.time.LocalDate.class),
                rs.getString("status_progres"), rs.getInt("persentase_progres"));
    }

    /** Semua tugas satu mahasiswa. */
    public List<LaporanItem> findByMahasiswa(int idMahasiswa) throws SQLException {
        return query(SELECT + "WHERE k.id_mahasiswa = ? " + URUT, idMahasiswa);
    }

    /** Semua mahasiswa pada mata kuliah satu dosen. */
    public List<LaporanItem> findByDosen(int idDosen) throws SQLException {
        return query(SELECT + "WHERE mk.id_dosen = ? " + URUT, idDosen);
    }
}
