package model;

import java.time.LocalDate;

/** Satu baris tabel tugas. namaMk hanya untuk tampilan (hasil JOIN). */
public class Tugas {
    private int id;
    private int idMk;
    private String namaMk;
    private String judul;
    private String deskripsi;
    private LocalDate tanggalDiberikan;
    private LocalDate deadline;

    public Tugas() {
    }

    public Tugas(int id, int idMk, String namaMk, String judul, String deskripsi,
                 LocalDate tanggalDiberikan, LocalDate deadline) {
        this.id = id;
        this.idMk = idMk;
        this.namaMk = namaMk;
        this.judul = judul;
        this.deskripsi = deskripsi;
        this.tanggalDiberikan = tanggalDiberikan;
        this.deadline = deadline;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdMk() {
        return idMk;
    }

    public void setIdMk(int idMk) {
        this.idMk = idMk;
    }

    public String getNamaMk() {
        return namaMk;
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = judul;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public LocalDate getTanggalDiberikan() {
        return tanggalDiberikan;
    }

    public void setTanggalDiberikan(LocalDate tanggalDiberikan) {
        this.tanggalDiberikan = tanggalDiberikan;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public void validasi() {
        if (idMk <= 0) {
            throw new IllegalArgumentException("Mata kuliah wajib dipilih.");
        }
        if (judul == null || judul.isBlank()) {
            throw new IllegalArgumentException("Judul tugas wajib diisi.");
        }
        if (tanggalDiberikan == null || deadline == null) {
            throw new IllegalArgumentException("Tanggal diberikan dan deadline wajib diisi.");
        }
        if (deadline.isBefore(tanggalDiberikan)) {
            throw new IllegalArgumentException("Deadline tidak boleh sebelum tanggal diberikan.");
        }
    }
}
