# Panduan Pengerjaan Proyek UAS — Native Mobile Programming (1604C052)

Dokumen ini berisi ringkasan status repository saat ini, aturan teknis yang wajib diikuti, kontrak data API, serta pembagian tugas untuk **3 anggota kelompok**.

---

## 1. Ringkasan Proyek & Status Repository Saat Ini

- **Konsep Aplikasi**: **SisaRasa** (Aplikasi Food Rescue & Surplus Makanan UMKM/Kantin). *(Jika tim sepakat memakai tema lain, model data & penamaan bisa disesuaikan bersama sebelum mulai fitur).*
- **Package / Namespace**: `com.google.uas_nmp`
- **Minimum SDK / Compile SDK**: `minSdk = 24` / `compileSdk = 37`
- **Deadline Pengumpulan ULS**: **Jumat, 04 Desember 2026 pukul 23.00 WIB** *(tidak ada perpanjangan waktu)*.

### Yang Sudah Tersedia di Branch `main` (Boilerplate Android)
Project Android Studio dasar sudah di-push dan siap di-build:
- **Gradle & Config**:
  - `gradle/libs.versions.toml` & `app/build.gradle.kts` (sudah terpasang **Volley**, **Gson**, **Picasso**, **ViewPager2**, **RecyclerView**, **Material3**, dan `viewBinding = true`).
  - `app/src/main/AndroidManifest.xml` (sudah ada permission `INTERNET`, `usesCleartextTraffic="true"`, tema `AppTheme`, dan deklarasi `LoginActivity`, `MainActivity`, `AddOfferActivity`, `DetailActivity`).
- **Resources & Theme**:
  - `res/values/colors.xml` & `res/values/themes.xml` (`AppTheme` berbasis `Theme.Material3.Light.NoActionBar` + `PageTitleExpanded`).
  - `res/menu/bottom_navigation_menu.xml` (`itemHome`, `itemExplore`, `itemProfile`).
  - `res/drawable/`: `ic_baseline_home_24.xml`, `ic_baseline_explore_24.xml`, `outline_frame_person_24.xml`.
- **File Kotlin & Layout XML**:
  - `Config.kt` (`BASE_URL = "http://10.0.2.2/UAS-nmp/"`, session sederhana `currentUserId`, `currentUserName`, `currentUserEmail`).
  - `Offer.kt` & `OfferItem.kt` (kontrak model data bersama).
  - `ViewPageAdapter.kt` (berisi class `ViewPagerAdapter` untuk `ViewPager2`).
  - `MainActivity.kt` & `activity_main.xml` (navigasi `ViewPager2` + `BottomNavigationView` sudah terhubung).
  - Skeleton Activity & Fragment (siap diisi tiap anggota):
    - `LoginActivity.kt` + `activity_login.xml`
    - `HomeFragment.kt` + `fragment_home.xml`
    - `ExploreFragment.kt` + `fragment_explore.xml` (sudah ada `RecyclerView` + `fabAdd`)
    - `AddOfferActivity.kt` + `activity_add_offer.xml`
    - `DetailActivity.kt` + `activity_detail.xml`
    - `ProfileFragment.kt` + `fragment_profile.xml`

### Yang Belum Ada di Repository (Masih Kosong)
- Folder `database/` -> **belum ada file `.sql`** (dikerjakan pertama oleh **Anggota 1**).
- Folder `webservice/` -> **belum ada file `.php`** (dikerjakan bertahap sesuai modul masing-masing anggota, dimulai dari `db.php` oleh **Anggota 1**).

---

## 2. Aturan Wajib & Larangan Keras (Anti Auto-NOL)

Sesuai ketentuan proyek NMP, **tugas akan Auto NOL** jika memakai teknologi di luar materi kelas (Week 1–14).

