# Akademik — UAS Praktikum Client-Server (Kelas Karyawan)

Aplikasi Android **Akademik** yang mengonsumsi REST API `mahasiswa.php` (PHP native, repo UTS)
memakai Retrofit + Gson + Coroutines.

## Identitas

| | |
|---|---|
| Nama | Bambang Irawan |
| NIM | 2511510008 |
| Kelas | Karyawan |
| Mata Kuliah | Pemrograman Database Client Server |
| Tahun Akademik | 2026/2027 Ganjil |

## Link Repo

| Repo | URL |
|---|---|
| REST API (UTS) | https://github.com/bambangirawan-dev/pdcs_uts |
| Android (UAS) | https://github.com/bambangirawan-dev/akademik |

## Konfigurasi

| | |
|---|---|
| Package / `namespace` / `applicationId` | `com.bi2511510008.akademik` |
| `BASE_URL` | `http://10.0.2.2/uts/api/` |
| Perangkat uji | Emulator Android Studio (API 34) |
| Lokasi API | `C:\xampp\htdocs\uts` (Apache port 80) |
| MySQL | XAMPP port **3307**, user `root`, password kosong |

`BASE_URL` ada di [`ApiClient.kt`](app/src/main/java/com/bi2511510008/akademik/network/ApiClient.kt).

Kalau pakai **HP fisik**, ganti jadi `http://<IP_LAN_laptop>/uts/api/` — laptop dan HP harus
satu WiFi/LAN dan firewall port 80 dibuka.

## Cara Menjalankan

**1. Jalankan server dulu**

1. Start **Apache** + **MySQL** di XAMPP.
2. Import `database/pdcs.sql` lewat phpMyAdmin (sekali saja).
3. Salin `config.local.example.php` jadi `config.local.php`, isi user/password/port MySQL laptop
   (di laptop ini: host `127.0.0.1`, user `root`, password kosong, port `3307`).
4. Taruh repo API di `C:\xampp\htdocs\uts`.
5. Cek di browser — harus keluar JSON, bukan error:
   - `http://localhost/uts/api/mahasiswa.php`
   - `http://localhost/uts/api/mahasiswa.php?id=1`
   - `http://localhost/uts/api/mahasiswa.php?search=2511510008`

**2. Baru jalankan app**

1. Buka folder `akademik` di Android Studio, tunggu Gradle sync selesai.
2. Jalankan di emulator (`BASE_URL` sudah `10.0.2.2`).
3. Tekan **Uji Koneksi API** — status harus hijau `Terhubung (HTTP 200)`.

## Endpoint yang Dipakai

| Method | Endpoint | Body | Sukses |
|---|---|---|---|
| GET | `mahasiswa.php` | – | `200 OK` |
| GET | `mahasiswa.php?search=<nama/NIM>` | – | `200 OK` |
| GET | `mahasiswa.php?id=<id>` | – | `200 OK` |
| POST | `mahasiswa.php` | `nama`, `nim`, `jurusan_id` | `201 Created` |
| PUT | `mahasiswa.php?id=<id>` | `nama`, `nim`, `jurusan_id` | `200 OK` |
| DELETE | `mahasiswa.php?id=<id>` | – | `200 OK` |

`jurusan_id` dikirim sebagai **angka (FK)**, tetapi yang tampil di list adalah **nama jurusan**
hasil `LEFT JOIN`. Karena itu field `Jurusan ID` di form Edit diisi manual sesuai tabel `jurusan`
(`1` = Teknik Informatika, `2` = Sistem Informasi, `3` = Manajemen).

## Struktur Kode

```
app/src/main/java/com/bi2511510008/akademik/
├── MainActivity.kt              # Uji koneksi + list + search + detail + hapus
├── TambahMahasiswaActivity.kt   # POST 201
├── EditMahasiswaActivity.kt     # PUT 200
├── MahasiswaAdapter.kt          # ViewHolder + updateData() + 3 listener
├── model/
│   ├── Mahasiswa.kt             # id, nama, nim, jurusan_id, jurusan, created_at
│   └── ApiResponse.kt           # MahasiswaResponse (list) & MahasiswaDetailResponse (object)
└── network/
    ├── ApiInterface.kt          # endpoint Retrofit
    ├── ApiClient.kt             # BASE_URL + OkHttp logging interceptor
    └── ApiError.kt              # pesan gagal dari errorBody + beda timeout/koneksi
```

## Daftar Screenshot

Semua ada di folder [`screenshots/`](screenshots/), berupa tangkapan layar aplikasi dari emulator
`Akademik_API34` dengan package `com.bi2511510008.akademik`.
Baris Logcat OkHttp untuk tiap langkah disimpan terpisah di
[`screenshots/logcat.txt`](screenshots/logcat.txt).

| File | Isi |
|---|---|
| `01-setup-koneksi.png` | Status hijau `Terhubung (HTTP 200) - 5 data` |
| `02-get-list.png` | RecyclerView terisi, terlihat NIM `2511510008` |
| `03-get-search-atau-detail.png` | Hasil search NIM `2511510008` |
| `04-post-form.png` | Form Tambah terisi NIM `2511510008` sebelum SIMPAN |
| `05-post-201.png` | Toast `Tersimpan` + list sudah auto-refresh (NIM sendiri di baris atas) |
| `06-put-200.png` | Toast `Diupdate` + jurusan berubah jadi Sistem Informasi |
| `07-delete-200.png` | AlertDialog konfirmasi `Hapus?` |
| `08-gagal.png` | Toast `Gagal (409): NIM sudah terdaftar`, form tetap terbuka |
| `logcat.txt` | Baris Logcat OkHttp: `GET/POST/PUT/DELETE` beserta `200/201/409` |

### Penjelasan Kasus Gagal (`08-gagal.png`)

Menyimpan mahasiswa dengan NIM `2511510008` yang sudah ada di database membuat server menolak
dengan `409 Conflict` karena kolom `nim` memakai `UNIQUE KEY`, sehingga app menampilkan
Toast `Gagal (409): NIM sudah terdaftar` dan form tetap terbuka.

## Checklist

- [x] Package `com.bi2511510008.akademik` sama di `namespace`, `applicationId`, dan semua `import`
- [x] `viewBinding = true`, Retrofit + Gson + Coroutines + Lifecycle KTX + OkHttp Logging + RecyclerView + Material
- [x] `INTERNET` + `ACCESS_NETWORK_STATE` + `usesCleartextTraffic="true"` di `AndroidManifest.xml`
- [x] Uji koneksi, GET list, search, detail, POST 201, PUT 200, DELETE 200 + auto-refresh
- [x] `screenshots/` terisi 8 file dari emulator sendiri
