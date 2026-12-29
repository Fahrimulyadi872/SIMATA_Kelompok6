package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Satu baris laporan hasil JOIN (mahasiswa, krs, mata_kuliah, dosen, tugas, progres_tugas).
 * Status "Terlambat" dan "Mendekati Deadline" tidak disimpan di database,
 * tetapi dihitung di sini dari tanggal deadline.
 */
public class LaporanItem {
    private final int idTugas;
    private final String nim;
    private final String namaMahasiswa;
    private final String kodeMk;
    private final String namaMk;
    private final String namaDosen;
    private final String judulTugas;
    private final LocalDate deadline;
    private final String statusProgres;
    private final int persentase;

    public LaporanItem(int idTugas, String nim, String namaMahasiswa, String kodeMk, String namaMk,
                       String namaDosen, String judulTugas, LocalDate deadline,
                       String statusProgres, int persentase) {
        this.idTugas = idTugas;
        this.nim = nim;
        this.namaMahasiswa = namaMahasiswa;
        this.kodeMk = kodeMk;
        this.namaMk = namaMk;
        this.namaDosen = namaDosen;
        this.judulTugas = judulTugas;
        this.deadline = deadline;
        this.statusProgres = statusProgres;
        this.persentase = persentase;
    }

    public int getIdTugas() {
        return idTugas;
    }

    public String getNim() {
        return nim;
    }

    public String getNamaMahasiswa() {
        return namaMahasiswa;
    }

    public String getKodeMk() {
        return kodeMk;
    }

    public String getNamaMk() {
        return namaMk;
    }

    public String getNamaDosen() {
        return namaDosen;
    }

    public String getJudulTugas() {
        return judulTugas;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public int getPersentase() {
        return persentase;
    }

    public long getSisaHari() {
        return ChronoUnit.DAYS.between(LocalDate.now(), deadline);
    }

    /** Selesai, Terlambat, Mendekati Deadline (0 sampai 3 hari), atau status progres biasa. */
    public String getStatus() {
        if (persentase >= 100) {
            return ProgresTugas.SELESAI;
        }
        long sisa = getSisaHari();
        if (sisa < 0) {
            return "Terlambat";
        }
        if (sisa <= 3) {
            return "Mendekati Deadline";
        }
        return statusProgres;
    }
}