### ✅ WAJIB Digunakan
- **Bahasa & UI**: Kotlin + **XML klasik** + **ViewBinding** (`binding = ...inflate(...)`).
- **Arsitektur & Navigasi**: Multi-Activity (`Intent`), `Fragment`, `ViewPager2` (`FragmentStateAdapter`), `BottomNavigationView`, `TabLayout`, `CollapsingToolbarLayout`.
- **List & Gambar**: `RecyclerView` + `MaterialCardView` + **Picasso** (`Picasso.get().load(...)`).
- **Komponen UI Form**: `TextInputLayout`/`TextInputEditText` (atau `EditText`), `Spinner`, `RadioGroup` & `RadioButton`, `CheckBox`, `DatePickerDialog`, `Button`/`MaterialButton`.
- **Networking & JSON**: **Volley** (`StringRequest` GET/POST + `getParams()`) + **Gson** (`TypeToken`) / `JSONObject`.
- **Backend**: **PHP** (`mysqli` + prepared statement) + **MySQL**.
- **Implicit Intent**: `Intent.ACTION_SEND` (`Intent.createChooser`), `Intent.ACTION_VIEW` (WhatsApp / Google Maps).

### ❌ DILARANG KERAS (Auto NOL)
- **Jetpack Compose**
- **Glide** / Coil (harus **Picasso**)
- **ViewModel**, **LiveData**, **StateFlow**, **Repository design pattern**
- **Retrofit**, OkHttp, Ktor
- **Coroutines** (`suspend`, `lifecycleScope`), **Room**, **Hilt/Dagger**

---

## 3. Cara Setup Awal untuk Anggota Tim

1. **Clone repository**:
   ```bash
   git clone <URL_REPO_GIT>
   cd UAS-NMP
   ```
2. **Buka di Android Studio**:
   - Pilih **Open** -> arahkan ke folder `UAS-NMP` -> tunggu **Gradle Sync** selesai.
   - Jangan ubah `.gitignore` dan **jangan pernah push** `local.properties`, `.gradle/`, atau `build/`.
3. **Buat branch masing-masing** sebelum mulai ngoding:
   - Anggota 1: `git checkout -b fitur/anggota1-core-auth`
   - Anggota 2: `git checkout -b fitur/anggota2-explore-form`
   - Anggota 3: `git checkout -b fitur/anggota3-detail-profile`
4. **Setup XAMPP & Database** *(setelah Anggota 1 push `database/sisarasa.sql` & `webservice/db.php`)*:
   - Nyalakan **Apache** dan **MySQL** di XAMPP Control Panel.
   - Buka `http://localhost/phpmyadmin` -> buat/import file `database/sisarasa.sql`.
   - Copy seluruh file dari folder repo `webservice/` ke `C:\xampp\htdocs\UAS-nmp\`.
   - Cek di browser: `http://localhost/UAS-nmp/get_offers.php` (setelah dibuat) untuk memastikan JSON keluar.
5. **Pengaturan URL di `Config.kt`**:
   - Jika pakai **Android Emulator**: biarkan `Config.BASE_URL = "http://10.0.2.2/UAS-nmp/"`.
   - Jika pakai **HP Fisik** (1 Wi-Fi dengan laptop): cek IPv4 laptop (`ipconfig`) lalu ubah sementara menjadi `"http://<IP_LAPTOP>/UAS-nmp/"` (usahakan tidak meng-commit IP pribadi ke `main`).

---

## 4. Kontrak Data & Format API Bersama

Semua anggota harus menyepakati format JSON dan struktur database berikut agar backend & Android langsung cocok saat digabung.

### Format Response JSON Standar PHP
- **Berhasil dengan array/data**:
  ```json
  { "result": "SUCCESS", "data": [ ... ] }
  ```
- **Berhasil untuk aksi (insert/update/like/claim)**:
  ```json
  { "result": "SUCCESS", "message": "Berhasil" }
  ```
- **Gagal**:
  ```json
  { "result": "ERROR", "message": "Pesan error" }
  ```

