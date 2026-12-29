package model;

/** Satu baris tabel mata_kuliah. namaDosen hanya untuk tampilan (hasil JOIN). */
public class MataKuliah {
    private int id;
    private String kode;
    private String nama;
    private int sks;
    private int semester;
    private int idDosen;
    private String namaDosen;

    public MataKuliah() {
    }

    public MataKuliah(int id, String kode, String nama, int sks, int semester, int idDosen, String namaDosen) {
        this.id = id;
        this.kode = kode;
        this.nama = nama;
        this.sks = sks;
        this.semester = semester;
        this.idDosen = idDosen;
        this.namaDosen = namaDosen;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        this.kode = kode;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public int getSks() {
        return sks;
    }

    public void setSks(int sks) {
        this.sks = sks;
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = semester;
    }

    public int getIdDosen() {
        return idDosen;
    }

    public void setIdDosen(int idDosen) {
        this.idDosen = idDosen;
    }

    public String getNamaDosen() {
        return namaDosen;
    }

    public void validasi() {
        if (kode == null || kode.isBlank() || kode.length() > 10) {
            throw new IllegalArgumentException("Kode mata kuliah wajib diisi (maksimal 10 karakter).");
        }
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama mata kuliah wajib diisi.");
        }
        if (sks < 1 || sks > 6) {
            throw new IllegalArgumentException("SKS harus antara 1 dan 6.");
        }
        if (semester < 1 || semester > 8) {
            throw new IllegalArgumentException("Semester harus antara 1 dan 8.");
        }
    }

    /** Dipakai combo box: tampil sebagai "IF302 - Pemrograman Berorientasi Objek". */
    @Override
    public String toString() {
        return kode + " - " + nama;
    }
}
