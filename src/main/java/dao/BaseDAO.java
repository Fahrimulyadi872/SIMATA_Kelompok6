package dao;

import util.KoneksiDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Abstract class: kode JDBC yang sama untuk semua DAO ditulis sekali di sini.
 * Semua query memakai PreparedStatement (tanda ?) dan try-with-resources.
 */
abstract class BaseDAO<T> {

    /** Setiap DAO menentukan sendiri cara membaca satu baris ResultSet menjadi object. */
    protected abstract T petakan(ResultSet rs) throws SQLException;

    /** Menjalankan SELECT dan mengembalikan daftar object. */
    protected List<T> query(String sql, Object... parameter) throws SQLException {
        try (Connection c = KoneksiDB.getKoneksi();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, parameter);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> hasil = new ArrayList<>();
                while (rs.next()) {
                    hasil.add(petakan(rs));
                }
                return hasil;
            }
        }
    }

    /** Menjalankan INSERT, UPDATE, atau DELETE. Mengembalikan jumlah baris yang berubah. */
    protected int execute(String sql, Object... parameter) throws SQLException {
        try (Connection c = KoneksiDB.getKoneksi();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, parameter);
            return ps.executeUpdate();
        }
    }

    private static void isi(PreparedStatement ps, Object... parameter) throws SQLException {
        for (int i = 0; i < parameter.length; i++) {
            ps.setObject(i + 1, parameter[i]);
        }
    }
}