### Skema Tabel Database MySQL (`sisarasa_db`)
1. **`users`**: `id` (PK, AI), `fullname`, `email` (UNIQUE), `password`, `phone`
2. **`offers`**: `id` (PK, AI), `title`, `merchant_name`, `category`, `pickup_method`, `is_halal` (`TINYINT(1)`), `is_available` (`TINYINT(1)`), `price` (`INT`), `expired_date` (`DATE`), `description` (`TEXT`), `address`, `phone`, `image_url`, `num_likes` (`INT DEFAULT 0`)
3. **`offer_items`**: `id` (PK, AI), `offer_id` (FK -> `offers.id` ON DELETE CASCADE), `item_name`, `qty`
4. **`claims`**: `id` (PK, AI), `user_id` (FK -> `users.id`), `offer_id` (FK -> `offers.id`), `claimed_at` (`TIMESTAMP`)

### Kontrak Data Class Kotlin (Sudah Ada di Repo)
- `Offer`: `id`, `title`, `merchant_name`, `category`, `pickup_method`, `is_halal`, `is_available`, `price`, `expired_date`, `description`, `address`, `phone`, `image_url`, `num_likes`, `items: ArrayList<OfferItem>`
- `OfferItem`: `item_name`, `qty`

---

## 5. Pembagian Tugas Detail (3 Anggota)

Pembagian disusun per layar dan per file agar **minim merge conflict**.

### Anggota 1 — Auth, Home, Core Database & Integrator
**Fokus**: Pondasi database + koneksi PHP, halaman Login/Register, halaman Home, dan merge pekerjaan tim.

- **Backend (`database/` & `webservice/`) — Kerjakan PERTAMA**:
  1. `database/sisarasa.sql`: Buat DDL 4 tabel (`users`, `offers`, `offer_items`, `claims`) + data dummy awal (minimal 1 user & 3–5 offers beserta `offer_items`).
  2. `webservice/db.php`: Koneksi `mysqli("localhost", "root", "", "sisarasa_db")` dengan header `Access-Control-Allow-Origin: *` dan `Content-Type: application/json; charset=utf-8` + `try-catch` JSON error.
  3. `webservice/login.php`: Terima POST `email` & `password`, return `result: SUCCESS` + data user (`id`, `fullname`, `email`, `phone`).
  4. `webservice/register.php`: Terima POST `fullname`, `email`, `password`, `phone`, insert ke tabel `users`.
- **Android**:
  1. `LoginActivity.kt` & `activity_login.xml`:
     - Input Email & Password (`TextInputLayout`), validasi kosong, Volley POST ke `login.php`.
     - Simpan hasil login ke `Config.currentUserId`, `Config.currentUserName`, `Config.currentUserEmail`.
     - Pindah ke `MainActivity` dan panggil `finish()`.
     - *(Opsional)* Mode/dialog atau `RegisterActivity` untuk daftar akun baru via `register.php`.
  2. `HomeFragment.kt` & `fragment_home.xml`:
     - Sapaan personal (`"Halo, ${Config.currentUserName}"`), ringkasan promo/edukasi food rescue dengan `MaterialCardView`.
     - Tombol aksi cepat menuju tab Explore menggunakan `(requireActivity() as MainActivity).navigateToTab(1)`.
- **Tugas Tambahan Integrator**:
  - Review & merge pull request / branch Anggota 2 dan Anggota 3 ke `main`, lalu test end-to-end dan build `.apk`.

---

### Anggota 2 — Catalog RecyclerView, Filter & Form Tambah Paket
**Fokus**: Menampilkan daftar paket surplus dari API, interaksi Like, filter/pencarian, dan form input lengkap.

- **Backend (`webservice/`)**:
  1. `webservice/get_offers.php`: Query semua `offers` (mendukung filter opsional `category` / `keyword`), serta nested query `offer_items` untuk mengisi `$row["items"]` (sama seperti pola `playlists` + `songs` di Week 11).
  2. `webservice/set_likes.php`: Terima POST `id`, jalankan `UPDATE offers SET num_likes = num_likes + 1 WHERE id = ?`.
  3. `webservice/add_offer.php`: Terima POST `title`, `merchant_name`, `category`, `pickup_method`, `is_halal`, `is_available`, `price`, `expired_date`, `description`, `address`, `phone`, `image_url`, serta item isi paket (opsional) -> `INSERT` ke `offers` (dan `offer_items`).
