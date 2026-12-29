# SIMATA 'Sistem informasi manajemen tugas dan jadwal mata kuliah mahasiswa'
(Kelompok 6)

**SIMATA Ringkas** adalah aplikasi berbasis Java untuk manajemen tugas yang dikembangkan oleh Kelompok 6. Project ini menggunakan arsitektur berorientasi objek (OOP) dan pola desain DAO (*Data Access Object*) untuk pengelolaan data ke database.

## Fitur & Komponen Utama
- **Manajemen Pengguna:** Pengelolaan data akun seperti `Pengguna` dan `Mahasiswa` lengkap dengan validasi input (nama dan format email).
- **Manajemen Tugas & Laporan:** Pemantauan progres tugas (`ProgresTugas`) dan item laporan (`LaporanItem`).
- **Akses Database (DAO):** Pemisahan logika database menggunakan `BaseDAO`, `CrudDAO`, `AkunDAO`, dan `LaporanDAO`.

## Struktur Project
```text
SIMATA_Kelompok6/
└── ringkas/
    ├── database/
    │   └── db_manajemen_tugas.sql    # Script SQL untuk membuat database
    ├── docs/
    │   ├── ClassDiagram.png          # Diagram kelas aplikasi
    │   └── ERD.png                   # Entity Relationship Diagram
    └── src/
        └── main/
            └── java/
                └── dao/              # Kelas-kelas Data Access Object
