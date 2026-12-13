# 00 — Ringkasan, Ruang Lingkup, Teknologi

## 1. Ringkasan
**JPG to PDF Converter** mengubah satu atau beberapa gambar menjadi PDF dengan langkah sesedikit mungkin. Semua proses lokal di perangkat.

**Alur:** Impor → Kelola → Atur & Pratinjau → Ekspor

Bukan editor foto, bukan editor PDF.

Prinsip: minimalis, lokal/offline, banyak gambar tanpa kehabisan memori, fleksibel tanpa membanjiri pilihan, fitur baru tidak masuk hanya karena mudah, setiap milestone diverifikasi build & test.

## 2. Identitas
| | |
|---|---|
| Nama aplikasi | JPG to PDF Converter |
| Project name | `JpgToPdf` |
| Package / Application ID | `com.kn.jpgtopdf` |
| Bahasa UI | Indonesia |
| Bahasa kode | English |
| Class / fungsi / resource | PascalCase / camelCase / snake_case |

## 3. Fitur inti
| ID | Fitur | Ringkasan |
|---|---|---|
| F01 | Impor | Galeri (Photo Picker) atau file manager, banyak gambar |
| F02 | Kamera | Kamera dalam aplikasi (CameraX, D27), beruntun: tetap terbuka, tiap foto langsung masuk sesi, penanda jumlah |
| F03 | Daftar gambar | Grid atau List, thumbnail bernomor + jumlah |
| F04 | Tambah | Tambah ke sesi berjalan |
| F05 | Hapus | Hapus dari sesi |
| F06 | Ubah urutan | Drag & drop |
| F07 | ~~Urutkan~~ (dihapus, D32) | Diganti toggle Grid/List di Kelola |
| F08 | ~~Putar 90° dari daftar~~ (dipindah ke editor, D34) | Putar kanan dan kiri di editor foto (T8.8b) |
| F09 | Rotasi EXIF | Otomatis |
| F10 | Ukuran halaman | A3, A4, A5, F4, Letter, Legal, Sesuai Gambar, Kustom |
| F11 | ~~Orientasi~~ | Dihapus dari UI (D31, T8.9); dikunci Otomatis |
| F12 | ~~Layout~~ | Dihapus dari UI (D31, T8.9); dikunci 1 gambar per halaman |
| F13 | Margin | Preset atau kustom per sisi |
| F14 | Penyesuaian | Pas (Contain), Penuh (Cover) |
| F15 | Pratinjau | Halaman asli dari engine, diperbarui saat pengaturan berubah |
| F16 | Mode ekspor | Satu PDF, per gambar ke folder, per gambar ke ZIP |
| F17 | Kualitas | Tinggi, Seimbang, Kecil |
| F18 | Nama file | Otomatis, bisa diubah |
| F19 | Info hasil | Jumlah halaman & ukuran file asli |
| F20 | Simpan | Otomatis ke `Documents/JPG to PDF` lewat MediaStore (API 29+) / file (API 26–28) (D30, T8.11) |
| F21 | Bagikan | Share sheet |
| F22 | Ingat pengaturan | DataStore |
| F23 | Draft (satu proyek tersimpan: gambar, urutan, rotasi, pengaturan) | File JSON di `filesDir/draft/` (D29, T8.2) |

**Ketahanan (wajib):** validasi gambar, progres & batal, tanpa OOM, pesan error informatif, pembersihan file sementara, pemulihan setelah rotasi layar & process death.

**Batas masukan (D43, M9/T9.4):** 200 gambar per proyek, 50 MiB per file, 100 megapiksel per gambar. Hanya pengaman terhadap input yang sangat besar; semua angka ada di `domain/model/ImageLimits.kt`.

**Di luar ruang lingkup:** editor foto, filter, crop, efek, OCR, watermark, tanda tangan, password PDF, penggabung/editor PDF, cloud, akun, riwayat ekspor, banyak proyek tersimpan (hanya **satu draft**, F23).

**Kandidat nanti:** custom grid, password PDF.

## 4. Teknologi
| Komponen | Keputusan |
|---|---|
| UI | XML + ViewBinding, Material Design 3 |
| Compose | Tidak digunakan |
| Arsitektur | MVVM + Domain Layer |
| Navigasi | Single Activity + Fragment + Navigation Component |
| minSdk | 26 |
| target/compileSdk | Stabil terbaru saat M0 |
| Build | Gradle Kotlin DSL + `gradle/libs.versions.toml` |
| Async | Coroutines + StateFlow |
| PDF | Penulis PDF minimal buatan sendiri, gambar sebagai JPEG/`DCTDecode` (buat, D26), `PdfRenderer` (pratinjau) |
| Penyimpanan pengaturan | DataStore Preferences |
| Database | Tidak ada. Draft = satu file JSON berversi (`filesDir/draft/draft.json`), tanpa dependency baru (D29) |
| DI | Manual: `AppContainer` + constructor injection + `ViewModelFactory` |
| Tema | Dynamic Color API 31+, fallback Light/Dark |

## 5. Dependency yang diizinkan
| Library | Kegunaan |
|---|---|
| AndroidX Core KTX | Kompatibilitas |
| AndroidX AppCompat | Basis Activity/tema |
| Material Components | Material 3 XML |
| AndroidX Activity KTX, Fragment KTX | Activity Result API, Fragment |
| Navigation Fragment KTX, Navigation UI KTX | Navigasi |
| Lifecycle ViewModel KTX, Runtime KTX, ViewModel SavedState | MVVM, `SavedStateHandle` |
| Kotlinx Coroutines Android | Async |
| RecyclerView | Daftar |
| Coil | Thumbnail |
| AndroidX ExifInterface | EXIF |
| AndroidX DocumentFile | Dihapus (D36): tidak dipakai sejak D30 |
| AndroidX DataStore Preferences | Pengaturan |
| AndroidX CameraX (`camera-core`, `camera-camera2`, `camera-lifecycle`, `camera-view`) | Kamera beruntun dalam aplikasi (D27, T8.5) |
| JUnit, kotlinx-coroutines-test | Unit test |
| AndroidX Test (JUnit ext, runner) | Uji instrumentasi |

**Dilarang:** Compose, Room, Retrofit, OkHttp, Firebase, Hilt/Dagger, WorkManager, library PDF pihak ketiga.

Versi dipilih di T0.1 sesuai kompatibilitas AGP, Kotlin, Gradle, compileSdk, dan Android Studio, lalu dicatat di `PROGRESS.md`.
