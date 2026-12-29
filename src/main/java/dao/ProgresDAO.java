package dao;

import model.ProgresTugas;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/** Tabel progres_tugas: simpan progres baru dan baca riwayatnya. */
public class ProgresDAO extends BaseDAO<ProgresTugas> {

    @Override
    protected ProgresTugas petakan(ResultSet rs) throws SQLException {
        return new ProgresTugas(rs.getInt("id_progres"), rs.getInt("id_tugas"), rs.getInt("id_mahasiswa"),
                rs.getInt("persentase_progres"), rs.getString("catatan"),
                rs.getObject("tanggal_update", java.time.LocalDateTime.class));
    }

    /** Riwayat progres satu mahasiswa pada satu tugas, terbaru di atas. */
    public List<ProgresTugas> riwayat(int idTugas, int idMahasiswa) throws SQLException {
        return query("SELECT id_progres, id_tugas, id_mahasiswa, persentase_progres, catatan, tanggal_update "
                        + "FROM progres_tugas WHERE id_tugas = ? AND id_mahasiswa = ? ORDER BY id_progres DESC",
                idTugas, idMahasiswa);
    }

    /**
     * Menambah satu baris riwayat. INSERT ... SELECT dengan JOIN ke krs memastikan
     * mahasiswa hanya bisa mengisi progres untuk tugas pada mata kuliah yang diambilnya.
     */
    public void simpan(ProgresTugas p) throws SQLException {
        p.validasi();
        int baris = execute(
                "INSERT INTO progres_tugas (id_tugas, id_mahasiswa, status_progres, persentase_progres, catatan) "
                        + "SELECT t.id_tugas, k.id_mahasiswa, ?, ?, ? "
                        + "FROM tugas t JOIN krs k ON k.id_mk = t.id_mk "
                        + "WHERE t.id_tugas = ? AND k.id_mahasiswa = ?",
                p.getStatus(), p.getPersentase(), p.getCatatan().trim(), p.getIdTugas(), p.getIdMahasiswa());
        if (baris == 0) {
            throw new IllegalArgumentException("Tugas ini bukan dari mata kuliah yang Anda ambil.");
        }
    }
}
