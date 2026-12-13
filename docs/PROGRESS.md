# PROGRESS — Status Pengerjaan

Perbarui file ini di akhir setiap task. Status: `⬜ belum` · `🔄 berjalan` · `✅ selesai` · `⛔ terblokir`

**Task berikutnya:** T9.5 (M9 Security Hardening), bila diminta pengguna. Semua task M0–M8 dan M7 selesai. Rilis ke Play Store masih butuh keystore rilis dari pengguna.

**Urutan resmi M8** (disetujui pengguna 2026-12-06; tabel task di bawah mengikuti urutan ini, nomor T8.x bukan urutan kerja; detail di `milestones/M8-revisi.md`):
`T8.2 → T8.1 → T8.3 → T8.4 → T8.5 → T8.8 → T8.6 → T8.7 → T8.9 → T8.10 → T8.11 → T8.12 → T8.13 → T8.14 → T8.15`

## Ringkasan milestone
| Milestone | Status |
|---|---|
| M0 — Inisialisasi | ✅ |
| M1 — Beranda & Impor | ✅ |
| M2 — Kelola Gambar | ✅ |
| M3 — Engine PDF | ✅ |
| M4 — Pengaturan & Pratinjau | ✅ |
| M5 — Ekspor | ✅ |
| M6 — Penyempurnaan UI | ✅ |
| M8 — Revisi Pengguna (dikerjakan sebelum M7, setelah T6.3) | ✅ |
| M7 — Pengujian Akhir | ✅ |
| M9 — Security Hardening (`milestones/M9-security.md`) | 🔄 T9.1–T9.4 ✅; T9.5 ⬜ |

## Daftar task
| Task | Judul | Status |
|---|---|---|
| T0.1 | Project & Gradle | ✅ |
| T0.2 | Tema Material 3 & strings | ✅ |
| T0.3 | Navigasi & 4 Fragment kosong | ✅ |
| T0.4 | Application, AppContainer, ViewModelFactory | ✅ |
| T1.1 | Model ImageItem & kontrak ImageRepository | ✅ |
| T1.2 | ImageMetadataReader & ImageRepositoryImpl | ✅ |
| T1.3 | LoadImagesUseCase & SessionViewModel | ✅ |
| T1.4 | Beranda: impor galeri & file | ✅ |
| T1.5 | Kamera & FileProvider | ✅ |
| T2.1 | Grid thumbnail | ✅ |
| T2.2 | Hapus & tambah gambar | ✅ |
| T2.3 | Drag & drop urutan | ✅ |
| T2.4 | Urutkan otomatis | ✅ |
| T2.5 | Putar 90° & rotasi EXIF | ✅ |
| T2.6 | Penanda tidak valid & lihat gambar | ✅ |
| T3.1 | Model PdfSettings | ✅ |
| T3.2 | CalculatePageLayoutUseCase + unit test | ✅ |
| T3.3 | BitmapDecoder | ✅ |
| T3.4 | PdfGenerator & PdfRepository | ✅ |
| T3.5 | Uji ukuran file per kualitas | ✅ |
| T3.6 | Penulis PDF JPEG | ✅ |
| T4.1 | Layar Pengaturan (UI & state) | ✅ |
| T4.2 | Aturan opsi nonaktif & validasi | ✅ |
| T4.3 | Pratinjau PdfRenderer | ✅ |
| T4.4 | Simpan pengaturan (DataStore) | ✅ |
| T5.1 | ExportOptions & GenerateFileNameUseCase | ✅ |
| T5.2 | Layar Ekspor: buat PDF, progres, batal | ✅ |
| T5.3 | Simpan satu PDF / ZIP | ✅ |
| T5.4 | Simpan ke folder | ✅ |
| T5.5 | Bagikan | ✅ |
| T5.6 | Mulai Baru & bersihkan cache | ✅ |
| T6.1 | Empty/loading/error state | ✅ |
| T6.2 | Pemulihan process death | ✅ |
| T6.3 | Dark mode & konsistensi visual | ✅ |
| T8.2 | Kelola: dialog tinggalkan proyek + simpan draft | ✅ |
| T8.1 | Beranda: "Draft (jumlah foto)" | ✅ |
| T8.3 | Kelola: tampilan Grid/List menggantikan Urutkan | ✅ |
| T8.4 | Kelola: pratinjau foto dengan hapus & geser | ✅ |
| T8.5 | Kamera beruntun dengan CameraX | ✅ |
| T8.8a | Editor foto: inti crop (model, CropMath, decoder, PDF/pratinjau, codec, ViewModel) | ✅ |
| T8.8b | Editor foto: layar editor (putar kanan/kiri, hapus, geser, buka dari pratinjau) | ✅ |
| T8.8c | Editor foto: mode crop (`CropView`, Terapkan/Batal/Reset) | ✅ |
| T8.8d | Editor foto: halaman "Tambah foto" (Kamera/File/Galeri) | ✅ |
| T8.6 | Kelola: hapus ikon putar di daftar | ✅ |
| T8.7 | Pengaturan: teks "Klik foto untuk pratinjau…" | ✅ |
| T8.9 | Pengaturan: hapus Orientasi & Gambar per halaman | ✅ |
| T8.10 | Ekspor: label "Mode" → "Ekspor" | ✅ |
| T8.11 | Ekspor: simpan otomatis ke Documents/JPG to PDF + "Buat baru" | ✅ |
| T8.12 | Ekspor: dialog "Hapus file sebelumnya?" | ✅ |
| T8.13 | Ekspor: tombol "Buka lokasi file" | ✅ |
| T8.14 | Ekspor: hapus tombol "Mulai Baru" | ✅ |
| T8.15 | Kamera: tombol flash Otomatis/Nyala/Mati | ✅ |
| T7.1 | Uji fungsional lengkap | ✅ |
| T7.2 | Uji memori & performa | ✅ |
| T7.3 | Release build | ✅ |
| T7.4 | Dokumentasi | ✅ |
| T9.1 | Draft tidak ikut backup & transfer perangkat | ✅ |
| T9.2 | Lepas izin URI permanen | ✅ |
| T9.3 | Validasi nama folder & canonical path | ✅ |
| T9.4 | Batas input gambar | ✅ |
| T9.5 | Update Gradle Wrapper | ⬜ |

## Log
Tambahkan entri baru di paling atas.

### T9.4 — Batas input gambar — ✅ 2026-12-13
- Masalah: tidak ada batas jumlah gambar, ukuran file, atau resolusi. Input yang sangat besar bisa membuat aplikasi lambat atau ekspor gagal. Decoder sudah memakai `inSampleSize` dan menangkap `OutOfMemoryError`, tetapi tidak membatasi jumlah dan ukuran input.
- Batas (D43, **disetujui pengguna 2026-12-13**), satu sumber `domain/model/ImageLimits.kt`: **200 gambar** per proyek (semua gambar sesi, termasuk yang tidak valid); **50 MiB** per file (hanya bila penyedia melaporkan ukuran); **100 megapiksel** per gambar (lebar × tinggi dari bounds, tanpa decode penuh).
- Perubahan:
  - `domain/model/ImageLimits.kt` (baru): konstanta, `slotsLeft`, `violation`, `violationOf`; enum `ImageLimitViolation`.
  - `data/image/ImageMetadataReader.kt`: `isValid` juga `false` bila melewati batas ukuran atau piksel (mekanisme yang sama dengan gambar rusak).
  - `ui/SessionViewModel.kt`: `addWithinLimit` (dipakai `addImages` dan `addCapturedPhoto`). Sisa batch dibuang: berkas kamera dihapus, izin picker dilepas (T9.2). `imageLimitNotice` (StateFlow, sekali tampil, dikosongkan `startNew`). Impor yang terpotong batas tetap mengirim `ImportFinished` (dengan `addedCount` bisa 0), sehingga Beranda membuka Kelola yang menampilkan pesan.
  - UI: `ui/InvalidImageText.kt` (baru): label **Terlalu besar** di grid/list, kalimat alasan di penampil (mis. "Terlalu besar: ukuran file lebih dari 1 MB"). Snackbar "Maksimal 200 foto per proyek; sebagian foto tidak ditambahkan" di Kelola (`ManageFragment`), penampil/editor (`ImageViewerFragment`), dan kamera (`CameraFragment`). Beranda tidak menampilkannya sendiri; impor dari Beranda berakhir di Kelola.
  - `strings.xml`: `manage_item_too_large`, `manage_item_too_large_description`, `image_limit_size`, `image_limit_resolution`, `image_limit_reached`. `manage_invalid_info` diubah menjadi "… gambar tidak bisa **dipakai** dan akan dilewati", karena sekarang mencakup gambar yang terlalu besar.
- Tes: `ImageLimitsTest` baru (10: batas tepat lolos, satu di atas ditolak, ukuran tak diketahui tidak dicek, ukuran dicek sebelum piksel, `65 536 × 65 536` tidak lolos karena overflow `Int`, `slotsLeft`). `SessionViewModelTest` +10: tepat di batas lolos tanpa pesan, melebihi batas ditolak dan pesan tampil, batch tepat di batas (`ImportFinished(0)`), campuran valid/tidak valid di dalam batas, tidak valid ikut menghitung dan tetap di daftar, berkas kamera ditolak dihapus sedangkan yang diterima dibiarkan, izin picker yang ditolak dilepas, kamera di batas tidak menambah penanda, kamera satu di bawah batas diterima, notice sekali tampil dan dikosongkan `startNew`. Fake `FakeImageRepository.invalid`. Test lama tidak diubah.
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL. `testDebugUnitTest` ✅ BUILD SUCCESSFUL (`--rerun-tasks`): 455 test, 0 gagal, 0 dilewati (435 sebelumnya + 20 baru).
- **Uji manual di emulator** (Medium_Phone_API_37.0). Batas **sementara** diturunkan: `MAX_IMAGES = 3`, `MAX_FILE_BYTES = 1 MiB`; dikembalikan ke 200 dan 50 MiB, lalu build ulang (`compileDebugKotlin` dijalankan ulang). Foto uji: 5 JPEG ~88 kB (1000×750) dan 1 JPEG 5,4 MB (3000×2500) di `Download/t94`, diimpor lewat picker File.
  1. Impor 01, 02, dan foto besar: Kelola "3 gambar"; foto 3 bertanda **Terlalu besar** dan info "1 gambar tidak bisa dipakai dan akan dilewati" ✅. Penampil foto 3: "Terlalu besar: ukuran file lebih dari 1 MB" ✅.
  2. Hapus foto 3 (Urungkan muncul), lalu Tambah → File → pilih 3 foto: hanya 1 masuk → "3 gambar" dan Snackbar "Maksimal 3 foto per proyek; sebagian foto tidak ditambahkan" ✅.
  3. Rotasi ke lanskap saat Snackbar tampil: daftar utuh (3 gambar), tidak crash ✅. Snackbar **tidak** muncul lagi setelah rotasi (lihat catatan).
  4. Kamera saat penuh: Ambil foto → Snackbar, penghitung tetap "0 foto", berkas di `cache/camera` dihapus ✅.
  5. Editor, halaman "Tambah foto" saat penuh: File → 1 foto → Snackbar di editor ✅.
  6. Beranda dengan sesi kosong → Impor File 5 foto → Kelola "3 gambar" + Snackbar ✅ (jalur `ImportFinished` dengan jumlah sebagian).
  - Foto normal dengan batas asli: impor 01, 02, dan foto besar 5,4 MB → 3 gambar valid, tanpa penanda, tanpa info, tanpa Snackbar ✅.
  - `logcat -b crash` kosong; `logcat` tanpa E/W dari aplikasi (selain peringatan CameraX/HWUI yang sudah ada).
- **Belum diuji:** Galeri (Photo Picker): emulator tidak punya foto di galeri; jalurnya sama dengan File (`addImages`). Batas 200 tidak diisi nyata (200 foto), hanya lewat unit test. Gambar dari penyedia yang tidak melaporkan `OpenableColumns.SIZE` tidak diperiksa ukurannya. Perangkat fisik belum diuji.
- Catatan: pesan batas hilang bila layar dirotasi saat tampil dan tidak diulang (pola yang sama dengan pesan pemulihan T6.2). Usulan di bawah.
- Catatan: draft hanya menyimpan gambar valid, jadi tidak pernah melebihi batas. Bila batas diturunkan kelak, sesi yang sudah berisi lebih banyak tetap utuh; hanya penambahan baru yang ditolak.
- File diubah: baru `domain/model/ImageLimits.kt`, `ui/InvalidImageText.kt`, `test/.../domain/model/ImageLimitsTest.kt`; ubah `data/image/ImageMetadataReader.kt`, `ui/SessionViewModel.kt`, `ui/manage/ImageAdapter.kt`, `ui/manage/ManageFragment.kt`, `ui/viewer/ViewerPageAdapter.kt`, `ui/viewer/ImageViewerFragment.kt`, `ui/camera/CameraFragment.kt`, `res/values/strings.xml`, `test/.../ui/SessionViewModelTest.kt`. Dokumen: `docs/DECISIONS.md` (D43), `docs/spec/00-overview.md` §3, `docs/spec/03-android-integration.md` §1 (di luar daftar: aturan validasi berubah), `docs/spec/04-ui.md` §3 Kelola, `docs/PROGRESS.md`. `milestones/M9-security.md` tidak diubah.

### T9.3 — Validasi nama folder & canonical path — ✅ 2026-12-13
- Masalah: `GenerateFileNameUseCase.sanitize()` membuang karakter terlarang tetapi menerima nama yang hanya titik. Nama folder ekspor `..` (mode folder) menjadi `Documents/JPG to PDF/../`. Di API 26–28, `DocumentSaver.createFile` membangun path sendiri dengan `File(storageRoot, …)`, sehingga bisa menulis di luar `Documents/JPG to PDF/`.
- Perubahan:
  - `GenerateFileNameUseCase.sanitize()`: setelah karakter terlarang dan `.pdf` dibuang, titik dan spasi di **awal dan akhir** nama dibuang (`Laporan.` → `Laporan`, `.nama` → `nama`). Hasil kosong atau hanya titik (`.`, `..`, `...`, `..pdf`) → `defaultBaseName`. Titik di tengah tetap (`Laporan 1.2`). Urutan: titik di ujung akhir dibuang dulu, baru `.pdf`, agar `nama.pdf.` tetap jadi `nama`.
  - `DocumentSaver.createFile` (API 26–28): sebelum `mkdirs`/`createNewFile`, canonical path folder dan berkas dibandingkan dengan canonical `storageRoot/Documents/JPG to PDF` lewat fungsi murni `isWithinDirectory` (top-level, `internal`). Di luar → `IOException`, yang sudah ditangani sebagai `WRITE_FAILED`. Jalur MediaStore (API 29+) tidak diubah.
- Keputusan kecil (tidak masuk D-log, menunggu persetujuan): titik di **awal** nama ikut dibuang, karena nama berawalan titik menjadi berkas/folder tersembunyi di Android. Bila pengguna hanya ingin titik di akhir, cukup ubah `isEdge`/`trim` di `sanitize()`.
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL. `testDebugUnitTest` ✅ BUILD SUCCESSFUL: 435 test, 0 gagal, 0 dilewati (425 dari T9.2 + 10 baru: `GenerateFileNameUseCaseTest` +5 (titik saja, titik + `.pdf`, titik di sekitar nama, titik di tengah, invarian "tidak pernah hanya titik"), `DocumentSaverPathTest` 5 baru (root, anak & cucu, induk/saudara, folder berawalan sama, prefiks teks)).
- **Uji manual di emulator** (Medium_Phone_API_37.0, API 37 → jalur MediaStore; 3 JPEG uji dari Downloads lewat picker File, 1 gambar per ekspor):
  1. Mode folder, nama `..`, Buat PDF → `Documents/JPG to PDF/JPG to PDF-20261213-200526/JPG to PDF-20261213-200526_001.pdf` (4,3 kB, `%PDF-1.4`). Nama default dipakai; tidak ada entri `.`/`..`, tidak ada berkas di `Documents/`. ✅
  2. Mode Satu PDF, nama `Laporan 1.2` → `Documents/JPG to PDF/Laporan 1.2.pdf` (4,3 kB, `%PDF-1.4`); titik tetap, tidak digandakan. ✅
  - `logcat` tanpa error dari aplikasi. Berkas uji dan folder uji dihapus; emulator yang saya jalankan dimatikan.
- **Tidak diuji:** cabang `File` (API 26–28) di `DocumentSaver.createFile`. Tidak ada AVD API 26–28 di mesin ini, dan di API 37 `isQ` selalu benar, jadi cabang itu tidak tercapai. Penjaga canonical hanya tercakup oleh unit test fungsi murninya. Perlu uji di perangkat API 26–28 (mis. HP lama) dengan nama `..`.
- Catatan: `delete`, `deleteFolderIfEmpty`, `hasFile`, dan `hasEntries` pada API 26–28 juga membentuk path dari nama, tanpa penjaga canonical. Lihat Usulan.
- File diubah: `domain/usecase/GenerateFileNameUseCase.kt`, `data/storage/DocumentSaver.kt`, test: `GenerateFileNameUseCaseTest.kt`, `data/storage/DocumentSaverPathTest.kt` (baru). Dokumen: `docs/spec/02-pdf-spec.md` §8, `docs/PROGRESS.md`. `DECISIONS.md` dan `milestones/M9-security.md` tidak diubah.

### T9.2 — Lepas izin URI permanen — ✅ 2026-12-13
- Masalah: `ImageSourceLauncher` memanggil `takePersistableUriPermission` untuk gambar Galeri/File, tetapi tidak ada `releasePersistableUriPermission`. Android membatasi izin permanen per aplikasi; error pemanggilan berikutnya ditelan. Terbukti nyata: emulator uji sudah menyimpan puluhan izin sisa dari sesi-sesi lama (`T72/*`, `l.png`, dst.).
- Perubahan (D42):
  - Domain: `repository/UriPermissionReleaser` (+ `NoUriPermissionReleaser`), `model/UriPermissionPolicy` (`inUse(session, draft)`, `releasable(candidates, inUse)`; Kotlin murni).
  - Data: `data/storage/ContentUriPermissionReleaser` (`releasePersistableUriPermission` flag baca, di IO; `SecurityException` dan `IllegalArgumentException` ditelan). Didaftarkan di `AppContainer.uriPermissionReleaser` dan `ViewModelFactory`.
  - `SessionViewModel` (parameter konstruktor baru `uriPermissions`, default `NoUriPermissionReleaser`; test lama tidak berubah): pelepasan hanya untuk `isTempFile = false`, hanya jika URI tidak ada di sesi sekarang **dan** tidak ada di draft tersimpan. Titik: `finalizeRemoval` (hapus foto, setelah Urungkan tidak mungkin), `startNew` (buang proyek, **Buat baru**, setelah **Simpan draft**; termasuk foto yang menunggu Urungkan), `saveDraft` (URI draft lama yang tidak ada di draft baru), `clearSavedDraft` (draft dihapus), dan impor yang dibuang karena `startNew`. Pelepasan dibungkus `try/catch(RuntimeException)` (kecuali `CancellationException`): housekeeping tidak boleh menjatuhkan aplikasi.
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL. `testDebugUnitTest` ✅ BUILD SUCCESSFUL: 425 test, 0 gagal, 0 dilewati (407 lama + 18 baru: `UriPermissionPolicyTest` 5, `SessionViewModelTest` +13 dengan `FakeUriPermissionReleaser`: URI dipakai ganda tidak dilepas, foto dihapus tidak di draft dilepas, tunggu jendela Urungkan, foto masih di draft dipertahankan sampai draft diganti, draft diganti melepas URI lama yang tak dipakai, simpan draft gagal tidak melepas apa pun, simpan draft tidak melepas URI yang dibawa draft baru, buang proyek menjaga URI draft, buang proyek dari draft melepas semua, Buat baru melepas sesi + draft, buang dengan Urungkan tertunda, URI temp tidak pernah dilepas, kegagalan melepas tidak crash).
- **Uji manual di emulator** (Medium_Phone API 37, 3 JPEG uji `t92_1..3.jpg` lewat picker File; izin dibaca dengan `dumpsys activity permissions com.kn.jpgtopdf`):
  1. Impor 3 foto dari File → 3 izin `persisted=0x1` ✅.
  2. **Simpan draft** → `force-stop` → buka → "Draft (3 foto)" → Kelola 3 gambar; 3 izin masih ada ✅.
  3. Dari draft, hapus foto 2 → izin foto 2 **tetap ada** (draft masih memuatnya) ✅.
  4. **Simpan draft** ulang (foto 1 dan 3) → izin foto 2 **dilepas**, izin 1 dan 3 tetap ✅ → `force-stop` → "Draft (2 foto)" → Kelola menampilkan foto 1 (merah) dan 3 (biru) ✅.
  5. Dari draft: Back → **Ya (hapus)** → draft dihapus, semua izin `t92` dilepas (0 tersisa) ✅.
  - `logcat -b crash` tanpa entri aplikasi. File uji di emulator dan `%TEMP%` dihapus; emulator yang saya jalankan dimatikan (`adb emu kill`).
- **Tidak diuji:** `ContentUriPermissionReleaser` lewat unit test (tanpa library mock/Robolectric, dependency baru dilarang; hanya diuji manual di atas), Galeri/Photo Picker (hanya File), jalur impor dibuang saat `startNew`, dan API < 37. Izin sisa dari build lama (sebelum T9.2) tidak dibersihkan otomatis; hanya izin baru yang dikelola.
- Batas yang diketahui: pelepasan berjalan async; bila pengguna memilih ulang URI yang sama di jendela milidetik yang sama, izin bisa terlepas padahal dipakai. Picker memberi izin baru tiap pemilihan, jadi risikonya kecil dan tidak diatasi.
- File diubah: baru `domain/repository/UriPermissionReleaser.kt`, `domain/model/UriPermissionPolicy.kt`, `data/storage/ContentUriPermissionReleaser.kt`, `test/.../UriPermissionPolicyTest.kt`; ubah `ui/SessionViewModel.kt`, `di/AppContainer.kt`, `di/ViewModelFactory.kt`, `SessionViewModelTest.kt`; dokumen `docs/DECISIONS.md` (D42), `docs/spec/03-android-integration.md` §1, `docs/PROGRESS.md`. Logika PDF, editor, ekspor, dan `ImageSourceLauncher` tidak diubah.

### T9.1 — Draft tidak ikut backup & transfer perangkat — ✅ 2026-12-13
- Task pertama milestone baru M9 (`milestones/M9-security.md`, T9.1–T9.5; hanya T9.1 yang dikerjakan).
- Masalah: `allowBackup="true"` dengan aturan template kosong, sehingga `filesDir/draft/` (foto kamera milik draft, `TempFileManager.DRAFT_PHOTOS_PATH`) ikut Auto Backup ke akun Google pengguna.
- Perubahan: `backup_rules.xml` (API ≤ 30) dan `data_extraction_rules.xml` (API 31+, di `cloud-backup` **dan** `device-transfer`) kini `<exclude domain="file" path="draft" />`; komentar template dihapus. `allowBackup`, kode Kotlin, dan fitur lain tidak diubah. Keputusan: D41.
- Konsekuensi (D41): draft berisi foto kamera tidak ikut pindah ke HP baru. `cache/` (foto kamera sesi aktif, PDF ekspor) memang tidak pernah dicadangkan.
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL. `testDebugUnitTest` ✅ BUILD SUCCESSFUL, tetapi task **UP-TO-DATE** (tidak ada kode Kotlin yang berubah; hasil 407 test, 0 gagal dari T7.3 tidak dijalankan ulang). `lintDebug` ✅ BUILD SUCCESSFUL: tidak ada temuan terkait backup/`DataExtractionRules`/`FullBackupContent` (0 kecocokan di laporan SARIF). Temuan lint lain (PluralsCandidate, UseKtx, Overdraw, dll.) sudah ada sebelumnya dan tidak disentuh.
- **Belum diuji:** pencadangan/pemulihan sungguhan (mis. `bmgr` atau `adb shell bmgr backupnow` di emulator dengan akun Google) dan `adb shell dumpsys backup`; yang terbukti hanya build + lint valid terhadap skema XML.
- File diubah: `res/xml/backup_rules.xml`, `res/xml/data_extraction_rules.xml`, `docs/milestones/M9-security.md` (baru), `docs/DECISIONS.md` (D41), `docs/PROGRESS.md`.

### T7.4 — Dokumentasi — ✅ 2026-12-13
- Task baru (diminta pengguna), ditambahkan ke `milestones/M7-final.md`.
- `README.md` (root): deskripsi, fitur, teknologi, cara build, struktur proyek, peta dokumen.
- `docs/ARCHITECTURE.md`: lapisan & aturan dependensi, navigasi/state, alur data (impor, pratinjau, ekspor, draft), ringkasan keputusan D05–D40, pengujian.
- `docs/USER_GUIDE.md`: panduan pengguna (Beranda, Kamera, Kelola, Pengaturan + editor, Ekspor, Draft, tips), teks tombol sesuai `strings.xml`.
- Tidak ada perubahan kode. Build: `assembleDebug` ✅ BUILD SUCCESSFUL.
- File diubah: `README.md`, `docs/ARCHITECTURE.md`, `docs/USER_GUIDE.md` (baru), `docs/milestones/M7-final.md`, `docs/PROGRESS.md`.

### T7.3 — Release build — ✅ 2026-12-13
- Build: `assembleRelease` ✅ BUILD SUCCESSFUL (APK `app-release-unsigned.apk`, ± 5,3 MB sebelum R8 penuh). `assembleRelease testDebugUnitTest` setelah R8 penuh ✅ BUILD SUCCESSFUL: 407 test, 0 gagal.
- `versionCode` 1, `versionName` "1.0.0". Ikon baru (adaptif): latar biru `#415F91` (primary tema) + halaman dokumen berlipat berisi foto; layer monokrom memakai foreground yang sama. Robot bawaan diganti; `mipmap-*dpi/*.webp` lama tidak dipakai (minSdk 26 → `mipmap-anydpi`), dibiarkan.
- R8: DSL AGP 9.3+ `optimization { enable = true }` (kode + resource shrinking). **`packageScope` dihapus**: sebelumnya R8 hanya menyentuh `androidx/kotlin/kotlinx`, kode aplikasi dan Coil tidak diperkecil/diobfuscate. Sekarang `com.kn.jpgtopdf` masuk `mapping.txt`. Tidak ada aturan keep tambahan (tidak ada `proguard-rules.pro`; aplikasi tidak memakai refleksi/`ServiceLoader`; CameraX, DataStore (protobuf lite), Coil, Material membawa consumer rules sendiri). Build tanpa error/peringatan R8 yang menggagalkan.
- **Uji APK release di emulator** (Medium_Phone API 37, x86_64) ✅. Penandatanganan: `apksigner` dengan debug keystore bawaan (`~/.android/debug.keystore`) atas persetujuan pengguna, hasil ke folder `%TEMP%` (sudah dihapus); tidak ada keystore/password di repo, `build.gradle.kts` tidak diberi `signingConfig`. APK itu **hanya untuk uji**, bukan untuk rilis; rilis sebenarnya tetap perlu keystore rilis dari pengguna. Terpasang `-r` di atas build debug (kunci sama).
  - Impor lewat picker File → thumbnail Coil tampil ✅. Pengaturan: pratinjau tampil ✅. Editor → crop (seret handle sisi bawah, Terapkan) → foto lebih pendek di editor dan thumbnail Kelola ✅.
  - Buat PDF mode Satu PDF, Tinggi ✅: `Documents/JPG to PDF/...-093007.pdf`, 29 kB, header `%PDF-1.4`, 1 halaman, MediaBox 842×595 (A4 lanskap mengikuti foto hasil crop), 1 gambar `DCTDecode`.
  - Draft: Simpan draft → `force-stop` → buka lagi → "Draft (1 foto)" → Kelola berisi foto yang sama dengan crop tetap ✅ (DataStore + serialisasi draft jalan di bawah R8).
  - Kamera (CameraX): pratinjau tampil, 2 jepretan → "2 foto" → Selesai → Kelola 3 gambar, urutan benar ✅.
  - Logcat seluruh sesi: 0 `FATAL EXCEPTION`, `ClassNotFound`, `NoSuchMethod/Field`, `NoClassDefFound`, `InvalidProtocolBuffer`, `OutOfMemory`, ANR. Peringatan CameraX (`CXCP`) dan HWUI hanya bersifat informatif/emulator.
  - Tidak diuji: rotasi, kamera di HP fisik, izin kamera ditolak (izin sudah diberikan dari sesi sebelumnya), mode ZIP/folder di release, APK pada API < 37. Satu seretan pertama dari tepi layar (x=1058) terbaca sebagai geser halaman editor ke "Tambah foto" (bukan crash; handle di pojok sangat dekat tepi). Dicatat saja, tidak diubah.
  - Kecukupan keep rules: terbukti untuk jalur yang diuji di atas; tidak ada `proguard-rules.pro`/`keepRules` yang dibutuhkan.
