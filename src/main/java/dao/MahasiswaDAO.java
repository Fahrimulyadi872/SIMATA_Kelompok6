package dao;

import model.Mahasiswa;
import util.PasswordUtil;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/** CRUD tabel mahasiswa. */
public class MahasiswaDAO extends BaseDAO<Mahasiswa> implements CrudDAO<Mahasiswa> {
    private static final String SELECT = "SELECT id_mahasiswa, nim, nama, email, password FROM mahasiswa ";

    @Override
    protected Mahasiswa petakan(ResultSet rs) throws SQLException {
        return new Mahasiswa(rs.getInt("id_mahasiswa"), rs.getString("nim"), rs.getString("nama"),
                rs.getString("email"), rs.getString("password"));
    }

    @Override
    public List<Mahasiswa> findAll() throws SQLException {
        return query(SELECT + "ORDER BY nim");
    }

    @Override
    public void insert(Mahasiswa m) throws SQLException {
        m.validasi();
        if (m.getPassword() == null || m.getPassword().length() < 6) {
            throw new IllegalArgumentException("Kata sandi minimal 6 karakter.");
        }
        execute("INSERT INTO mahasiswa (nim, nama, email, password) VALUES (?, ?, ?, ?)",
                m.getNim().trim(), m.getNama().trim(), m.getEmail().trim(), PasswordUtil.hash(m.getPassword()));
    }

    @Override
    public void update(Mahasiswa m) throws SQLException {
        m.validasi();
        execute("UPDATE mahasiswa SET nim = ?, nama = ?, email = ? WHERE id_mahasiswa = ?",
                m.getNim().trim(), m.getNama().trim(), m.getEmail().trim(), m.getId());
    }

    @Override
    public void delete(int id) throws SQLException {
        execute("DELETE FROM mahasiswa WHERE id_mahasiswa = ?", id);
    }
}
