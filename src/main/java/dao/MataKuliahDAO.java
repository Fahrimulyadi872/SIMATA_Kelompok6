package dao;

import model.MataKuliah;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/** CRUD tabel mata_kuliah, digabung (JOIN) dengan nama dosen pengampu. */
public class MataKuliahDAO extends BaseDAO<MataKuliah> implements CrudDAO<MataKuliah> {
    private static final String SELECT =
            "SELECT mk.id_mk, mk.kode_mk, mk.nama_mk, mk.sks, mk.semester, mk.id_dosen, d.nama AS nama_dosen "
                    + "FROM mata_kuliah mk JOIN dosen d ON d.id_dosen = mk.id_dosen ";

    @Override
    protected MataKuliah petakan(ResultSet rs) throws SQLException {
        return new MataKuliah(rs.getInt("id_mk"), rs.getString("kode_mk"), rs.getString("nama_mk"),
                rs.getInt("sks"), rs.getInt("semester"), rs.getInt("id_dosen"), rs.getString("nama_dosen"));
    }

    @Override
    public List<MataKuliah> findAll() throws SQLException {
        return query(SELECT + "ORDER BY mk.kode_mk");
    }

    /** Mata kuliah yang diampu satu dosen. */
    public List<MataKuliah> findByDosen(int idDosen) throws SQLException {
        return query(SELECT + "WHERE mk.id_dosen = ? ORDER BY mk.kode_mk", idDosen);
    }

    /** Mata kuliah yang diambil satu mahasiswa (lewat tabel krs). */
    public List<MataKuliah> findByMahasiswa(int idMahasiswa) throws SQLException {
        return query(SELECT + "JOIN krs k ON k.id_mk = mk.id_mk WHERE k.id_mahasiswa = ? ORDER BY mk.kode_mk",
                idMahasiswa);
    }

    @Override
    public void insert(MataKuliah mk) throws SQLException {
        mk.validasi();
        execute("INSERT INTO mata_kuliah (kode_mk, nama_mk, sks, semester, id_dosen) VALUES (?, ?, ?, ?, ?)",
                mk.getKode().trim(), mk.getNama().trim(), mk.getSks(), mk.getSemester(), mk.getIdDosen());
    }

    @Override
    public void update(MataKuliah mk) throws SQLException {
        mk.validasi();
        execute("UPDATE mata_kuliah SET kode_mk = ?, nama_mk = ?, sks = ?, semester = ? WHERE id_mk = ?",
                mk.getKode().trim(), mk.getNama().trim(), mk.getSks(), mk.getSemester(), mk.getId());
    }

    @Override
    public void delete(int id) throws SQLException {
        execute("DELETE FROM mata_kuliah WHERE id_mk = ?", id);
    }
}