- File diubah: `app/build.gradle.kts`, `res/drawable/ic_launcher_background.xml`, `res/drawable/ic_launcher_foreground.xml`, `docs/PROGRESS.md`.
- **Putaran 2 (2026-12-13) — logo pengguna + uji ulang release:**
  - Logo dari gambar pengguna dibuat ulang sebagai vector `res/drawable/img_app_logo.xml` (60×32). Beranda memakainya (`fragment_home.xml`, `dimens.xml`: `home_logo_width/height` 240×128dp menggantikan `home_illustration_size`). `ic_launcher_foreground.xml` = `inset` logo ke zona aman 66dp; latar putih; `ic_launcher_monochrome.xml` baru (siluet) di kedua XML `mipmap-anydpi`. `mipmap-*dpi/*.webp` (robot) dihapus (D40).
  - Build: `assembleRelease testDebugUnitTest` ✅ BUILD SUCCESSFUL, 407 test 0 gagal; APK release 2,9 MB. Ditandatangani debug keystore di `%TEMP%` (seperti putaran 1), versi terpasang 1.0.0 / code 1, non-debuggable.
  - Ikon launcher: bentuk **Circle** dan **Square** (Wallpaper & style → Icons → Shape) — logo utuh, tidak terpotong ✅; bentuk dikembalikan ke Circle.
  - Kamera beruntun: 4 jepretan → "4 foto", kamera tetap terbuka ✅. **Flash tidak bisa diuji di emulator**: kamera belakang `flash.info.available = FALSE` (dumpsys), tombol tersembunyi sesuai D38; flash sebelumnya sudah dicek pengguna di HP (T8.15).
  - Impor File multi-pilih 3 foto ✅ → 7 gambar. Crop foto 1 di editor ✅ (thumbnail ikut).
  - Ekspor Tinggi, tiga mode ✅: Satu PDF (7 halaman, 7 `DCTDecode`, 615 kB); folder (subfolder `_001`…`_007`); ZIP (7 PDF di dalam, 577 kB).
  - Bagikan ✅: share sheet "Sharing 1 file" (PDF), "Sharing 7 files" (folder), "Sharing 1 file" (ZIP) — FileProvider jalan; tidak dikirim ke aplikasi tujuan.
  - Draft: Simpan draft → `force-stop` → "Draft (7 foto)" → Kelola 7 gambar, urutan & crop tetap ✅.
  - Logcat sesi: 0 `FATAL`/`ClassNotFound`/`NoSuchMethod`/`NoSuchField`/`NoClassDefFound`/`AbstractMethodError`/`InvalidProtocolBuffer`/`VerifyError`/ANR. **Tidak ada aturan keep yang perlu ditambah.**
  - Catatan (bukan R8, tidak diubah): nama file tersimpan memakai waktu saat Buat PDF (mis. `-094312`), berbeda dari nama di field (`-094305`).
  - Berkas uji di emulator & `%TEMP%` dihapus; APK release di `app/build/outputs/apk/release/` dihapus (folder `build/` di-ignore git).
  - File diubah: `res/drawable/{img_app_logo,ic_launcher_foreground,ic_launcher_background,ic_launcher_monochrome}.xml`, `res/mipmap-anydpi/ic_launcher{,_round}.xml`, `res/mipmap-*dpi/*.webp` (dihapus), `res/layout/fragment_home.xml`, `res/values/dimens.xml` (di luar baris "File": diminta pengguna untuk logo Beranda), `docs/DECISIONS.md` (D39, D40), `docs/PROGRESS.md`.

### T8.15 — Kamera: tombol flash Otomatis/Nyala/Mati — ✅ 2026-12-09
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL. `testDebugUnitTest` ✅ BUILD SUCCESSFUL: 407 test, 0 gagal.
- Tombol ikon di kanan atas layar kamera, siklus Otomatis → Nyala → Mati; awal Otomatis (D38). Tersembunyi bila kamera tanpa flash atau tidak bisa dipakai. Pilihan di `SavedStateHandle`.
- **Uji manual di HP oleh pengguna:** flash menyala — berhasil (2026-12-13). Belum dilaporkan: rotasi, process death, kamera tanpa flash.
- File diubah: `domain/model/FlashMode.kt` (baru), `ui/SessionViewModel.kt`, `ui/camera/CameraFragment.kt`, `res/layout/fragment_camera.xml`, `res/drawable/ic_flash_{auto,on,off}.xml` (baru), `res/values/strings.xml`, `SessionViewModelTest.kt`. Dokumen: `milestones/M8-revisi.md`, `spec/03-android-integration.md` §2, `DECISIONS.md` (D38), `PROGRESS.md`.

### T7.2 — Uji memori & performa — ✅ 2026-12-09
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL. `testDebugUnitTest` (`--rerun-tasks`) ✅ BUILD SUCCESSFUL: 405 test, 0 gagal.
- Lingkungan: emulator Medium_Phone API 37 (RAM 2 GB, heap 336 MB). 50 JPEG **sintetis** 4000×3000 (12 MP, gradien + noise, ± 3,7 MB/foto, total 178 MB), diimpor lewat picker File. Memori diukur dengan `dumpsys meminfo` (sampel ± 0,3 detik) dan GC paksa sebelum angka "sesudah"; bukan Android Studio Profiler. Responsivitas: ketukan pada judul toolbar tiap sampel + `dumpsys gfxinfo`.
- Kelola 50 foto: PSS 99–113 MB; scroll 14× bawah/atas: 452 frame, 3,3% janky, p50 17 ms.
- Ekspor Tinggi, Satu PDF (50 halaman, 71 MB), 5× berturut-turut:

  | Ekspor | Puncak PSS / native / Java (MB) | PSS sesudah, GC (MB) | Janky | p99 |
  |---|---|---|---|---|
  | sebelum | — | 111,7 | — | — |
  | 1 | 186 / 114 / 14 | 115,2 | 0,63% | 24 ms |
  | 2 | 188 / 114 / 17 | 115,4 | 0,46% | 28 ms |
  | 3 | 189 / 114 / 20 | 111,5 | 2,10% | 42 ms |
  | 4 | 189 / 110 / 20 | 111,6 | 0,60% | 26 ms |
  | 5 | 185 / 110 / 17 | 111,6 | 3,29% | 53 ms |

  PSS setelah ekspor tidak naik (111–115 MB) → **tidak ada leak**. Activities 1, Views 57 tetap. Tiap ekspor ± 9–12 detik.
- Mode folder (50 PDF di subfolder): puncak PSS 186 MB, sesudah 111,7 MB, janky 0,49%. Mode ZIP (71 MB): puncak 187 MB, sesudah 112,0 MB, janky 0,83%.
- Logcat: tidak ada `OutOfMemoryError`, ANR, atau crash; 0 baris level E dari proses aplikasi; PID sama sepanjang uji.
- Catatan: sesi pertama (2026-12-07) terputus karena emulator offline; emulator dijalankan ulang dan semua ekspor diulang di sesi ini. Uji di HP fisik dengan foto kamera asli belum dilakukan.
- Tidak ada perubahan kode. Sisa uji dihapus (`Pictures/T72`, PDF/folder/ZIP `20261209` di `Documents/JPG to PDF`, skrip `%TEMP%\t72`); PDF uji T7.1 (7 Des) dibiarkan.
- File diubah: `docs/PROGRESS.md`.

### T8.14 — Ekspor: hapus tombol "Mulai Baru" — ✅ 2026-12-07
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL. `testDebugUnitTest` ✅ BUILD SUCCESSFUL: 405 test, 0 gagal.
- Tombol, dialog konfirmasi, flag `start_new_dialog_open`, dan tiga string dihapus. `startNew()` dipertahankan; **Buat baru** (`startNewAndClearDraft()`) dan buang proyek tetap membersihkan cache lewat fungsi itu.
- **Uji manual dilakukan pengguna** (belum diuji di sini): ekspor → Buat baru → `cache/` kosong; layar Ekspor di potret/lanskap/gelap.
- File diubah: `ui/export/ExportFragment.kt`, `res/layout/fragment_export.xml`, `res/values/strings.xml`, `ui/SessionViewModel.kt` dan `SessionViewModelTest.kt` (hanya komentar). Dokumen: `docs/spec/04-ui.md` §3 Ekspor, `docs/spec/03-android-integration.md` §9, `docs/PROGRESS.md`.

### T8.13 — Ekspor: tombol "Buka lokasi file" — ✅ 2026-12-07
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL. `testDebugUnitTest` ✅ BUILD SUCCESSFUL: 405 test, 0 gagal (baru: `FileLocationIntentTest` 3, `ExportViewModelTest` +3).
- Manual di emulator API 37: mode folder membuka Files di subfolder hasil ✅; mode Satu PDF membuka `Documents/JPG to PDF` ✅; kembali ke aplikasi dan ketuk lagi dari kartu hasil ✅; Files (`documentsui`) dinonaktifkan sementara → Snackbar berisi path utuh, tidak crash ✅ (sudah diaktifkan kembali).
- **Belum diuji di perangkat:** mode ZIP (folder tujuan sama dengan Satu PDF; uji unit), API 26–28, dan pengelola file selain bawaan.
- Snackbar fallback dibuat maksimal 6 baris, karena batas bawaan 2 baris memotong path.
- File diubah: `ui/export/FileLocationIntent.kt` (baru), `ui/export/ExportViewModel.kt`, `ui/export/ExportFragment.kt`, `res/layout/fragment_export.xml`, `res/values/strings.xml`, tes: `FileLocationIntentTest.kt` (baru), `ExportViewModelTest.kt`. Dokumen: `docs/spec/04-ui.md` §3 Ekspor, `docs/PROGRESS.md`.

### T8.12 — Ekspor: dialog "Hapus file sebelumnya?" — ✅ 2026-12-07
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL. `testDebugUnitTest` ✅ BUILD SUCCESSFUL: 399 test, 0 gagal (12 test baru di `ExportViewModelTest`).
- Manual di emulator `Medium_Phone_API_37.0`, 3 gambar: ekspor pertama tanpa dialog ✅; Seimbang → Tinggi: dialog muncul ✅; rotasi dan process death saat dialog terbuka ✅; Back = batal, tidak ada file baru ✅; **Ya** menghapus file lama dari Documents ✅; **Tidak** menyisakan dua file ✅; mode folder + Ya: folder lama hilang ✅; file lama sudah dihapus manual + Ya: PDF tetap dibuat + pesan ✅; keluar dari Ekspor lalu kembali: dialog tetap muncul ✅.
- **Belum diuji di perangkat:** mode ZIP, dan API 26–28.
- Keputusan dan perubahan di luar daftar "File":
  - `ui/SessionViewModel.kt`: `lastSavedExport` (di `SavedStateHandle` sesi). "Proyek yang sama" lebih panjang umurnya daripada `ExportViewModel`, yang hilang saat layar Ekspor ditinggalkan. Dilupakan di `startNew()`.
  - `data/storage/DocumentSaver.kt`: `delete` dan `deleteFolderIfEmpty` (akses penyimpanan publik ada di sini).
  - `domain/usecase/SaveExportUseCase.kt`: `deleteSaved`; `domain/model/SavedExport.kt` baru.
  - Sesuai urutan task, **Ya** menghapus dulu baru membuat: jika pembuatan lalu gagal atau dibatalkan, file lama sudah hilang.
  - Draft tidak menyimpan hasil ekspor terakhir: proyek yang dibuka lagi dari draft tidak memunculkan dialog.
- File diubah: `ui/export/ExportViewModel.kt`, `ui/export/ExportFragment.kt`, `domain/repository/ExportRepository.kt`, `data/repository/ExportRepositoryImpl.kt`, `res/values/strings.xml`, file di atas, tes: `ExportFakes.kt`, `ExportViewModelTest.kt`. Dokumen: `docs/spec/04-ui.md` §3 Ekspor, `docs/PROGRESS.md`.

### T8.11 — Ekspor: simpan otomatis ke Documents/JPG to PDF + "Buat baru" — ✅ 2026-12-07
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL. `testDebugUnitTest` ✅ BUILD SUCCESSFUL: 387 test, 0 gagal (baru: `SaveExportUseCaseTest` 7, `ExportViewModelTest` 36, `PublicPathFormatterTest` 7).
- Manual di emulator `Medium_Phone_API_37.0` (API 37), mode Satu PDF, 3 gambar: Buat PDF → Snackbar "Tersimpan di Documents/JPG to PDF/JPG to PDF-20261207-024144.pdf" ✅; tombol bawah "Buat baru" ✅; file ada di `/sdcard/Documents/JPG to PDF/` (144 kB, header `%PDF-1.4`) dan tampil di aplikasi Files ✅; putar layar ke lanskap lalu kembali: hasil & "Buat baru" tetap ✅; Buat baru → Beranda, `cache/export/` kosong, file di Documents tetap ✅.
- **Belum diuji:** mode folder & ZIP di emulator (uji unit saja), nama bentrok di perangkat (uji unit `PublicPathFormatterTest`; jalur MediaStore tidak diuji instrumentasi), penyimpanan penuh, dan **API 26–28** (tidak ada AVD API 26–28 di mesin ini: izin `WRITE_EXTERNAL_STORAGE`, penolakan izin, dan penulisan `File`).
- Keputusan dan perubahan di luar daftar "File" (perlu dicatat):
  - `ui/SessionViewModel.kt`: `startNewAndClearDraft()` baru. "Buat baru" harus menghapus draft tersimpan apa pun asalnya; `discardProject()` hanya melakukannya untuk sesi dari draft.
  - `ui/settings/SettingsFragment.kt`: satu cabang `when` ditambah `STORAGE_PERMISSION_DENIED` (enum baru wajib ditangani; tidak pernah dipakai di Pratinjau).
  - `domain/model/ExportResult.kt`: `ExportError.STORAGE_PERMISSION_DENIED` baru.
  - Tambahan file baru: `domain/model/PublishResult.kt`, `domain/model/PublicPathFormatter.kt` (aturan path & nama bentrok, pure Kotlin), `ExportFakes.kt` & tes.
  - Alur: setelah **Buat PDF** berhasil file dibuat di cache lalu fase `Saving`, lalu `Saved` (cache tetap untuk Bagikan). Gagal menulis → fase `Failed(WRITE_FAILED)`, file parsial di Documents dihapus. Batal selama menyimpan → `Cancelled` + cache dibersihkan.
  - Nama bentrok: pengecekan awal (`hasFile` / `hasEntries`) lalu `(2)`, `(3)`; nama final tetap dari yang dipilih, tidak dibaca ulang dari MediaStore.
  - `AndroidManifest.xml`: `WRITE_EXTERNAL_STORAGE` dengan `maxSdkVersion="28"`.
  - `DocumentFile` tidak lagi dipakai (lihat Usulan).
- File diubah: `data/storage/DocumentSaver.kt`, `domain/repository/ExportRepository.kt`, `data/repository/ExportRepositoryImpl.kt`, `domain/usecase/SaveExportUseCase.kt`, `ui/export/ExportViewModel.kt`, `ui/export/ExportFragment.kt`, `res/layout/fragment_export.xml`, `res/values/strings.xml`, `AndroidManifest.xml`, `ui/SessionViewModel.kt`, `ui/settings/SettingsFragment.kt`, `domain/model/ExportResult.kt`, `domain/model/PublishResult.kt` (baru), `domain/model/PublicPathFormatter.kt` (baru), tes: `ExportFakes.kt`, `SaveExportUseCaseTest.kt`, `ExportViewModelTest.kt`, `PublicPathFormatterTest.kt` (baru). Dokumen: `docs/spec/03-android-integration.md` §6–§7, `docs/spec/04-ui.md` §3 Ekspor, `docs/spec/00-overview.md` (F20, DocumentFile), `docs/PROGRESS.md`.

### T8.10 — Ekspor: label "Mode" → "Ekspor" — ✅ 2026-12-06
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL. `testDebugUnitTest` ✅ BUILD SUCCESSFUL (task test sudah up-to-date dari build sebelumnya; tidak ada test baru, sesuai rencana).
- Yang dikerjakan: `strings.xml` `export_mode` = "Ekspor" (dipakai `fragment_export.xml` pada label bagian pilihan mode). Tidak ada "Mode" lain di UI.
- Dokumen: `04-ui` §3 Ekspor (label diperbarui).
- File diubah: `res/values/strings.xml`, `docs/spec/04-ui.md`, `docs/PROGRESS.md`.
- Belum diuji manual: terang & gelap, locale lain (oleh pengguna).

### T8.9 — Pengaturan: hapus Orientasi & Gambar per halaman — ✅ 2026-12-06
- Build: `assembleDebug` ✅ dan `testDebugUnitTest` ✅ BUILD SUCCESSFUL.
- Yang dikerjakan: kedua bagian dihapus dari `content_settings_options.xml` (potret & lanskap memakai include yang sama); `SettingsFragment` (toggle/render), `SettingsViewModel` (`onOrientationSelected`, `onLayoutSelected`, `isOrientationEnabled`, `isLayoutEnabled`), string terkait dihapus. Nilai lama dipaksa `AUTO`/`ONE` di `SettingsRepositoryImpl.sanitize` (DataStore), `PdfSettingsCodec` di `SessionViewModel` (`SavedStateHandle`), dan `DraftCodec.readSettings` (draft). Nilai lama tidak membuat crash/null. `Orientation`, `LayoutPreset`, `CalculatePageLayoutUseCase` tidak diubah.
- Test: `SettingsViewModelTest`, `SettingsPreviewTest` (pemicu diganti margin/fit), `SettingsRepositoryImplTest`, `SessionViewModelTest`, `DraftCodecTest` diperbarui + test baru nilai lama dipaksa AUTO/ONE.
- Uji manual di perangkat: belum dijalankan (lihat laporan).

### T8.7 — Pengaturan: teks "Klik foto untuk pratinjau dan edit lanjutan" — ✅ 2026-12-06
- Build: `assembleDebug` ✅ dan `testDebugUnitTest` ✅ BUILD SUCCESSFUL (tidak ada test baru: sesuai rencana T8.7, uji manual).
- Yang dikerjakan:
  - `strings.xml`: `settings_preview_hint`.
  - `layout/fragment_settings.xml` (potret) dan `layout-land/fragment_settings.xml` (lanskap): `TextView` `text_preview_hint` dengan `Widget.JpgToPdf.SupportingText`, di bawah navigasi halaman, mulai `gone`.
  - `SettingsFragment`: hint tampil hanya bila `pageCount > 0 && error == null`, jadi tidak tampil pada pratinjau kosong/error.
- Catatan: saat hint muncul, area pratinjau/opsi di potret menyusut sedikit (tinggi satu baris teks). Tombol Berikutnya tetap di bawah.
- Dokumen: `04-ui` §3 Pengaturan.
- Belum diuji manual: potret, lanskap, mode gelap, keyboard terbuka, dan pratinjau kosong/error (tidak menampilkan teks).
- File diubah: `res/values/strings.xml`, `res/layout/fragment_settings.xml`, `res/layout-land/fragment_settings.xml`, `ui/settings/SettingsFragment.kt`, `docs/spec/04-ui.md`, `docs/PROGRESS.md`.

### T8.6 — Kelola: hapus ikon putar di daftar — ✅ 2026-12-06
- Build: `assembleDebug` ✅ dan `testDebugUnitTest` ✅ BUILD SUCCESSFUL (tidak ada test baru: sesuai rencana T8.6, uji manual; `SessionViewModelTest` rotasi tetap lulus tanpa perubahan).
- Yang dikerjakan:
  - Hapus `button_rotate` dari `item_image.xml` (grid) dan `item_image_list.xml` (list).
  - `ImageAdapter`: hapus parameter `onRotateClick`, `setOnRotateClick`, binding dan status tombol putar. `PAYLOAD_ROTATION` tetap (dipakai refresh thumbnail setelah rotasi di editor).
  - `ManageFragment`: hapus `onRotateClick`.
  - `strings.xml`: hapus `manage_rotate_description` (tak terpakai).
  - `ic_rotate_right.xml`, `SessionViewModel.rotateImage`, dan `editor_action_rotate_right` dipertahankan (dipakai editor).
- Dokumen: `04-ui` §3 Kelola (tombol putar dihapus), `00-overview` §3 (F08 ditandai dipindah ke editor, D34).
- Belum diuji manual: putar di editor lalu cek thumbnail di Kelola (grid & list) dan PDF.
- File diubah: `res/layout/item_image.xml`, `res/layout/item_image_list.xml`, `ui/manage/ImageAdapter.kt`, `ui/manage/ManageFragment.kt`, `res/values/strings.xml`, `docs/spec/04-ui.md`, `docs/spec/00-overview.md`, `docs/PROGRESS.md`.

### T8.8d — Editor foto: halaman "Tambah foto" — ✅ 2026-12-06
- Build: `assembleDebug` ✅ dan `testDebugUnitTest` ✅ BUILD SUCCESSFUL; 389 test, 0 gagal (+1: `SessionViewModelTest.addImages_afterEdits_appendsAtEnd_andKeepsEarlierEdits`).
- Yang dikerjakan:
  - **`ViewerPageAdapter`**: halaman terakhir "Tambah foto" (`item_viewer_add.xml`, tombol Kamera/File/Galeri) aktif bila `onAddSource` diisi (hanya editor; penampil T8.4 tidak berubah). Posisi halaman = jumlah foto.
  - **`ImageViewerFragment`**: `adapter` protected, hook `onAddPageShown()`, `goToPage` mengenal halaman ekstra, `focusNewPhotos` (pindah ke foto baru pertama saat daftar bertambah).
  - **`ImageEditorFragment`**: memakai `ImageSourceLauncher` (alur impor yang ada; kamera = CameraX T8.5); di halaman tambah toolbar kosong, bar "Tambah foto", ‹ kembali ke foto terakhir, › nonaktif; › dari foto terakhir menuju halaman tambah. `ImageSourceLauncher` mendapat `openGallery()`/`openFiles()` publik.
  - **Perbaikan kedipan**: `ViewerPageAdapter.ViewHolder` memakai gambar lama sebagai placeholder Coil bila memuat ulang foto yang sama (Terapkan/Batal crop), sehingga foto utuh tidak berkedip lagi.
- Dokumen: tidak ada perubahan spesifikasi (sesuai `M8-revisi` T8.8d). Sisa dokumen T8.8 (`00-overview` §1/§3, `03` §3, D28) belum diperbarui.
- Uji manual (emulator API 37): 2 foto kamera → Pengaturan → editor → geser ke halaman tambah ✅ (toolbar kosong, bar "Tambah foto"); Kamera → 1 foto → Selesai ✅ kembali ke editor di "3 dari 3" (foto baru); Galeri ✅ dan File ✅ membuka picker sistem dan kembali ke halaman tambah saat dibatalkan (galeri/dokumen emulator kosong, jadi impor lewat picker belum diuji; jalurnya sama dengan Kelola). `logcat -b crash` kosong.
- Belum diuji: kedipan crop secara visual (perbaikan hanya lewat kode), impor nyata via Galeri/File, process death di halaman tambah (kembali ke foto terakhir, bukan halaman tambah).
- File diubah: baru `res/layout/item_viewer_add.xml`; ubah `ui/viewer/ViewerPageAdapter.kt`, `ui/viewer/ImageViewerFragment.kt`, `ui/editor/ImageEditorFragment.kt`, `ui/ImageSourceLauncher.kt`, `res/values/strings.xml`, `SessionViewModelTest.kt`, `docs/PROGRESS.md`.

### T8.8c — Editor foto: mode crop — ✅ 2026-12-06
- Build: `assembleDebug` ✅ dan `testDebugUnitTest` ✅ BUILD SUCCESSFUL; 388 test, 0 gagal (tidak ada test baru: sesuai rencana T8.8c, pengujian manual; logika crop murni sudah dicakup `CropMathTest` dari T8.8a).
- Yang dikerjakan:
  - **`ui/editor/CropView`** (custom View, bingkai bebas): hitung persegi foto sendiri (fitCenter di dalam padding yang sama dengan halaman penampil), sudut/sisi/geser dalam, tidak keluar foto, minimum `CropMath.DEFAULT_MIN_SIZE`, area luar diredupkan, panduan sepertiga. Bingkai dalam koordinat foto **yang ditampilkan** (setelah rotasi); editor mengonversi dengan `CropMath.toRotated`/`fromRotated`.
  - **`ImageEditorFragment`**: aksi Crop (`ic_crop`), bar Batal/Reset/Terapkan menggantikan bar ‹ n dari N ›, toolbar lain disembunyikan, geser dimatikan, Back = Batal. Terapkan → `session.setCrop` (disanitasi; penuh = hapus crop). Foto tak valid → Snackbar `editor_crop_invalid`. State (id foto + bingkai) lewat `onSaveInstanceState`, dipulihkan saat foto yang di-crop tampil lagi.
  - **`ImageViewerFragment`** (hook baru): `setPagingEnabled`, `setUncropped`, `onPrepareToolbarMenu`. **`ViewerPageAdapter`**: `uncroppedId` (halaman yang sedang di-crop tampil utuh), decode diperbesar (maks 2×) agar crop tetap tajam.
  - **Thumbnail/penampil**: `ImageItem.displayTransformations()` (`CropTransformation` lalu `RotateTransformation`, di `ImageAdapter.kt`) dipakai grid, list, penampil, editor. Thumbnail berkrop di-decode lebih besar (maks 3×). Perubahan crop dirender ulang sebagai `PAYLOAD_ROTATION` (gambar lama tetap tampil selama memuat).
- Dokumen: `04-ui` §3 Pengaturan (mode crop). Sisa dokumen T8.8 (`00-overview` §1/§3, `03` §3, D28) tetap di T8.8d/penutupan T8.8.
- Uji manual (emulator API 37, foto kamera virtual): Crop → seret sudut ✅ (bingkai tepat di atas foto); putar layar ke lanskap dan kembali saat crop ✅ (bingkai & mode tetap); Terapkan ✅ (halaman menampilkan area crop); putar kanan lalu Crop lagi ✅ (bingkai terpetakan benar ke foto terputar); Reset ✅ (bingkai = seluruh foto); Batal ✅ (crop lama tetap); geser bingkai (move) ✅; **process death** (Home → `am kill` → buka lagi) saat crop ✅ (mode crop, bingkai, dan rotasi pulih persis); Terapkan lalu kembali: **pratinjau Pengaturan (dirender dari PDF) memakai bentuk & isi crop terputar** ✅ (PDF mencerminkan crop); thumbnail Kelola grid ✅; penampil T8.4 ✅. `logcat -b crash` kosong. Auto-rotate emulator dikembalikan.
- Belum diuji: thumbnail mode **List** (kode sama dengan grid), crop pada foto EXIF 6/8 dan 12 MP di perangkat nyata, crop di 53 foto, foto tak valid (Snackbar), tombol Up saat crop (keluar dari editor = Batal).
- Catatan: setelah Terapkan/Batal halaman sempat menampilkan foto utuh ±1 detik sebelum crop dimuat (latensi Coil); tidak ada placeholder. Swipe dari tepi layar memicu gestur Back sistem = Batal (perilaku sistem, bukan bug).
- File diubah: baru `ui/editor/CropView.kt`, `res/drawable/ic_crop.xml`; ubah `ui/editor/ImageEditorFragment.kt`, `ui/viewer/ImageViewerFragment.kt`, `ui/viewer/ViewerPageAdapter.kt`, `ui/manage/ImageAdapter.kt`, `res/layout/fragment_image_editor.xml`, `res/menu/menu_editor.xml`, `res/values/strings.xml`; dokumen `04-ui.md`, `PROGRESS.md`.

### T8.8b — Editor foto: layar editor — ✅ 2026-12-06
- Build: `assembleDebug` ✅ dan `testDebugUnitTest` ✅ BUILD SUCCESSFUL; 388 test, 0 gagal, 0 dilewati (+4: `ImageListOpsTest.firstImageOnPage_*`). Test hapus/urungkan/putar (`SessionViewModelTest`) sudah ada dari T8.4/T8.8a dan tidak diubah.
- Yang dikerjakan:
  - **`ImageViewerFragment` dijadikan `open`** (hook: `destinationId`, `menuRes`, `snackbarAnchor`, `onCurrentChanged`, `onToolbarAction`, `updateTitle`, `navigateBack`, `goToPage`; `ViewBinding` diganti `findViewById` agar layout subclass bisa dipakai). Perilaku penampil T8.4 tidak berubah.
  - **`ui/editor/ImageEditorFragment`** (subclass): toolbar Putar kiri (`rotateLeft`) / Putar kanan (`rotateImage`) / Hapus; bar `‹ n dari N ›` (panah nonaktif di ujung, geser tetap bisa); judul toolbar tetap "Edit foto"; Snackbar Urungkan di atas bar; foto tidak valid tidak diputar; jika foto habis kembali ke Kelola (`popBackStack(manageFragment)`, karena Pengaturan tanpa foto tak berguna).
  - **Pengaturan:** ketuk halaman pratinjau → `action_settings_to_editor` pada foto di halaman itu (`SettingsViewModel.imageIdOnCurrentPage()` → `ImageListOps.firstImageOnPage`, melewati gambar tidak valid; perPage = 1 untuk Sesuai Gambar, selain itu `layout.perPage`).
  - Resource baru: `fragment_image_editor.xml`, `menu_editor.xml`, `ic_rotate_left.xml` (cermin `ic_rotate_right`), string `title_editor`, `editor_*`; `nav_graph` (`imageEditorFragment`, `action_settings_to_editor`).
