package util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class KoneksiDB {
    private static final Properties KONFIGURASI = new Properties();

    static {
        try (InputStream in = KoneksiDB.class.getResourceAsStream("/db.properties")) {
            if (in != null) {
                KONFIGURASI.load(in);
            }
        } catch (IOException e) {
            System.err.println("db.properties tidak terbaca: " + e.getMessage());
        }
        DriverManager.setLoginTimeout(5);
    }

    private KoneksiDB() {
    }

    private static String baca(String kunci, String bawaan) {
        // -Ddb.password=... pada VM options menimpa isi db.properties
        return System.getProperty(kunci, KONFIGURASI.getProperty(kunci, bawaan));
    }

    /** Pemanggil wajib menutup koneksi (pakai try-with-resources). */
    public static Connection getKoneksi() throws SQLException {
        return DriverManager.getConnection(
                baca("db.url", "jdbc:postgresql://localhost:5432/db_manajemen_tugas"),
                baca("db.user", "postgres"),
                baca("db.password", "postgres"));
    }

    /** Uji koneksi: jalankan file ini langsung dari IntelliJ. */
    public static void main(String[] args) {
        try (Connection c = getKoneksi()) {
            System.out.println("Koneksi BERHASIL ke " + c.getMetaData().getURL());
        } catch (SQLException e) {
            System.out.println("Koneksi GAGAL: " + e.getMessage());
        }
    }
}
