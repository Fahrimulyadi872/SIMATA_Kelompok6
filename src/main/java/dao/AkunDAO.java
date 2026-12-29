package dao;

import model.Dosen;
import model.Mahasiswa;
import model.Pengguna;
import util.PasswordUtil;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Login untuk mahasiswa dan dosen sekaligus. Hasilnya bertipe Pengguna,
 * isinya bisa Mahasiswa atau Dosen (polymorphism).
 */
public class AkunDAO extends BaseDAO<Pengguna> {
    private static final String SQL =
            "SELECT 'M' AS peran, id_mahasiswa AS id, nim AS nomor, nama, email, password "
                    + "FROM mahasiswa WHERE nim = ? OR LOWER(email) = LOWER(?) "
                    + "UNION ALL "
                    + "SELECT 'D', id_dosen, nidn, nama, email, password "
                    + "FROM dosen WHERE nidn = ? OR LOWER(email) = LOWER(?)";

    @Override
    protected Pengguna petakan(ResultSet rs) throws SQLException {
        if ("M".equals(rs.getString("peran"))) {
            return new Mahasiswa(rs.getInt("id"), rs.getString("nomor"), rs.getString("nama"),
                    rs.getString("email"), rs.getString("password"));
        }
        return new Dosen(rs.getInt("id"), rs.getString("nomor"), rs.getString("nama"),
                rs.getString("email"), rs.getString("password"));
    }

    /** Mengembalikan pengguna jika identitas dan kata sandi cocok, selain itu null. */
    public Pengguna login(String identitas, String kataSandi) throws SQLException {
        List<Pengguna> kandidat = query(SQL, identitas, identitas, identitas, identitas);
        for (Pengguna p : kandidat) {
            if (PasswordUtil.cocok(kataSandi, p.getPassword())) {
                return p;
            }
        }
        return null;
    }
}