- Dokumen: `04-ui` §3 Pengaturan. Sisa dokumen T8.8 (`00-overview` §1/§3, `03` §3, D28) tetap di sub-task berikutnya.
- Uji manual (emulator API 37, 3 foto dari kamera virtual): buka editor dari pratinjau → "1 dari 3" ✅; putar kiri (langit-langit ke kiri) dan putar kanan 2× (ke kanan) ✅; panah › dan swipe → "2 dari 3", "3 dari 3" (› nonaktif) ✅; hapus foto terakhir → "2 dari 2" + Snackbar di atas bar ✅; hapus lalu Urungkan → kembali "1 dari 3" pada foto yang sama (masih terputar) ✅; putar layar ke lanskap → foto, indikator, dan rotasi tetap ✅; kembali ke Pengaturan → pratinjau mengikuti rotasi (halaman lanskap) ✅; Kelola menampilkan thumbnail terputar dan jumlah benar ✅. `logcat -b crash` kosong. Pengaturan emulator (auto-rotate) dikembalikan.
- Belum diuji: process death di editor; hapus foto terakhir dari editor (jalur ke Kelola); crop belum ada (T8.8c). Thumbnail/penampil belum menampilkan crop (T8.8c).
- Catatan: Urungkan via alat UI sulit diuji karena latensi ketukan lebih lama dari durasi Snackbar; diuji dengan rangkaian `adb input` satu perintah.
- File diubah: baru `ui/editor/ImageEditorFragment.kt`, `res/layout/fragment_image_editor.xml`, `res/menu/menu_editor.xml`, `res/drawable/ic_rotate_left.xml`; ubah `ui/viewer/ImageViewerFragment.kt`, `ui/settings/SettingsFragment.kt`, `ui/settings/SettingsViewModel.kt`, `domain/model/ImageListOps.kt`, `res/navigation/nav_graph.xml`, `res/values/strings.xml`, `ImageListOpsTest.kt`; dokumen `04-ui.md`, `PROGRESS.md`.

### T8.8a — Editor foto: inti crop (tanpa UI) — ✅ 2026-12-06
- Build: `assembleDebug` ✅ dan `testDebugUnitTest` ✅ BUILD SUCCESSFUL; 384 test, 0 gagal (+41: `CropMathTest` 21 baru, `ImageItemTest` +5, `CalculatePageLayoutUseCaseTest` +3, `DraftCodecTest` +3, `SessionViewModelTest` +9).
- Instrumentasi (emulator API 37): `connectedDebugAndroidTest` hanya untuk `BitmapDecoderTest` (baru, 9) + `PdfGeneratorTest` (18, +3 crop) ✅ BUILD SUCCESSFUL; 27 test, 0 gagal.
- Yang dikerjakan:
  - **Domain:** `CropRect` (0–1, gambar mentah sebelum rotasi; `FULL`) + `PixelRect`; `CropMath` (`normalize`, `clamp` dengan ukuran minimum 5%, `isFull`, `sanitize` → `null` untuk seluruh gambar/NaN, `toRotated`/`fromRotated` 0/90/180/270, `toPixelRect`, `normalizeRotation`). `ImageItem.crop` (default `null`), `cropPixels`; `orientedWidth/Height` kini memakai piksel crop (ukuran 0 tetap 0). `ImageListOps.rotate(..., degrees = 90)` dan `setCrop` (disanitasi).
  - **Decoder:** `BitmapDecoder.decode(..., crop = null)` men-decode hanya wilayah crop dengan `BitmapRegionDecoder` (inSampleSize dari ukuran wilayah), fallback decode penuh bersampel lalu dipotong untuk format yang tak didukung; lalu skala + putar seperti sebelumnya. `PdfGenerator` meneruskan `image.crop`. `PdfPreviewRenderer` **tidak perlu diubah** (merender PDF hasil `PdfGenerator`).
  - **Codec:** `ImageItemsCodec` (`SavedStateHandle`) versi 2 = 13 token (crop `l,t,r,b` atau null); data versi 1 tetap terbaca. `DraftCodec` menulis objek `crop` hanya jika ada; versi tetap 1 (field tak dikenal diabaikan pembaca lama); crop hilang/rusak → tanpa crop, draft tetap terbaca.
  - **ViewModel:** `rotateLeft(id)` (+270), `setCrop(id, crop)` (gambar tidak valid & id tak dikenal diabaikan; `null`/seluruh gambar menghapus crop). `rotateImage` tetap (putar kanan).
- Dokumen: `02-pdf-spec` §1a (crop) baru; `03-integrasi` §4 (alur & langkah `BitmapDecoder`). Sisa dokumen T8.8 (`00-overview` §1/§3, `03` §3, `04-ui`, D28) di sub-task berikutnya.
- Belum tercakup (sesuai pemecahan): thumbnail Kelola & penampil T8.4 belum menampilkan crop (Coil) — crop belum bisa dibuat dari UI sampai T8.8c; ditangani di T8.8b/c.
- File diubah: baru `domain/model/CropRect.kt`, `domain/model/CropMath.kt`, `test/.../CropMathTest.kt`, `androidTest/.../data/image/BitmapDecoderTest.kt`; ubah `domain/model/ImageItem.kt`, `domain/model/ImageListOps.kt`, `domain/model/DraftCodec.kt`, `data/image/BitmapDecoder.kt`, `data/pdf/PdfGenerator.kt`, `ui/SessionViewModel.kt`, `ImageItemTest.kt`, `CalculatePageLayoutUseCaseTest.kt`, `DraftCodecTest.kt`, `SessionViewModelTest.kt`, `PdfGeneratorTest.kt`; dokumen `02-pdf-spec.md`, `03-android-integration.md`, `PROGRESS.md`.

### T8.8 — dipecah menjadi T8.8a–d — 2026-12-06 (disetujui pengguna, belum ada kode)
- Alasan: task terbesar di M8; peringatan ukuran di `M8-revisi.md` mewajibkan berhenti dan bertanya (aturan 9). Pengguna menyetujui pemecahan ini.
- Urutan: **T8.8a → T8.8b → T8.8c → T8.8d**, lalu T8.6 → T8.7 → T8.9 … (urutan resmi M8 tidak berubah; T8.8 diganti keempat sub-task).
- T8.8a: `CropRect`, `CropMath`, `ImageItem.crop`, `BitmapDecoder` (decode wilayah crop lalu putar), pratinjau/PDF, codec `SavedStateHandle` & `DraftCodec`, `SessionViewModel` (`rotateLeft`, `setCrop`). Tanpa UI.
- T8.8b: `ImageEditorFragment` (memakai ulang penampil T8.4), putar kanan/kiri, hapus, geser, panah, "n dari N", ketuk pratinjau Pengaturan membuka editor.
- T8.8c: `CropView` + Terapkan/Batal/Reset, pesan untuk gambar tak valid, state crop tahan rotasi/process death.
- T8.8d: halaman "Tambah foto" (Kamera/File/Galeri) di akhir editor.
- File diubah: `docs/PROGRESS.md`, `docs/milestones/M8-revisi.md`.

### Fix: cache dibersihkan hanya saat proses baru — ✅ 2026-12-06
- Masalah (usulan dari T8.5): MainActivity kedua di proses yang sama (mis. `am start -n`) membuat `SessionViewModel` baru dengan sesi kosong, yang memanggil `clearAll()` dan menghapus foto kamera milik instance pertama.
- Perbaikan (opsi "hanya saat proses baru", disetujui pengguna; bukan `singleTask`): `AppContainer.claimStartupCleanup()` (`AtomicBoolean.compareAndSet`) bernilai true hanya untuk pemanggil pertama per proses. `ViewModelFactory` meneruskannya ke `SessionViewModel(cleanStaleTempFiles = ...)` (default `true`, jadi test dan pemanggil lain tidak berubah). Pembersihan awal hanya jalan jika `cleanStaleTempFiles` **dan** sesi kosong; `startNew()`/buang proyek tetap membersihkan seperti biasa.
- Build: `assembleDebug` ✅, `testDebugUnitTest` ✅ BUILD SUCCESSFUL; 343 test, 0 gagal (+1: `SessionViewModelTest.freshSession_notFirstInProcess_keepsTempFiles`).
- Uji ulang manual (emulator API 37): 2 foto lewat kamera → Selesai → `am start -n com.kn.jpgtopdf/.MainActivity` → kedua file di `cache/camera` tetap ada (sebelumnya terhapus); activity kedua tampil di Beranda dengan sesi kosong (diharapkan; sesi per Activity). `logcat -b crash` kosong.
- Batasan: setelah process death, sesi yang dipulihkan tetap tidak dibersihkan (sudah ditangani `images.isNotEmpty()`); activity kedua tidak berbagi sesi dengan yang pertama (di luar lingkup perbaikan ini).
- File diubah: `di/AppContainer.kt`, `di/ViewModelFactory.kt`, `ui/SessionViewModel.kt`, `SessionViewModelTest.kt`, `docs/PROGRESS.md`.

### T8.5 — Kamera beruntun dengan CameraX — ✅ 2026-12-06
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL. `testDebugUnitTest` ✅ BUILD SUCCESSFUL; 342 test, 0 gagal, 0 dilewati (8 test kamera lama `prepareCamera`/`onCameraResult` diganti 8 test baru; 2 test `startNew`/cleanup disesuaikan).
- Versi: CameraX **1.7.0** (`camera-core`, `camera-camera2`, `camera-lifecycle`, `camera-view`; satu `version.ref = camerax`), stabil terbaru saat task.
- Yang dikerjakan:
  - **Layar baru** `ui/camera/CameraFragment` + `fragment_camera.xml` (`PreviewView`, rana FAB, penanda "n foto", **Selesai**, area pesan + tombol "Buka pengaturan aplikasi"). Aksi global `action_global_camera` di `nav_graph`; Selesai/Back = `popBackStack` ke layar asal. Dari Beranda, event `ImportFinished` yang tertunda lalu membuka Kelola (perilaku impor yang sama).
  - **Jepretan:** `SessionViewModel.prepareCapture()` (suspend) membuat `cache/camera/IMG_<timestamp>.jpg` dan mencatatnya sebagai *pending* (`pending_camera_captures` di `SavedStateHandle`) → CameraX menulis ke `OutputStream` URI FileProvider → `addCapturedPhoto(uri, saved)`. Foto masuk akhir sesi berurutan (Mutex), `cameraShotCount` naik; gagal/0 byte/URI tak dikenal → file dihapus. Rana nonaktif sampai foto tersimpan.
  - **State:** `cameraShotCount` (`camera_shot_count`) di `SavedStateHandle`, direset `startCameraVisit()` hanya saat layar dibuka baru. Saat ViewModel dipulihkan, jepretan *pending* (terpotong process death) dihapus.
  - **Orientasi:** `targetRotation` dari rotasi layar saat bind lalu mengikuti `OrientationEventListener`; CameraX menulis EXIF orientasi.
  - **Izin (`ImageSourceLauncher`):** tanpa `FEATURE_CAMERA_ANY` → "Kamera tidak tersedia…"; belum ada izin → `RequestPermission`; ditolak → pesan + arahan ke Pengaturan; ditolak permanen → Snackbar dengan tombol **Pengaturan** (`ACTION_APPLICATION_DETAILS_SETTINGS`). `CameraFragment` mengecek ulang izin setiap `STARTED`; kamera gagal dibind/tidak ada → pesan di layar (tidak crash).
  - **Dihapus (jalur T1.5):** `TakePicture`, `prepareCamera`, `onCameraResult`, event `LaunchCamera`/`CameraFileFailed`, key `pending_camera_uri`.
  - Manifest: `uses-permission CAMERA` + `uses-feature android.hardware.camera required="false"`.
- File diubah: `gradle/libs.versions.toml`, `app/build.gradle.kts`, `AndroidManifest.xml`, baru `ui/camera/CameraFragment.kt`, `res/layout/fragment_camera.xml`, `res/navigation/nav_graph.xml`, `ui/ImageSourceLauncher.kt`, `ui/SessionViewModel.kt`, `res/values/strings.xml`, `SessionViewModelTest.kt`; dokumen `00-overview` §3 (F02) & §5, `03-integrasi` §2 & §7.
- Di luar daftar "File" (alasan teknis): `ui/home/HomeFragment.kt` dan `ui/manage/ManageFragment.kt` (konstruktor `ImageSourceLauncher` kini menerima view Snackbar; cabang event kamera lama dihapus); baru `res/drawable/ic_camera.xml` (ikon rana). `TempFileManager.kt` **tidak perlu diubah** (`createCameraFile` dipakai apa adanya). `DECISIONS.md` D27 sudah ada, tidak diubah.
- Uji manual (emulator API 37, kamera virtual):
  - Izin ditolak sekali → Snackbar "Izin kamera ditolak…" ✅; ditolak lagi ("jangan tanya lagi") → Snackbar "Izin kamera diblokir…" + tombol **Pengaturan** ✅ (ketukan tombolnya tidak sempat diuji — Snackbar sudah hilang).
  - Beruntun dari Beranda: 5 jepretan → penanda 1…5, kamera tetap terbuka, 5 file ~200 KB di `cache/camera` ✅. Rotasi layar (lanskap) di kamera → "5 foto" tetap ✅.
  - Process death (Home → `run-as kill` → buka dari launcher) dengan 3 foto → kembali ke Kamera "3 foto" ✅; 1 jepretan lagi → **Selesai** → Kelola "4 gambar" berurutan, thumbnail tegak (tidak salah putar) ✅.
  - Dari Kelola: Tambah → Kamera → 1 jepretan → Back → Kelola "5 gambar" ✅. Buffer `logcat -b crash` kosong ✅.
  - **Belum diuji:** perangkat nyata (orientasi EXIF saat perangkat benar-benar diputar; di emulator rotasi dipaksa lewat `user_rotation` sehingga sensor virtual tetap potret), perangkat tanpa kamera, tombol Pengaturan.
  - Catatan uji: `am start -n` saat aplikasi sudah dipulihkan membuat MainActivity **kedua** di task yang sama; ViewModel baru instance itu (sesi kosong) membersihkan `cache/camera`, sehingga foto instance di bawahnya hilang. Bukan jalur normal (launcher memakai task yang ada) dan sudah ada sejak T5.6/T6.2 → dicatat di Usulan.
  - Pengaturan emulator dikembalikan: auto-rotate 1, izin kamera diberikan.

### T8.4 — Kelola: ketuk foto → pratinjau dengan hapus & geser — ✅ 2026-12-06
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL. `testDebugUnitTest` ✅ BUILD SUCCESSFUL; 342 test, 0 gagal, 0 dilewati (+8: `ImageListOpsTest.indexAfterRemove` ×5, `SessionViewModelTest` ×3).
- Yang dikerjakan:
  - **Layar baru** `ui/viewer/ImageViewerFragment` + `ViewerPageAdapter` (`RecyclerView` horizontal + `PagerSnapHelper`, satu halaman per gambar, Coil decode ukuran layar + `RotateTransformation`), layout `fragment_image_viewer` & `item_viewer_page`, menu `menu_viewer` (ikon hapus), destinasi `imageViewerFragment` + aksi `action_manage_to_viewer` di `nav_graph`. Judul "Gambar n dari N" mengikuti halaman yang tampil. Gambar tidak valid menampilkan "Tidak bisa dibaca".
  - **Hapus:** `session.removeImage` → foto berikutnya (sebelumnya jika yang terakhir) lewat `ImageListOps.indexAfterRemove`; Snackbar **Urungkan** di penampil, dan Urungkan menampilkan lagi foto itu. Jika foto terakhir: penampil berhenti mengambil event lalu menutup, sehingga event `ImageRemoved` tetap di buffer dan Snackbar muncul di Kelola.
  - **Tahan rotasi/process death:** id + indeks foto yang tampil disimpan di `onSaveInstanceState`; jika id hilang, dipakai indeks lama (dijepit).
  - **Catatan T8.1 (berkas foto draft):** `SessionViewModel.finalizeRemoval()` kini tidak menghapus foto kamera yang masih tercantum di draft tersimpan (`draftRepository.load()`), jadi draft tidak menyebut foto yang hilang. Berlaku untuk hapus dari Kelola maupun penampil. Foto yatim di `filesDir/draft/photos/` dibersihkan saat draft diganti (`deleteDraftPhotosExcept`) atau dibuang (`discardProject`).
  - **Dihapus:** `dialog_image_viewer.xml`, `viewer_min_height`, string `action_close`, kode dialog di `ManageFragment`.
- File diubah: baru `ui/viewer/ImageViewerFragment.kt`, `ui/viewer/ViewerPageAdapter.kt`, `res/layout/fragment_image_viewer.xml`, `res/layout/item_viewer_page.xml`, `res/menu/menu_viewer.xml`; ubah `res/navigation/nav_graph.xml`, `ui/manage/ManageFragment.kt`, `domain/model/ImageListOps.kt`, `ui/SessionViewModel.kt`, `res/values/strings.xml`, `res/values/dimens.xml`, `ImageListOpsTest.kt`, `SessionViewModelTest.kt`; `ui/manage/ImageAdapter.kt` (hanya komentar KDoc); `docs/spec/04-ui.md` §3 Kelola. Hapus `res/layout/dialog_image_viewer.xml`.
- Uji manual: dijalankan sendiri oleh pengguna (2026-12-06) dengan sesi berisi beberapa foto; berhasil tanpa masalah (dikonfirmasi pengguna). Skenario yang direncanakan: geser 3+ foto, hapus di posisi pertama/tengah/terakhir/satu-satunya + Urungkan, rotasi layar di penampil, gambar tidak valid, process death di penampil, hapus foto dari sesi draft. Hasil per skenario tidak dirinci pengguna.

### T8.3 — Kelola: tampilan Grid/List menggantikan Urutkan — ✅ 2026-12-06
- Build: `assembleDebug` ✅ dan `testDebugUnitTest` ✅ BUILD SUCCESSFUL (satu eksekusi gabungan).
- Yang dikerjakan: menu Urutkan, `SortImagesUseCase`, `SortOrder`, `SessionViewModel.sort`, `ic_sort`, dan string urutkan dihapus. Ditambah `ViewMode { GRID, LIST }` + `SessionViewModel.viewMode`/`toggleViewMode()` (disimpan di `SavedStateHandle`, kunci `session_view_mode`). `ImageAdapter` punya dua tipe tampilan (`item_image` / `item_image_list`, id view sama, satu `ViewHolder` berbasis `findViewById`). `ManageFragment.applyViewMode` mengganti LayoutManager (Grid/Linear), mempertahankan item pertama yang terlihat, dan memperbarui ikon menu (menunjukkan mode tujuan). `ImageDragCallback` tidak diubah (sudah 4 arah, jalan di List).
- Test: `SessionViewModelTest` — toggle, bertahan setelah recreate, nilai tersimpan tak dikenal → GRID. `SortImagesUseCaseTest` dihapus dan 2 test `sort_*` diganti.
- File: `ui/SessionViewModel.kt`, `ui/manage/ManageFragment.kt`, `ui/manage/ImageAdapter.kt`, `res/menu/menu_manage.xml`, `res/layout/item_image_list.xml` (baru), `res/drawable/ic_view_grid.xml` & `ic_view_list.xml` (baru), `res/values/strings.xml`, `dimens.xml`, `SessionViewModelTest.kt`; spesifikasi `00-overview`, `01-architecture`, `04-ui`, `05-testing`.
- Catatan: uji manual di emulator **belum dijalankan** (butuh impor foto lewat picker); toggle, seret di List, dan rotasi hanya tertutup build + unit test.

### T8.1 — Beranda: "Draft (jumlah foto)" — ✅ 2026-12-06
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL
- Test: `testDebugUnitTest` ✅ BUILD SUCCESSFUL; 349 test, 0 gagal (+6 di `SessionViewModelTest`: `draftCount` mengikuti simpan/buang + notice, `openDraft` memuat gambar/rotasi/pengaturan & event, gambar tak terbaca ditandai tidak valid, `openDraft` tanpa draft atau saat sesi berjalan tidak melakukan apa-apa, `discardProject` pada sesi dari draft menghapus draft + foto (tanda bertahan setelah recreate), `discardProject` setelah simpan ulang tidak menyentuh draft baru).
- Yang dikerjakan:
  - **`SessionViewModel`:** `draftCount` (dimuat saat init, diperbarui saat simpan/buka/buang), `openDraft()` (muat draft → sesi, cek ulang URI seperti T6.2, tandai `session_from_draft` di `SavedStateHandle`, event `DraftOpened`), `discardProject()` kini menghapus draft + foto draft jika sesi berasal dari draft (tanda dihapus oleh `startNew`), `draftSavedNotice` + `onDraftSavedNoticeShown()`.
  - **UI:** `HomeFragment` — tombol "Draft (n foto)" (sesi berjalan didahulukan, jika tidak draft tersimpan), `DraftOpened` → Kelola, Snackbar "Draft disimpan" (permintaan pengguna, di luar teks task). `ManageFragment`: cabang `DraftOpened` (when harus lengkap). `strings.xml`: `action_continue_session` diganti `action_draft`, tambah `draft_saved`.
- Uji manual (emulator API 37, kamera emulator): foto kamera → Kelola → Back → **Simpan draft** → Beranda menampilkan Snackbar "Draft disimpan" + "Draft (1 foto)"; foto tersalin ke `files/draft/photos/` ✅ → `am force-stop` → buka lagi → tombol "Draft (1 foto)" → Kelola dengan 1 foto kamera ✅. Back → **Ya (hapus)** → `draft.json` dan foto draft terhapus, tombol Draft hilang ✅. `logcat -b crash` tanpa entri aplikasi.
- Catatan: menghapus (ikon hapus) foto draft dari sesi yang dibuka dari draft ikut menghapus berkasnya, sehingga draft tersimpan masih menyebut foto itu; saat dibuka lagi ia ditandai tidak valid (tidak crash). Tidak diubah karena di luar task.
- File diubah: `ui/SessionViewModel.kt`, `ui/home/HomeFragment.kt`, `ui/manage/ManageFragment.kt` (cabang `when`, alasan teknis), `res/values/strings.xml`, `test/.../SessionViewModelTest.kt`, `docs/spec/04-ui.md` (Beranda). `fragment_home.xml` tidak perlu diubah (tombol sudah ada).
- Belum diuji manual: process death saat Kelola terbuka dari draft (tanda `session_from_draft` hanya diuji unit).

### T8.2 — Kelola: dialog "Tinggalkan dan buang proyek?" + simpan draft — ✅ 2026-12-06
- Tag `M6` dibuat di `a589434` (T6.3) sebelum task ini.
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL
- Test: `testDebugUnitTest` ✅ BUILD SUCCESSFUL; 343 test, 0 gagal (+23). `DraftCodecTest` (+9: round-trip semua field/jenis ukuran/pengaturan, `NaN`, karakter khusus, field tak dikenal diabaikan, versi asing → `null`, data rusak/terpotong → `null`), `DraftRepositoryImplTest` (+7: simpan/baca dari instance baru, ganti draft tanpa sisa `.tmp`, gagal tulis menjaga draft lama, folder tak bisa dibuat, file rusak → tanpa draft, `clear`), `SessionViewModelTest` (+7: `saveDraft` urutan/rotasi/pengaturan lalu sesi kosong, foto kamera disalin & selamat dari pembersihan cache, gagal tulis → sesi utuh + salinan dihapus + bisa coba lagi, gagal salin → draft lama utuh, foto draft lama yang tak dipakai dihapus, gambar tidak valid dilewati & tanpa gambar valid tidak melakukan apa-apa, `discardProject` mengosongkan sesi tetapi tidak menyentuh draft tersimpan).
- Yang dibuat:
  - **Domain:** `Draft` (gambar + `PdfSettings`), `DraftRepository` (`load`/`save`/`clear`; + `NoDraftRepository` sebagai nilai bawaan agar konstruktor `SessionViewModel` lama tetap valid), `DraftCodec` — JSON berversi (`version` = 1) **buatan sendiri** karena domain tidak boleh memakai `org.json` dan dependency baru dilarang; field tak dikenal diabaikan (siap untuk crop T8.8); versi lebih tinggi, field wajib hilang, atau teks rusak → `null`, tidak crash. Float non-hingga (`NaN` dari input ukuran kustom yang belum selesai diketik) ditulis sebagai string.
  - **Data:** `DraftRepositoryImpl` (`filesDir/draft/draft.json`, tulis ke `.tmp` lalu rename atomik, fallback non-atomik); `TempFileManager` + `TempFileRepository`: `copyToDraft(uri)` (salin foto dari `cache/camera/` ke `filesDir/draft/photos/`; foto yang sudah di draft dikembalikan apa adanya) dan `deleteDraftPhotosExcept(keep)`; URI draft `…/draft_photos/<nama>` lewat entri baru `files-path` di `file_paths.xml`. `deleteFile`/`fileSize` kini mengenali kedua folder, sehingga menghapus gambar dari sesi tetap menghapus berkasnya. `clearAll()` hanya membersihkan cache, **tidak** menyentuh foto draft.
  - **`SessionViewModel`:** `saveDraft()` (hanya gambar valid; salin foto kamera → tulis draft → hapus foto draft lama yang tak terpakai → `startNew()` → event `DraftSaved`; gagal di tahap mana pun → sesi tidak berubah, salinan baru dihapus, event `DraftSaveFailed`) dan `discardProject()` (= `startNew()`). Dua event baru di `SessionEvent`.
  - **UI:** `ManageFragment` — `OnBackPressedCallback` aktif selama sesi berisi gambar → dialog tiga tombol **Ya (hapus)** / **Tidak (tetap di sini)** / **Simpan draft** (nonaktif tanpa gambar valid). Dialog tahan rotasi & process death (flag `leave_dialog_open`, pola T6.2). `DraftSaved`/Ya → `popBackStack(homeFragment)`; `DraftSaveFailed` → Snackbar "Draft gagal disimpan. Coba lagi.". `MainActivity.onSupportNavigateUp`: di Kelola, Up diarahkan ke `onBackPressedDispatcher` agar lewat dialog yang sama. `HomeFragment`: dua event baru diabaikan (hanya muncul di Kelola).
- Uji manual (emulator API 37, 2 gambar galeri: 1 tak terbaca + 1 valid):
  - Back sistem di Kelola → dialog dengan 3 tombol ✅. Dialog **bertahan saat rotasi potret↔lanskap** ✅ (dicoba 2 arah; lihat catatan).
  - **Tidak** → dialog tutup, tetap di Kelola dengan 2 gambar ✅.
  - **Simpan draft** → kembali ke Beranda (sesi kosong) ✅. `files/draft/` hanya berisi `draft.json` (534 B, tanpa `.tmp`): `version` 1, 1 gambar saja (yang tak terbaca dilewati), `exifRotation` 90, `settings` ikut. **Berkas tetap ada setelah `am force-stop`** ✅.
  - **Ya (hapus)** → Beranda, sesi kosong ✅; draft yang tersimpan **tidak ikut terhapus** ✅ (sengaja, lihat keputusan).
  - `logcat -b crash` tanpa entri aplikasi.
  - **Belum diuji manual:** (1) *memuat* draft kembali ke sesi setelah aplikasi dibuka — tombol "Draft (n foto)" baru ada di T8.1; yang terbukti sekarang: berkas bertahan setelah proses dimatikan, dan `load()` dari instance baru sudah ditest otomatis (`DraftRepositoryImplTest`); (2) foto **kamera** dalam draft (emulator tidak dipakai untuk kamera; jalur salin/hapus diuji unit lewat fake, bukan `TempFileManager` asli); (3) process death saat dialog terbuka (rotasi sudah; mekanismenya flag `onSaveInstanceState` yang sama dengan T6.2).
  - **Catatan:** pada rotasi pertama (potret→lanskap) dialog sempat tidak muncul lagi sekali; dua percobaan berikutnya (kedua arah) normal dan tidak berhasil direproduksi lagi. Kemungkinan terkait waktu tap/screenshot pada pengujian itu, tetapi tidak terbukti. Perlu dicek ulang di T7.1.
- **Keputusan (disetujui pengguna 2026-12-06, termasuk usul di butir 1: draft ikut dihapus jika sesi yang dibuka dari draft dibuang dengan "Ya" — dikerjakan di T8.1):**
  1. **Ya (hapus) tidak menghapus draft tersimpan.** Alasan: pengguna bisa punya draft A lalu memulai proyek B; "Ya" untuk B tidak boleh memusnahkan A. **T8.1 harus memutuskan** apa yang terjadi jika sesi dibuka *dari* draft lalu dibuang (usul: `openDraft()` menandai sesi berasal dari draft, dan `discardProject()` lalu menghapus draft + foto-nya).
  2. **Gambar tidak valid tidak ikut disimpan** ke draft (di PDF juga dilewati).
  3. Tidak ada pesan "Draft disimpan" di Beranda sekarang (Snackbar milik Kelola hilang saat pindah layar); umpan baliknya adalah tombol "Draft (n foto)" dari T8.1.
