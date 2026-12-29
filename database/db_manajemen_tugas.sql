-- =====================================================================
--  SIMATA (versi ringkas) - Sistem Manajemen Tugas dan Jadwal Mata Kuliah
--  Kelompok 6 - Final Project PBO
--
--  LANGKAH 1 (sekali saja, jalankan terpisah):
--      CREATE DATABASE db_manajemen_tugas;
--  LANGKAH 2: sambungkan ke db_manajemen_tugas, lalu jalankan SELURUH file ini.
--
--  File ini aman dijalankan ulang: tabel lama dihapus dan data diisi lagi.
--  Tanggal contoh relatif terhadap CURRENT_DATE, jadi saat demo selalu ada
--  tugas yang terlambat dan yang mendekati deadline.
-- =====================================================================

DROP TABLE IF EXISTS progres_tugas, tugas, jadwal_kuliah, krs, mata_kuliah, dosen, mahasiswa CASCADE;

-- ---------------------------------------------------------------- TABEL (6)

CREATE TABLE mahasiswa (
    id_mahasiswa SERIAL       PRIMARY KEY,
    nim          VARCHAR(20)  NOT NULL UNIQUE,
    nama         VARCHAR(100) NOT NULL,
    email        VARCHAR(100) NOT NULL UNIQUE,
    password     VARCHAR(200) NOT NULL
);

CREATE TABLE dosen (
    id_dosen SERIAL       PRIMARY KEY,
    nidn     VARCHAR(20)  NOT NULL UNIQUE,
    nama     VARCHAR(100) NOT NULL,
    email    VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(200) NOT NULL
);

CREATE TABLE mata_kuliah (
    id_mk    SERIAL       PRIMARY KEY,
    kode_mk  VARCHAR(10)  NOT NULL UNIQUE,
    nama_mk  VARCHAR(100) NOT NULL,
    sks      SMALLINT     NOT NULL CHECK (sks BETWEEN 1 AND 6),
    semester SMALLINT     NOT NULL CHECK (semester BETWEEN 1 AND 8),
    id_dosen INTEGER      NOT NULL REFERENCES dosen (id_dosen)
);

-- Penghubung banyak-ke-banyak antara mahasiswa dan mata kuliah
CREATE TABLE pendaftaran mk (
    id_krs       SERIAL     PRIMARY KEY,
    id_mahasiswa INTEGER    NOT NULL REFERENCES mahasiswa (id_mahasiswa),
    id_mk        INTEGER    NOT NULL REFERENCES mata_kuliah (id_mk),
    tahun_ajaran VARCHAR(9) NOT NULL,
    UNIQUE (id_mahasiswa, id_mk)
);

CREATE TABLE tugas (
    id_tugas          SERIAL       PRIMARY KEY,
    id_mk             INTEGER      NOT NULL REFERENCES mata_kuliah (id_mk),
    id_dosen          INTEGER      NOT NULL REFERENCES dosen (id_dosen),
    judul_tugas       VARCHAR(150) NOT NULL,
    deskripsi         TEXT         NOT NULL DEFAULT '',
    tanggal_diberikan DATE         NOT NULL DEFAULT CURRENT_DATE,
    deadline          DATE         NOT NULL,
    CHECK (deadline >= tanggal_diberikan)
);

-- Setiap penyimpanan progres menambah satu baris (riwayat).
-- Progres "saat ini" = baris dengan id_progres terbesar.
CREATE TABLE progres_tugas (
    id_progres         SERIAL      PRIMARY KEY,
    id_tugas           INTEGER     NOT NULL REFERENCES tugas (id_tugas),
    id_mahasiswa       INTEGER     NOT NULL REFERENCES mahasiswa (id_mahasiswa),
    status_progres     VARCHAR(20) NOT NULL
                       CHECK (status_progres IN ('Belum Dimulai', 'Sedang Dikerjakan', 'Selesai')),
    persentase_progres SMALLINT    NOT NULL CHECK (persentase_progres BETWEEN 0 AND 100),
    catatan            TEXT        NOT NULL DEFAULT '',
    tanggal_update     TIMESTAMP   NOT NULL DEFAULT LOCALTIMESTAMP
);

