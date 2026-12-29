# SIMATA (versi ringkas) - Kelompok 6 - Final Project PBO

Sistem Manajemen Tugas dan Jadwal Mata Kuliah Mahasiswa. Aplikasi desktop Java Swing, PostgreSQL, JDBC, Maven.
27 file Java, 6 tabel.

## Cara menjalankan
1. Pasang PostgreSQL, buka psql, lalu jalankan:
   `CREATE DATABASE db_manajemen_tugas;`
2. Isi tabel dan data contoh (pakai garis miring biasa pada path):
   `\c db_manajemen_tugas`
   `\i 'C:/lokasi/project/database/db_manajemen_tugas.sql'`
   File ini boleh dijalankan ulang kapan saja (data kembali seperti awal).
3. Buka `src/main/resources/db.properties`, ganti `db.password` dengan password PostgreSQL Anda.
4. Buka folder project di IntelliJ (Open > pilih `pom.xml` > Open as Project), tunggu Maven selesai.
5. Uji koneksi: jalankan `util/KoneksiDB.java` (harus tercetak "Koneksi BERHASIL").
6. Jalankan `Main.java`.

## Akun contoh (kata sandi semuanya `password123`)
| Peran | Login |
|---|---|
| Mahasiswa | `230411100042` (Fahri), `230411100018` (Nadia), atau email `fahri@student.ac.id` |
| Dosen | `budi@dosen.ac.id` atau NIDN `0415048201` |

## Fitur
- Mahasiswa: dashboard, mata kuliah (dari KRS), daftar tugas dengan filter status, perbarui progres dan riwayatnya, laporan.
- Dosen: kelola mata kuliah (CRUD), kelola tugas (CRUD), kelola data mahasiswa (CRUD), laporan seluruh mahasiswa.
- Status "Terlambat" dan "Mendekati Deadline" (0 sampai 3 hari) dihitung otomatis dari tanggal.

## Database (6 tabel)
mahasiswa, dosen, mata_kuliah, krs, tugas, progres_tugas. Lihat `docs/ERD.png`.

## Peta file
| Package | File | Fungsi |
|---|---|---|
| (root) | `Main` | titik awal, membuka LoginFrame |
| util | `KoneksiDB` | satu-satunya pembuat koneksi JDBC (membaca db.properties) |
| util | `PasswordUtil` | hash kata sandi PBKDF2 |
| model | `Pengguna` (abstract), `Mahasiswa`, `Dosen` | inheritance, abstract class, encapsulation |
| model | `MataKuliah`, `Tugas`, `ProgresTugas` | satu class per tabel, ada method `validasi()` |
| model | `LaporanItem` | baris laporan JOIN, menghitung status dari deadline |
| dao | `CrudDAO<T>` | interface: findAll, insert, update, delete |
| dao | `BaseDAO<T>` | abstract class: query/execute dengan PreparedStatement dan try-with-resources |
| dao | `MahasiswaDAO`, `MataKuliahDAO`, `TugasDAO` | CRUD tiga tabel (implements CrudDAO, extends BaseDAO) |
| dao | `ProgresDAO` | simpan progres (INSERT ... SELECT dengan JOIN krs), baca riwayat |
| dao | `LaporanDAO` | JOIN 6 tabel + LEFT JOIN LATERAL |
| dao | `AkunDAO` | login mahasiswa dan dosen, hasil bertipe Pengguna |
| ui | `LoginFrame`, `MainFrame` | login dan jendela utama (menu sesuai peran) |
| ui | `Halaman` | abstract class: kerangka semua halaman, alat bantu, penerjemah pesan error |
| ui | `HalamanDashboard`, `HalamanMataKuliah`, `HalamanTugas`, `HalamanProgres`, `HalamanMahasiswa`, `HalamanLaporan` | halaman-halaman |

Alur: `ui` memanggil `dao`; `dao` menjalankan SQL lewat `KoneksiDB`; hasil kembali sebagai object `model`. Tidak ada SQL di package `ui`.

## Konsep OOP dan letaknya
- Inheritance: `Mahasiswa`, `Dosen` extends `Pengguna`
- Abstract class: `Pengguna`, `BaseDAO`, `Halaman`
- Interface: `CrudDAO<T>`
- Polymorphism: `AkunDAO.login` mengembalikan `Pengguna` (isinya Mahasiswa atau Dosen); `MainFrame` memanggil `muatData()` pada tipe `Halaman`; `CrudDAO<Mahasiswa> dao = new MahasiswaDAO();`
- Encapsulation: atribut private, getter/setter, validasi di model
- Generics: `CrudDAO<T>`, `BaseDAO<T>`

## Skenario demo (5 menit)
1. Login mahasiswa Fahri: dashboard, Daftar Tugas (filter Terlambat), Progres Tugas: pilih tugas, Perbarui Progres, riwayat bertambah.
2. Laporan: filter status.
3. Keluar, login dosen Budi: Kelola Tugas > Tambah (coba deadline sebelum tanggal diberikan: ditolak).
4. Data Mahasiswa > Tambah dengan NIM yang sudah ada (ditolak), hapus Fahri (ditolak karena masih punya KRS dan progres).
5. Mata Kuliah > Ubah satu data.