- File diubah (daftar "File"): baru `domain/repository/DraftRepository.kt`, `domain/model/DraftCodec.kt`, `data/repository/DraftRepositoryImpl.kt`; ubah `data/storage/TempFileManager.kt`, `ui/manage/ManageFragment.kt`, `ui/SessionViewModel.kt`, `di/AppContainer.kt`, `di/ViewModelFactory.kt`, `res/values/strings.xml` (`leave_*`, `draft_save_failed`).
- File di luar daftar "File" (alasan teknis): `domain/model/Draft.kt` (model data draft, dipakai codec & repository); `domain/repository/TempFileRepository.kt` (kontrak `copyToDraft`/`deleteDraftPhotosExcept`); `res/xml/file_paths.xml` (URI FileProvider untuk foto draft); `MainActivity.kt` (Up lewat dialog, sudah disebut di M8); `ui/home/HomeFragment.kt` (`when` event harus lengkap); test: `ExportViewModelTest`, `SettingsPreviewTest`, `SettingsViewModelTest` (fake `TempFileRepository` mengimplementasikan 2 method baru).
- Dokumen diperbarui: `spec/04-ui.md` §2, `spec/00-overview.md` §3 (F23, ruang lingkup) & §4 (Database), `spec/03-android-integration.md` §8 (baris Draft) & §9 (`filesDir/draft/photos/`). D29 di `DECISIONS.md` sudah memuat keputusannya.

### T6.3 — Dark mode & konsistensi visual — ✅ 2026-12-06
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL
- Test: `testDebugUnitTest` ✅ BUILD SUCCESSFUL; 320 test, 0 gagal (tidak ada test baru; task ini UI/resource saja).
- Yang dikerjakan:
  - **Style bersama (`values/styles.xml`, baru):** `Widget.JpgToPdf.SectionTitle` (judul grup opsi), `SupportingText` (teks penjelas/loading/placeholder), `WarningText` (baris peringatan + ikon), `BottomButton` (tombol utama di bawah layar: Lanjut, Lanjut ke Ekspor, Buat PDF), `PageNavButton` (‹ ›). Warna hanya dari atribut tema, jadi terang/gelap & Dynamic Color ikut. Layout Beranda, Kelola, Pengaturan, Ekspor memakai style ini menggantikan atribut yang diulang.
  - **Pratinjau (spec 04 §4):** halaman putih di atas area abu-abu (`colorSurfaceContainerHighest`) dengan bayangan tipis (`preview_page_elevation`), sehingga tepi halaman tetap terlihat di mode gelap. `ImageView` kini `wrap_content` di dalam `frame_preview_page`; ukuran render diambil dari frame (`SettingsFragment.setUpPreview`). Dimens baru: `preview_area_padding`, `preview_page_elevation`, `preview_nav_text_size`.
  - **Pengaturan lanskap (langkah 5):** `layout-land/fragment_settings.xml` — pratinjau + navigasi halaman di kiri (2/5), opsi (scroll) + Lanjut ke Ekspor di kanan (3/5). Opsi dipindah ke `layout/content_settings_options.xml` (di-`include` dengan id `options`) agar potret & lanskap memakai kontrol yang sama tanpa duplikasi; id view sama. `SettingsFragment` mengakses kontrol opsi lewat `binding.options`.
  - **Cek hardcode (langkah 4):** grep `layout*/` untuk `text/hint/contentDescription` literal, warna `#RRGGBB`, dan `textSize` angka → tidak ada.
- Uji visual (emulator API 37, Dynamic Color aktif; `cmd uimode night yes/no`, rotasi lewat `user_rotation`). 3 gambar galeri (1 `truncated.jpg`, 1 `broken.jpg` sisa uji T2.6, 1 normal):
  - **Beranda** terang ✅ / gelap ✅ (termasuk tombol "Lanjutkan (3 gambar)").
  - **Kelola** terang ✅ / gelap ✅: nomor, tombol hapus/putar, penanda "Tidak bisa dibaca", baris peringatan, FAB, Lanjut — kontras cukup di kedua mode.
  - **Pengaturan** terang ✅ / gelap ✅: halaman pratinjau tetap putih di mode gelap (margin Normal sementara agar tepi putih terlihat; dikembalikan ke Tanpa). Halaman 1 tampak hitam di kedua mode karena isi `truncated.jpg` (bagian yang tidak terdekode), bukan tema — engine sudah mengisi putih untuk alpha (`PdfGenerator`, `PdfPreviewRenderer`).
  - **Pengaturan lanskap** gelap ✅ / terang ✅: pratinjau & opsi berdampingan, opsi bisa di-scroll, Lanjut ke Ekspor tetap di bawah kolom kanan; halaman pratinjau, margin, dan posisi scroll tetap setelah rotasi bolak-balik. Fokus field margin Kustom di lanskap → keyboard memakai mode layar penuh (extract mode) bawaan sistem, nilai tetap terlihat.
  - **Ekspor** terang ✅ / gelap ✅: Idle dan kartu hasil "PDF siap" (2 halaman, 2 file, 54 kB); kartu hasil tetap setelah ganti tema.
  - `logcat -b crash` tanpa entri aplikasi. Emulator dikembalikan ke mode terang + rotasi otomatis.
  - **Belum diuji: palet statis fallback API 26–30** (tanpa Dynamic Color; tertunda sejak T0.2). Emulator yang tersedia hanya API 37. **Dimasukkan ke T7.1** (uji di emulator API ≤ 30, terang & gelap).
- File diubah (daftar "File": `res/values*/`, layout): `res/values/styles.xml` (baru), `res/values/dimens.xml`, `res/layout/fragment_home.xml`, `res/layout/fragment_manage.xml`, `res/layout/fragment_settings.xml`, `res/layout/content_settings_options.xml` (baru), `res/layout-land/fragment_settings.xml` (baru), `res/layout/fragment_export.xml`.
- File diubah di luar daftar "File" (alasan teknis): `ui/settings/SettingsFragment.kt` — kontrol opsi kini di layout `include` (`binding.options.*`), dan ukuran pratinjau diukur dari `frame_preview_page` karena `ImageView` sekarang `wrap_content`. Tanpa perubahan logika.

### T6.2 — Pemulihan process death — ✅ 2026-12-06
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL
- Test: `testDebugUnitTest` ✅ BUILD SUCCESSFUL; 320 test, 0 gagal (+7). `LoadImagesUseCaseTest` (+2): `findUnreadable_returnsIdsOfValidItemsThatCannotBeRead` (URI sama dicek sekali), `findUnreadable_skipsItemsAlreadyInvalid`. `SessionViewModelTest` (+5): `restore_marksUnreadableImagesInvalid_andReportsCount` (loading selama cek, tanda ikut tersimpan untuk process death berikutnya), `restore_keepsChangesMadeWhileChecking` (urutan/hapus saat cek tetap; hanya yang masih di daftar dihitung), `restore_resultArrivingAfterStartNew_isDropped`, `restore_importDuringCheck_stillEmitsImportFinished`, `freshSession_doesNotCheckReadability`. `images_surviveRecreationThroughSavedStateHandle` kini menunggu cek selesai sebelum memeriksa `isLoading`.
- Yang sudah ada sebelum task ini (diverifikasi, tidak diubah): gambar/urutan/rotasi/pengaturan/mode/kualitas di `SavedStateHandle` `SessionViewModel`; nama file Ekspor di `SavedStateHandle` `ExportViewModel`; fase ekspor hanya di memori, jadi setelah process death layar Ekspor mulai dari **Buat PDF** (langkah 3 terpenuhi tanpa perubahan kode; sisa file parsial di `cache/export/` dikosongkan sebelum ekspor berikutnya atau saat Mulai Baru, spec 03 §9).
- Yang ditambahkan:
  - **Cek ulang URI setelah pulih (spec 03 §8):** jika `SessionViewModel` dibuat dengan gambar valid dari `SavedStateHandle`, setiap URI dibuka ulang (`ImageMetadataReader.canRead`, di IO). Yang gagal (izin baca hilang / file terhapus) → `isValid = false` (dicocokkan per id, perubahan selama cek tetap) dan disimpan lagi ke `SavedStateHandle`. Selama cek, sesi berstatus loading (Lanjut di Kelola menunggu); dihitung sebagai load sehingga `ImportFinished` dari impor yang tumpang-tindih tetap terkirim. Hasil cek dibuang jika Mulai Baru ditekan sebelum selesai.
  - **Pesan:** `SessionViewModel.unreadableAfterRestore` (StateFlow jumlah gambar) → layar yang terlihat (Beranda, Kelola, Pengaturan, atau Ekspor) menampilkan Snackbar "Sesi dipulihkan. N gambar tidak bisa dibuka lagi dan akan dilewati." sekali, lalu `onRestoreNoticeShown()`. State (bukan event Channel), karena event sesi hanya dikumpulkan Beranda/Kelola dan pesan harus muncul di layar mana pun proses dipulihkan. Info permanen "N gambar tidak bisa dibaca…" di Kelola tetap ada.
  - **Dialog Mulai Baru tahan rotasi & process death (usulan T5.6):** flag `start_new_dialog_open` di `onSaveInstanceState` `ExportFragment`, dibuka lagi di `onViewCreated` (pola sama dengan viewer di Kelola). Flag dihapus lewat `OnDismissListener` (tombol, back, tap di luar); dismiss di `onDestroyView` melepas listener dulu sehingga flag tetap ada.
  - **Dialog lihat gambar (Kelola):** sudah tahan rotasi sejak T2.6; kini juga terverifikasi pulih setelah process death. Tidak diubah.
- Uji manual (emulator API 37). Process death disimulasikan: Home → `adb shell am kill com.kn.jpgtopdf` (pid hilang) → buka task lagi (`am start -n`, "task brought to front"). "Don't keep activities" tidak dipakai karena `am kill` sekaligus menguji ViewModel baru + proses baru; recreate Activity biasa sudah tercakup rotasi.
  - **Kelola:** impor 3 gambar (1 salinan sementara `pd_delete.png`), putar gambar 2, buka viewer gambar 3 → process death + file `pd_delete.png` dihapus saat proses mati → pulih: viewer "Gambar 3" terbuka lagi ✅, gambar 1 "Tidak bisa dibaca" + "1 gambar tidak bisa dibaca dan akan dilewati" ✅, rotasi gambar 2 tetap ✅, Lanjut aktif ✅. Snackbar tidak tertangkap di screenshot karena tertutup viewer.
  - **Ekspor:** tambah gambar ke-4 (`pd_delete2.png`), Pengaturan → Potret, Ekspor ZIP/Seimbang → Buat PDF (3 halaman) → Mulai Baru → dialog → **rotasi ke lanskap: dialog tetap** ✅ → potret → process death + `pd_delete2.png` dihapus → pulih: dialog Mulai Baru terbuka lagi ✅, Snackbar "Sesi dipulihkan. 1 gambar tidak bisa dibuka lagi dan akan dilewati." ✅, ZIP/Seimbang/nama `…081605` tetap ✅, kartu hasil hilang & tombol **Buat PDF** (bukan progres) ✅ → Batal → Buat PDF → 2 halaman (2 gambar tidak valid dilewati) ✅.
  - **Pengaturan** (Up): Potret, 4/halaman, Lebar tetap; pratinjau "Halaman 1 dari 1" ✅. **Kelola** (Up): "4 gambar", "2 gambar tidak bisa dibaca dan akan dilewati" ✅.
  - `logcat -b crash` tanpa entri aplikasi. File uji `pd_delete*.png` sudah terhapus (bagian dari uji); rotasi emulator dikembalikan ke otomatis.
  - **Belum diuji manual:** process death saat foto kamera tertunda (jalur `KEY_PENDING_CAMERA_URI` sudah ada sejak T1.5) dan izin baca yang dicabut tanpa file dihapus (photo picker & SAF memberi izin persisten di emulator ini, jadi tidak bisa dipicu; jalurnya sama — `openInputStream` gagal → tidak valid).
- File diubah (daftar "File"): `ui/SessionViewModel.kt` (`recheckRestoredImages`, `unreadableAfterRestore`, `onRestoreNoticeShown`, `finishLoad` dipakai bersama impor & cek), `data/repository/ImageRepositoryImpl.kt` (`findUnreadable`), Fragment terkait: `ui/export/ExportFragment.kt` (dialog tahan rotasi + Snackbar), `ui/manage/ManageFragment.kt`, `ui/home/HomeFragment.kt`, `ui/settings/SettingsFragment.kt` (Snackbar pemulihan).
- File diubah di luar daftar "File" (alasan teknis):
  - `domain/repository/ImageRepository.kt`: kontrak `findUnreadable(uris)` (repository diakses lewat interface domain).
  - `domain/usecase/LoadImagesUseCase.kt`: `findUnreadable(items)` — memilih item valid & memetakan URI → id (business logic tidak di ViewModel; tanpa use case baru).
  - `data/image/ImageMetadataReader.kt`: `canRead(uri)`.
  - `res/values/strings.xml`: `restore_unreadable`.
  - Test: `LoadImagesUseCaseTest.kt`, `SessionViewModelTest.kt`, dan fake `ImageRepository` di `ExportViewModelTest`, `SettingsPreviewTest`, `SettingsViewModelTest` (method baru di interface).

### T6.1 — Empty/loading/error state — ✅ 2026-12-06
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL
- Test: `testDebugUnitTest` ✅ BUILD SUCCESSFUL; 313 test, 0 gagal (tidak ada test baru; task ini UI saja).
- Audit keempat layar terhadap `spec/04-ui.md` §1/§3. Sudah ada sebelumnya: empty state Beranda & Kelola, penanda tidak valid + info, pratinjau loading/error/placeholder, progres/hasil/dibatalkan/gagal di Ekspor, opsi & tombol nonaktif saat membuat/menyimpan. Celah yang diperbaiki:
  - **Beranda loading:** sebelumnya hanya spinner (teks hanya di `contentDescription`). Kini teks "Membaca gambar…" tampil di bawah spinner (live region).
  - **Kelola loading saat daftar kosong:** sebelumnya hanya bar tipis di atas layar kosong. Kini teks "Membaca gambar…" di tengah.
  - **Kelola: Lanjut nonaktif saat impor berjalan**, agar Pengaturan/Ekspor tidak dibuka dengan daftar yang belum lengkap.
  - **Ekspor: Bagikan nonaktif saat menyimpan** (Simpan sudah nonaktif).
  - **Pesan error:** `OUT_OF_MEMORY` di Ekspor kini menyebut nama gambar jika diketahui; pengaturan tidak valid saat Buat PDF kini `ExportError.INVALID_SETTINGS` → "Pengaturan PDF tidak valid. Kembali ke Pengaturan PDF…" (sebelumnya `UNKNOWN` + detail teks "Invalid settings" → "PDF gagal dibuat. Coba lagi.", padahal mencoba lagi tidak membantu); `WRITE_FAILED` di pratinjau kini punya pesan sendiri (ruang penyimpanan), sebelumnya pesan generik.
- Uji manual (emulator API 37):
  - Beranda kosong ✅ → Impor 3 gambar galeri → tertangkap state loading: Impor/Ambil Foto nonaktif + "Membaca gambar…" ✅ → otomatis ke Kelola.
  - Kelola: 1 gambar tidak valid → penanda + "1 gambar tidak bisa dibaca dan akan dilewati" ✅; sisakan hanya gambar tidak valid → Lanjut nonaktif ✅; hapus semua → empty state "Belum ada gambar" + Tambah Gambar, FAB tersembunyi ✅.
  - Tambah 2 gambar dari empty state → impor terlalu cepat sehingga teks loading Kelola tidak sempat tertangkap di screenshot (logika sama dengan Beranda: `isEmpty && isLoading`).
  - Pengaturan: pratinjau sukses "Halaman 1 dari 1" ✅ (loading/error pratinjau sudah diuji di T4.3).
  - Ekspor: Idle ✅ → Buat PDF → progres "Halaman 0 dari 2", semua opsi + Mulai Baru nonaktif ✅ → kartu hasil (2 halaman, 1 file, 123 kB) ✅ → ganti kualitas → Buat PDF → Batal → "Pembuatan PDF dibatalkan." ✅.
  - `logcat -b crash` tanpa entri aplikasi.
  - Tidak bisa dipicu manual di emulator: error engine (gambar rusak saat ekspor, OOM, gagal tulis) dan `INVALID_SETTINGS` (Lanjut ke Ekspor sudah nonaktif jika pengaturan tidak valid). Pemetaan pesannya langsung di `ExportFragment.failureText` / `SettingsFragment.previewErrorText`.
- File diubah (daftar "File"): `res/layout/fragment_home.xml`, `res/layout/fragment_manage.xml`, `ui/home/HomeFragment.kt`, `ui/manage/ManageFragment.kt`, `ui/export/ExportFragment.kt`, `ui/settings/SettingsFragment.kt`, `res/values/strings.xml` (`home_loading` → `loading_images`; baru: `preview_error_write`, `export_error_memory_image`, `export_error_settings`).
- File diubah di luar daftar "File" (alasan teknis):
  - `domain/model/ExportResult.kt`: `ExportError.INVALID_SETTINGS` agar pesan bisa dipilih per jenis error, bukan dari teks `detail`.
  - `ui/export/ExportViewModel.kt`: memakai `INVALID_SETTINGS` (satu baris).

### T5.6 — Mulai Baru & bersihkan cache — ✅ 2026-12-06
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL
- Test: `testDebugUnitTest` ✅ BUILD SUCCESSFUL; 313 test, 0 gagal (+6). `SessionViewModelTest`: `freshSession_clearsLeftoverTempFiles`, `restoredSession_keepsTempFiles`, `startNew_emptiesImages_keepsSettings_andClearsTempFiles`, `startNew_dropsImportStillRunning`, `startNew_discardsPendingUndoAndCameraCapture`, `cameraFileCreatedAfterCleanup_isKept`.
- Uji manual (emulator API 37):
  - Ada sisa `export/*.zip` + `preview/preview.pdf` dari sesi lama → force-stop → buka aplikasi → `cache/camera`, `export`, `preview` kosong ✅ (pembersihan saat dibuka tanpa sesi).
  - Impor 2 gambar → Pengaturan (pratinjau dibuat) → Ekspor ZIP → `export/…zip` + `preview/preview.pdf` ada → **Mulai Baru** → dialog "Mulai sesi baru?" → **Mulai Baru** → kembali ke Beranda tanpa tombol Up dan tanpa "Lanjutkan"; `run-as … ls -R cache` → ketiga folder **kosong** ✅.
  - Back di Beranda menutup aplikasi (back stack bersih) ✅. Pengaturan (Lanskap, 4/halaman, Lebar, ZIP, Tinggi) tetap. `logcat -b crash` tanpa entri aplikasi.
  - Foto kamera tidak diuji manual di emulator; `camera/` ikut dibersihkan lewat `clearAll` yang sama (diuji di unit test).
- File diubah (daftar "File"): `ui/export/ExportFragment.kt` (tombol + dialog konfirmasi `MaterialAlertDialogBuilder`, `popBackStack(homeFragment)`, tombol nonaktif saat membuat/menyimpan), `ui/SessionViewModel.kt` (`startNew()`, pembersihan saat init tanpa sesi tersimpan, `sessionGeneration` untuk impor yang masih berjalan, `cleanupJob` agar file kamera baru tidak ikut terhapus), `data/storage/TempFileManager.kt` (`clearAll()`: `camera/`, `preview/`, `export/`).
- File diubah di luar daftar "File" (alasan teknis):
  - `domain/repository/TempFileRepository.kt`: `clearCamera()` (tidak pernah dipakai) diganti `clearAll()` agar ViewModel bisa menghapus ketiga folder lewat kontrak domain.
  - `res/layout/fragment_export.xml`: tombol teks `button_start_new` (`spec/04-ui.md` layar Ekspor).
  - `res/values/strings.xml`: `action_start_new`, `start_new_title`, `start_new_message`.
  - Test: `SessionViewModelTest.kt` (+6 test; 3 test hapus-file kini menaruh file **setelah** VM dibuat, karena VM baru membersihkan cache), fake `TempFileRepository` di `ExportViewModelTest`, `SettingsPreviewTest`, `SettingsViewModelTest` (rename `clearCamera` → `clearAll`).
- **`JpgToPdfApp.kt` tidak diubah.** Di `Application.onCreate` belum diketahui apakah ada sesi yang akan dipulihkan (setelah process death, `SavedStateHandle` baru tersedia saat Activity/ViewModel dibuat), sehingga membersihkan di sana bisa menghapus foto kamera milik sesi yang dipulihkan. Pembersihan dipindah ke `init` `SessionViewModel`: dijalankan hanya jika tidak ada gambar tersimpan dan tidak ada tangkapan kamera tertunda.
- Catatan:
  - Dialog konfirmasi berupa `AlertDialog` biasa: hilang saat rotasi. **Dijadwalkan di T6.2** (lihat "Usulan").

### T5.5 — Bagikan — ✅ 2026-12-06
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL
- Test: `testDebugUnitTest` ✅ BUILD SUCCESSFUL; 307 test, 0 gagal (+5). `ExportViewModelTest`: `share_notAvailableBeforeAResult`, `share_singlePdf_sharesThePdf` (1 path, `application/pdf`), `share_folder_sharesEveryPdfInOrder` (`_001…_003`, `application/pdf`), `share_zip_sharesTheArchive` (`Laporan.zip`, `application/zip`), `share_afterResultDiscardedOrWhileGenerating_isIgnored`.
- Uji manual (emulator API 37, 2 gambar valid + 1 tidak valid, kualitas Tinggi):
  - Mode **folder** → kartu hasil menampilkan **Simpan** dan **Bagikan** → share sheet sistem "Sharing 2 files", `JPG to PDF-…_001.pdf` + 1 file lagi ✅ (`ACTION_SEND_MULTIPLE`; nama terbaca lewat FileProvider = grant URI berfungsi).
  - Mode **ZIP** → share sheet "Sharing 1 file", `JPG to PDF-….zip` ✅ (`ACTION_SEND`). Target yang tersedia: Quick Share, Gmail, Drive, Bluetooth.
  - Gmail dan Quick Share terbuka dari share sheet, tetapi berhenti di layar setup karena emulator **tidak punya akun Google**. Pengiriman sampai ke aplikasi tujuan **belum terverifikasi**.
  - `logcat -b crash` tanpa entri aplikasi; tidak ada `Permission Denial`/`SecurityException` ✅.
- **Keputusan pengguna (2026-12-06):** bukti di atas (share sheet terbuka dengan file yang benar, tanpa error izin) diterima untuk T5.5. Uji berbagi ke **2 aplikasi nyata (mis. WhatsApp dan Drive)** dipindah ke **T7.1** dan dilakukan di HP asli.
- File diubah (daftar "File"): `ui/export/ExportViewModel.kt` (`onShareClicked`, event `Share(filePaths, mimeType)`, `ExportUiState.canShare`), `ui/export/ExportFragment.kt` (`share()`: URI FileProvider, `ACTION_SEND`/`ACTION_SEND_MULTIPLE`, `ClipData` + `FLAG_GRANT_READ_URI_PERMISSION`, `createChooser`), `res/xml/file_paths.xml` (`<cache-path name="export" path="export/">`).
- File diubah di luar daftar "File" (alasan teknis):
  - `res/layout/fragment_export.xml`: tombol `button_share` di kartu hasil (`spec/04-ui.md`, layar Ekspor: "tombol Simpan dan Bagikan").
  - `res/drawable/ic_share.xml`: ikon tombol (Material Symbols "share").
  - `res/values/strings.xml`: `action_share`, `export_share_chooser`, `export_share_no_app`, `export_share_failed`.
  - Test: `ExportViewModelTest.kt` (+5 test).
- Catatan:
  - **Alur:** Bagikan → `ExportViewModel.onShareClicked` → event `Share` (daftar path dari hasil `Done`, MIME `application/zip` untuk mode ZIP, selain itu `application/pdf`) → Fragment membuat Intent.
  - **Grant:** semua URI dimasukkan ke `ClipData` agar izin baca ikut diteruskan lewat chooser ke aplikasi tujuan (termasuk `ACTION_SEND_MULTIPLE`).
  - **Gagal:** path di luar `cache/export/` → Snackbar `export_share_failed`; tidak ada aplikasi → `export_share_no_app`.
  - Bagikan tetap aktif saat menyimpan (hanya membaca file cache).