-- ---------------------------------------------------------------- DATA CONTOH
-- Semua akun contoh memakai kata sandi: password123 (tersimpan sebagai hash)

INSERT INTO mahasiswa (nim, nama, email, password) VALUES
('230411100042', 'Fahri Ramadhan',  'fahri@student.ac.id',     'qyxD7Z7qYGKb1BV/4HYy8A==:Yqq0RdkJkAnqY3RmJzBWQFah69V9sv2RpR86bFF3aFI='),
('230411100018', 'Nadia Putri',     'nadia@student.ac.id',     'gibAKf6zXab0kRBCMnoobA==:YaYLydQ6img/9c+6BGD3DMbnQ/Nsgseq8GqR/2pskvk='),
('230411100077', 'Dimas Pratama',   'dimas@student.ac.id',     'swR2kSyT6GALxEBBwzBIJA==:PzL7mX43/bPoTwhCAvu4ZFVbVwH0Eh06d4X/MlJDuoQ='),
('230411100091', 'Rizky Maulana',   'rizky@student.ac.id',     'HCOmppud1iKSJtwDZsxUVQ==:RCruEXXAKPLiuCwDG4NHk//vzkOVuCLq6VvBOMHIiAk='),
('230411100055', 'Salsabila Zahra', 'salsabila@student.ac.id', 'EqVRo44qzRRHAuUGAfVKtQ==:UL041R17SN04FlBlkTIoOMni1agkESoWEoKbEcMRUKc=');

INSERT INTO dosen (nidn, nama, email, password) VALUES
('0415048201', 'Dr. Budi Santoso, M.Kom.',   'budi@dosen.ac.id',   'br7BJoCdQOLO/npdbD0C8g==:2nuL4KioLkA5IhXQ5QSDyDH/UggB7ExpeQwUOp5OUhY='),
('0412078502', 'Siti Aminah, M.T.',          'siti@dosen.ac.id',   'U+xP6ip+Ou0pq+WHCFxdqA==:P3bSh15HkgGgcFCkoWo3sDLbUg4G2knr4/xOl10r0i8='),
('0421098003', 'Ahmad Fauzi, M.Kom.',        'ahmad@dosen.ac.id',  'h95N/iGV/i/myep5CRR6fQ==:E+t1LOICCP+SGLgccCi9aJ4xU/UNr8L/lB8aGnDY4TY='),
('0407118804', 'Rina Wijaya, M.Ds.',         'rina@dosen.ac.id',   '/H8+CF2LdtYOmiomLsmrtg==:J3tl9GAr4bAhEl3IXBspldjsv+1YeeLOyRZiryq7BIU='),
('0402037505', 'Prof. Hendra Kusuma, Ph.D.', 'hendra@dosen.ac.id', 'a7A3HeS6I72zxYPlzWaXNQ==:AzatrNHXz0JCzuvWUYsBbWdP9zJBR6tvnpIs3+t3nAE=');

INSERT INTO mata_kuliah (kode_mk, nama_mk, sks, semester, id_dosen) VALUES
('IF302', 'Pemrograman Berorientasi Objek', 3, 5, 1),
('IF304', 'Basis Data Lanjut',              3, 5, 2),
('IF306', 'Rekayasa Perangkat Lunak',       3, 5, 1),
('IF308', 'Jaringan Komputer',              3, 5, 3),
('IF310', 'Interaksi Manusia & Komputer',   2, 5, 4),
('IF312', 'Kecerdasan Buatan',              3, 5, 5);

