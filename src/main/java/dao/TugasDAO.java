package dao;

import model.Tugas;
import util.KoneksiDB;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/** CRUD tabel tugas, digabung dengan nama mata kuliah. */
public class TugasDAO extends BaseDAO<Tugas> implements CrudDAO<Tugas> {
    private static final String SELECT =
            "SELECT t.id_tugas, t.id_mk, mk.nama_mk, t.judul_tugas, t.deskripsi, t.tanggal_diberikan, t.deadline "
                    + "FROM tugas t JOIN mata_kuliah mk ON mk.id_mk = t.id_mk ";

    @Override
    protected Tugas petakan(ResultSet rs) throws SQLException {
        return new Tugas(rs.getInt("id_tugas"), rs.getInt("id_mk"), rs.getString("nama_mk"),
                rs.getString("judul_tugas"), rs.getString("deskripsi"),
                rs.getObject("tanggal_diberikan", java.time.LocalDate.class),
                rs.getObject("deadline", java.time.LocalDate.class));
    }

    @Override
    public List<Tugas> findAll() throws SQLException {
        return query(SELECT + "ORDER BY t.deadline");
    }

    /** Tugas dari mata kuliah yang diampu satu dosen. */
    public List<Tugas> findByDosen(int idDosen) throws SQLException {
        return query(SELECT + "WHERE t.id_dosen = ? ORDER BY t.deadline", idDosen);
    }

    /** id_dosen diambil dari mata_kuliah, jadi tugas selalu milik dosen pengampunya. */
    @Override
    public void insert(Tugas t) throws SQLException {
        t.validasi();
        execute("INSERT INTO tugas (id_mk, id_dosen, judul_tugas, deskripsi, tanggal_diberikan, deadline) "
                        + "SELECT id_mk, id_dosen, ?, ?, ?, ? FROM mata_kuliah WHERE id_mk = ?",
                t.getJudul().trim(), nullKeKosong(t.getDeskripsi()),
                Date.valueOf(t.getTanggalDiberikan()), Date.valueOf(t.getDeadline()), t.getIdMk());
    }

    @Override
    public void update(Tugas t) throws SQLException {
        t.validasi();
        execute("UPDATE tugas SET judul_tugas = ?, deskripsi = ?, tanggal_diberikan = ?, deadline = ? "
                        + "WHERE id_tugas = ?",
                t.getJudul().trim(), nullKeKosong(t.getDeskripsi()),
                Date.valueOf(t.getTanggalDiberikan()), Date.valueOf(t.getDeadline()), t.getId());
    }

    /**
     * Menghapus tugas beserta riwayat progresnya dalam satu transaksi:
     * jika salah satu gagal, keduanya dibatalkan (rollback).
     */
    @Override
    public void delete(int id) throws SQLException {
        try (Connection c = KoneksiDB.getKoneksi()) {
            c.setAutoCommit(false);
            try (PreparedStatement hapusProgres = c.prepareStatement("DELETE FROM progres_tugas WHERE id_tugas = ?");
                 PreparedStatement hapusTugas = c.prepareStatement("DELETE FROM tugas WHERE id_tugas = ?")) {
                hapusProgres.setInt(1, id);
                hapusProgres.executeUpdate();
                hapusTugas.setInt(1, id);
                hapusTugas.executeUpdate();
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private static String nullKeKosong(String s) {
        return s == null ? "" : s.trim();
    }
}
