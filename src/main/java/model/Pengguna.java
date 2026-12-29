package model;

/**
 * Induk dari Mahasiswa dan Dosen (abstract class).
 * Atribut private (encapsulation); subclass wajib mengisi getRole() dan getNomorInduk().
 */
public abstract class Pengguna {
    private int id;
    private String nama;
    private String email;
    private String password;

    protected Pengguna() {
    }

    protected Pengguna(int id, String nama, String email, String password) {
        this.id = id;
        this.nama = nama;
        this.email = email;
        this.password = password;
    }

    /** Peran pengguna: "Mahasiswa" atau "Dosen". */
    public abstract String getRole();

    /** NIM untuk mahasiswa, NIDN untuk dosen. */
    public abstract String getNomorInduk();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    /** Pemeriksaan isian yang sama untuk semua pengguna. */
    public void validasi() {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama wajib diisi.");
        }
        if (email == null || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("Format email tidak valid.");
        }
    }

    @Override
    public String toString() {
        return nama;
    }
}
