# DECISIONS — Riwayat Keputusan

Dokumen ini mencatat **mengapa** sesuatu diputuskan. AI tidak perlu membacanya di setiap sesi. Baca hanya jika ragu atau ingin mengubah keputusan.

Perubahan terhadap baseline harus ditambahkan di bagian "Perubahan setelah baseline" beserta alasannya.

## Asal dokumen
Baseline v2.0 adalah gabungan `PERENCANAAN.md` (rencana awal) dan `Image_to_PDF_Project_Plan.md` (referensi). Kerangka arsitektur dan proses diambil dari referensi; keputusan fitur diambil dari rencana awal.

## Keputusan baseline
| # | Keputusan | Alasan |
|---|---|---|
| D01 | Nama **JPG to PDF Converter**, package `com.kn.jpgtopdf` | Ditetapkan pemilik proyek |
| D02 | Nama file `JPG to PDF-yyyyMMdd-HHmmss` | Ditetapkan pemilik proyek |
| D03 | Nomor urut 3 digit (`_001`) | Urutan file tetap benar jika gambar > 99 |
| D04 | `PdfDocument` bawaan Android, tanpa library PDF — **diganti D26** | Ditetapkan pemilik proyek; tanpa dependency tambahan |
| D05 | Tanpa database & riwayat ekspor; pengaturan di DataStore | Ditetapkan pemilik proyek |
| D06 | Kontrak repository di `domain/repository` | ViewModel & Use Case bisa diuji dengan repository palsu |
| D07 | 4 repository kecil, bukan 1 repository besar | Single Responsibility |
| D08 | Tanpa `AppNavigator.kt` | Navigation Component sudah cukup |
| D09 | `core/` hanya berisi `DispatcherProvider` | Menghindari folder kosong |
| D10 | Pratinjau memakai `PdfRenderer` dari engine yang sama dengan ekspor | Pratinjau pasti sama dengan hasil; logika gambar tidak ditulis dua kali |
| D11 | Ukuran file asli ditampilkan setelah PDF dibuat di cache, tanpa rumus estimasi | Lebih akurat |
| D12 | Tanpa mode Stretch | Mengubah rasio gambar; tidak cocok untuk dokumen |
| D13 | Custom grid ditunda | Preset 1/2/4 cukup untuk versi pertama |
| D14 | F4 = 215 × 330 mm | Ukuran F4/Folio yang umum di Indonesia |
| D15 | Sesuai Gambar: sisi terpanjang 297 mm | Ukuran dari piksel menghasilkan halaman > 1 m untuk foto besar |
| D16 | Kualitas lewat DPI maksimum (300/150/96) — **direvisi D26** (DPI + kualitas JPEG) | `PdfDocument` tidak menyediakan pengaturan kompresi |
| D17 | Impor dari galeri **dan** file manager | Sebagian gambar tidak muncul di Photo Picker |
| D18 | Putar 90°, urutkan otomatis, Bagikan, ZIP, ingat pengaturan | Sering dipakai, bukan edit foto |
| D19 | DI manual (`AppContainer`), tanpa Hilt | Lebih sederhana, lebih sedikit sumber error build |
| D20 | Engine PDF (M3) sebelum layar Pengaturan (M4) | Pratinjau di Pengaturan butuh engine |
| D21 | Dokumen dipecah per topik & per milestone, 1 sesi = 1 task | AI cukup membaca bagian yang relevan; risiko bug per perubahan lebih kecil |