- **Android**:
  1. `card_offer.xml` & `OfferAdapter.kt`:
     - Gunakan `MaterialCardView` untuk item card.
     - Load foto dengan `Picasso.get().load(...).into(...)`.
     - Tampilkan judul, nama toko, harga, badge/status kategori, dan ringkasan `items`.
     - Tombol **Like**: panggil Volley POST `set_likes.php` dan update counter likes di layar.
     - Klik **Card / Detail**: buka `DetailActivity` via `Intent` sambil mengirim `DetailActivity.EXTRA_OFFER_ID` (`offer.id`).
  2. `ExploreFragment.kt` & `fragment_explore.xml`:
     - Tambahkan UI filter (`Spinner` kategori dan/atau `EditText` pencarian) di atas `RecyclerView`.
     - Di `onResume()`, panggil Volley ke `get_offers.php`, parse JSON dengan `Gson` (`TypeToken`), lalu pasang `LinearLayoutManager` & `OfferAdapter`.
     - Pastikan `fabAdd` membuka `AddOfferActivity`.
  3. `AddOfferActivity.kt` & `activity_add_offer.xml`:
     - **Wajib memanfaatkan komponen UI berikut**:
       - `TextInputEditText` / `EditText`: judul, nama toko, harga, alamat, no. WA, deskripsi, URL gambar.
       - `Spinner`: pilih kategori (`Bakery`, `Makanan Berat`, `Minuman`, `Snack`).
       - `RadioGroup` & `RadioButton`: pilih metode (`Pickup` / `Delivery`).
       - `CheckBox`: centang `Halal` dan `Tersedia Sekarang`.
       - `DatePickerDialog`: pilih `expired_date` (format `yyyy-MM-dd` untuk MySQL, `dd/MM/yyyy` untuk tampilan).
       - Preview gambar dengan `Picasso` dan tombol `MaterialButton` **Submit** (Volley POST ke `add_offer.php`, lalu `finish()`) & **Cancel**.

---

### Anggota 3 — Detail Page, Material Design Lanjutan, Implicit Intent & Profile
**Fokus**: Halaman detail produk yang interaktif, seluruh fitur Implicit Intent, klaim paket, dan halaman profil.

- **Backend (`webservice/`)**:
  1. `webservice/get_offer_detail.php`: Terima `id` (GET/POST), return detail 1 `offer` lengkap beserta array `items`.
  2. `webservice/claim_offer.php`: Terima POST `user_id` & `offer_id`, insert ke tabel `claims` (dan opsional tandai status/kurangi stok).
  3. `webservice/update_profile.php`: Terima POST `id`, `fullname`, `phone` -> update tabel `users`.
- **Android**:
  1. `DetailActivity.kt`, `activity_detail.xml`, `toolbar_menu.xml`, `DetailTabFragment.kt`, `fragment_detail_tab.xml`:
     - Gunakan `CoordinatorLayout` + `AppBarLayout` + `CollapsingToolbarLayout` + `Toolbar` (tombol back `setDisplayHomeAsUpEnabled(true)`) + `NestedScrollView` (`fillViewport="true"`) + `TabLayout` + `ViewPager2` (3 tab: misal **Info & Isi Paket**, **Lokasi & Toko**, **Ketentuan**).
     - Ambil `offerId` dari `intent.getIntExtra(EXTRA_OFFER_ID, 0)` lalu fetch `get_offer_detail.php` via Volley, tampilkan gambar header via `Picasso` dan judul di `CollapsingToolbarLayout`.
     - Tombol **Klaim Paket**: tampilkan `AlertDialog` konfirmasi -> Volley POST ke `claim_offer.php` -> tampilkan `Snackbar`.
  2. **Implementasi Implicit Intent** di `DetailActivity.kt` *(minimal 1 wajib, sangat disarankan pasang semua tombol ini)*:
     - **Share Paket**: `Intent(Intent.ACTION_SEND)` + `putExtra(Intent.EXTRA_TEXT, ...)` + `type = "text/plain"` + `Intent.createChooser(...)`.
     - **Chat Penjual (WhatsApp)**: `Intent(Intent.ACTION_VIEW, Uri.parse("https://api.whatsapp.com/send?phone=$phone&text=$pesan"))`.
     - **Buka Lokasi di Google Maps**: `Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(address)))`.
  3. `ProfileFragment.kt` & `fragment_profile.xml`:
     - Tampilkan profil user aktif dari `Config` (`currentUserName`, `currentUserEmail`), form edit nama & no. HP (`TextInputLayout`) + tombol Update (`update_profile.php`).
     - Tombol **Logout**: reset `Config`, kembali ke `LoginActivity` (`finishAffinity()` / `finish()`).

