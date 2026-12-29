package model;

import java.time.LocalDateTime;

/** Satu catatan progres. Setiap penyimpanan menambah satu baris riwayat. */
public class ProgresTugas {
    public static final String BELUM = "Belum Dimulai";
    public static final String SEDANG = "Sedang Dikerjakan";
    public static final String SELESAI = "Selesai";

    private int id;
    private int idTugas;
    private int idMahasiswa;
    private int persentase;
    private String catatan;
    private LocalDateTime tanggalUpdate;

    public ProgresTugas() {
    }

    public ProgresTugas(int id, int idTugas, int idMahasiswa, int persentase,
                        String catatan, LocalDateTime tanggalUpdate) {
        this.id = id;
        this.idTugas = idTugas;
        this.idMahasiswa = idMahasiswa;
        this.persentase = persentase;
        this.catatan = catatan;
        this.tanggalUpdate = tanggalUpdate;
    }

    public int getId() {
        return id;
    }

    public int getIdTugas() {
        return idTugas;
    }

    public void setIdTugas(int idTugas) {
        this.idTugas = idTugas;
    }

    public int getIdMahasiswa() {
        return idMahasiswa;
    }

    public void setIdMahasiswa(int idMahasiswa) {
        this.idMahasiswa = idMahasiswa;
    }

    public int getPersentase() {
        return persentase;
    }

    public void setPersentase(int persentase) {
        this.persentase = persentase;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    public LocalDateTime getTanggalUpdate() {
        return tanggalUpdate;
    }

    /** Status mengikuti persentase, jadi tidak mungkin tidak konsisten. */
    public String getStatus() {
        if (persentase <= 0) {
            return BELUM;
        }
        return persentase >= 100 ? SELESAI : SEDANG;
    }

    public void validasi() {
        if (persentase < 0 || persentase > 100) {
            throw new IllegalArgumentException("Persentase progres harus antara 0 dan 100.");
        }
        if (catatan == null) {
            catatan = "";
        }
    }
}
