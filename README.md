# SisaRasa

> **Project UAS Native Mobile Programming**

**SisaRasa** adalah aplikasi Android yang menghubungkan pengguna dengan UMKM atau kantin terdekat untuk menyelamatkan makanan surplus yang masih segar dan layak konsumsi dengan harga hemat.

---

## Informasi Kelompok

- **Kelompok:** SKT1 — KP D
- **Mata Kuliah:** Native Mobile Programming
- **Repository GitHub:** [https://github.com/s160424182-darren/NMP-UAS](https://github.com/s160424182-darren/NMP-UAS)

| No | Nama | NRP |
| :---: | :--- | :--- |
| 1 | Steven Hans Fielo | `160424179` |
| 2 | R. Matteo Darren Putranto | `160424182` |
| 3 | Made Putra Girinatha | `160424176` |

---

## Fitur Aplikasi

- **Login & Register** (`LoginActivity`)
- **Beranda & Navigasi** (`MainActivity`, `HomeFragment`)
- **Explore, Filter & Like** (`ExploreFragment`)
- **Tambah Paket** (`AddOfferActivity`)
- **Detail, Klaim & Implicit Intent** (`DetailActivity`)
- **Profil & Riwayat** (`ProfileFragment`)

---

## Struktur Direktori

```text
NMP-UAS/
├── app/src/main/             # Source code aplikasi Android
├── database/
│   └── sisarasa_db.sql       # File skema dan data dummy database MySQL
└── webservice/               # Endpoint PHP
```

---

## Cara Menjalankan

1. Nyalakan **Apache** & **MySQL** di XAMPP.
2. Import file `database/sisarasa_db.sql` melalui **phpMyAdmin**.
3. Copy semua file di dalam folder `webservice/` ke:
   ```text
   C:\xampp\htdocs\UAS-nmp\
   ```
4. Install file `.apk` di Android Emulator (`BASE_URL`: `http://10.0.2.2/UAS-nmp/`).
5. Login menggunakan akun uji coba berikut:

| Email | Password |
| :--- | :--- |
| `budi@ubaya.ac.id` | `123456` |
| `messi@ubaya.ac.id` | `123456` |

---

## Deklarasi Penggunaan AI

Kelompok kami menggunakan **Gemini** sebagai asisten pemrograman dan tutor untuk:

- Membantu merancang struktur awal skema database dan boilerplate awal aplikasi.
- Debugging error saat coding seperti `TimeoutError` pada Volley dan sinkronisasi parameter form Android dengan PHP.
- Referensi penyusunan layout XML (`activity_login.xml`, `fragment_home.xml`, serta penyesuaian filter kategori, search box, dan Navigation Drawer).