---

## 6. Urutan Kerja & Aturan Git (Anti Conflict)

1. **Fase 1 (Hari 1)**: **Anggota 1** menyelesaikan & push `database/sisarasa.sql` dan `webservice/db.php` (+ `login.php`) ke `main`, lalu Anggota 2 & 3 `git pull origin main`.
2. **Fase 2 (Paralel)**: Masing-masing anggota bekerja di branch sendiri dan **hanya mengedit file bagiannya**.
   - Jika butuh drawable/icon baru, tambahkan file drawable baru dengan nama spesifik agar tidak bentrok.
   - Jika perlu menambah string di `strings.xml` atau warna di `colors.xml`, koordinasikan atau edit di bagian paling bawah saat merge.
3. **Fase 3 (Integrasi)**:
   - Setiap fitur selesai & sudah dites jalan di emulator/HP -> `git add` -> `git commit` -> `git push origin <nama-branch>`.
   - Lakukan Pull Request / merge ke `main` satu per satu, selesaikan conflict (jika ada), lalu uji seluruh alur aplikasi dari Login -> Home -> Explore -> Add Offer -> Detail (Share/WA/Maps/Claim) -> Profile.

---

## 7. Checklist Rubrik Penilaian & Deliverables ULS

Pastikan sebelum **Jumat, 04 Desember 2026 jam 23.00 WIB**, semua item berikut sudah terpenuhi:

### Bobot Penilaian
- [ ] **Web Service (30%)**: Koneksi ke API PHP + MySQL via Volley (GET & POST), parsing JSON/Gson akurat.
- [ ] **RecyclerView & Form (25%)**: `RecyclerView` + `MaterialCardView` + Adapter lancar; form memakai `Spinner`, `RadioButton`, `CheckBox`, `EditText`/`TextInputEditText`, `Button`, dan `DatePickerDialog`.
- [ ] **Activity, Fragment, Intent (20%)**: Multi-Activity (`Login`, `Main`, `AddOffer`, `Detail`), Fragment (`ViewPager2` + `BottomNavigationView` + `TabLayout`), serta **Implicit Intent** berjalan.
- [ ] **Material Design (15%)**: Warna, tipografi, `AppTheme`, `MaterialCardView`, `CollapsingToolbarLayout`, layout responsif & konsisten.
- [ ] **Kualitas Kode & Dokumentasi (10%)**: Penamaan variabel/fungsi rapi, kelengkapan berkas, dan video demo jelas.

### Berkas Pengumpulan ULS
- [ ] **Source Code**: Link/repo Git atau `.zip` proyek Android Studio lengkap **beserta folder `webservice/` (`.php`) dan `database/` (`.sql`)**.
- [ ] **File `.apk`**: Sudah di-build (*Build > Build Bundle(s) / APK(s) > Build APK(s)*) dan dites install di perangkat.
- [ ] **Video Demo (1–3 menit)**: Menunjukkan seluruh fitur wajib berjalan (Login, Home, Explore + Like + Filter, Tambah Data Form lengkap, Detail + CollapsingToolbar + Tab + Implicit Intent Share/Maps/WA, Profile).
