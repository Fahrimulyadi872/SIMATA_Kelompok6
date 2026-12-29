package model;

/** Mahasiswa mewarisi Pengguna dan menambah NIM. */
public class Mahasiswa extends Pengguna {
    private String nim;

    public Mahasiswa() {
    }

    public Mahasiswa(int id, String nim, String nama, String email, String password) {
        super(id, nama, email, password);
        this.nim = nim;
    }

    public String getNim() {
        return nim;
    }

    public void setNim(String nim) {
        this.nim = nim;
    }

    @Override
    public String getRole() {
        return "Mahasiswa";
    }

    @Override
    public String getNomorInduk() {
        return nim;
    }

    @Override
    public void validasi() {
        if (nim == null || !nim.matches("\\d{5,20}")) {
            throw new IllegalArgumentException("NIM harus berupa angka (5 sampai 20 digit).");
        }
        super.validasi();
    }
}
