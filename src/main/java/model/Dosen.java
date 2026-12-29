package model;

/** Dosen mewarisi Pengguna dan menambah NIDN. */
public class Dosen extends Pengguna {
    private String nidn;

    public Dosen() {
    }

    public Dosen(int id, String nidn, String nama, String email, String password) {
        super(id, nama, email, password);
        this.nidn = nidn;
    }

    public String getNidn() {
        return nidn;
    }

    public void setNidn(String nidn) {
        this.nidn = nidn;
    }

    @Override
    public String getRole() {
        return "Dosen";
    }

    @Override
    public String getNomorInduk() {
        return nidn;
    }
}