### T5.4 — Simpan ke folder — ✅ 2026-12-06
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL
- Test: `testDebugUnitTest` ✅ BUILD SUCCESSFUL; 302 test, 0 gagal (+12). `SaveExportUseCaseTest` (+5): `folderFilesFor` mode FOLDER → semua PDF berurutan (pemisah `/` dan `\`); mode lain / 0 file / nama kosong → null; `saveToFolder` menulis semua file dengan progres (0/3, 1/3, 2/3, 3/3); satu file gagal tidak menghentikan yang lain (2 tersimpan, 1 gagal); semua gagal → 0 tersimpan. `ExportViewModelTest` (+7, 1 test lama diganti): Simpan di mode FOLDER → event `OpenFolder`; folder dipilih → semua file disalin + `FolderSaved(3, 0)`; sebagian gagal → `FolderSaved(2, 1)`; semua gagal → `SaveFailed`; progres `SaveProgress` naik per file, opsi & simpan kedua diabaikan selama menyimpan; picker ditutup / hasil dibuang → tidak apa-apa; mode SINGLE_PDF mengabaikan URI folder.
- Uji manual (emulator API 37, 3 gambar valid, mode **Satu PDF per gambar (folder)**, kualitas Tinggi): Buat PDF → kartu hasil "File: 3" dengan tombol **Simpan** → picker folder sistem terbuka → pilih `Documents` → USE THIS FOLDER → ALLOW → Snackbar "3 file berhasil disimpan ke folder." ✅. `/sdcard/Documents/` berisi `JPG to PDF-20261206-071017_001.pdf`, `_002.pdf`, `_003.pdf` (31.717 / 100.238 / 135.444 B); md5 ketiganya sama dengan file di `cache/export/` ✅. `logcat -b crash` tanpa entri aplikasi ✅.
- **Belum diuji manual:** jalur sebagian gagal / semua gagal (sulit dipicu di emulator; dicakup unit test), teks progres "Menyimpan 2 dari 3…" (3 file kecil selesai seketika; dicakup unit test `folder_progressIsShownAndOptionsBlockedWhileSaving`), dan penyedia cloud.
- File diubah (daftar "File"): `data/storage/DocumentSaver.kt` (`createInTree` via `DocumentFile.fromTreeUri(...).createFile`; konstruktor kini menerima `Context`), `data/repository/ExportRepositoryImpl.kt` (`copyToFolder`; logika salin + hapus-jika-gagal dipakai bersama dengan `copyToDocument`), `ui/export/ExportViewModel.kt`, `ui/export/ExportFragment.kt`
- File diubah di luar daftar "File" (alasan teknis):
  - `domain/repository/ExportRepository.kt`: kontrak `copyToFolder` (repository diakses lewat interface domain).
  - `domain/usecase/SaveExportUseCase.kt`: `folderFilesFor` + `saveToFolder` (lanjut saat gagal, hitung gagal) — business logic tidak boleh di ViewModel (aturan 5).
  - `di/AppContainer.kt`: `DocumentSaver(appContext)` karena `DocumentFile.fromTreeUri` butuh `Context`.
  - `res/values/strings.xml`: `export_saving_progress`, `export_folder_saved`, `export_folder_partial`.
  - Test: `ExportFakes.kt` (`copyToFolder` di fake), `SaveExportUseCaseTest.kt`, `ExportViewModelTest.kt` (`save_notAvailableBeforeAResultOrInFolderMode` → `save_notAvailableBeforeAResult`, karena mode FOLDER kini bisa disimpan).
- Catatan:
  - **Alur:** Simpan (mode FOLDER) → event `OpenFolder` → launcher `OpenDocumentTree` → `onFolderChosen(treeUri)` → `SaveExportUseCase.saveToFolder` → per file `ExportRepository.copyToFolder` → `DocumentSaver.createInTree` + `copy`. Akses folder sekali pakai (tanpa `takePersistableUriPermission`).
  - **Nama:** `createFile("application/pdf", "<nama>_001.pdf")` dengan ekstensi; ExternalStorageProvider tidak menggandakan `.pdf`, dan penyedia lain tetap mendapat nama berekstensi. Jika nama sudah ada, penyedia memberi nama unik (mis. `… (1).pdf`).
  - **Gagal:** file yang gagal/terpotong dihapus (best effort), file berikutnya tetap dicoba. Pesan: semua berhasil → "N file berhasil disimpan ke folder."; sebagian → "N file disimpan, M gagal. …"; semua gagal → pesan gagal simpan yang sudah ada.
  - **State:** `ExportUiState.isSaving: Boolean` diganti `saveProgress: SaveProgress?` (`isSaving` kini properti turunan). Tombol menampilkan "Menyimpan X dari N…" saat folder berisi >1 file, "Menyimpan…" untuk satu dokumen.
  - Meninggalkan layar saat menyimpan membatalkan salinan file yang sedang berjalan (dihapus); file yang sudah selesai tetap ada di folder.

### T5.3 — Simpan satu PDF / ZIP — ✅ 2026-12-05
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL
- Test: `testDebugUnitTest` ✅ BUILD SUCCESSFUL; 290 test, 0 gagal (+14). `SaveExportUseCaseTest` (6): dokumen SINGLE_PDF → `application/pdf`, ZIP → `application/zip`, nama = nama file cache (pemisah `/` dan `\`), FOLDER / 0 file / >1 file / nama kosong → null, salin diteruskan ke repository, gagal dilaporkan. `ExportViewModelTest` (+8): Simpan tidak tersedia sebelum hasil & di mode FOLDER; event `CreateDocument` dengan nama & MIME (PDF/ZIP); URI dipilih → salin + `Saved`, hasil tetap ada; gagal → `SaveFailed`; picker ditutup (null) → tidak apa-apa; selama menyimpan opsi, Buat PDF, dan simpan kedua diabaikan; URI datang setelah hasil dibuang → diabaikan.
- Uji manual (emulator API 37, 1 gambar valid + 1 tidak valid): **Satu PDF** → kartu hasil menampilkan tombol **Simpan** → picker sistem terbuka di Downloads dengan nama `JPG to PDF-20261205-140428.pdf` → SAVE → Snackbar "File berhasil disimpan." ✅. File di `Download/` 7.803 B, md5 sama dengan file cache, header `%PDF-1.4`; dibuka dari aplikasi Files → tampil di PDF viewer ✅. **ZIP** → picker hanya mengaktifkan file ZIP, nama `….zip` → tersimpan 3.720 B, md5 sama dengan cache, `unzip -l` berisi `…_001.pdf` ✅; terlihat di aplikasi Files ✅. `logcat -b crash` tanpa entri aplikasi ✅.
- **Belum diuji manual:** jalur gagal simpan (penyedia menolak / izin dicabut) dan rotasi saat menyalin (file uji kecil, selesai seketika); dicakup unit test (`save_failureIsReported`, `save_whileSaving_*`). Penyedia cloud (Drive) tidak ada di emulator.
- File baru: `data/storage/DocumentSaver.kt`, `domain/usecase/SaveExportUseCase.kt`
- File diubah: `domain/repository/ExportRepository.kt` (`copyToDocument`), `data/repository/ExportRepositoryImpl.kt`, `di/AppContainer.kt`, `ui/export/ExportViewModel.kt`, `ui/export/ExportFragment.kt`
- File baru/diubah di luar daftar "File" (alasan teknis):
  - `res/layout/fragment_export.xml`, `res/values/strings.xml`, `res/drawable/ic_save.xml` (baru): tombol **Simpan** di kartu hasil (spec 04 §3) beserta teks "Simpan", "Menyimpan…", pesan berhasil/gagal, dan pesan jika tidak ada picker.
  - `di/ViewModelFactory.kt`: menyuntikkan `SaveExportUseCase` ke `ExportViewModel`.
  - Test: `ExportFakes.kt` (`copyToDocument` di fake), `SaveExportUseCaseTest.kt` (baru), `ExportViewModelTest.kt`.
- Catatan:
  - **Alur:** Simpan → ViewModel mengirim event satu kali `CreateDocument(nama, MIME)` (Channel) → Fragment memanggil launcher `CreateDocument` yang sesuai (dua launcher karena MIME tetap saat registrasi) → URI hasil ke `onSaveTargetChosen` → `SaveExportUseCase` → `ExportRepository.copyToDocument` → `DocumentSaver.copy` (buffer 64 KB, `Dispatchers.IO`, `ensureActive()` per chunk).
  - **Gagal/batal saat menyalin:** dokumen tujuan dihapus (`DocumentsContract.deleteDocument`, best effort) agar tidak tertinggal file kosong/terpotong. Mode buka `"w"` (bukan `"wt"`) karena beberapa penyedia cloud tidak mendukung truncate; dokumen baru dari picker memang kosong.
  - **State:** `ExportUiState.isSaving` menonaktifkan opsi & Buat PDF dan mengubah teks tombol jadi "Menyimpan…"; `canSave` hanya true untuk hasil SINGLE_PDF/ZIP. Mode FOLDER belum punya tombol Simpan (T5.4).
  - Hasil tetap ada setelah disimpan, jadi bisa disimpan lagi/dibagikan.
  - Jika proses mati saat picker terbuka, hasil di ViewModel hilang dan URI yang kembali diabaikan (pemulihan → T6.2).

### T5.2 — Layar Ekspor: buat PDF, progres, batal — ✅ 2026-12-05
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL
- Test: `testDebugUnitTest` ✅ BUILD SUCCESSFUL; 276 test, 0 gagal (+37). `GeneratePdfUseCaseTest` (14): SINGLE (1 file, semua gambar, folder dikosongkan dulu, kualitas → DPI/JPEG, progres per halaman, gagal → tanpa sisa file); tanpa gambar valid (semua mode) → `NO_VALID_IMAGES` tanpa generate; FOLDER (satu file `_001`… per gambar valid, `forceOnePerPage`, progres `0..n`, gagal di gambar ke-2 → file sebelumnya dihapus); ZIP (nama arsip dari `zipFileName`, entri `_001`…, PDF individual dihapus, gagal ZIP → tanpa sisa); batal saat SINGLE dan di antara file FOLDER → `Cancelled` + semua file parsial dihapus; `discard`. `ExportViewModelTest` (23): state awal, mode/kualitas ke sesi, nama otomatis stabil lewat `SavedStateHandle`, nama dibuat dari waktu klik jika tidak diubah / disanitasi jika diketik / kosong → otomatis, tiga mode, kualitas ke engine, tanpa gambar, gagal + coba lagi, progres `Generating(page,total)`, batal → `Cancelled` + cache kosong + bisa buat lagi, klik ganda & ubah opsi saat berjalan diabaikan, ubah mode/kualitas/nama setelah hasil → `Idle` + file dibuang, opsi sama tidak membuang hasil.
- Uji manual (emulator API 37, 3 gambar, pengaturan Lanskap/4 per hal/Lebar): tampilan sesuai spec 04 §3 (radio mode, kualitas + teks bantuan, nama file dengan suffix `.pdf`/`.zip`) ✅. **Satu PDF:** progres "Menyiapkan…", opsi nonaktif saat berjalan, hasil "Halaman 1, File 1, 37 kB"; nama file memakai waktu klik (`...134818`), bukan waktu layar dibuka (`...134809`) ✅. **Ganti mode setelah hasil:** kartu hilang, `cache/export/` kosong ✅. **ZIP:** hanya `.zip` di cache; isi diperiksa: `<nama>_001.pdf`, `_002.pdf`, `_003.pdf`; ukuran 78.739 B = "79 kB" di kartu ✅. **Folder (Tinggi):** 3 file, 267.399 B = "267 kB" ✅. **Batal:** Buat PDF lalu Batal beruntun → "Pembuatan PDF dibatalkan.", `cache/export/` kosong ✅. **Rotasi** dengan hasil tampil: mode, kualitas, nama, kartu hasil tetap ✅. `logcat -b crash` tanpa entri aplikasi ✅. Rotasi emulator dikembalikan ke otomatis.
- **Belum diuji manual:** rotasi *saat* proses berjalan dan batal di tengah proses panjang (gambar uji terlalu kecil, selesai < 1 dtk); dicakup unit test (`cancel_*`, `progress_isShownWhileGenerating`) dan jalur yang sama dengan Batal beruntun di atas. Pembersihan saat keluar layar (VM dibersihkan → job dibatalkan → use case menghapus file) hanya lewat desain/unit test.
- File baru: `ui/export/ExportViewModel.kt`, `domain/usecase/GeneratePdfUseCase.kt`
- File diubah: `ui/export/ExportFragment.kt`, `res/layout/fragment_export.xml`, `res/values/strings.xml`
- File baru/diubah di luar daftar "File" (alasan teknis):
  - `domain/repository/ExportRepository.kt` (baru), `data/repository/ExportRepositoryImpl.kt` (baru), `data/storage/ZipWriter.kt` (baru): spec 01 sudah menyebut ketiganya; dibutuhkan use case untuk mengosongkan `cache/export/`, menghapus file parsial, dan membuat ZIP (`java.util.zip`, tanpa dependency baru). Domain tetap tanpa import Android. `ExportRepository` kelak dipakai simpan/bagikan (T5.3–T5.5).
  - `data/storage/TempFileManager.kt`: tambah `clearExportFiles()`.
  - `di/AppContainer.kt`, `di/ViewModelFactory.kt`: `exportRepository`, initializer `ExportViewModel` (sesi lewat `SESSION_KEY` seperti `SettingsViewModel`).
  - Test baru: `domain/usecase/ExportFakes.kt` (fake `ExportRepository` & `PdfRepository`), `GeneratePdfUseCaseTest`, `ui/export/ExportViewModelTest`.
- Catatan:
  - **Pembatalan (catatan T3.4):** `PdfRepository.generate` tetap meneruskan `CancellationException`. `GeneratePdfUseCase` menangkapnya, menghapus semua file yang sempat dibuat (di `NonCancellable`), lalu mengembalikan `ExportResult.Cancelled`; `ExportViewModel` memetakannya ke `ExportPhase.Cancelled` (teks "Pembuatan PDF dibatalkan."). Jika scope ViewModel sendiri dibatalkan (layar ditinggalkan), `catch` di ViewModel mengisi `Cancelled` lalu melempar ulang.
  - **Nama arsip ZIP** dari `GenerateFileNameUseCase.zipFileName(base)`; entri di dalamnya `fileNames(base, ZIP, n)`.
  - **Alur:** `Idle → Generating(page,total) → Done | Failed | Cancelled`. Total halaman 0 (progres tak tentu, "Menyiapkan…") sampai diketahui; mode terpisah mengetahui total dari awal (`0..n` file). Progres mode terpisah dihitung per file (satu gambar = satu halaman).
  - **Nama file:** field berisi nama otomatis saat layar dibuka (disimpan di `SavedStateHandle` bersama teks ketikan). Jika saat **Buat PDF** teksnya masih sama dengan nama otomatis awal, nama dibuat ulang dari waktu klik (spec 02 §8); jika tidak, `sanitize`. Mode FOLDER menampilkan teks bantuan "Nomor urut (_001, _002, …) ditambahkan otomatis."
  - **Kartu hasil:** `Halaman` (total), `File` (jumlah file di cache; ZIP = 1), `Ukuran` (`Formatter.formatShortFileSize`, jadi "kB"/"MB" mengikuti sistem). Tombol Simpan/Bagikan/Mulai Baru belum ada (T5.3, T5.5, T5.6).
  - **Membuang hasil:** ubah mode/kualitas/nama setelah `Done` → `Idle` dan `cache/export/` dikosongkan; setelah `Failed`/`Cancelled` hanya pesan dihapus. Ubah opsi diabaikan saat berjalan (kontrol dinonaktifkan di UI).
  - **Batas yang diketahui:** `ExportViewModel` milik fragment, jadi keluar dari layar membatalkan proses dan menghilangkan kartu hasil; file hasil tetap di cache sampai ekspor berikutnya / Mulai Baru (T5.6). Sesi/pengaturan tidak bisa berubah dari layar ini.

### T5.1 — ExportOptions & GenerateFileNameUseCase — ✅ 2026-12-05
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL
- Test: `testDebugUnitTest` ✅ BUILD SUCCESSFUL; 239 test, 0 gagal (+25: `GenerateFileNameUseCaseTest`). Kasus: format waktu tetap & 24 jam; karakter terlarang & kontrol dihapus; trim; nama kosong / hanya karakter terlarang / hanya `.pdf` → nama otomatis; `.pdf`/`.PDF` tidak digandakan; `.pdf` di tengah dipertahankan; potong 100 (tanpa spasi sisa); 100 pas dipertahankan; unicode; SINGLE_PDF; SEPARATE `_001`…; 999 → 3 digit, 1000 → `_0001`; count 0; nama unik; `.zip`.
- File diubah: `domain/model/ExportOptions.kt` (tambah `data class ExportOptions(mode, quality, baseName)`)
- File baru: `domain/usecase/GenerateFileNameUseCase.kt`, `test/.../domain/usecase/GenerateFileNameUseCaseTest.kt`
- Catatan:
  - **API:** `defaultBaseName(time: LocalDateTime)`, `sanitize(input, time)`, `fileNames(base, mode, count)`, plus `zipFileName(base)`. Tanpa import Android; waktu disuntikkan (`java.time` murni).
  - `sanitize` menerima `time` karena spesifikasi meminta nama kosong kembali ke nama otomatis; hasilnya tidak pernah kosong. Urutan: hapus karakter terlarang/kontrol → trim → buang `.pdf` di akhir → potong 100 → trim.
  - `fileNames` untuk SEPARATE_TO_ZIP mengembalikan nama PDF di dalam arsip; nama arsip dari `zipFileName` (tambahan kecil agar T5.2/T5.3 tidak menebak ekstensi). `ExportOptions.baseName` tanpa ekstensi.
  - Uji manual: tidak ada (logika murni, belum ada UI yang memakai).

### T4.4 — Simpan pengaturan (DataStore) — ✅ 2026-12-05
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL
- Test: `testDebugUnitTest` ✅ BUILD SUCCESSFUL; 214 test, 0 gagal (+20, ditambahkan setelah usulan disetujui pengguna): `SettingsRepositoryImplTest` baru (9: `Quality` sesuai spec 01 §3 HIGH 300/90, BALANCED 150/85, SMALL 96/75; `sanitize` untuk default/valid/FitToImage tetap, margin di luar batas/negatif/NaN/∞ → margin default dengan field lain tetap, ukuran kustom di luar batas/NaN/∞ → default utuh, area isi terlalu kecil → default, semua preset kertas × margin tetap) dan `SessionViewModelTest` +11 (muat nilai tersimpan, tidak ada nilai tersimpan, perubahan pengguna sebelum muat selesai tidak tertimpa, pemulihan dari `SavedStateHandle` tanpa muat, nilai mode/kualitas rusak → default, simpan perubahan valid, tidak valid tidak disimpan lalu tersimpan setelah diperbaiki, nilai sama tidak disimpan, perubahan cepat → terakhir menang, pilihan ekspor tersimpan & dipulihkan, pilihan ekspor sama tidak disimpan).
- **Bug ditemukan test & diperbaiki:** versi awal memakai satu flag untuk mode+kualitas, jadi mengubah kualitas sebelum muat selesai membuang mode tersimpan, dan simpan menulis mode default di atasnya. Kini mode dan kualitas dilacak terpisah, dan penulisan pilihan ekspor menunggu muat awal selesai (`storedLoaded`) serta menulis nilai yang berlaku saat itu.
- Tidak diuji unit: `SettingsDataStore.read` untuk file kosong/rusak/tipe salah (butuh `Context`); hanya lewat desain kode.
- Uji manual (emulator API 37): impor 1 gambar → Pengaturan → Lanskap, 4/hal, margin Lebar. Isi `settings.preferences_pb` dicek lewat `run-as`: `LANDSCAPE`, `FOUR`, `WIDE` tersimpan ✅. Tutup paksa (`am force-stop`) → buka lagi → impor gambar baru → Pengaturan menampilkan Lanskap, 4, Lebar ✅. Uji nilai rusak di DataStore tidak dilakukan manual.
- File baru: `data/local/SettingsDataStore.kt`, `domain/repository/SettingsRepository.kt`, `data/repository/SettingsRepositoryImpl.kt`
- File diubah: `di/AppContainer.kt`, `ui/SessionViewModel.kt`
- File diubah untuk test: `data/repository/SettingsRepositoryImpl.kt` (companion `internal` agar `sanitize` bisa diuji; tanpa perubahan perilaku). File test baru: `test/.../data/repository/SettingsRepositoryImplTest.kt`
- File diubah di luar daftar "File" (alasan teknis):
  - `domain/model/ExportOptions.kt` (baru): hanya enum `ExportMode` & `Quality`, persis spec 01 §3. Diperlukan karena langkah 1 menyimpan mode & kualitas ekspor, sedangkan modelnya baru dibuat di T5.1. **Disetujui pengguna** sebelum dikerjakan. `data class ExportOptions` (+ `baseName`) menyusul di T5.1.
  - `di/ViewModelFactory.kt`: meneruskan `settingsRepository` ke `SessionViewModel`.
  - Test (hanya agar terkompilasi): `ui/FakeSettingsRepository.kt` (baru), `SessionViewModelTest`, `SettingsPreviewTest`, `SettingsViewModelTest`.
- Catatan:
  - **Kontrak:** `SettingsRepository.load(): StoredSettings(pdfSettings, exportMode, quality)`, `savePdfSettings`, `saveExportChoice`. Tidak pernah melempar; `IOException` dicatat (`Log.w`) lalu diabaikan. Nama file ekspor tidak disimpan.
  - **Penyimpanan:** Preferences DataStore `settings`, satu key per field + `format_version`. Versi tidak dikenal/belum ada → default. Pembacaan per field lewat `asMap()` + safe cast: nilai hilang, beda tipe, enum tidak dikenal, atau float non-finit hanya mereset field (atau grup ukuran halaman / margin) itu. File rusak → `ReplaceFileCorruptionHandler` (preferensi kosong). `SettingsRepositoryImpl.sanitize`: margin kustom di luar 0–50 mm → margin default; settings yang masih gagal `SettingsValidator` → `PdfSettings()` utuh.
  - **`SessionViewModel`:** menerima `SettingsRepository`. Jika `SavedStateHandle` belum punya nilai, memuat nilai tersimpan di `init` (default sampai selesai dimuat; hasil muat tidak menimpa nilai yang sudah diubah pengguna / dipulihkan dari process death — flag `hasSessionSettings`/`hasSessionExportChoice`). Pengaturan valid disimpan tiap berubah lewat `MutableStateFlow` + satu collector (nilai terakhir menang, urutan tulis terjaga); nilai tidak valid (mis. sedang mengetik) tidak disimpan. Tambah `exportMode`/`quality` (`StateFlow`) + `updateExportMode`/`updateQuality`, juga di `SavedStateHandle`. T5.2 memakai ini.
  - **Batas yang diketahui:** pengaturan tersimpan dimuat asinkron, jadi pada pembukaan Pengaturan yang sangat cepat setelah proses baru, nilai default bisa tampil sekejap sebelum nilai tersimpan; dalam praktik muat selesai lama sebelum pengguna mencapai layar Pengaturan (impor gambar dulu).

### T4.3 — Pratinjau PdfRenderer — ✅ 2026-12-05
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL
- Test: `testDebugUnitTest` ✅ BUILD SUCCESSFUL; 194 test, 0 gagal. `SettingsPreviewTest` baru (17, ditambahkan setelah usulan disetujui pengguna) dengan `PdfRepository` palsu + waktu virtual: debounce (belum generate di 299 ms, generate di 300 ms dengan 72 DPI/q80/`Preview`/tanpa paksa 1 per hal), perubahan cepat → satu generate dengan nilai terakhir, perubahan saat generate → generate lama dibatalkan, settings tidak valid tidak memicu generate & pratinjau lama tetap, nilai sama tidak memicu generate, tambah gambar memicu generate, render di ukuran view, tanpa ukuran tetap loading sampai ukuran datang (ukuran 0 diabaikan), ukuran baru → render ulang halaman yang sama, halaman lama tetap saat loading, navigasi ‹ › & batas, › sebelum ada pratinjau diabaikan, jumlah halaman berkurang → halaman terakhir, gagal generate → error + detail, pulih setelah gagal, render gagal → `UNKNOWN`, Sesuai Gambar. `SettingsViewModelTest` disesuaikan dengan konstruktor baru.
- Uji manual (emulator API 37): impor 5 gambar (1 JPEG EXIF 6 + 4 PNG) → Pengaturan. Pratinjau A4/Otomatis/1 per hal tampil ("Halaman 1 dari 5"), foto EXIF tegak ✅. › sampai halaman 5, tombol › nonaktif ✅. Pilih 4/hal → halaman aktif disesuaikan ke "Halaman 2 dari 2" ✅; ‹ → halaman 1 berisi grid 2×2 ✅. **Uji tekanan:** 48 ketukan cepat (orientasi, gambar/hal, margin) dalam ±4 detik → tanpa lag terasa/crash, pratinjau akhir sesuai state terakhir (Lanskap, 4/hal, Normal) ✅. `preview.pdf` dicek: 2 halaman `MediaBox [0 0 842 595]` (A4 lanskap), 5 `DCTDecode`, 26 KB ✅. Rotasi ke lanskap: pratinjau dirender ulang sesuai ukuran area baru, halaman tetap ✅. `logcat -b crash` kosong, proses tetap hidup ✅. Rotasi emulator dikembalikan (otomatis).
- **"Pratinjau sama dengan hasil ekspor"**: ekspor belum ada (M5). Sama secara konstruksi: pratinjau memanggil `PdfRepository.generate` / `PdfGenerator` yang sama dengan pengaturan yang sama; yang beda hanya DPI 72 & JPEG q80 (spec 02 §7), yang tidak memengaruhi layout. Perbandingan visual dengan file ekspor nyata dilakukan di T5.2/T7.1.
- File baru: `data/pdf/PdfPreviewRenderer.kt`, `domain/usecase/GeneratePreviewUseCase.kt`
- File diubah: `domain/repository/PdfRepository.kt`, `data/repository/PdfRepositoryImpl.kt`, `ui/settings/SettingsViewModel.kt`, `ui/settings/SettingsFragment.kt`, `res/layout/fragment_settings.xml`, `res/values/strings.xml`
- File diubah di luar daftar "File" (alasan teknis):
  - `di/AppContainer.kt`: membuat satu `PdfPreviewRenderer` untuk `PdfRepositoryImpl`.
  - `di/ViewModelFactory.kt`: `SettingsViewModel` kini butuh `GeneratePreviewUseCase`.
  - `test/.../ui/settings/SettingsViewModelTest.kt`: konstruktor baru + `PdfRepository` palsu (agar test tetap terkompilasi).
- File test baru: `test/.../ui/settings/SettingsPreviewTest.kt`
- Catatan:
  - **Keputusan pengguna (2026-12-05):** halaman hasil render melewati domain sebagai array piksel. `PreviewPage(pageIndex, pageCount, widthPx, heightPx, pixels: IntArray)` (di `PdfRepository.kt`, Kotlin murni, bukan data class). `PdfPreviewRenderer` merender ke `Bitmap`, menyalin piksel, lalu langsung `recycle()`. ViewModel hanya memegang `IntArray`; Fragment membuat `Bitmap` hanya jika halaman berganti (referensi berbeda). Tidak ada Bitmap di state ViewModel/`SavedStateHandle`. Biaya: satu salinan ±4–6 MB per render.
  - **`PdfRepository.renderPreviewPage(pageIndex, maxWidthPx, maxHeightPx)`**: indeks di luar jangkauan → halaman terakhir; `null` jika file tidak ada/rusak/OOM. Bitmap dibuat **muat di dalam** area ImageView (lebar *dan* tinggi, rasio tetap, maks 4096 px per sisi), bukan hanya selebar view: untuk halaman potret di area pratinjau yang pendek, ini menghemat memori tanpa beda tampilan. Latar putih (`eraseColor`) sebelum `render`.
  - **Serialisasi:** `PdfPreviewRenderer` memegang satu `Mutex`. `render()` dan `withExclusiveAccess {}` memakainya; `PdfRepositoryImpl` membungkus pembuatan `PdfOutput.Preview` dengan `withExclusiveAccess`, jadi halaman tidak pernah dibaca saat `preview.pdf` sedang ditimpa. `ParcelFileDescriptor`/`PdfRenderer`/`Page` dibuka dan ditutup per panggilan (`finally`; descriptor ditutup sendiri hanya jika `PdfRenderer` gagal dibuat, karena renderer memilikinya). Ekspor (`PdfOutput.Export`) tidak memakai lock.
  - **`GeneratePreviewUseCase`**: `invoke(images, settings)` → `generate(..., maxDpi = 72, jpegQuality = 80, forceOnePerPage = false, Preview)`; `renderPage(...)` meneruskan ke repository.
  - **ViewModel:** alur 1: `combine(gambar, settings)` → hanya settings valid (`SettingsValidator`; pratinjau lama tetap saat tidak valid, spec 04 §3) → `distinctUntilChanged` → tandai loading → `debounce(300)` → `collectLatest { generate }`. Alur 2: `combine(pdfTerbuat, halamanDiminta, ukuranArea)` → `collectLatest { render }`; jika halaman diminta ≥ jumlah halaman, nilainya dikoreksi lalu render ulang. `PreviewUiState(page, isGenerating, isRendering, error, errorDetail)`; halaman lama tetap terlihat selama loading. Gagal → pesan sesuai `ExportError` (gambar tidak terbaca menyebut namanya).
  - **UI:** `CircularProgressIndicator` di tengah kartu saat loading; teks di tengah untuk kosong/error; baris `‹ Halaman x dari y ›` di bawah kartu (`invisible` sampai ada halaman, tombol nonaktif di ujung). Ukuran area dari `OnLayoutChangeListener` ImageView dikurangi padding. Tombol ‹ › memakai teks (tanpa drawable baru).
  - Indeks halaman tidak disimpan di `SavedStateHandle` (setelah process death kembali ke halaman 1). Latar abu-abu/bayangan halaman (spec 04 §4) sesuai jadwal di T6.3. Lanskap ponsel: pratinjau kecil karena area sempit (sudah dijadwalkan T6.3 langkah 5).

### T4.2 — Aturan opsi nonaktif & validasi — ✅ 2026-12-05
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL
- Test: `testDebugUnitTest` ✅ BUILD SUCCESSFUL; 177 test, 0 gagal (`SettingsViewModelTest` +4: opsi aktif untuk setiap ukuran halaman, Sesuai Gambar mempertahankan orientasi/layout tersimpan, `canContinue` untuk ukuran/margin di luar batas, teks kosong, dan area isi terlalu kecil, serta valid lagi setelah keluar dari Kustom yang tidak valid).
- Uji manual: **belum** dilakukan ("Selesai jika" hanya mensyaratkan build sukses).
- File diubah: `ui/settings/SettingsViewModel.kt`, `ui/settings/SettingsFragment.kt`, `res/values/strings.xml`
- File test: `test/.../ui/settings/SettingsViewModelTest.kt` (diubah)
- Catatan:
  - **Logika di ViewModel:** `SettingsUiState` mendapat `isFitToImage`, `isOrientationEnabled`, `isLayoutEnabled` (false untuk Sesuai Gambar) dan `canContinue` (= `errors.isEmpty()`, dari `SettingsValidator`). Fragment hanya me-render dari state.
  - **Sesuai Gambar:** tombol Orientasi & Gambar per halaman dinonaktifkan (setiap tombol, karena menonaktifkan `MaterialButtonToggleGroup` tidak ikut menonaktifkan anaknya). Teks bantuan ditampilkan sebagai `helperText` dropdown Ukuran halaman, jadi `fragment_settings.xml` tidak perlu diubah. Nilai orientasi/layout tersimpan **tidak diubah** dan tetap terlihat (dalam kondisi nonaktif); nilai itu dipakai lagi saat pengguna memilih ukuran lain. Engine sudah mengabaikan keduanya untuk Sesuai Gambar (T3.2).
  - **Lanjut ke Ekspor** nonaktif selama ada error validasi. `navigateToExport()` juga mengecek `canContinue` untuk ketukan yang terjadi bersamaan dengan perubahan state.

### T4.1 — Layar Pengaturan (UI & state) — ✅ 2026-12-05
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL
- Test: `testDebugUnitTest` ✅ BUILD SUCCESSFUL; 173 test, 0 gagal (`SettingsViewModelTest` baru 22, `SessionViewModelTest` kini 45: +6 untuk settings & `PdfSettingsCodec`). Test ditambahkan setelah usulan disetujui pengguna.
- Test yang ditambahkan: codec round-trip semua jenis ukuran (preset, Sesuai Gambar, Kustom) & semua field, `NaN` bertahan, data rusak (kosong, sampah, field kurang/lebih, versi/enum/angka tidak dikenal) → `null`; `SessionViewModel`: default jika belum ada, `updateSettings` tersimpan & dipulihkan, nilai tersimpan rusak → default. `MmText`: titik & koma desimal, `10.`/`010`/spasi, teks kosong/bukan angka → `NaN`, format per locale (`215.9` US, `215,9` id-ID) dan round-trip format→parse, `shows`. `SettingsViewModel`: setiap opsi ukuran, Kustom dari preset saat ini / A4 dari Sesuai Gambar / ukuran kustom dipertahankan, input ukuran & margin (koma/titik, kosong, di luar batas → error field), input diabaikan jika bukan Kustom, margin kustom bertahan saat ganti preset, area isi terlalu kecil, toggle.
- Uji manual (emulator API 37, locale English): impor 1 gambar → Kelola → Pengaturan. Default tampil benar (A4, Otomatis, 1, Normal, Pas) ✅. Ubah Lanskap, 4/hal, margin Kustom (4 field muncul, 10 mm), Penuh, ukuran Kustom (field muncul, terisi 210×297 dari A4) ✅. Lebar `30` → error "Isi 50–1000 mm" di field, kursor tidak lompat; `305` → error hilang ✅. Kanan `100` → "Isi 0–50 mm" ✅. **Keyboard:** konten naik di atas IME, field yang fokus tetap terlihat, tombol Lanjut di atas keyboard ✅. Rotasi potret↔lanskap (dengan keyboard terbuka dan tertutup): semua nilai, teks field, dan error tetap ✅. Kembali ke Kelola lalu masuk lagi: pengaturan tetap ✅. **Process death** (`HOME` → `am kill` → buka lagi): kembali ke Pengaturan dengan semua nilai & error yang sama ✅. `logcat -b crash` tanpa entri aplikasi ✅. Rotasi otomatis emulator dikembalikan ke 1.
- File baru: `ui/settings/SettingsViewModel.kt`
- File diubah: `ui/settings/SettingsFragment.kt`, `res/layout/fragment_settings.xml`, `res/values/strings.xml`, `ui/SessionViewModel.kt`
- File test: `test/.../ui/settings/SettingsViewModelTest.kt` (baru), `test/.../ui/SessionViewModelTest.kt` (diubah)
- Dokumen: `milestones/M6-polish.md` (T6.3 langkah 5: tata letak lanskap Pengaturan, disetujui pengguna)
- File diubah di luar daftar "File" (alasan teknis):
  - `di/ViewModelFactory.kt`: mendaftarkan `SettingsViewModel` + kunci `SESSION_KEY` (tanpa ini ViewModel tidak bisa dibuat).
  - `MainActivity.kt`: insets IME (catatan T0.3). Insets di-consume di Activity, jadi Fragment tidak bisa menanganinya sendiri. Padding bawah `nav_host_fragment` = `max(systemBars.bottom, ime.bottom)`; berlaku juga untuk input nama file di T5.2.
  - `AndroidManifest.xml`: `windowSoftInputMode="adjustResize"` pada `MainActivity` (di API 26–29 insets IME hanya dikirim pada mode ini).
  - `dimens.xml` tidak diubah (tidak perlu ukuran baru; preview:opsi dibagi dengan `layout_weight` 2:3).
- Catatan:
  - **State:** `PdfSettings` ada di `SessionViewModel.settings` (`StateFlow`) + `updateSettings(transform)`; disalin ke `SavedStateHandle` (`session_settings`) lewat `PdfSettingsCodec` (13 field dipisah `|`, berversi; data rusak → `null` → default). Float termasuk `NaN` round-trip.
  - **`SettingsViewModel(session)`** (scope Fragment) memegang referensi ke `SessionViewModel` (scope nav graph, umurnya lebih panjang, jadi aman), diberikan lewat `CreationExtras` (`ViewModelFactory.SESSION_KEY`). State: `SettingsUiState(settings, errors)` dari `SettingsValidator`, plus turunan `pageSizeOption`, `customSize`, `showCustomMargins`, `isContentTooSmall`. T4.3 bisa memakai `session.state` (gambar) + `session.settings` dari sini.
  - **Tanpa loop listener:** Fragment hanya me-render dari state; selama `render()` flag `isRendering` membuat semua listener diam. Selain itu setiap aksi yang hasilnya sama adalah no-op (`MutableStateFlow` membandingkan; data class membandingkan `Float` dengan `compare`, jadi `NaN == NaN`). Toggle/chip/dropdown hanya di-set jika berbeda; field teks hanya ditimpa jika angka yang ditampilkan berbeda dari state (`MmText.shows`), sehingga mengetik `10.` atau `010` tidak menggeser kursor.
  - **Input mm:** `.` dan `,` diterima saat parse; teks bukan angka/kosong → `NaN` → ditolak validator → error di field (bukan diam-diam memakai nilai lama). Format tampil `0.##` dengan pemisah desimal locale perangkat. Pemisah yang bisa diketik mengikuti `DigitsKeyListener` locale perangkat (di emulator English hanya `.`; tombol `,` diabaikan) — perilaku standar Android.
  - **Keputusan kecil (bukan dari spec):** memilih Kustom mengambil dimensi preset saat ini (A4 jika dari Sesuai Gambar); ukuran kustom yang sudah ada dipertahankan. Memilih margin Kustom memakai `margins` tersimpan (default 10 mm), sesuai desain `PdfSettings` (T3.1). Tidak ada perubahan opsi lain saat ganti ukuran.
  - Error area isi < 20 mm (`CONTENT_*`) ditampilkan sebagai satu teks di bawah bagian margin (bisa terjadi tanpa field kustom, mis. Kustom 50 mm + margin Lebar). Tampilan teksnya **belum diuji manual**; state `isContentTooSmall` diuji di `SettingsViewModelTest`.
  - Dropdown ukuran halaman `saveEnabled=false` dan teks di-set dengan `filter = false`, agar daftar tidak tersaring menjadi satu item setelah rotasi.
  - Sengaja **belum** dikerjakan (task lain): opsi nonaktif untuk Sesuai Gambar & tombol Lanjut nonaktif saat tidak valid (T4.2), pratinjau/loading/navigasi halaman (T4.3; area pratinjau masih placeholder), DataStore (T4.4).
  - Lanskap ponsel: area opsi hanya ±360 px tinggi (pratinjau mengambil 2/5). Bisa dipakai, tetapi sempit; dijadwalkan di T6.3 (langkah 5).

### T3.6 — Penulis PDF JPEG — ✅ 2026-12-05
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL
- Test: `testDebugUnitTest` ✅ BUILD SUCCESSFUL (tidak berubah, cek regresi); `connectedDebugAndroidTest` ✅ BUILD SUCCESSFUL di emulator `Medium_Phone_API_37.0` (API 37): 16 test, 0 gagal (`PdfGeneratorTest` 15 = 12 lama + 3 baru, `ExampleInstrumentedTest` 1)
- File baru: `data/pdf/JpegPdfWriter.kt`
- File diubah: `data/pdf/PdfGenerator.kt`, `domain/repository/PdfRepository.kt`, `data/repository/PdfRepositoryImpl.kt`, `androidTest/.../data/pdf/PdfGeneratorTest.kt`
- Dokumen diubah (disetujui pengguna sebelum T3.6): `DECISIONS.md` (D26; D04 diganti, D16 direvisi), spec 00 §4, spec 01 §1 & §3 (`Quality(maxDpi, jpegQuality)`: dokumen saja, kode menyusul di T5.1), spec 02 §6 & §7 (pratinjau 72 dpi/q80 disetujui), spec 03 §4 & §5, milestone M3 (T3.6 baru) & M4 T4.3 (72 DPI, JPEG q80).
- Catatan:
  - `JpegPdfWriter`: PDF 1.4 minimal, streaming ke `OutputStream` (buffer 64 KB): header + komentar biner, Image XObject per gambar (`/DCTDecode`, `/DeviceRGB`, 8 bit) ditulis langsung saat digambar, content stream & objek Page di `endPage`, lalu Pages, Catalog, `xref` (entri 20 byte, offset dihitung dari byte yang ditulis) dan `trailer` di `finish`. Koordinat masuk = point, origin kiri atas (`RectPt`); dibalik ke ruang PDF di writer. Per gambar: `q · re W n (clip sel) · cm · Do · Q`.
  - `PdfGenerator.generate(images, settings, maxDpi, jpegQuality, forceOnePerPage, outFile, onProgress)`; `PdfRepository.generate(..., maxDpi, jpegQuality, ...)` ikut berubah. Per gambar: decode → jika `hasAlpha()` komposit ke bitmap putih baru (sumber langsung di-recycle; sesaat ada 2 bitmap hanya untuk gambar beralpha) → `compress(JPEG, q)` ke satu buffer yang dipakai ulang → `recycle()` → tulis XObject. Ukuran halaman tetap dibulatkan ke point bulat. Pemetaan error/batal/hapus file sama seperti T3.4; `compress()` yang mengembalikan `false` → `Failure(UNKNOWN, nama)`.
  - Test baru: `imagesAreStoredAsJpeg_dctDecode` (jumlah `/DCTDecode` = jumlah gambar, tanpa `/FlateDecode`, header/`%%EOF`), `transparentPng_becomesWhite_notBlack` (PNG transparan penuh dirender `PdfRenderer` di atas bitmap hitam → putih), `cover_imageIsClippedToCell` (gambar 4:1 COVER: margin tetap putih, sel merah).
  - **Ukuran file per kualitas** (set yang sama dengan T3.5: 10 JPEG, A4, AUTO, 1/hal, margin NORMAL, Pas; sumber 20,19 MB; waktu di emulator):

    | Kualitas | DPI / q | T3.5 (`PdfDocument`) | T3.6 (JPEG) | Perubahan | Waktu T3.5 → T3.6 |
    |---|---|---|---|---|---|
    | HIGH | 300 / 90 | 128,08 MB | 10,16 MB (10.648.701 B) | −92% | 20,1 s → 3,5 s |
    | BALANCED | 150 / 85 | 39,36 MB | 2,27 MB (2.378.377 B) | −94% | 5,1 s → 2,0 s |
    | SMALL | 96 / 75 | 17,03 MB | 0,83 MB (871.400 B) | −95% | 2,6 s → 1,6 s |

    Tambahan, 12 gambar (termasuk 2 PNG), 4/hal, 3 halaman: HIGH 2,53 MB · BALANCED 0,70 MB · SMALL 0,29 MB (T3.5: 30,15 / 8,46 / 3,52 MB).
  - Hasil wajar: HIGH kini ± setengah ukuran JPEG sumber; nilai DPI/q awal **tidak** perlu diubah, tidak ada usulan baru. Kualitas visual belum dinilai dengan mata (hanya uji piksel); dicek di T7.1 (uji fungsional "Kualitas") dengan foto kamera asli.

### T3.5 — Uji engine & ukuran file per kualitas — ✅ 2026-12-05
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL
- Test: `connectedDebugAndroidTest` ✅ BUILD SUCCESSFUL di emulator `Medium_Phone_API_37.0` (API 37); 13 test, 0 gagal (`PdfGeneratorTest` baru 12 + `ExampleInstrumentedTest`). Unit test tidak berubah.
- File baru: `androidTest/.../data/pdf/PdfGeneratorTest.kt`, `androidTest/assets/sample_images/` (12 gambar, ±21 MB)
- File diubah: -
- Gambar contoh (sintetis, dibuat dengan Python/Pillow di luar repo karena tidak ada foto contoh): 10 JPEG q90 "mirip foto" (gradien acak + tekstur + noise σ5, label nama & bingkai) — 4000×3000, 3000×4000, 4032×3024, 3024×4032 (12 MP), 4624×3472 (16 MP), 2448×3264, 1920×1080, 1080×1920, 2000×2000, 800×600 — plus PNG screenshot 1080×2400 dan PNG transparan 1600×1200. Disalin ke cache app dan dipakai sebagai URI `file://`.
- Yang diuji (ukuran halaman dibaca dengan `PdfRenderer`, toleransi ±1 pt dari nilai yang dibulatkan): 1/hal A4 potret; 2/hal (ceil n/2); 4/hal lanskap (ceil n/4); AUTO 1/hal mengikuti orientasi gambar; `forceOnePerPage` mengalahkan 4/hal; Letter lanskap; Sesuai Gambar (rasio gambar, sisi terpanjang 297 mm + margin, layout/orientasi diabaikan); Sesuai Gambar dengan rotasi 90° memakai dimensi tertukar; progres terakhir = (n, n); file hilang → `Failure(IMAGE_UNREADABLE, nama)` dan tidak ada PDF tersisa; semua gambar tidak valid → `NO_VALID_IMAGES`.
- **Ukuran file per kualitas** (10 JPEG, pengaturan default: A4, AUTO, 1/hal, margin NORMAL, Pas; total sumber 20,19 MB; waktu di emulator):

  | Kualitas | DPI | Ukuran PDF | Waktu |
  |---|---|---|---|
  | HIGH | 300 | 128,08 MB (134.299.310 B) | 20,1 s |
  | BALANCED | 150 | 39,36 MB (41.266.738 B) | 5,1 s |
  | SMALL | 96 | 17,03 MB (17.862.000 B) | 2,6 s |

  Tambahan, 12 gambar (termasuk 2 PNG), 4/hal, 3 halaman: HIGH 30,15 MB · BALANCED 8,46 MB · SMALL 3,52 MB.
- Catatan:
  - Hasil **tidak wajar**: SMALL ≈ ukuran semua JPEG sumber, HIGH 6× lebih besar. Ukuran per halaman ≈ 75% dari ukuran RGB mentah bitmap (mis. SMALL ±0,75 MP/halaman → ±1,7 MB), jadi `PdfDocument` tampaknya menyimpan bitmap tanpa kompresi lossy (Flate, bukan JPEG). Ini kesimpulan dari angka, belum dicek di isi file PDF. Usulan dicatat di bawah; spesifikasi & DPI **tidak** diubah.
  - Gambar uji punya noise per piksel (seperti noise sensor foto asli), kasus terburuk untuk kompresi lossless. Foto asli kemungkinan sedikit lebih kecil; screenshot/PNG datar jauh lebih kecil. Sebaiknya diukur ulang dengan foto kamera asli di T7.2.
  - Rasio HIGH/SMALL 7,5× (teoretis (300/96)² ≈ 9,8×) karena gambar kecil tidak diperbesar.
  - Asset ±21 MB hanya masuk APK test, bukan APK aplikasi.

### T3.4 — PdfGenerator & PdfRepository — ✅ 2026-12-04
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL
- Test: tidak ada unit test baru (Selesai jika: build sukses); `testDebugUnitTest` ✅ BUILD SUCCESSFUL sebagai cek regresi
- File baru: `data/pdf/PdfGenerator.kt`, `domain/repository/PdfRepository.kt`, `data/repository/PdfRepositoryImpl.kt`, `domain/model/ExportResult.kt`
- File diubah: `di/AppContainer.kt`, `data/storage/TempFileManager.kt`
- Catatan:
  - `ExportResult`/`ExportError` persis sesuai spec 01 §3.
  - `PdfRepository.generate(images, settings, dpi, forceOnePerPage, output: PdfOutput, onProgress)` → `ExportResult`. `PdfOutput` (di file yang sama) = `Export(fileName)` → `cache/export/<fileName>` (nama lengkap termasuk ekstensi, tanpa path) atau `Preview` → `cache/preview/preview.pdf` (ditimpa). Dijalankan di `dispatchers.default`. `onProgress(halaman, total)` dipanggil dari thread background.
  - `PdfGenerator.generate(images, settings, dpi, forceOnePerPage, outFile, onProgress): ExportResult` sesuai alur spec 03 §4: `CalculatePageLayoutUseCase` → per halaman `PageInfo(roundToInt)`, latar putih (`drawColor(WHITE)`, PNG transparan di atasnya) → per gambar `fitImage` → `targetPx = ceil(tujuanPt / 72 * dpi)` (ukuran tujuan, termasuk bagian COVER yang ter-clip) → `BitmapDecoder.decode(uri, targetW, targetH, totalRotation)` → `withClip(sel)` + `drawBitmap(..., FILTER_BITMAP_FLAG)` → `recycle()` (di `finally`) → `finishPage` → `onProgress` → `ensureActive()`. Satu bitmap besar dalam satu waktu.
  - **Penanganan error per gambar (catatan T2.6):** `ImageDecodeException` dan `OutOfMemoryError` ditangkap **terpisah** di sekitar decode/gambar tiap gambar → `Failure(IMAGE_UNREADABLE, nama)` / `Failure(OUT_OF_MEMORY, nama)` (`detail` = `displayName ?: uri`). Gambar yang ukurannya terbaca saat impor tetapi decode penuhnya gagal (decode null/exception, file hilang, izin dicabut) jatuh ke `IMAGE_UNREADABLE`, tanpa crash. Proses berhenti di gambar itu (sel sudah dialokasikan layout, jadi tidak dilewati diam-diam).
  - Error lain: tidak ada gambar valid → `NO_VALID_IMAGES`; `IOException` saat menulis / file tujuan tidak bisa dibuat → `WRITE_FAILED`; OOM di luar gambar → `OUT_OF_MEMORY`; exception lain → `UNKNOWN`.
  - `PdfDocument.close()` selalu di `finally`; file tujuan dihapus jika tidak selesai (gagal atau batal). `CancellationException` diteruskan (bukan dikembalikan sebagai `ExportResult.Cancelled`) agar structured concurrency tetap benar; pemetaan ke `Cancelled` tugas pemanggil (use case/ViewModel, M5).
  - `Paint` dibuat per panggilan, sehingga pratinjau & ekspor aman berjalan bersamaan pada satu `PdfGenerator`.
  - `TempFileManager`: `exportFile(fileName)` (menolak nama kosong, `.`/`..`, `/`, `\`, dan cek canonical parent) dan `previewFile()`; keduanya membuat folder jika perlu. Pembersihan folder export/preview belum ditambahkan (T5.2/T5.6). Tidak ditambahkan ke `TempFileRepository` karena hanya dipakai lapisan data. Path FileProvider untuk `export/` menyusul di T5.5.
  - `AppContainer`: `TempFileManager` kini satu instance privat yang dibagi `tempFileRepository` dan `pdfRepository` baru.
  - Batasan: JPEG terpotong yang tetap menghasilkan bitmap parsial dari `BitmapFactory` (tanpa error) tidak bisa dideteksi dan akan tergambar sebagian. Uji instrumentasi engine di T3.5.

### T3.3 — BitmapDecoder — ✅ 2026-12-04
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL
- Test: tidak ada unit test untuk task ini (Selesai jika: build sukses)
- File baru: `data/image/BitmapDecoder.kt`
- File diubah: -
- Catatan:
  - `BitmapDecoder(contentResolver).decode(uri: Uri, targetW, targetH, rotation): Bitmap`. Blocking, panggil dari background dispatcher. Belum di-wire di `AppContainer` (dilakukan di T3.4 bersama `PdfGenerator`).
  - `targetW/targetH` dalam orientasi **akhir** (setelah rotasi, sama dengan `orientedWidth/Height`); untuk 90°/270° target ditukar sebelum menghitung sample size terhadap dimensi mentah.
  - Langkah sesuai spec 03 §4: bounds → `inSampleSize` pangkat 2 terbesar yang hasilnya masih ≥ target di kedua sisi → decode `ARGB_8888` → skala (hanya memperkecil, skala = max(rasio lebar, rasio tinggi) agar kedua sisi ≥ target) dan rotasi digabung dalam **satu** `Matrix` + `Bitmap.createBitmap` (menghemat satu bitmap antara) → bitmap sumber langsung di-recycle. Jika tidak perlu skala & rotasi 0, bitmap hasil decode dikembalikan langsung.
  - Target ≤ 0 di-clamp ke 1. Rotasi dinormalisasi ke 0/90/180/270 (nilai negatif/>360 aman).
  - `ImageDecodeException(uri, message, cause)` (di file yang sama) dilempar jika stream tidak bisa dibuka (file hilang, izin dicabut), bounds ≤ 0, atau decode menghasilkan null/exception. `OutOfMemoryError` **tidak** ditangkap (diteruskan ke pemanggil; jika terjadi saat `createBitmap`, bitmap sumber di-recycle dulu). T3.4 memetakan `ImageDecodeException` dan `OutOfMemoryError` ke error masing-masing.
  - Latar putih untuk PNG transparan menjadi tugas `PdfGenerator` (T3.4), bukan decoder.
  - Peringatan IDE "never used" untuk `BitmapDecoder` wajar sampai T3.4.

### T3.2 — CalculatePageLayoutUseCase + unit test — ✅ 2026-12-04
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL
- Test: `testDebugUnitTest` ✅ BUILD SUCCESSFUL; 145 test, 0 gagal (`CalculatePageLayoutUseCaseTest` baru 29, `FitImageTest` baru 8)
- File baru: `domain/usecase/CalculatePageLayoutUseCase.kt`, `domain/model/FitImage.kt`, `test/.../domain/usecase/CalculatePageLayoutUseCaseTest.kt`, `test/.../domain/model/FitImageTest.kt`
- File diubah di luar daftar "File" (alasan teknis): `docs/DECISIONS.md` (D24, D25: dua ambiguitas spesifikasi yang diputuskan pengguna)
- Catatan:
  - `CalculatePageLayoutUseCase()(images, settings, forceOnePerPage): List<PageLayout>`: fungsi murni tanpa dependency. Margin **selalu** dari `settings.effectiveMargins` (juga untuk Sesuai Gambar); nilai `margins` lama diabaikan jika preset bukan CUSTOM (ada test-nya).
  - Gambar `isValid = false` atau berdimensi 0 dilewati sendiri oleh use case (pengaman; pemanggil tetap sebaiknya hanya memberi yang valid). Input kosong → list kosong.
  - Halaman: sisi pendek/panjang dinormalisasi (D25), lanskap = sisi panjang sebagai lebar. Berlaku juga untuk preset (sudah potret).
  - AUTO: dihitung per halaman dari gambar di halaman itu; lanskap/potret pakai `orientedWidth/Height`, persegi netral (D24). 1/hal & 4/hal: lanskap > potret → halaman lanskap. 2/hal: potret > lanskap → halaman lanskap (kiri-kanan), selain itu potret (atas-bawah). `forceOnePerPage` memakai aturan 1/hal.
  - Sel: urutan baris dulu (kiri→kanan, atas→bawah); 2/hal potret = 2 baris × 1 kolom, lanskap = 1 × 2; 4/hal = 2 × 2. Gutter `GUTTER_MM` = 5 mm, 0 **hanya** jika preset NONE (CUSTOM 0 mm tetap pakai gutter, sesuai spec). Halaman terakhir yang sebagian memakai posisi sel yang sama, sel sisa dibiarkan kosong. Jika pengaturan tidak valid (area isi negatif), lebar/tinggi sel di-clamp ke 0 (tidak melempar); validasi tetap tugas `SettingsValidator`.
  - Sesuai Gambar: area gambar sisi terpanjang `FIT_TO_IMAGE_LONG_SIDE_MM` = 297 mm, sisi lain mengikuti rasio `orientedWidth/orientedHeight`; halaman = area + margin per sisi; sel = area gambar di (kiri, atas) margin. Layout & orientasi diabaikan.
  - `fitImage(imgW, imgH, cell, mode): RectPt` (top-level di `FitImage.kt`): CONTAIN = skala min, COVER = skala max, selalu di tengah sel; hasil COVER bisa keluar sel (T3.4 wajib `clipRect`). Dimensi gambar ≤ 0/NaN → sel dikembalikan. Gambar kecil juga diperbesar ke sel (ini ukuran tampil; batas DPI/"tidak memperbesar" di spec 02 §7 berlaku untuk piksel decode di T3.3/T3.4).
  - Semua nilai dalam point (`Float`), tanpa pembulatan; pembulatan halaman di `PdfGenerator` (T3.4).
  - Peringatan IDE "never used" untuk `fitImage`/use case wajar sampai T3.4.

### T3.1 — Model PdfSettings — ✅ 2026-12-04
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL
- Test: `testDebugUnitTest` ✅ BUILD SUCCESSFUL; 108 test, 0 gagal (`PdfSettingsTest` baru 7, `SettingsValidatorTest` baru 16)
- File baru: `domain/model/PdfSettings.kt`, `domain/model/PageLayout.kt`, `domain/model/SettingsValidator.kt`, `test/.../domain/model/PdfSettingsTest.kt`, `test/.../domain/model/SettingsValidatorTest.kt`
- File diubah: -
- Catatan:
  - `PdfSettings.kt` dan `PageLayout.kt` sama dengan `spec/01-architecture.md` §3 (nama, nilai, default). Tambahan kecil: `Margins.all(mm)` dan `PdfSettings.effectiveMargins` (nilai preset di keempat sisi, atau `margins` jika `CUSTOM`). **Engine (T3.2) dan validator wajib memakai `effectiveMargins`**, bukan `margins` langsung, karena `margins` bisa berisi nilai kustom lama saat preset bukan CUSTOM.
  - `mmToPt(mm)` = `mm / 25.4 * 72`, fungsi top-level di `PageLayout.kt` (satuan point).
  - `SettingsValidator.validate(settings): List<SettingsError>` (object, tidak pernah melempar). `enum SettingsError` per field agar T4.1 bisa menampilkan error di field yang tepat: `CUSTOM_WIDTH/HEIGHT_OUT_OF_RANGE` (50–1000 mm), `MARGIN_TOP/BOTTOM/LEFT/RIGHT_OUT_OF_RANGE` (0–50 mm, hanya jika preset CUSTOM), `CONTENT_WIDTH/HEIGHT_TOO_SMALL` (area isi < 20 mm). Batas tersedia sebagai konstanta publik.
  - Rentang ditulis `x >= min && x <= max`, jadi `NaN` ditolak.
  - Area isi hanya dicek jika semua field ukuran/margin sudah dalam batas; jika ada field di luar batas, hanya error field itu yang dilaporkan (mis. margin 200 mm → hanya `MARGIN_LEFT_OUT_OF_RANGE`). Ini juga mencegah `NaN` merembet ke error area isi.
  - Orientasi tidak memengaruhi validasi (hanya menukar sisi). **Sesuai Gambar:** area isi tidak dicek, karena halaman dibangun dari area gambar (sisi terpanjang 297 mm) + margin; hanya margin kustom yang dicek. Gutter 5 mm tidak termasuk perhitungan area isi (spec 02 §5: "halaman − margin").

### T2.6 — Penanda tidak valid & lihat gambar — ✅ 2026-12-04
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL
- Test: - (task tanpa unit test); `testDebugUnitTest` ✅ BUILD SUCCESSFUL sebagai cek regresi
- Uji manual (emulator API 37). Dibuat 2 file rusak di `/sdcard/Pictures/broken/` (dibiarkan untuk T7.1): `broken.jpg` (teks 13 byte) dan `truncated.jpg` (2 KB pertama `exif6_portrait.jpg`); perlu `content call --uri content://media --method scan_volume --arg external_primary` agar muncul di picker.
  - Impor kedua file rusak (Beranda → File, lalu FAB → File): keduanya `isValid = false`, sel redup + ikon peringatan + "Tidak bisa dibaca", tombol putar nonaktif, hapus tetap aktif ✅. Info "2 gambar tidak bisa dibaca dan akan dilewati" di atas Lanjut; Lanjut nonaktif selama semua gambar tidak valid ✅. Ketuk sel tidak valid → tidak terjadi apa-apa ✅. **Tidak ada crash** ✅
  - Tambah `exif6_portrait.jpg` → Lanjut aktif, info tetap 2 ✅. Ketuk → dialog "Gambar 3" dengan gambar tegak (EXIF 6 diterapkan lewat `totalRotation`), sama dengan thumbnail ✅
  - Rotasi layar ke lanskap saat dialog terbuka → dialog dibuka ulang, gambar muat di layar; kembali ke potret → tetap terbuka ✅
  - Putar gambar 3 sekali → buka dialog: orientasi sama dengan thumbnail (EXIF + putaran pengguna) ✅
  - `logcat -b crash` tanpa entri aplikasi ini ✅. Rotasi otomatis emulator dikembalikan ke 1.
- File baru: `res/layout/dialog_image_viewer.xml`, `res/drawable/ic_warning.xml`
- File diubah: `res/layout/item_image.xml`, `ui/manage/ImageAdapter.kt`, `ui/manage/ManageFragment.kt`, `res/values/strings.xml`
- File diubah di luar daftar "File" (alasan teknis):
  - `res/layout/fragment_manage.xml`: TextView info tidak valid di atas Lanjut (langkah 2 tidak bisa tanpa mengubah layout layar).
  - `res/values/dimens.xml`: `viewer_min_height` (spec 04 melarang ukuran hardcode).
  - `res/drawable/ic_warning.xml` (baru): ikon peringatan (vektor Material, tanpa dependency baru).
- Catatan:
  - **Item tidak valid** tidak pernah diberikan ke Coil (`dispose()` + drawable null), jadi file rusak tidak di-decode sama sekali. Thumbnail `alpha` 0.38 (latar redup), `text_invalid` (ikon + label, compound drawable), tombol putar `isEnabled = false`, kartu `isClickable = false` (tanpa ripple). `contentDescription` = "Gambar n, tidak bisa dibaca". Status valid tidak pernah berubah untuk id yang sama, jadi payload `number`/`rotation` tidak perlu menyentuhnya.
  - Klik putar & klik kartu lewat `validIdAt` (null saat drag, posisi basi, atau item tidak valid); hapus tetap lewat `idAt`. Callback baru `ImageAdapter(onImageClick)`.
  - **Dialog lihat gambar** (`MaterialAlertDialogBuilder` + `dialog_image_viewer.xml`, judul "Gambar n", tombol Tutup): Coil dengan ukuran eksplisit = ukuran layar (`Scale.FIT`), sehingga hanya bitmap seukuran layar yang di-decode. Rotasi `totalRotation` lewat `RotateTransformation` yang kini `internal` top-level di `ImageAdapter.kt` (dipakai grid & dialog, satu implementasi). Untuk 90/270 kotak decode ditukar (tinggi×lebar) karena Coil menentukan ukuran sebelum rotasi. `maxHeight` ImageView = 60% tinggi layar agar judul & tombol tetap muat di lanskap.
  - Dialog bukan DialogFragment (tidak ada file baru di daftar "File"): id gambar disimpan di `onSaveInstanceState` (`viewer_image_id`), dialog ditutup di `onDestroyView` (tanpa window leak, listener dilepas dulu agar id tidak terhapus) dan dibuka ulang di `onViewCreated`. Jika gambar sudah tidak ada/tidak valid, tidak dibuka.
  - `truncated.jpg` ternyata gagal di decode bounds (header EXIF > 2 KB), jadi tidak valid di `ImageMetadataReader`. Kasus "bounds terbaca tapi decode penuh gagal" tidak diuji; Coil hanya menampilkan sel kosong (error tidak melempar), dan engine PDF (M3) tetap wajib menangani gagal decode sendiri.

### T2.5 — Putar 90° & rotasi EXIF — ✅ 2026-12-04
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL
- Test: `testDebugUnitTest` ✅ BUILD SUCCESSFUL; 85 test, 0 gagal (`SessionViewModelTest` kini 39: +3 untuk `rotateImage`)
- Uji manual (emulator API 37, kamera bawaan `com.android.camera2`):
  - Kamera emulator menulis piksel yang sudah tegak dengan EXIF Orientation = 1, jadi tidak menguji EXIF. Karena itu dibuat JPEG uji yang meniru kamera ponsel: foto kamera diputar 90° ke kiri (piksel lanskap 1920×1440) + tag Orientation = 6, di `/sdcard/Pictures/exif/exif6_portrait.jpg` (dibiarkan untuk task berikutnya).
  - Ambil Foto → Kelola: foto kamera tampil tegak, sama dengan pratinjau kamera ✅
  - Tambah → File → `exif6_portrait.jpg`: tampil tegak (potret), tidak terputar dua kali ✅
  - Putar gambar 2: 90° (atas di kanan) → 180° (terbalik) → 270° → 4× kembali ke posisi semula ✅. Tidak ada sel kosong sesaat saat memutar.
  - Putar gambar 1 lalu rotasi layar ke lanskap: rotasi tetap ✅. `logcat -b crash` tanpa entri aplikasi ini ✅. Rotasi otomatis emulator dikembalikan ke 1.
- File baru: `res/drawable/ic_rotate_right.xml`
- File diubah: `res/layout/item_image.xml`, `ui/manage/ImageAdapter.kt`, `ui/SessionViewModel.kt`
- File diubah di luar daftar "File" (alasan teknis):
  - `JpgToPdfApp.kt`: kini `SingletonImageLoader.Factory` dengan `bitmapFactoryExifOrientationStrategy(IGNORE)`. Di Coil 3.6 strategi EXIF **hanya bisa diatur di level `ImageLoader`**, tidak per request (dicek di source Coil). Tanpa ini Coil sudah memutar JPEG sesuai EXIF, lalu `totalRotation` memutarnya lagi (dua kali).
  - `ui/manage/ManageFragment.kt`: meneruskan `onRotateClick` → `session.rotateImage(id)`.
  - `res/values/strings.xml`: `manage_rotate_description` ("Putar gambar %1$d").
  - `res/drawable/ic_rotate_right.xml` (baru): ikon tombol putar (vektor Material, tanpa dependency baru).
  - `test/.../ui/SessionViewModelTest.kt`: test untuk aksi baru.
- Catatan:
  - `SessionViewModel.rotateImage(id)` → `ImageListOps.rotate` (`userRotation` +90, 270 → 0; `exifRotation` tidak disentuh), tersimpan ke `SavedStateHandle` seperti operasi lain. Id tidak dikenal diabaikan.
  - **Satu sumber rotasi:** thumbnail selalu memakai `ImageItem.totalRotation` (EXIF dari `ImageMetadataReader` + putaran pengguna); EXIF bawaan Coil dimatikan untuk seluruh aplikasi. Jadi tampilan selalu sama dengan nilai yang dipakai engine PDF (M3), juga untuk PNG/WebP ber-EXIF yang sebelumnya diperlakukan berbeda oleh Coil/`ImageDecoder`. Efek samping: Coil memakai `BitmapFactory` (bukan `ImageDecoder`) di API 29+, tidak masalah karena gambar animasi tidak didukung. **T2.6 (dialog lihat gambar) wajib memakai `totalRotation` juga**, karena Coil tidak lagi memutar gambar.
  - Rotasi diterapkan lewat `RotateTransformation` (private di `ImageAdapter`) pada bitmap hasil decode yang **sudah seukuran sel**, bukan file penuh. Rotasi 0 tidak memakai transformasi (cache key sama seperti sebelumnya). `cacheKey` = `rotate-<derajat>`, jadi tiap rotasi punya entri memory cache sendiri.
  - `DiffUtil`: jika hanya `userRotation` yang berubah → payload `rotation`; holder yang sama dipakai ulang (tanpa animasi crossfade) dan thumbnail dimuat ulang dengan drawable lama sebagai placeholder, sehingga tidak ada kedipan sel kosong. Payload `number` tetap seperti T2.1.
  - Tombol putar `IconButton.Filled.Tonal` di pojok kanan bawah sel (kanan atas = hapus). Klik diabaikan saat drag atau jika posisi sudah tidak valid (helper `idAt` dipakai bersama tombol hapus).

### T2.4 — Urutkan otomatis — ✅ 2026-12-04
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL
- Test: `testDebugUnitTest` ✅ BUILD SUCCESSFUL; 82 test, 0 gagal (`SortImagesUseCaseTest` baru 16; `SessionViewModelTest` kini 36: +2 untuk `sort`)
- Uji manual: tidak dilakukan (kriteria "Selesai jika" hanya build & unit test). Disarankan dicek bersama uji fungsional Kelola di T7.1.
- File baru: `domain/usecase/SortImagesUseCase.kt`, `res/menu/menu_manage.xml`, `test/.../domain/usecase/SortImagesUseCaseTest.kt`
- File diubah: `ui/manage/ManageFragment.kt`, `ui/SessionViewModel.kt`, `test/.../ui/SessionViewModelTest.kt`
- File diubah di luar daftar "File" (alasan teknis):
  - `res/values/strings.xml`: judul menu "Urutkan" + 4 opsi (spec 04 melarang teks hardcode).
  - `res/drawable/ic_sort.xml` (baru): ikon menu di toolbar (vektor Material, tanpa dependency baru).
- Catatan:
  - **`enum SortOrder { NAME_ASC, NAME_DESC, DATE_ASC, DATE_DESC }`** didefinisikan di file yang sama dengan `SortImagesUseCase` (tidak ada file model terpisah di daftar "File").
  - `SortImagesUseCase.invoke(images, order)`: fungsi murni, `sortedWith` (stabil). Urutan turun membalik **comparator kunci**, bukan list, sehingga item dengan kunci sama tetap pada urutan semula di kedua arah. `nullsLast` dipakai di kedua arah, jadi nama/tanggal null selalu di akhir. Hanya `null` yang dianggap kosong; nama `""` diurutkan biasa (paling depan saat A–Z).
  - **`NaturalOrder`** (`internal`): deret digit ASCII dibandingkan sebagai angka tanpa parsing (buang nol depan, bandingkan panjang, lalu digit), jadi angka sangat panjang tidak overflow; karakter lain dibandingkan tanpa membedakan huruf besar/kecil (pelipatan sama dengan `compareTo(ignoreCase = true)`). Nama yang hanya berbeda huruf besar/kecil atau nol depan (`img01` vs `img1`) dianggap sama → urutan semula dipertahankan.
  - `SessionViewModel.sort(order)` → `updateImages`, jadi tersimpan ke `SavedStateHandle` seperti operasi lain. Use case disuntik sebagai parameter konstruktor dengan default `SortImagesUseCase()` (tanpa state/dependency), sehingga `ViewModelFactory` dan konstruktor di test tidak perlu diubah.
  - Gambar dari impor yang masih berjalan saat diurutkan ditambahkan di akhir, tidak ikut terurut (urutkan ulang jika perlu).
  - Penghapusan yang masih bisa diurungkan lalu diurutkan: Urungkan mengembalikan item ke index lamanya (di-clamp), sama dengan perilaku setelah seret (T2.3).
  - **Menu:** `MenuProvider` di `ManageFragment` (`addMenuProvider(..., viewLifecycleOwner, RESUMED)`), item "Urutkan" (ikon, `ifRoom`) dengan submenu Nama A–Z / Nama Z–A / Tanggal terlama / Tanggal terbaru. Item nonaktif jika gambar < 2; `invalidateMenu()` hanya dipanggil saat status aktif berubah. Setelah diurutkan, `DiffUtil` menganimasikan perpindahan dan hanya badge nomor yang diperbarui (payload T2.1). Saat drag berlangsung, `submitImages` tertunda seperti biasa (T2.3).

### T2.3 — Drag & drop urutan — ✅ 2026-12-04
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL
- Test: `testDebugUnitTest` ✅ BUILD SUCCESSFUL; 64 test, 0 gagal (`SessionViewModelTest` kini 34: +3 untuk `moveImage`)
- Uji manual (emulator API 37; 4 screenshot berbeda dibuat dengan `screencap` di `/sdcard/Pictures/drag/drag_{A..D}.png` agar urutan bisa dibedakan secara visual, dibiarkan untuk task berikutnya):
  - Urutan awal Display, Date, Settings, Picker. Seret diagonal 1 → 4 → Date, Settings, Picker, Display; nomor 1–4 diperbarui ✅
  - Seret vertikal 3 → 1: saat masih ditahan, item yang diseret tetap bernomor 3 (nomor belum berubah) ✅; setelah dilepas → Picker, Date, Settings, Display ✅
  - Seret horizontal 4 → 3 → Picker, Date, Display, Settings ✅
  - Rotasi ke lanskap (3 kolom): urutan tetap ✅. Seret di lanskap 1 → 2 → Date, Picker, Display, Settings ✅. Rotasi kembali ke potret: urutan tetap ✅
  - Catatan uji: seret pertama 3 → 1 yang berhenti **tepat** di tepi sel tidak memindahkan apa pun. Ini perilaku `ItemTouchHelper` (target harus dilewati, bukan disentuh tepinya), bukan bug; diulang dengan sedikit melewati tepi → berhasil.
  - `logcat -b crash` tanpa entri aplikasi ini (hanya crash Bluetooth sistem emulator, sebelum pengujian). Rotasi otomatis emulator dikembalikan ke 1.
- File baru: `ui/manage/ImageDragCallback.kt`
- File diubah: `ui/manage/ManageFragment.kt`, `ui/manage/ImageAdapter.kt`, `ui/SessionViewModel.kt`
- File diubah di luar daftar "File" (alasan teknis):
  - `test/.../ui/SessionViewModelTest.kt`: test untuk aksi baru `moveImage` (pindah, index tidak valid, tersimpan di `SavedStateHandle`).
- Catatan:
  - **`ImageDragCallback(adapter, onDrop)`**: `ItemTouchHelper.Callback`, drag `UP|DOWN|LEFT|RIGHT`, swipe 0, `isLongPressDragEnabled = true`. `onSelectedChanged(DRAG)` → `adapter.startDrag`, `onMove` → `adapter.moveDragged`, `clearView` → `adapter.endDrag()` → `onDrop(id, from, to)` **sekali** per seretan.
  - **Adapter saat drag:** `startDrag` mencatat id + index awal. `moveDragged` memindahkan `Cell` pada salinan `currentList` lalu `submitList` (hanya tampilan; `Cell` tidak dinomori ulang, jadi badge tetap nomor lama). Selama drag, `submitImages` diabaikan agar update sesi tidak memotong seretan, dan tombol hapus tidak bereaksi. `endDrag` mengembalikan `Drop(id, from, to)` dengan `to` = posisi id di daftar terakhir yang di-submit (tidak bergantung pada diff async yang mungkin belum selesai).
  - **Commit:** `ManageFragment.onImageDropped` memanggil `session.moveImage(from, to)` hanya jika `images[from].id == id` (pengaman jika daftar sesi berubah saat drag), lalu `adapter.submitImages(session.state.value.images)`. `moveImage` sinkron, jadi resubmit langsung memakai urutan baru → diff hanya mengirim payload nomor (badge 1..n diperbarui tanpa memuat ulang thumbnail). Jika tidak dipindah, resubmit mengembalikan urutan sesi.
  - `SessionViewModel.moveImage(from, to)`: `from == to` diabaikan; selain itu `ImageListOps.move` (index tidak valid → tidak berubah) dan disimpan ke `SavedStateHandle` seperti operasi lain.
  - `ItemTouchHelper` dibuat per view (memegang RecyclerView) dan dilepas di `onDestroyView`. Drag yang terputus karena view hancur (mis. rotasi saat jari masih menahan) **dibuang**, tidak di-commit (`adapter.cancelDrag()` sebelum detach); render berikutnya memakai urutan sesi.
  - Snackbar Urungkan setelah pemindahan: index lama di-clamp oleh `ImageListOps.add`, jadi item kembali ke index semula pada daftar yang sudah diurutkan ulang (perilaku yang sama dengan T2.2).
  - **Untuk T2.4/T2.5:** `ImageAdapter` kini punya state drag; aksi baru dari Fragment (urutkan, putar) tetap lewat ViewModel → `submitImages`, yang otomatis tertunda selama drag.

### T2.2 — Hapus & tambah gambar — ✅ 2026-12-04
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL
- Test: `testDebugUnitTest` ✅ BUILD SUCCESSFUL; 61 test, 0 gagal (`SessionViewModelTest` kini 31: +9 untuk hapus/urungkan)
- Uji manual (emulator API 37, kamera bawaan `com.android.camera2`):
  - Beranda → Ambil Foto lewat helper baru → Kelola "1 gambar" ✅
  - FAB Tambah → menu Galeri / File / Kamera ✅; Kamera dari Kelola → foto masuk, tetap di Kelola ("2 gambar"), `ImportFinished` diabaikan ✅
  - FAB (y 1980–2127) berada di atas tombol Lanjut (y 2190–2316) dan tidak menutupinya; di lanskap juga (FAB 660–807, Lanjut 870–996) ✅
  - Hapus → Snackbar "Gambar dihapus / Urungkan" muncul di atas Lanjut, FAB bergeser naik ✅. Urungkan → item kembali, file kamera tetap ada setelah Snackbar hilang ✅
  - Hapus foto kamera tanpa Urungkan → setelah Snackbar habis, file di `cache/camera` terhapus ✅ (sekali terjadi tidak sengaja karena ketukan Urungkan terlambat, lalu diuji ulang dengan sengaja)
  - Hapus semua → empty state "Belum ada gambar" + tombol Tambah Gambar, FAB disembunyikan, Lanjut nonaktif ✅; Tambah Gambar → File (3 PNG) → "3 gambar" ✅
  - Rotasi ke lanskap: "3 gambar", 3 kolom ✅. Hapus lalu rotasi saat Snackbar tampil → "2 gambar", tanpa crash ✅
  - Back ke Beranda → "Lanjutkan (2 gambar)", tidak ada navigasi otomatis dari event basi ✅; `logcat -b crash` kosong ✅. Rotasi otomatis emulator dikembalikan ke 1.
- File baru: `ui/ImageSourceLauncher.kt`, `res/drawable/ic_delete.xml`, `res/drawable/ic_add.xml`
- File diubah: `ui/manage/ManageFragment.kt`, `ui/manage/ImageAdapter.kt`, `res/layout/item_image.xml`, `ui/SessionViewModel.kt`
- File diubah di luar daftar "File" (alasan teknis):
  - `ui/ImageSourceLauncher.kt` (baru) + `ui/home/HomeFragment.kt`: langkah 3 meminta logika peluncur dipindah ke helper bersama di `ui/`; Beranda kini memakainya sehingga tidak ada duplikasi.
  - `res/layout/fragment_manage.xml`: FAB, empty state, indikator loading, `CoordinatorLayout`.
  - `res/values/strings.xml`, `res/values/dimens.xml`, `res/drawable/ic_delete.xml`, `ic_add.xml`: spec 04 melarang teks/ukuran hardcode; ikon belum ada di proyek (tanpa dependency baru).
  - `test/.../ui/SessionViewModelTest.kt`: test untuk aksi baru.
- Catatan:
  - **Helper `ImageSourceLauncher(fragment, session, showMessage)`** dibuat sebagai field Fragment (register activity result sebelum CREATED). Berisi Photo Picker, SAF, `TakePicture`, `takePersistableUriPermission`, `galleryMaxItems()`, dan `PopupMenu` sumber (`showSourceMenu(anchor, includeCamera)`). Beranda: Galeri/File (kamera punya tombol sendiri, sesuai spec 04); Kelola: Galeri/File/Kamera. Tanpa state sendiri; semua hasil ke `SessionViewModel`.
  - **Event sesi di Kelola:** `ManageFragment` kini meng-collect `session.events` dalam `repeatOnLifecycle(STARTED)`: `ImportFinished` diabaikan, `LaunchCamera` → `launchCamera`, `CameraFileFailed` → Snackbar, `ImageRemoved` → Snackbar Urungkan. Beranda mengabaikan `ImageRemoved`.
  - **Hapus/urungkan di ViewModel:** `removeImage(id)`, `undoRemove(id)`, `confirmRemove(id)`, event baru `SessionEvent.ImageRemoved(id)`. Satu penghapusan tertunda (`lastRemoved`: item + index); penghapusan baru membuat yang lama final. Urungkan memakai `ImageListOps.add(..., index)` (index di-clamp). File kamera (`isTempFile`) baru dihapus lewat `TempFileRepository.deleteFile` saat penghapusan final. File non-temp tidak pernah dihapus.
  - Snackbar: `onDismissed` dengan event selain `DISMISS_EVENT_ACTION` (timeout, swipe, Snackbar baru, keluar layar, **rotasi**) → `confirmRemove`. Akibatnya Urungkan tidak tersedia lagi setelah rotasi; daftar tetap benar. `lastRemoved` hanya di memori: jika proses mati sebelum final, file kamera tertinggal di `cache/camera` dan dibersihkan oleh `clearCamera()` (T5.6 / aplikasi dibuka tanpa sesi).
  - **Tata letak:** area di atas Lanjut adalah `CoordinatorLayout` (RecyclerView, indikator loading, empty state, `ExtendedFloatingActionButton` "Tambah" dengan `layout_dodgeInsetEdges=bottom`). Snackbar dibuat di coordinator ini, sehingga muncul di atas Lanjut dan FAB bergeser naik. RecyclerView `paddingBottom` = `manage_list_bottom_padding` (88dp = FAB 56 + margin 16 + 16) agar baris terakhir bisa di-scroll keluar dari bawah FAB.
  - Empty state tampil jika daftar kosong dan tidak loading; FAB disembunyikan saat kosong (tombol empty state menggantikannya). FAB & tombol empty state nonaktif saat `isLoading`; `LinearProgressIndicator` di atas grid saat loading (diperlukan agar tambah dari empty state tidak tampak kosong; penyempurnaan state di T6.1).
  - Item: tombol hapus `Widget.Material3.Button.IconButton.Filled.Tonal` di pojok kanan atas, `contentDescription` "Hapus gambar n" (diperbarui bersama badge via payload). Klik memakai `bindingAdapterPosition` yang dicek terhadap `NO_POSITION`/`itemCount`, sehingga ketukan saat animasi keluar diabaikan; `removeImage` juga mengabaikan id yang tidak dikenal.
  - Snackbar `LENGTH_LONG` (±2,75 dtk; otomatis lebih lama jika layanan aksesibilitas aktif).
  - **Untuk T2.3/T2.5:** tombol putar nanti ditempatkan di pojok lain (kanan atas sudah dipakai hapus). Untuk drag, `ImageAdapter` sudah menerima callback per id; pola yang sama bisa dipakai.

### T2.1 — Grid thumbnail — ✅ 2026-12-04
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL
- Test: - (task tanpa unit test); `testDebugUnitTest` ✅ BUILD SUCCESSFUL sebagai cek regresi
- Uji manual (emulator API 37, renderer GPU `emulation`):
  - 53 gambar diimpor lewat File ("Select all" di DocumentsUI; 50 salinan PNG 1080×2400 di `/sdcard/Pictures/grid50/` + 3 PNG uji lama, dibiarkan untuk task berikutnya) → Kelola tampil grid 2 kolom, nomor 1–53, judul "53 gambar", Lanjut aktif ✅
  - Scroll (8 fling atas/bawah, `dumpsys gfxinfo`), cache Coil hangat: 21% janky, p50 26 ms, 0 "slow bitmap upload". Pembanding aplikasi Settings di emulator yang sama: 20% janky, p50 30 ms. Putaran pertama (cache dingin, decode berjalan) 36% janky, p50 32 ms. Kesimpulan: lancar setara aplikasi sistem; angka absolut dibatasi renderer software emulator. Cek di perangkat fisik tetap disarankan (T7.2).
  - Rotasi ke lanskap → 3 kolom (lebar ≥ 600dp), 53 item & judul "53 gambar" tetap ✅
  - Lanjut → "Pengaturan PDF"; Back → kembali "53 gambar" ✅ (lihat catatan bug judul)
  - `logcat -b crash` tanpa entri aplikasi ini ✅. Rotasi otomatis emulator dikembalikan ke 1.
- File baru: `ui/manage/ImageAdapter.kt`, `res/layout/item_image.xml`
- File diubah: `ui/manage/ManageFragment.kt`, `res/layout/fragment_manage.xml`, `res/values/strings.xml`, `res/values/dimens.xml`
- Catatan:
  - `ImageAdapter`: `ListAdapter<Cell>` dengan `Cell(image, number)`; `submitImages(images)` memetakan ke nomor 1-based. `DiffUtil` berdasarkan `image.id`. Jika hanya nomor yang berubah (hapus/pindah di T2.2/T2.3), `getChangePayload` mengirim payload `number` sehingga hanya badge yang diperbarui, tanpa memuat ulang thumbnail. Adapter tidak memodifikasi list. Tanpa stable ids (hash UUID berisiko tabrakan; `ListAdapter` tidak membutuhkannya).
  - Thumbnail: `ImageView.load(uri)` Coil 3; ukuran permintaan otomatis dari ukuran view (`ViewSizeResolver`), jadi hanya bitmap seukuran sel yang di-decode. Sel tinggi tetap `manage_thumbnail_height` (176dp) + `fitCenter` → rasio terjaga dan tinggi baris stabil saat scroll. Latar `?attr/colorSurfaceContainerHighest` sebagai placeholder. Rotasi `totalRotation` belum diterapkan (T2.5); item tidak valid belum diberi penanda (T2.6).
  - Badge nomor: `MaterialCardView` kecil (`colorPrimaryContainer`), sehingga tidak perlu drawable baru. `contentDescription` gambar = "Gambar n"; badge `importantForAccessibility=no`.
  - Jumlah kolom dihitung di kode (`screenWidthDp >= 600` → 3, selain itu 2) agar tidak perlu folder `values-w600dp/` baru.
  - Lanjut aktif jika ada ≥ 1 gambar `isValid`. Menggantikan tombol sementara T0.3; letaknya di bawah grid (LinearLayout, RecyclerView `weight=1`).
  - **Bug judul yang ditemukan & diperbaiki:** `setupActionBarWithNavController` memasang label tujuan ("Kelola Gambar") dan bisa berjalan *setelah* Fragment sudah STARTED (terlihat saat kembali dari Pengaturan), sehingga judul dari `render` tertimpa. Solusi: `ManageFragment` mendaftarkan `OnDestinationChangedListener` sendiri di `onViewCreated` (dilepas di `onDestroyView`); karena didaftarkan setelah listener `MainActivity`, ia berjalan sesudahnya dan memasang ulang "n gambar". Judul hanya diubah jika `currentDestination` = Kelola, jadi update state yang terlambat tidak menimpa judul layar lain.
  - Adapter disimpan sebagai field Fragment dan dilepas dari RecyclerView di `onDestroyView` agar view lama tidak bocor.
  - **Untuk T2.2:** `ManageFragment` belum meng-collect `session.events` (lihat catatan T1.4/T1.5); wajib ditambahkan bersama FAB Tambah. FAB perlu diberi ruang di atas tombol Lanjut / padding bawah RecyclerView.

### T1.5 — Kamera & FileProvider — ✅ 2026-12-02
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL
- Test: `testDebugUnitTest` ✅ BUILD SUCCESSFUL; 52 test, 0 gagal (`SessionViewModelTest` kini 22: +8 untuk kamera)
- Uji manual (emulator API 37, kamera bawaan `com.android.camera2`):
  - Ambil Foto → kamera terbuka tanpa dialog izin; file kosong `cache/camera/IMG_<timestamp>.jpg` dibuat sebelum kamera tampil ✅
  - Batal (Back) → tetap di Beranda, file 0 byte terhapus (`cache/camera` kosong) ✅
  - Foto + Done → ke Kelola; file 1440×1920 (resolusi penuh kamera emulator, ~64 KB), bukan thumbnail ✅
  - Perubahan konfigurasi saat kamera terbuka (`wm density`; rotasi tidak bisa dipakai karena aplikasi kamera mengunci potret): Activity dibuat ulang (`wm_on_destroy_called` → `wm_on_create_called`), hasil diterima instance baru, foto masuk sesi ✅
  - Process death saat kamera terbuka (`run-as ... kill`): setelah Done, proses dibuat ulang, URI tertunda dipulihkan dari `SavedStateHandle`, foto masuk sesi, "Lanjutkan (4 gambar)" ✅
  - Manifest gabungan tanpa `CAMERA`/izin penyimpanan ✅; buffer `logcat -b crash` kosong ✅
  - 4 foto uji dibiarkan di `cache/camera` emulator (berguna untuk M2). Pengaturan emulator dikembalikan: density reset, auto-rotate 1, "Don't keep activities" 0.
- File baru: `data/storage/TempFileManager.kt`, `res/xml/file_paths.xml`, `domain/repository/TempFileRepository.kt`
- File diubah: `AndroidManifest.xml` (provider), `ui/home/HomeFragment.kt`, `ui/SessionViewModel.kt`, `di/AppContainer.kt`
- File diubah di luar daftar "File" (alasan teknis):
  - `domain/repository/TempFileRepository.kt` (baru): kontrak agar ViewModel tidak meng-import `data/` dan bisa diuji dengan fake; **dipilih pengguna** (DECISIONS D23).
  - `di/ViewModelFactory.kt`: meneruskan `tempFileRepository` ke `SessionViewModel`.
  - `res/layout/fragment_home.xml`: tombol Ambil Foto tidak lagi `enabled=false`.
  - `res/values/strings.xml`: `camera_not_available`, `camera_prepare_failed` (spec 04 melarang teks hardcode).
  - `test/.../ui/SessionViewModelTest.kt`: konstruktor baru + 8 test kamera.
  - `docs/DECISIONS.md`: D23.
- Catatan:
  - `TempFileRepository` (Kotlin murni) memakai **URI String**, sama dengan `ImageItem.uri`: `createCameraFile(): String?` (null jika gagal), `fileSize(uri)`, `deleteFile(uri)`, `clearCamera()`. Tidak ada method yang melempar exception. Spec menyebut `deleteFile(path)`; dipakai URI supaya pemanggil (mis. hapus item `isTempFile` di T2.2) cukup memberi `item.uri`.
  - `TempFileManager`: `cache/camera/IMG_yyyyMMdd_HHmmss_SSS.jpg` (+ `_n` jika nama sudah ada), URI via `FileProvider.getUriForFile`, authority `packageName + ".fileprovider"` (= `${applicationId}.fileprovider`; BuildConfig tidak dipakai). URI → File hanya untuk authority sendiri, segmen `camera/<nama>`, dan dicek dengan canonical path, sehingga URI lain (galeri, `..`) diabaikan dan **tidak pernah dihapus**.
  - `file_paths.xml` baru berisi `<cache-path name="camera" path="camera/">`. Folder `export/` (untuk Bagikan, T5.5) ditambahkan nanti.
  - Alur: `HomeFragment` → `session.prepareCamera()` → ViewModel membuat file, menyimpan URI ke key `pending_camera_uri` di `SavedStateHandle`, lalu mengirim `SessionEvent.LaunchCamera(uri)` → Fragment `takePicture.launch(uri)` → callback `session.onCameraResult(saved)`. `onCameraResult` mengambil & menghapus URI tertunda; `true` + file > 0 byte → `addImages([uri], isTemp = true)` (memicu `ImportFinished` → navigasi ke Kelola), selain itu file dihapus. Tanpa URI tertunda → diabaikan.
  - `prepareCamera()` mengabaikan ketukan ganda selama file sedang dibuat, dan menghapus sisa URI tertunda lama (hasil yang tidak pernah datang) sebelum membuat yang baru.
  - Event baru: `LaunchCamera(uri)` dan `CameraFileFailed` (gagal membuat file → Snackbar "Gagal menyiapkan kamera"). `ActivityNotFoundException` ditangkap di Fragment → `onCameraResult(false)` (hapus file) + Snackbar "Tidak ada aplikasi kamera".
  - Tombol Ambil Foto nonaktif saat `isLoading`, sama seperti Impor.
  - **Untuk T2.2:** FAB Tambah → Kamera memakai `prepareCamera`/`onCameraResult` yang sama; `ManageFragment` wajib meng-collect `events` dan menangani `LaunchCamera`/`CameraFileFailed` (lihat juga catatan T1.4 soal `ImportFinished`). Peluncur dipindah ke helper bersama di `ui/` sesuai T2.2.
  - `clearCamera()` sudah ada tetapi belum dipanggil; dipakai di T5.6 (Mulai Baru) dan saat aplikasi dibuka tanpa sesi aktif (spec 03 §9). Penghapusan file saat item dihapus dari sesi = T2.2.

### T1.4 — Beranda: impor galeri & file — ✅ 2026-12-02
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL
- Test: `testDebugUnitTest` ✅ BUILD SUCCESSFUL; 44 test, 0 gagal (`SessionViewModelTest` kini 14: +4 untuk event)
- Uji manual (emulator API 37, 3 PNG uji dibuat dengan `screencap` di `/sdcard/Pictures/test_{1,2,3}.png`, dibiarkan untuk task berikutnya):
  - Galeri (Photo Picker): batal → tetap di Beranda ✅; pilih 1 gambar → otomatis ke Kelola ✅
  - Kembali ke Beranda: sesi tetap, tombol "Lanjutkan (1 gambar)" muncul, tidak ada navigasi ganda dari event basi ✅
  - File (DocumentsUI): pilih 3 gambar sekaligus → ke Kelola; kembali → "Lanjutkan (4 gambar)" ✅; batal → tetap di Beranda ✅
  - Tombol Lanjutkan → Kelola ✅; buffer `logcat -b crash` kosong ✅
- File baru: `domain/model/SupportedImageFormats.kt`
- File diubah: `ui/home/HomeFragment.kt`, `res/layout/fragment_home.xml`, `res/values/strings.xml`, `ui/SessionViewModel.kt` (diizinkan pengguna), `data/image/ImageMetadataReader.kt` (pindah daftar MIME, diminta pengguna), `test/.../ui/SessionViewModelTest.kt`
- File diubah di luar daftar "File" (alasan teknis):
  - `res/values/dimens.xml`: tambah `home_illustration_size` (144dp); spec 04 §1 melarang ukuran hardcode di layout.
  - `SessionViewModelTest.kt`: test untuk event baru di `SessionViewModel`.
- `ViewModelFactory.kt` tidak perlu diubah.
- Catatan:
  - **Event satu kali:** `sealed interface SessionEvent { ImportFinished(addedCount) }`, `SessionViewModel.events: Flow<SessionEvent>` dari `Channel(BUFFERED).receiveAsFlow()`. Dikirim **sekali per gelombang impor**: saat semua `addImages` yang tumpang-tindih selesai (`activeLoads == 0`) dan ada ≥ 1 gambar masuk. Dengan begitu tidak ada event sisa di buffer yang bisa memicu navigasi tak terduga saat pengguna kembali ke Beranda. Event yang terjadi saat view tidak STARTED (mis. rotasi) menunggu di buffer, tidak hilang.
  - **Untuk M2 (T2.2, tambah gambar dari Kelola):** `addImages` dari Kelola juga mengirim `ImportFinished`. Karena `receiveAsFlow` hanya mengirim ke satu kolektor, `ManageFragment` sebaiknya ikut meng-collect `events` (dan mengabaikan `ImportFinished`) agar event tidak tertinggal di buffer lalu diterima Beranda.
  - `HomeFragment`: `session` lewat `navGraphViewModels(R.id.nav_graph) { ViewModelFactory }` (langkah 5 T1.3 kini terpasang). State & event di-collect dalam `repeatOnLifecycle(STARTED)`.
  - Pilihan sumber impor memakai `PopupMenu` (item dibuat di kode dari `strings.xml`), jadi tidak perlu file `res/menu` baru. Spec 04 mengizinkan "bottom sheet/menu".
  - Galeri: `PickMultipleVisualMedia(maxItems)` + `ImageOnly`. `maxItems` = `MediaStore.getPickImagesMaxLimit()` jika API 33+ atau API 30–32 dengan SDK extension R ≥ 2 (cek yang sama dengan contract AndroidX), selain itu 100; minimal 2 karena contract menolak ≤ 1.
  - File: `OpenMultipleDocuments` dengan MIME dari `domain/model/SupportedImageFormats.MIME_TYPES`. Atas permintaan pengguna, daftar MIME dipindah dari `ImageMetadataReader.SUPPORTED_MIME_TYPES` ke `SupportedImageFormats` (object murni Kotlin, `MIME_TYPES` + `isSupported(mime)`), sehingga `HomeFragment` dan `ImageMetadataReader` sama-sama memakai domain: satu sumber kebenaran, dan UI tidak mengimpor dari `data/`.
  - `takePersistableUriPermission(READ)` dicoba untuk tiap URI di `try/catch (SecurityException)`; gagal → akses hanya selama sesi.
  - Saat `isLoading`: `CircularProgressIndicator` tampil, tombol Impor nonaktif, tombol Lanjutkan disembunyikan.
  - Tombol Ambil Foto tampil nonaktif sampai T1.5. Tombol sementara "Lanjut" dari T0.3 dihapus dari Beranda (`action_next` tetap dipakai layar lain).
  - Ilustrasi sementara memakai `@drawable/ic_launcher_foreground` (dekoratif, `importantForAccessibility="no"`); ilustrasi khusus bisa dibuat di T6.3.

### T1.3 — LoadImagesUseCase & SessionViewModel — ✅ 2026-12-02
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL
- Test: `testDebugUnitTest` ✅ BUILD SUCCESSFUL; 40 test, 0 gagal (`ImageListOpsTest` 17, `LoadImagesUseCaseTest` 6, `SessionViewModelTest` 10, `ImageItemTest` 6, `ExampleUnitTest` 1)
- File baru: `domain/usecase/LoadImagesUseCase.kt`, `domain/model/ImageListOps.kt`, `ui/SessionViewModel.kt`, `test/.../domain/model/ImageListOpsTest.kt`, `test/.../domain/usecase/LoadImagesUseCaseTest.kt`, `test/.../ui/SessionViewModelTest.kt`
- File diubah: `di/ViewModelFactory.kt`
- Catatan:
  - `LoadImagesUseCase(repository, newId = { UUID.randomUUID().toString() })`: `invoke(uris, isTemp)` mengisi `id` lewat `copy(id = newId())`; urutan = urutan input; input kosong tidak memanggil repository. `newId` bisa diganti di test. `java.util.UUID` bukan import Android.
  - `ImageListOps` (object, fungsi murni, tidak memutasi input): `add(list, items, index = list.size)` (index di-*clamp*, untuk Urungkan di T2.2), `remove(list, id)`, `move(list, from, to)` (hasil: item berada di index `to`), `rotate(list, id)` (`userRotation` +90 searah jarum jam, 270 → 0; `exifRotation` tidak disentuh). Id/index tidak valid → list yang sama dikembalikan (tidak crash oleh event UI yang basi).
  - `SessionViewModel(savedStateHandle, loadImages)`: `state: StateFlow<SessionState(images, isLoading)>`; aksi `addImages(uris, isTemp)` (list kosong diabaikan). `isLoading` memakai penghitung, jadi tetap `true` sampai semua pemuatan yang tumpang-tindih selesai.
  - **SavedStateHandle:** setiap perubahan daftar disimpan ke key `session_images` sebagai String lewat `ImageItemsCodec` (internal, di `SessionViewModel.kt`). Format manual tanpa library: token `<panjang>:<teks>` atau `~` untuk null, diawali versi format `1`. Aman untuk karakter apa pun di URI/nama file; data rusak/versi tidak dikenal → list kosong (tidak crash). Dipulihkan di konstruktor.
  - Use case dirakit di `ViewModelFactory` (`LoadImagesUseCase(appContainer().imageRepository)`), bukan di `AppContainer`, karena use case ringan dan tanpa state; `AppContainer` tidak diubah.
  - **Langkah 5 (Fragment mengambil ViewModel dengan `navGraphViewModels`) belum dipasang di Fragment** karena file Fragment tidak ada di baris "File" T1.3. Dipasang di T1.4: `private val session: SessionViewModel by navGraphViewModels(R.id.nav_graph) { ViewModelFactory }`.
  - **Untuk T1.4:** belum ada event satu kali "impor selesai" untuk navigasi ke Kelola; bisa ditambahkan di T1.4 (mis. `Channel` → `receiveAsFlow()`, sesuai spec 01 §1).
  - Penandaan URI yang tidak bisa dibaca lagi setelah process death (spec 03 §8) belum dilakukan; itu bagian T6.2.
  - Peringatan IDE "never used" untuk `addImages` dan fungsi `ImageListOps` wajar sampai T1.4/M2.

### T1.2 — ImageMetadataReader & ImageRepositoryImpl — ✅ 2026-12-02
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL
- Test: - (task tanpa unit test); `testDebugUnitTest` tetap ✅ sebagai cek regresi
- File baru: `data/image/ImageMetadataReader.kt`, `data/repository/ImageRepositoryImpl.kt`
- File diubah: `di/AppContainer.kt`
- Catatan:
  - `ImageMetadataReader(contentResolver).read(uri, isTemp): ImageItem` — blocking, tidak pernah melempar exception. Setiap langkah (query kolom, `getType`, decode bounds, EXIF) punya `try/catch` sendiri, jadi kegagalan satu langkah hanya mengosongkan field-nya.
  - Valid jika MIME ∈ {`image/jpeg`, `image/png`, `image/webp`} **dan** `inJustDecodeBounds` memberi lebar & tinggi > 0 (spec 03 §1). Daftar MIME ada di `ImageMetadataReader.SUPPORTED_MIME_TYPES`.
  - MIME: `ContentResolver.getType`; jika null, fallback ke `outMimeType` dari decode bounds (detail implementasi kecil, bukan dari spesifikasi).
  - Query kolom memakai projection `null` karena document provider bisa menolak kolom yang tidak dikenal (mis. `DATE_TAKEN`); kolom yang tidak ada dibiarkan null.
  - Tanggal: EXIF `DateTimeOriginal` (+ `OffsetTimeOriginal` jika ada, selain itu zona waktu perangkat) → `DATE_TAKEN` (ms) → `DATE_MODIFIED` (detik ×1000) → `DocumentsContract.Document.COLUMN_LAST_MODIFIED` (ms, untuk file dari document provider/file manager; ditambahkan atas permintaan pengguna).
  - Rotasi EXIF: `ExifInterface(InputStream).rotationDegrees`; nilai di luar 0/90/180/270 dianggap 0.
  - **Untuk T1.3:** `ImageRepositoryImpl` mengembalikan item dengan `id = ""`; `LoadImagesUseCase` wajib mengisinya dengan UUID (`copy(id = ...)`). Urutan hasil = urutan input. Berjalan di `dispatchers.io`, dengan `ensureActive()` per gambar agar bisa dibatalkan.
  - `AppContainer.imageRepository` dibuat `by lazy`. Peringatan IDE "never used" wajar sampai T1.3.

### T1.1 — Model ImageItem & kontrak ImageRepository — ✅ 2026-12-02
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL
- Test: `testDebugUnitTest` ✅ BUILD SUCCESSFUL; `ImageItemTest` 6 test, 0 gagal
- File baru: `domain/model/ImageItem.kt`, `domain/repository/ImageRepository.kt`, `test/.../domain/model/ImageItemTest.kt`
- Catatan:
  - `ImageItem` sama persis dengan `spec/01-architecture.md` §3 (termasuk `totalRotation`, `orientedWidth`, `orientedHeight`).
  - `ImageRepository.loadMetadata(uris, isTemp)`: KDoc menegaskan urutan hasil = urutan input dan gambar gagal dibaca dikembalikan dengan `isValid = false` (bukan exception), sesuai langkah T1.2.
  - Test mencakup: tanpa rotasi, penjumlahan EXIF + user, wrap di 360, dimensi tetap di 0/180, tertukar di 90/270, gambar persegi.
  - Tidak ada import Android di `domain/` (dicek dengan grep).
  - Peringatan IDE "never used" untuk `ImageRepository` wajar; dipakai mulai T1.2.

### T0.4 — Application, AppContainer, ViewModelFactory — ✅ 2026-12-02
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL
- Test: - (task tanpa unit test)
- Uji manual (emulator API 37): APK dipasang, cold start `MainActivity` sukses dan menjadi activity teratas; buffer `logcat -b crash` kosong ✅. Perilaku tidak berubah karena `AppContainer` lazy dan belum diakses siapa pun.
- File baru: `core/DispatcherProvider.kt`, `di/AppContainer.kt`, `di/ViewModelFactory.kt`
- File diubah: `JpgToPdfApp.kt`
- Catatan:
  - `DispatcherProvider`: interface `main`/`io`/`default`; implementasi produksi `object DefaultDispatcherProvider` (`Dispatchers.Main/IO/Default`). Unit test nanti cukup membuat implementasi sendiri dengan `TestDispatcher`.
  - `AppContainer(context)`: menyimpan `context.applicationContext` sebagai `private val appContext` (private agar Context tidak bocor ke ViewModel; repository dirakit di dalam container), dan `val dispatchers: DispatcherProvider`.
  - `JpgToPdfApp.container` dibuat `by lazy`, sehingga baru dibuat saat ViewModel pertama memintanya.
  - `ViewModelFactory` adalah `object : ViewModelProvider.Factory` yang meneruskan ke `viewModelFactory { initializer { ... } }` (DSL lifecycle berbasis `CreationExtras`). Di dalam `initializer`, `SavedStateHandle` diambil lewat `createSavedStateHandle()` dan container lewat ekstensi private `CreationExtras.appContainer()` (dari `APPLICATION_KEY`). Pemakaian: `by viewModels { ViewModelFactory }` atau `by navGraphViewModels(R.id.nav_graph) { ViewModelFactory }`. ViewModel yang belum didaftarkan → `IllegalArgumentException`.
  - **Untuk T1.3:** daftarkan `SessionViewModel` dengan menambah satu `initializer { SessionViewModel(createSavedStateHandle(), appContainer()....) }` di `ViewModelFactory.kt` (import `androidx.lifecycle.viewmodel.initializer` dan `androidx.lifecycle.createSavedStateHandle`).
  - Peringatan IDE "never used" untuk `appContext`, `dispatchers`, dan `appContainer()` wajar; semuanya baru dipakai mulai T1.2/T1.3.

### T0.3 — Navigasi & 4 Fragment kosong — ✅ 2026-12-02
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL
- Test: - (task tanpa unit test)
- Uji manual (emulator API 37, Dynamic Color aktif): Beranda → Kelola → Pengaturan → Ekspor lewat tombol "Lanjut" ✅; kembali lewat tombol Up toolbar dan Back sistem ✅; rotasi potret↔lanskap di Ekspor dan Pengaturan tidak crash, back stack & judul tetap ✅; buffer `logcat -b crash` kosong ✅
- File baru: `MainActivity.kt`, `ui/home/HomeFragment.kt`, `ui/manage/ManageFragment.kt`, `ui/settings/SettingsFragment.kt`, `ui/export/ExportFragment.kt`, `res/layout/activity_main.xml`, `res/layout/fragment_{home,manage,settings,export}.xml`, `res/navigation/nav_graph.xml`
- File diubah di luar daftar "File" (alasan teknis):
  - `AndroidManifest.xml`: mendaftarkan `MainActivity` sebagai launcher; tanpa ini aplikasi tidak punya layar.
  - `res/values/strings.xml`: tambah `action_next` ("Lanjut") karena `spec/04-ui.md` §1 melarang teks hardcode di layout. String ini bisa dipakai lagi untuk tombol Lanjut permanen di M2.
- Catatan:
  - `nav_graph.xml`: `homeFragment` (start) → `manageFragment` → `settingsFragment` → `exportFragment`, dengan action `action_home_to_manage`, `action_manage_to_settings`, `action_settings_to_export`. Label tujuan = `title_*`, dipakai sebagai judul toolbar.
  - `MainActivity`: `MaterialToolbar` dipasang dengan `setSupportActionBar` + `setupActionBarWithNavController`; Up ditangani di `onSupportNavigateUp`. Beranda adalah top-level (tanpa tombol Up). Karena memakai ActionBar, Fragment nanti bisa menambah menu (mis. Urutkan di T2.4) lewat `MenuProvider`.
  - **Edge-to-edge:** targetSdk 37 memaksa edge-to-edge di API 35+, sehingga toolbar tertimpa status bar jika insets tidak ditangani. `MainActivity` memanggil `enableEdgeToEdge()` (perilaku sama di API 26–34) dan memberi padding dari insets `systemBars | displayCutout`: atas/kiri/kanan ke `app_bar`, bawah/kiri/kanan ke `nav_host_fragment`. Insets di-consume di sini, sehingga Fragment tidak menerimanya. Terverifikasi: toolbar mulai di bawah status bar, konten berakhir di atas navigation bar.
  - **Perlu diperhatikan nanti:** insets keyboard (IME) belum ditangani. Di API 35+ `adjustResize` tidak lagi mengecilkan jendela edge-to-edge, jadi saat input teks ditambahkan (input mm kustom di T4.1, nama file di T5.2) bagian bawah layar perlu memperhitungkan `WindowInsetsCompat.Type.ime()`.
  - Fragment memakai `Fragment(R.layout.x)` + `XBinding.bind(view)` di `onViewCreated`; `_binding = null` di `onDestroyView`.
  - Tombol "Lanjut" sementara hanya ada di Beranda, Kelola, Pengaturan. Ekspor adalah layar terakhir, jadi tanpa tombol Lanjut. Binding di `ExportFragment` belum dipakai (peringatan IDE "never used") sampai M5.
  - Tombol Lanjut mengecek `currentDestination` sebelum `navigate()` agar ketukan ganda tidak memicu `IllegalArgumentException`.
  - Root `activity_main` memakai `LinearLayout` (bukan `CoordinatorLayout`) karena belum ada konten yang di-scroll; efek *lift on scroll* AppBar bisa ditinjau di M6.
  - **Verifikasi visual T0.2 (tertunda):** mode terang & gelap dicek di emulator API 37 dan tampil benar (latar, teks toolbar, tombol, ikon status bar menyesuaikan). Karena API 37 memakai Dynamic Color, palet statis aplikasi (API 26–30) belum dicek visual; dapat dicek di emulator API ≤ 30 (mis. di T6.3).

### T0.2 — Tema Material 3 & strings — ✅ 2026-12-02
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL (`JpgToPdfApp` terkompilasi; source Kotlin `main` pertama, sekaligus membuktikan D22 bekerja)
- Test: - (task tanpa unit test)
- File diubah: `res/values/colors.xml`, `res/values/themes.xml`, `res/values/strings.xml`, `res/values-night/themes.xml`, `AndroidManifest.xml`
- File baru: `res/values/dimens.xml`, `res/values-night/colors.xml`, `JpgToPdfApp.kt`
- Catatan:
  - Tema `Theme.JpgToPdf` ← `Base.Theme.JpgToPdf` ← `Theme.Material3.DayNight.NoActionBar`. Pemetaan peran warna M3 hanya di `Base.Theme.JpgToPdf` (values/); nilai light di `values/colors.xml`, dark di `values-night/colors.xml` dengan nama sama (`md_theme_*`). `values-night/themes.xml` hanya mengatur ikon status/navigation bar terang.
  - Palet: tonal palette M3 dari seed biru (primary light `#415F91`, dark `#AAC7FF`).
  - Warna template lama (`purple_*`, `teal_*`, `black`, `white`) dan tema `Theme.JPGToPDFConverter` dihapus; hanya dipakai tema lama.
  - `JpgToPdfApp` memanggil `DynamicColors.applyToActivitiesIfAvailable(this)`; didaftarkan di manifest (`android:name`).
  - `strings.xml`: `app_name` + `title_home` (Beranda), `title_manage` (Kelola Gambar), `title_settings` (Pengaturan PDF), `title_export` (Ekspor).
  - `dimens.xml`: skala spasi dasar `spacing_small/medium/large` (8/16/24dp).
  - **Belum diverifikasi visual:** "tampil benar di mode terang & gelap" belum bisa dicek karena belum ada Activity (dibuat di T0.3). Cek visual dilakukan di T0.3.

### T0.1 — Project & Gradle — ✅ 2026-12-02
- Build: `assembleDebug` ✅ BUILD SUCCESSFUL
- Test: `testDebugUnitTest` ✅ (hanya `ExampleUnitTest`, untuk memastikan kompilasi Kotlin jalan)
- Versi: Android Studio template "No Activity"; AGP 9.5.3 (built-in Kotlin); Kotlin (KGP) 2.4.21; Gradle 9.9.3; compileSdk/targetSdk 37; minSdk 26; JDK/jvmTarget 17
- Dependency (semua dari `spec/00-overview.md` §5): core-ktx 1.19.1, appcompat 1.8.0, material 1.14.0, activity-ktx 1.13.0, fragment-ktx 1.9.1, navigation 2.10.2, lifecycle 2.11.1, coroutines 1.11.0, recyclerview 1.4.0, Coil 3.6.3 (`io.coil-kt.coil3:coil`), exifinterface 1.4.2, documentfile 1.1.0, datastore-preferences 1.3.0, junit 4.13.2, coroutines-test 1.11.0, androidx.test.ext:junit 1.3.0, androidx.test:runner 1.7.0
- File diubah: `build.gradle.kts`, `app/build.gradle.kts`, `gradle/libs.versions.toml`, `.gitignore`, `app/src/test/.../ExampleUnitTest.kt`, `app/src/androidTest/.../ExampleInstrumentedTest.kt` (dipindah ke `com/kn/jpgtopdf`, deklarasi package diperbarui), folder kosong `app/src/main/java/com/kn/jpgtopdf`
- Tidak diubah: `settings.gradle.kts`, `gradle.properties`, `AndroidManifest.xml` (tidak perlu perubahan; package diatur lewat `namespace`)
- Catatan:
  - namespace & applicationId: `com.kn.jpgtopdfconverter` → `com.kn.jpgtopdf`.
  - AGP 9.5.3 bawaan memakai KGP 2.2.10, yang tidak bisa membaca metadata kotlin-stdlib 2.4.x dari library terbaru (error "incompatible version of Kotlin" saat compile Kotlin). Diperbaiki dengan `classpath(libs.kotlin.gradle.plugin)` 2.4.21 di `buildscript` root (cara resmi AGP 9). `assembleDebug` saja tidak mendeteksi masalah ini karena `main` belum punya source Kotlin.
  - `espresso-core` bawaan template dihapus karena tidak ada di daftar dependency yang diizinkan; diganti `androidx.test:runner`.
  - `viewBinding = true`; tidak ada Compose.
  - `.gitignore`: tambah `.kotlin` (folder cache Kotlin 2.x).
  - Nama tema masih `Theme.JPGToPDFConverter` dari template; diganti di T0.2.
  - Build CLI butuh `JAVA_HOME`; dipakai JBR Android Studio (`C:\Program Files\Android\Android Studio\jbr`).

<!--
### T0.1 — Project & Gradle — ✅ 2026-12-xx
- Build: assembleDebug ✅
- Test: -
- File diubah: ...
- Catatan: versi AGP x, Kotlin y, compileSdk z
-->

## Usulan (belum disetujui)

- **Penjaga canonical path untuk sisa jalur API 26–28 (dari T9.3):** `DocumentSaver.hasFile`, `hasEntries`, `delete`, dan `deleteFolderIfEmpty` juga membentuk path dari `relativeDir` + nama tanpa pemeriksaan canonical. Hari ini aman karena nama sudah dibersihkan `sanitize()` (T9.3) dan `relativeDir` hanya dibentuk dari nama itu. Usul: pakai `isWithinDirectory` yang sama di keempat fungsi itu, supaya `delete` tidak bisa menghapus berkas di luar folder ekspor bila suatu saat ada jalur baru yang memberi nama mentah. Belum dikerjakan: di luar lingkup T9.3.
- ✅ **Hapus dependency `androidx.documentfile` (dari T8.11)** — dihapus 2026-12-07, disetujui pengguna (D36). Tidak dipakai sejak D30 (`DocumentSaver` memakai MediaStore/File).
- ✅ **Diperbaiki 2026-12-06 (opsi pembersihan hanya saat proses baru, lihat log "Fix: cache dibersihkan hanya saat proses baru").** **Instance MainActivity ganda membersihkan cache (dari T8.5):** intent eksplisit tanpa kategori launcher (mis. `am start -n`, shortcut pihak ketiga) bisa membuat MainActivity kedua; ViewModel sesi barunya menganggap "aplikasi dibuka tanpa sesi" dan memanggil `clearAll()`, menghapus foto kamera milik instance lain. Usul: `android:launchMode="singleTask"` pada MainActivity, atau membersihkan cache hanya saat proses baru dimulai (di `Application`), bukan per ViewModel.
- ✅ **Dialog Mulai Baru tahan rotasi (dari T5.6)** — diputuskan pengguna 2026-12-06: dimasukkan ke **T6.2**; dikerjakan 2026-12-06 di T6.2 (juga pulih setelah process death). Dialog konfirmasi Mulai Baru di `ExportFragment` (`AlertDialog` biasa) hilang saat rotasi/recreate dan harus tetap terbuka setelahnya (mis. simpan flag di `onSaveInstanceState` lalu buka lagi, seperti viewer, atau `DialogFragment`). Dialog lihat gambar di `ManageFragment` **sudah** tahan rotasi (`viewerImageId` disimpan di `onSaveInstanceState` dan dibuka lagi), jadi tidak perlu diubah.
- ✅ **Unit test untuk T4.4** — disetujui & dikerjakan 2026-12-05 di T4.4. Usulan asli: `SettingsRepositoryImpl.sanitize` (margin di luar batas, settings tidak valid → default) dan `SessionViewModel` dengan `FakeSettingsRepository`: sesi baru memakai nilai tersimpan, nilai yang sudah diubah pengguna tidak ditimpa hasil muat, perubahan valid disimpan, nilai tidak valid tidak disimpan, nilai terakhir menang saat berubah cepat, `exportMode`/`quality` dipulihkan dari `SavedStateHandle`. Belum dikerjakan karena tidak diminta task.
- ✅ **Unit test pratinjau (dari T4.3)** — disetujui & dikerjakan 2026-12-05 di T4.3 (`SettingsPreviewTest`). Usulan asli: `SettingsViewModelTest` dengan `PdfRepository` palsu + waktu virtual: debounce (perubahan cepat → satu generate), settings tidak valid tidak memicu generate, koreksi halaman saat jumlah halaman berkurang, navigasi ‹ › di batas, pemetaan error. Belum dikerjakan karena tidak diminta task.
- ✅ **Unit test untuk T4.1** — disetujui & dikerjakan 2026-12-05 di T4.1 (`SettingsViewModelTest`, test codec di `SessionViewModelTest`).
- ✅ **Tata letak lanskap Pengaturan (dari T4.1)** — disetujui 2026-12-05, dimasukkan ke T6.3 langkah 5 (`milestones/M6-polish.md`).
- ✅ **Diputuskan 2026-12-05: opsi 2** → `DECISIONS.md` D26, task T3.6. Catatan asli di bawah dipertahankan sebagai riwayat.
- **Ukuran PDF (dari T3.5):** dengan `PdfDocument` saat ini, 10 foto 8–16 MP menjadi 128/39/17 MB untuk HIGH/BALANCED/SMALL, karena bitmap disimpan lossless. Menurunkan DPI saja tidak cukup (ukuran ~ sebanding DPI²: SMALL 72 DPI ≈ 9,6 MB, 50 DPI ≈ 4,6 MB, tetapi kualitas cetak buruk). Pilihan:
  1. Ubah DPI (mis. HIGH 200, BALANCED 120, SMALL 72) → kira-kira 57/25/10 MB. Murah, tetapi tetap besar.
  2. Ganti engine penulisan PDF dengan penulis PDF minimal buatan sendiri yang menyematkan gambar sebagai JPEG (`DCTDecode`, `Bitmap.compress(JPEG, q)` per gambar) — tanpa dependency baru; kualitas = DPI + kualitas JPEG. Perkiraan ukuran jauh lebih kecil (mendekati ukuran JPEG sumber atau di bawahnya). Perubahan besar pada spec 02 §7 / 03 §4 dan `PdfGenerator`; pratinjau `PdfRenderer` tetap bisa dipakai.
  3. Library PDF pihak ketiga — perlu persetujuan dependency (aturan 7).
  Perlu keputusan pengguna sebelum M5 (ekspor).
- **Pesan batas gambar bertahan saat rotasi (dari T9.4):** Snackbar "Maksimal … foto per proyek" hilang saat layar dirotasi dan tidak diulang. Pilihan: (a) biarkan seperti sekarang (sama dengan pesan pemulihan T6.2); (b) jangan tandai "sudah tampil" sampai Snackbar ditutup, sehingga pesan muncul lagi di layar baru.
- **Pesan crop untuk foto terlalu besar (dari T9.4):** di editor, Crop pada foto yang melewati batas masih berbunyi "Foto ini tidak bisa dibaca, jadi tidak bisa di-crop." Bisa diganti dengan alasan batas (`InvalidImageText.sentence`), belum dikerjakan.