## Perubahan setelah baseline
| Tanggal | Perubahan | Alasan |
|---|---|---|
| 2026-12-02 | **D22** — Kotlin Gradle Plugin (KGP) dinaikkan ke 2.4.21 lewat `buildscript` classpath di `build.gradle.kts` root (T0.1) | Kotlin bawaan AGP 9.5.3 (KGP 2.2.10) tidak bisa membaca library yang dikompilasi dengan Kotlin 2.4 (kotlin-stdlib 2.4.x dari AndroidX/Coil terbaru), sehingga kompilasi Kotlin gagal |
| 2026-12-02 | **D23** — Kontrak `domain/repository/TempFileRepository` (berbasis URI String), diimplementasikan oleh `data/storage/TempFileManager` (T1.5; dipilih pengguna) | `SessionViewModel` perlu membuat/mengecek/menghapus file kamera tanpa meng-import `data/` dan tetap bisa diuji dengan repository palsu (D06); `TempFileManager` butuh `Context` sehingga tidak bisa dipakai langsung di unit test |
| 2026-12-04 | **D24** — Orientasi AUTO (2/4 per halaman): "mayoritas" = jumlah gambar lanskap dibandingkan jumlah potret di halaman itu; gambar persegi netral (T3.2; dipilih pengguna) | Spec 02 §3 tidak menjelaskan peran gambar persegi. Contoh: 4/hal 2 lanskap + 1 persegi + 1 potret → lanskap; 2/hal 1 potret + 1 persegi → halaman lanskap |
| 2026-12-04 | **D25** — Ukuran Kustom dinormalisasi: halaman potret = sisi pendek sebagai lebar, lanskap = sisi panjang sebagai lebar, apa pun urutan input (T3.2; dipilih pengguna) | Spec 02 §2 "diisi dalam bentuk potret" tidak menjelaskan input lebar > tinggi; normalisasi membuat Potret/Lanskap/AUTO selalu konsisten dengan bentuk halaman |
| 2026-12-05 | **D26** — **Mengganti D04** (dan merevisi D16): PDF ditulis oleh penulis PDF minimal buatan sendiri di `data/pdf/` yang menyimpan setiap gambar sebagai JPEG (`DCTDecode`, `Bitmap.compress(JPEG, q)`), tanpa dependency baru. Kualitas = DPI maksimum + kualitas JPEG (usulan awal HIGH 300/q90, BALANCED 150/q85, SMALL 96/q75; diverifikasi di T3.6). Pratinjau tetap dibaca dengan `PdfRenderer` (D10 tetap berlaku) (T3.6; dipilih pengguna, opsi 2 dari Usulan T3.5) | Hasil T3.5: `PdfDocument` menyimpan bitmap tanpa kompresi lossy, sehingga 10 foto 8–16 MP (sumber 20,19 MB) menjadi 128,08 / 39,36 / 17,03 MB untuk HIGH/BALANCED/SMALL — SMALL pun ≈ ukuran semua JPEG sumber, HIGH 6× lebih besar. Menurunkan DPI saja tidak cukup (ukuran ∝ DPI²; 72 DPI masih ± 9,6 MB dengan kualitas cetak buruk). Library pihak ketiga ditolak agar tetap tanpa dependency (aturan 7) |
| 2026-12-06 | **D27** — **Merevisi** spec 03 §2 & §7, `00-overview` §5, dan T1.5: kamera beruntun memakai **CameraX** (`camera-core/camera2/lifecycle/view`), izin runtime `CAMERA` dideklarasikan (M8/T8.5; revisi 5; dipilih pengguna) | Kamera sistem (`TakePicture`) menutup setelah satu foto; kamera yang tetap terbuka dengan penanda jumlah hanya mungkin dengan kamera dalam aplikasi. Dependency CameraX disetujui pengguna (aturan 7) |
| 2026-12-06 | **D28** — **Merevisi** `00-overview` §1 & §3 ("bukan editor foto", crop di luar ruang lingkup): ada **crop** buatan sendiri (`CropView`), non-destruktif (persegi ternormalisasi di `ImageItem`, diterapkan `BitmapDecoder`), tanpa library crop (M8/T8.8; revisi 8; dipilih pengguna) | Tanpa dependency baru, tidak menulis/menggandakan file, pratinjau dan PDF memakai satu jalur decode. Filter/efek/OCR tetap di luar ruang lingkup |
| 2026-12-06 | **D29** — **Merevisi** `04-ui` §2 dan `00-overview` §3 ("penyimpanan proyek" di luar ruang lingkup): ada **satu draft** persisten, disimpan sebagai `filesDir/draft/draft.json` (JSON berversi, tulis atomik) + foto kamera disalin ke `filesDir/draft/photos/`; Kembali dari Kelola memunculkan dialog Ya/Tidak/Simpan draft; Beranda menampilkan "Draft (n foto)" (M8/T8.1, T8.2; revisi 1 & 2; dipilih pengguna) | Room dilarang (`00-overview` §5, D05); DataStore tidak cocok untuk data besar yang sering ditulis ulang; JSON file tanpa dependency dan mudah diuji. Riwayat ekspor tetap di luar ruang lingkup |
| 2026-12-06 | **D30** — **Merevisi** F20, `03-integrasi` §6 & §7, T5.3/T5.4: Buat PDF langsung menyimpan ke `Documents/JPG to PDF` (MediaStore `RELATIVE_PATH` di API 29+; `File` + `WRITE_EXTERNAL_STORAGE maxSdkVersion=28` di API 26–28). Tiga mode ekspor dipertahankan (per gambar → subfolder, ZIP → `.zip`); pemilih lokasi SAF (`CreateDocument`, `OpenDocumentTree`) dan tombol Simpan dihapus; Bagikan tetap; setelah berhasil tombol menjadi "Buat baru" (M8/T8.11–T8.13; revisi 11–13; dipilih pengguna) | Simpan satu langkah, tanpa pemilih lokasi. Izin penyimpanan hanya untuk API ≤ 28 |
| 2026-12-06 | **D31** — **Merevisi** F11, F12, `02-pdf-spec` §3: opsi Orientasi dan Gambar per halaman dihapus dari UI; nilai dikunci `Orientation.AUTO` + `LayoutPreset.ONE`. Kode domain 2/4 per halaman dipertahankan (tidak aktif) (M8/T8.9; revisi 9) | Penyederhanaan UI; 1 gambar per halaman mengikuti bentuk gambar. Asumsi penguncian (AUTO + ONE) disetujui pengguna; nilai lama dipaksa di DataStore, `SavedStateHandle`, dan draft |
| 2026-12-06 | **D32** — **Merevisi** F07 dan **sebagian D18** (urutkan otomatis dihapus; drag & drop F06 tetap): menu Urutkan diganti pengalih tampilan **Grid/List** di Kelola; `SortImagesUseCase` dihapus (M8/T8.3; revisi 3) | Permintaan pengguna; urutan manual cukup |
| 2026-12-06 | **D33** — Pratinjau foto di Kelola menjadi layar penuh dengan hapus dan geser antar foto, memakai `RecyclerView` + `PagerSnapHelper` (bukan ViewPager2, tidak ada di daftar dependency); menggantikan dialog T2.6 (M8/T8.4; revisi 4) | Tanpa dependency baru; penampil dipakai ulang oleh editor (T8.8) |
| 2026-12-06 | **D34** — **Merevisi** F08/T2.5: ikon putar dihapus dari daftar; putar kanan **dan kiri** hanya di editor (M8/T8.6, T8.8; revisi 6 & 8) | Permintaan pengguna; daftar lebih bersih |
| 2026-12-06 | **D35** — **Merevisi** `04-ui` §3 Ekspor, T5.6, dialog T6.2: tombol dan dialog "Mulai Baru" dihapus; "Buat baru" setelah ekspor berhasil (T8.11) dan dialog buang di Kelola (T8.2) menggantikannya; pembersihan cache dipindah ke keduanya (M8/T8.14; revisi 14) | Permintaan pengguna; alur selesai lebih jelas |
| 2026-12-07 | **D36** — Dependency `androidx.documentfile:documentfile:1.1.0` **dihapus** dari `gradle/libs.versions.toml` dan `app/build.gradle.kts` (disetujui pengguna 2026-12-07; sisa dari Usulan T8.11). Tidak ada kode yang memakainya sejak D30 | Aturan 7 (`AGENTS.md`): dependency tanpa pemakai dihapus. `DocumentSaver` memakai MediaStore/`File`, bukan SAF |
| 2026-12-07 | **D37** — Dialog "Hapus file sebelumnya?" (T8.12): **Ya** menghapus hasil lama **sebelum** PDF baru dibuat, bukan sesudahnya (disetujui pengguna 2026-12-07). Akibatnya bila pembuatan gagal atau dibatalkan, file lama sudah terhapus dan tidak ada file baru; **Tidak** menyimpan keduanya; Back/tap luar membatalkan tanpa membuat apa pun | Urutan ini membuat file baru bisa memakai nama yang sama dengan yang lama. Risiko kehilangan file lama bila pembuatan gagal diterima pengguna. Hasil terakhir diingat di `SessionViewModel` selama proyek ada |
| 2026-12-09 | **D38** — Kamera beruntun mendapat tombol flash tiga mode **Otomatis → Nyala → Mati** (`ImageCapture.flashMode`), disembunyikan bila kamera tanpa flash; pilihan disimpan di `SavedStateHandle`, tidak di DataStore (M8/T8.15). Nilai awal **Otomatis** (sebelumnya flash tidak pernah menyala) | Permintaan pengguna. Cukup bertahan saat rotasi dan process death; tidak diminta bertahan setelah aplikasi ditutup |
| 2026-12-13 | **D39** — Release memakai R8 **penuh** (`optimization { enable = true }`, DSL AGP 9.3+), `packageScope` dihapus (M7/T7.3). Tanpa aturan keep tambahan; uji APK release di emulator tanpa crash R8 | `packageScope` hanya menyentuh `androidx/kotlin/kotlinx`, sehingga kode aplikasi dan Coil tidak diperkecil. Aplikasi tidak memakai refleksi; CameraX/DataStore/Coil membawa consumer rules |
| 2026-12-13 | **D40** — Ikon & logo final dari gambar pengguna (JPG → panah → PDF), dibuat ulang sebagai vector `img_app_logo`; dipakai di Beranda dan sebagai foreground ikon adaptif (inset ke zona aman), latar putih, layer monokrom tersendiri. `mipmap-*dpi/*.webp` (robot bawaan) dihapus (M7/T7.3) | Permintaan pengguna. Vector tajam di semua densitas; minSdk 26 hanya memakai `mipmap-anydpi` |