INSERT INTO krs (id_mahasiswa, id_mk, tahun_ajaran) VALUES
(1, 1, '2026/2027'), (1, 2, '2026/2027'), (1, 3, '2026/2027'),
(1, 4, '2026/2027'), (1, 5, '2026/2027'), (1, 6, '2026/2027'),
(2, 1, '2026/2027'), (2, 2, '2026/2027'), (2, 3, '2026/2027'),
(3, 1, '2026/2027'), (3, 4, '2026/2027'),
(4, 3, '2026/2027'), (4, 6, '2026/2027'),
(5, 1, '2026/2027'), (5, 5, '2026/2027');

INSERT INTO tugas (id_mk, id_dosen, judul_tugas, deskripsi, tanggal_diberikan, deadline) VALUES
(1, 1, 'Implementasi Class Diagram dan Inheritance Java',
 'Rancang hierarki kelas dengan abstract class, inheritance, dan interface. Sertakan diagram UML.',
 CURRENT_DATE - 6,  CURRENT_DATE + 2),
(2, 2, 'Normalisasi dan Query JDBC PostgreSQL',
 'Normalisasi skema sampai 3NF lalu buat query JDBC memakai PreparedStatement.',
 CURRENT_DATE - 8,  CURRENT_DATE - 2),
(3, 1, 'Penyusunan Dokumen SRS Modul Akademik',
 'Susun dokumen Software Requirements Specification untuk modul akademik.',
 CURRENT_DATE - 4,  CURRENT_DATE + 6),
(4, 3, 'Konfigurasi VLAN dan Subnetting Cisco',
 'Konfigurasikan VLAN dan subnetting pada simulator jaringan.',
 CURRENT_DATE - 15, CURRENT_DATE - 6),
(5, 4, 'Prototipe Wireframe Desktop Dashboard',
 'Buat wireframe dashboard desktop dan jelaskan keputusan desainnya.',
 CURRENT_DATE - 11, CURRENT_DATE - 4),
(6, 5, 'Implementasi Algoritma A* Search',
 'Implementasikan algoritma A* untuk pencarian rute pada grid.',
 CURRENT_DATE - 2,  CURRENT_DATE + 12);

INSERT INTO progres_tugas
    (id_tugas, id_mahasiswa, status_progres, persentase_progres, catatan, tanggal_update) VALUES
(4, 1, 'Selesai', 100, 'Konfigurasi VLAN sudah diuji dan dikumpulkan.', CURRENT_DATE - 7 + TIME '20:10'),
(5, 1, 'Selesai', 100, 'Wireframe dashboard selesai.',                  CURRENT_DATE - 4 + TIME '16:40'),
(1, 1, 'Sedang Dikerjakan', 35, 'Membuat sketsa class diagram UML.',    CURRENT_DATE - 3 + TIME '19:30'),
(2, 1, 'Sedang Dikerjakan', 40, 'Normalisasi selesai, query belum diuji.', CURRENT_DATE - 3 + TIME '21:00'),
(3, 1, 'Sedang Dikerjakan', 50, 'Bab kebutuhan fungsional sudah ditulis.', CURRENT_DATE - 2 + TIME '15:00'),
(1, 1, 'Sedang Dikerjakan', 65, 'Class inheritance dan DAO selesai. Selanjutnya menguji INSERT dan UPDATE.', CURRENT_DATE - 1 + TIME '10:15'),
(1, 2, 'Selesai', 100, 'Sudah dikumpulkan.',                            CURRENT_DATE - 1 + TIME '14:00'),
(1, 3, 'Sedang Dikerjakan', 20, 'Baru membuat class model.',            CURRENT_DATE - 2 + TIME '09:00'),
(3, 4, 'Sedang Dikerjakan', 10, 'Draf use case belum lengkap.',         CURRENT_DATE - 1 + TIME '11:00'),
(2, 2, 'Sedang Dikerjakan', 80, 'Tinggal dokumentasi.',                 CURRENT_DATE - 1 + TIME '13:00');
