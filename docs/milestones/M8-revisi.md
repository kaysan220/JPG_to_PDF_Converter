# M8 — Revisi Pengguna (2026-12-06)

**Tujuan:** menerapkan 14 revisi dari pengguna. Aturan penulisan: 1 halaman = 1 kelompok task, 1 revisi = 1 task.
**Urutan nomor ≠ urutan kerja.** M8 dikerjakan **setelah T6.3 selesai dan sebelum M7** (M7 menguji hasil akhir). Urutan kerja yang disarankan ada di bagian "Urutan kerja".
**Selesai jika:** semua T8.x ✅, spesifikasi lama sudah diperbarui sesuai kolom "Dokumen" tiap task, dan `DECISIONS.md` memuat D27–D35.

Keputusan pengguna 2026-12-06: (a) **CameraX**, (b) **crop buatan sendiri**, (c) **draft = file JSON di `filesDir`**, (d) **pertahankan 3 mode ekspor, buang pemilih lokasi**, (e) semua perubahan spesifikasi dicatat di `DECISIONS.md`.

Tanda **⚠ KONFLIK** = revisi bertentangan dengan spesifikasi lama. Pengguna sudah meminta revisinya, jadi spesifikasi lama **diganti**, bukan revisinya ditolak. Task yang bersangkutan wajib memperbarui dokumen yang disebut di "Dokumen".

## Urutan kerja
`T8.2 → T8.1 → T8.3 → T8.4 → T8.5 → T8.8 → T8.6 → T8.7 → T8.9 → T8.10 → T8.11 → T8.12 → T8.13 → T8.14 → T8.15`

Alasan: T8.2 membuat penyimpanan draft yang dibaca T8.1. T8.4 membuat penampil geser yang dipakai ulang T8.8. T8.6 (hapus ikon putar di daftar) harus setelah T8.8 supaya fitur putar tidak hilang di antara keduanya. T8.7 (teks "Klik foto…") setelah T8.8 supaya teksnya tidak menjanjikan fitur yang belum ada. T8.14 terakhir karena "Buat baru" (T8.11) menggantikan fungsi "Mulai Baru".

## Ringkasan konflik dengan spesifikasi lama
| Revisi | Bertentangan dengan | Keputusan |
|---|---|---|
| 2 | `04-ui` §2 ("kembali ke Beranda tidak menghapus sesi"); `00-overview` §3 di luar ruang lingkup: "penyimpanan proyek" | D29 |
| 1 | `04-ui` §3 Beranda ("Lanjutkan (n gambar)") | D29 |
| 3 | F07 / D18 (urutkan otomatis); `04-ui` §3 Kelola (menu Urutkan); T2.4 | D32 |
| 4 | `04-ui` §3 Kelola (dialog lihat gambar T2.6 tanpa hapus/geser) | D33 |
| 5 | `03-integrasi` §2 (kamera sistem `TakePicture`), §7 (tanpa izin `CAMERA`); `00-overview` §5 (daftar dependency); T1.5 | D27 |
| 6, 8 | F08 (putar 90° di daftar); T2.5 | D34 |
| 8 | `00-overview` §1 ("bukan editor foto") dan §3 di luar ruang lingkup: "crop"; `02-pdf-spec` §3–§7 (ukuran gambar terorientasi memperhitungkan crop) | D28 |
| 9 | F11 (Orientasi), F12 (Layout 1/2/4); `02-pdf-spec` §3; `04-ui` §3 Pengaturan | D31 |
| 11 | F20 (Simpan SAF); `03-integrasi` §6 langkah 2, §7 (tanpa izin penyimpanan); T5.3, T5.4 | D30 |
| 14 | `04-ui` §3 Ekspor ("Mulai Baru"); T5.6; dialog tahan rotasi (T6.2) | D35 |
| 7, 10, 12, 13 | Tidak ada | — |

## Asumsi (semua **disetujui pengguna 2026-12-06**, bersama D27–D35; jika kenyataan di lapangan berbeda, berhenti dan tanya)
1. **Draft tunggal.** Hanya ada satu draft; menyimpan draft baru menimpa yang lama. (Revisi 1 menyebut "Draft (jumlah foto)", bukan daftar draft.)
2. **Revisi 9:** setelah Orientasi dan Gambar per halaman dihapus, nilainya dikunci ke `Orientation.AUTO` + `LayoutPreset.ONE` (1 gambar per halaman, halaman mengikuti bentuk gambar). Kode domain 2/4 per halaman **tidak dihapus** (tidak aktif).
3. **Revisi 7/8:** "Klik foto" di Pengaturan = ketuk halaman pratinjau; editor terbuka di gambar pada halaman itu.
4. **Revisi 11:** "Buat baru" = mengosongkan sesi (termasuk draft tersimpan) dan kembali ke Beranda **tanpa dialog**, karena hasil sudah tersimpan.
5. **Revisi 11:** mode "per gambar (folder)" menyimpan ke subfolder `Documents/JPG to PDF/<nama>/`; "ZIP" ke `Documents/JPG to PDF/<nama>.zip`. Bagikan tetap ada.
6. **Revisi 12:** menutup dialog tanpa memilih (Back/tap luar) = batal, PDF tidak dibuat.
7. **Revisi 11 di API 26–28:** menulis ke `Documents` butuh izin `WRITE_EXTERNAL_STORAGE` (hanya `maxSdkVersion="28"`, diminta saat Buat PDF). API 29+ memakai `MediaStore` tanpa izin.
8. **Revisi 4:** geser antar foto memakai `RecyclerView` + `PagerSnapHelper` (sudah diizinkan), bukan ViewPager2 (tidak ada di daftar dependency).

---

## T8.1 — Beranda: "Draft (jumlah foto)" (revisi 1)
**⚠ KONFLIK:** `04-ui` §3 Beranda ("Lanjutkan (n gambar)"). Maknanya berubah: tombol kini menunjukkan draft persisten, bukan sekadar sesi yang sedang berjalan.
**Baca:** `04-ui` §3 Beranda; `PROGRESS.md` log T6.2 (pemulihan sesi)
**File:** `ui/home/HomeFragment.kt`, `res/layout/fragment_home.xml`, `res/values/strings.xml`, `ui/SessionViewModel.kt` (`draftCount`, `openDraft()`)
**Dokumen:** `04-ui` §3 Beranda
**Prasyarat:** T8.2 (penyimpanan draft).

Langkah:
1. Ganti teks tombol `button_continue` dari "Lanjutkan (n gambar)" menjadi "Draft (n foto)"; string dengan plural/format `n`.
2. Tombol tampil hanya jika ada draft (jumlah foto > 0), baik draft tersimpan maupun sesi yang sedang berjalan.
3. Ketuk → draft dimuat ke sesi (URI dicek ulang seperti T6.2) lalu navigasi ke Kelola.
4. (Disetujui 2026-12-06, dari T8.2) `openDraft()` menandai sesi berasal dari draft; jika sesi itu dibuang dengan "Ya (hapus)" (`discardProject()`), draft tersimpan **dan** foto draft-nya ikut dihapus. Sesi yang tidak berasal dari draft: "Ya" tidak menyentuh draft tersimpan. Tanda ini ikut `SavedStateHandle`.

**Selesai jika:** build sukses; tidak ada teks "Lanjutkan" tersisa; tombol hilang saat tidak ada draft; jumlah benar setelah proses dimatikan lalu aplikasi dibuka lagi.
**Test:** unit — `SessionViewModelTest`: `draftCount` dari `FakeDraftRepository` (0, n, berubah setelah simpan/buang). Manual: simpan draft 3 foto → matikan proses → buka → "Draft (3 foto)" → ketuk → 3 foto di Kelola.

---

## T8.2 — Kelola: dialog "Tinggalkan dan buang proyek?" + penyimpanan draft (revisi 2)
**⚠ KONFLIK:** `04-ui` §2 (kembali dari Kelola tidak menghapus sesi) dan `00-overview` §3 ("penyimpanan proyek" di luar ruang lingkup). Keduanya diganti (D29).
**Baca:** `03-integrasi` §8–§9; `PROGRESS.md` log T6.2 (dialog tahan rotasi & process death)
**File:**
- baru: `domain/repository/DraftRepository.kt`, `domain/model/DraftCodec.kt` (JSON, berversi, pure Kotlin), `data/repository/DraftRepositoryImpl.kt` (`filesDir/draft/draft.json`, tulis atomik: tulis ke `.tmp` lalu rename)
- ubah: `data/storage/TempFileManager.kt` (pindahkan foto kamera dari `cache/camera/` ke `filesDir/draft/photos/` saat draft disimpan), `ui/manage/ManageFragment.kt`, `ui/SessionViewModel.kt`, `di/AppContainer.kt`, `di/ViewModelFactory.kt`, `strings.xml`
- di luar daftar (alasan teknis): `MainActivity.kt` — tombol Up toolbar (`onSupportNavigateUp`) harus lewat jalur dialog yang sama dengan Back sistem.
**Dokumen:** `04-ui` §2; `00-overview` §3 & §4 (baris Database/penyimpanan); `03-integrasi` §8 (tambah baris "Draft") dan §9

Langkah:
1. Back sistem (`OnBackPressedCallback`) dan Up di Kelola: jika sesi berisi gambar → dialog "Tinggalkan dan buang proyek?" dengan tombol **Ya (hapus)** / **Tidak (tetap di sini)** / **Simpan draft**. Sesi kosong → langsung kembali.
2. **Ya:** kosongkan sesi (sama seperti `startNew`) + hapus file sementara → Beranda. **Tidak:** tutup dialog. **Simpan draft:** tulis draft (gambar, urutan, rotasi, pengaturan; foto kamera disalin permanen) → Beranda.
3. Dialog tahan rotasi dan process death (pola flag `onSaveInstanceState` dari T6.2).
4. `DraftCodec` memuat nomor versi; field tak dikenal diabaikan agar kompatibel dengan crop (T8.8). File draft rusak → dianggap tidak ada draft (tidak crash).

**Selesai jika:** build sukses; ketiga tombol berfungsi; draft bertahan setelah proses dimatikan; foto kamera dalam draft tidak hilang saat cache dibersihkan.
**Test:** unit — `DraftCodecTest` (round-trip semua field, versi tak dikenal, data rusak → `null`), `DraftRepositoryImplTest` (simpan/baca/hapus, tulis atomik, file rusak), `SessionViewModelTest` (`saveDraft`, `discardProject`, Tidak tidak mengubah sesi). Manual: tiga pilihan dialog, rotasi saat dialog terbuka, process death saat dialog terbuka.

---

## T8.3 — Kelola: tampilan Grid/List menggantikan Urutkan (revisi 3)
**⚠ KONFLIK:** F07 / D18 (urutkan otomatis), `04-ui` §3 Kelola (menu Urutkan), T2.4, bagian uji urutkan di `05-testing`.
**Baca:** `04-ui` §3 Kelola; `03-integrasi` §3
**File:** `res/menu/menu_manage.xml` (hapus Urutkan, tambah toggle Grid/List), `ui/manage/ManageFragment.kt`, `ui/manage/ImageAdapter.kt` (dua tipe tampilan), `res/layout/item_image_list.xml` (baru), `ui/manage/ImageDragCallback.kt` (jalan di grid dan list), `ui/SessionViewModel.kt` (`viewMode`, hapus `sortBy`), `domain/usecase/SortImagesUseCase.kt` (hapus) + testnya, `strings.xml`, `drawable/ic_view_grid.xml`, `ic_view_list.xml`
**Dokumen:** `00-overview` §3 (F03, hapus F07); `04-ui` §3 Kelola; `05-testing`; `DECISIONS.md` (D18 ditandai "sebagian diganti D32")

Langkah:
1. Hapus menu Urutkan dan `SortImagesUseCase`.
2. Ikon toolbar mengganti Grid (2/3 kolom, perilaku sekarang) ↔ List (1 kolom, thumbnail kecil + nama + nomor). Ikon menunjukkan mode yang akan dipilih.
3. Mode tersimpan di `SavedStateHandle` (tahan rotasi/process death).
4. Seret untuk mengubah urutan, hapus, dan penanda tidak valid harus tetap berfungsi di kedua mode.

**Selesai jika:** build sukses; menu Urutkan hilang; bisa bolak-balik Grid/List tanpa kehilangan posisi scroll; drag & drop jalan di List; tidak ada referensi `SortImagesUseCase`.
**Test:** unit — `SessionViewModelTest`: toggle `viewMode`, bertahan setelah recreate. Hapus `SortImagesUseCaseTest`. Manual: 53 gambar di kedua mode, seret di List, rotasi.

---

## T8.4 — Kelola: ketuk foto → pratinjau dengan hapus & geser (revisi 4)
**⚠ KONFLIK:** `04-ui` §3 Kelola dan T2.6 (dialog lihat gambar tanpa hapus/geser) diganti.
**Baca:** `04-ui` §3 Kelola; log T2.6 & T6.2 (viewer tahan rotasi)
**File:** baru `ui/viewer/ImageViewerFragment.kt` (layar penuh), `res/layout/fragment_image_viewer.xml`, `res/layout/item_viewer_page.xml`, `ui/viewer/ViewerPageAdapter.kt` (`RecyclerView` horizontal + `PagerSnapHelper`); ubah `res/navigation/nav_graph.xml`, `ui/manage/ManageFragment.kt`, `domain/model/ImageListOps.kt` (`indexAfterRemove`), `strings.xml`; hapus `res/layout/dialog_image_viewer.xml`
**Dokumen:** `04-ui` §3 Kelola (dialog_image_viewer → layar pratinjau)
**Catatan:** dirancang agar T8.8 memakai ulang penampil ini (tambah toolbar edit).
**Catatan dari T8.1:** menghapus foto pada sesi yang dibuka dari draft (`session_from_draft`) **tidak boleh menghapus berkasnya** jika masih dipakai draft tersimpan (`filesDir/draft/photos/`). Sekarang `finalizeRemoval()` di `SessionViewModel` menghapus berkas itu sehingga draft menyebut foto yang hilang. Berlaku untuk hapus dari Kelola maupun dari penampil; tambahkan test `SessionViewModelTest`.

Langkah:
1. Ketuk item → `ImageViewerFragment` pada indeks item; judul "Gambar n dari N".
2. Geser kiri/kanan pindah foto; rotasi EXIF + putaran manual diterapkan; gambar tidak valid menampilkan pesan.
3. Ikon hapus di toolbar: hapus foto lalu pindah ke foto berikutnya (atau sebelumnya jika yang terakhir); jika habis → kembali ke Kelola. Snackbar **Urungkan** tetap berlaku.
4. Indeks tahan rotasi dan process death.

**Selesai jika:** build sukses; geser dan hapus bekerja di foto pertama, tengah, terakhir, dan satu-satunya.
**Test:** unit — `ImageListOpsTest.indexAfterRemove` (awal/tengah/akhir/satu-satunya), `SessionViewModelTest` hapus dari viewer + urungkan. Manual: geser 3+ foto, hapus tiap posisi, rotasi, gambar tidak valid.

---

## T8.5 — Kamera beruntun dengan CameraX (revisi 5)
**⚠ KONFLIK:** `03-integrasi` §2 (kamera sistem `TakePicture`, tanpa FileProvider izin), §7 ("jangan deklarasikan `CAMERA`"), `00-overview` §5 (dependency CameraX belum diizinkan), T1.5. Persetujuan dependency dari pengguna: 2026-12-06 (D27).
**Baca:** `03-integrasi` §2, §7, §9; log T1.5
**File:** `gradle/libs.versions.toml`, `app/build.gradle.kts` (`camera-core`, `camera-camera2`, `camera-lifecycle`, `camera-view`, versi dipilih dan dicatat di PROGRESS), `AndroidManifest.xml` (`CAMERA` + `uses-feature camera required="false"`), baru `ui/camera/CameraFragment.kt`, `res/layout/fragment_camera.xml` (`PreviewView`, tombol rana, penanda jumlah, tombol Selesai), `res/navigation/nav_graph.xml`, `ui/ImageSourceLauncher.kt` (izin runtime + fallback), `data/storage/TempFileManager.kt`, `ui/SessionViewModel.kt` (`addCapturedPhoto`), `strings.xml`
**Dokumen:** `00-overview` §5 (daftar dependency), `03-integrasi` §2 & §7, `DECISIONS.md` D27

Langkah:
1. Tombol Ambil Foto dan menu FAB Kamera membuka `CameraFragment` (minta izin `CAMERA` bila belum).
2. Tiap jepretan: simpan JPEG ke `cache/camera/IMG_<timestamp>.jpg`, **langsung masuk sesi** (`isTempFile = true`), dan penanda jumlah foto naik. Kamera **tetap terbuka**.
3. **Selesai** atau Back → kembali ke layar asal; foto sudah di sesi. Tahan rotasi dan process death (foto yang sudah diambil tidak hilang).
4. Izin ditolak → pesan + arahan ke pengaturan; izin "jangan tanya lagi" → tombol buka pengaturan aplikasi. Tidak ada kamera → pesan (tidak crash).
5. Orientasi hasil benar (EXIF/target rotation) tanpa putar manual.

**Selesai jika:** build sukses; ≥ 5 foto beruntun masuk sesi dengan penanda 1…5 dan urutan benar; foto tidak salah putar; tidak crash saat izin ditolak.
**Test:** unit — `SessionViewModelTest.addCapturedPhoto` (urutan, jumlah, bertahan setelah recreate). Manual di emulator (kamera virtual) + perangkat nyata bila ada: beruntun, tolak izin, rotasi layar, process death di tengah, Back.

---

## T8.6 — Kelola: hapus ikon putar di daftar (revisi 6)
**⚠ KONFLIK:** F08 / T2.5 (putar 90° dari daftar) — fungsinya pindah ke editor (T8.8, putar kanan & kiri). **Kerjakan setelah T8.8.**
**Baca:** log T2.5
**File:** `res/layout/item_image.xml`, `res/layout/item_image_list.xml`, `ui/manage/ImageAdapter.kt`, `ui/manage/ManageFragment.kt`, `strings.xml` (hapus string yang tak terpakai)
**Dokumen:** `04-ui` §3 Kelola (per item: hapus `putar`), `00-overview` §3 (F08)
**Catatan:** `ic_rotate_right.xml` dan `SessionViewModel.rotate…` **dipertahankan** (dipakai editor).

Langkah:
1. Hapus `button_rotate` di kedua layout item dan callback-nya di adapter/Fragment.
2. Rotasi yang sudah diterapkan sebelumnya tetap tampil di thumbnail dan masuk PDF.

**Selesai jika:** build sukses; tidak ada ikon putar di grid maupun list; foto yang pernah diputar tetap terputar.
**Test:** manual — putar foto di editor lalu cek thumbnail di Kelola; tidak ada referensi `button_rotate`. Unit: `SessionViewModelTest` rotasi tetap lulus (tidak diubah).

---

## T8.7 — Pengaturan: teks "Klik foto untuk pratinjau dan edit lanjutan" (revisi 7)
**Baca:** `04-ui` §3 Pengaturan; `layout-land/fragment_settings.xml` (T6.3)
**File:** `res/layout/fragment_settings.xml`, `res/layout-land/fragment_settings.xml`, `res/values/strings.xml`
**Dokumen:** `04-ui` §3 Pengaturan
**Catatan:** dikerjakan setelah T8.8 agar teks sesuai kenyataan.

Langkah:
1. Tambah teks keterangan (`Widget.JpgToPdf.SupportingText`) "Klik foto untuk pratinjau dan edit lanjutan" di bawah navigasi halaman pratinjau, di layout potret dan lanskap.
2. Teks tidak ikut tampil saat pratinjau kosong/error (tidak ada foto untuk diklik).

**Selesai jika:** build sukses; teks terbaca di potret, lanskap, mode terang & gelap; tidak menggeser atau menutupi tombol.
**Test:** manual — potret, lanskap, gelap, keyboard terbuka.

---

## T8.8 — Pengaturan: editor foto (crop, putar kanan/kiri, hapus, geser, tambah) (revisi 8)
**⚠ KONFLIK:** `00-overview` §1 ("bukan editor foto") & §3 (crop di luar ruang lingkup); `02-pdf-spec` §3–§7 (dimensi gambar terorientasi kini memperhitungkan crop); F08. Diputuskan D28 (crop buatan sendiri, non-destruktif).
**Baca:** `02-pdf-spec` §3–§7; `03-integrasi` §4 (`BitmapDecoder`); T8.4 (penampil geser)
**File:**
- baru: `ui/editor/ImageEditorFragment.kt`, `ui/editor/CropView.kt` (custom View: kotak crop bebas, handle 4 sudut/sisi, tidak keluar gambar, ukuran minimum), `res/layout/fragment_image_editor.xml`, `domain/model/CropRect.kt`, `domain/model/CropMath.kt` (pure: normalisasi, klem, konversi saat rotasi 0/90/180/270)
- ubah: `domain/model/ImageItem.kt` (`crop: CropRect?`, ukuran terorientasi memperhitungkan crop), `data/image/BitmapDecoder.kt` (decode wilayah crop lalu putar), `data/pdf/PdfGenerator.kt`/`PdfPreviewRenderer` bila perlu, `domain/model/ImageListOps.kt`, `ui/SessionViewModel.kt` (`rotateLeft/Right`, `setCrop`, hapus, tambah), codec `SavedStateHandle` & `DraftCodec` (field `crop`), `ui/settings/SettingsFragment.kt` (ketuk pratinjau → editor di gambar halaman itu), `ui/ImageSourceLauncher.kt`, `res/navigation/nav_graph.xml`, `strings.xml`, `drawable/ic_crop.xml`, `ic_rotate_left.xml`
**Dokumen:** `00-overview` §1 & §3, `02-pdf-spec` (crop), `03-integrasi` §3–§4, `04-ui` §3 Pengaturan, `DECISIONS.md` D28
**Peringatan ukuran:** task terbesar di M8. Jika tidak muat satu sesi, **berhenti dan tanya** sebelum memecahnya (aturan 9).

**PEMECAHAN (disetujui pengguna 2026-12-06):** T8.8 dikerjakan sebagai empat sesi berurutan; "Selesai jika" T8.8 terpenuhi setelah keempatnya selesai. Tiap sub-task harus build sukses sendiri.
- **T8.8a — Inti crop (tanpa UI):** `domain/model/CropRect.kt`, `CropMath.kt`, `ImageItem.crop` + ukuran terorientasi, `BitmapDecoder` (decode wilayah crop lalu putar), `PdfGenerator`/`PdfPreviewRenderer`, codec `SavedStateHandle` & `DraftCodec` (field `crop`), `SessionViewModel` (`rotateLeft`, `setCrop`). Test: `CropMathTest`, `ImageItemTest`, `CalculatePageLayoutUseCaseTest`, `DraftCodecTest`, `SessionViewModelTest`; instrumentasi `BitmapDecoderTest`, `PdfGeneratorTest`.
- **T8.8b — Layar editor:** `ImageEditorFragment` + `fragment_image_editor.xml` (memakai ulang penampil T8.4): putar kanan/kiri, hapus, swipe, panah ‹ ›, "n dari N"; ketuk pratinjau di `SettingsFragment` membuka editor; `nav_graph`, `ic_rotate_left`, `strings.xml`. Test: `SessionViewModelTest` (hapus, pulih) + manual.
- **T8.8c — Mode crop:** `ui/editor/CropView.kt` (handle sudut/sisi, tidak keluar gambar, ukuran minimum), Terapkan/Batal/Reset, `ic_crop`, pesan untuk gambar tak valid, state crop tahan rotasi & process death. **Selesai jika** (tambahan dari T8.8a): thumbnail Kelola (grid & list), penampil T8.4, dan editor menampilkan crop (dengan rotasi benar). Test: manual.
- **T8.8d — Tambah foto:** halaman terakhir editor dengan tombol Kamera/File/Galeri (alur impor yang ada, `ImageSourceLauncher`); foto masuk ke akhir daftar. Test: `SessionViewModelTest` (tambah) + manual.

Langkah:
1. Ketuk halaman pratinjau di Pengaturan → editor layar penuh pada gambar tersebut (memakai penampil geser T8.4).
2. Toolbar/aksi: **Crop**, **Putar kanan**, **Putar kiri**, **Hapus**. Panah **‹ ›** dan swipe pindah foto; indikator "n dari N".
3. Di akhir daftar ada halaman "Tambah foto" dengan tombol **Kamera / File / Galeri** (memakai alur impor yang ada, kamera = CameraX T8.5). Foto baru masuk ke akhir daftar.
4. Crop **non-destruktif**: disimpan sebagai persegi ternormalisasi (0–1) pada gambar asli sebelum rotasi; file asli tidak diubah. Mode crop punya **Terapkan / Batal / Reset**.
5. Pratinjau Pengaturan dan PDF mencerminkan crop, rotasi, dan penghapusan setelah kembali dari editor. Gambar tak valid tidak bisa di-crop (pesan).
6. Semua state (indeks, crop yang sedang digambar) tahan rotasi layar dan process death.

**Selesai jika:** build sukses; crop terlihat di pratinjau dan PDF dengan proporsi benar untuk gambar tanpa rotasi, rotasi 90/180/270, dan EXIF 6/8; putar kiri/kanan, hapus, geser, dan tambah foto berfungsi; tidak OOM pada foto 12 MP.
**Test:** unit — `CropMathTest` (normalisasi, klem, ukuran minimum, pemetaan crop untuk rotasi 0/90/180/270), `ImageItemTest` (ukuran terorientasi dengan crop), `CalculatePageLayoutUseCaseTest` (halaman mengikuti bentuk crop), `SessionViewModelTest` (`rotateLeft` = +270, `setCrop`, hapus, tambah, pulih), `DraftCodecTest` (field crop). Instrumentasi — `BitmapDecoderTest` & `PdfGeneratorTest`: ukuran piksel hasil crop. Manual: alur lengkap di emulator, 53 foto, rotasi, process death di editor.

---

## T8.9 — Pengaturan: hapus opsi Orientasi dan Gambar per halaman (revisi 9)
**⚠ KONFLIK:** F11, F12, `02-pdf-spec` §3 (aturan 2/4 per halaman tidak lagi dapat dipilih), `04-ui` §3 Pengaturan, bagian uji di `05-testing`. Diputuskan D31 (kunci AUTO + ONE).
**Baca:** `02-pdf-spec` §3; log T4.1, T4.2, T4.4
**File:** `res/layout/content_settings_options.xml` (hapus kedua bagian), `ui/settings/SettingsFragment.kt`, `ui/settings/SettingsViewModel.kt` (`onOrientationSelected`, `onLayoutSelected`, `isOrientationEnabled`, `isLayoutEnabled`), `data/repository/SettingsRepositoryImpl.kt` (`sanitize` memaksa AUTO/ONE untuk nilai tersimpan lama), codec `PdfSettings` di `SessionViewModel` (nilai lama dipaksa), `strings.xml`
**Dokumen:** `00-overview` §3, `02-pdf-spec` §3, `04-ui` §3 Pengaturan, `05-testing`, `DECISIONS.md` D31
**Catatan:** `Orientation`, `LayoutPreset`, `CalculatePageLayoutUseCase` **tidak dihapus** (kode domain tetap, tidak dapat dicapai dari UI).

Langkah:
1. Hapus kedua bagian dari layout (potret dan lanskap memakai include yang sama) dan seluruh listener/render-nya.
2. `PdfSettings` yang dimuat dari DataStore, `SavedStateHandle`, atau draft dipaksa `orientation = AUTO`, `layout = ONE`.
3. Pratinjau dan PDF tetap benar: 1 gambar per halaman, halaman mengikuti bentuk gambar.

**Selesai jika:** build sukses; kedua bagian hilang di potret & lanskap; pengaturan lama (mis. Lanskap + 4/halaman) tersimpan di perangkat berubah menjadi AUTO/ONE tanpa crash.
**Test:** unit — `SettingsViewModelTest` (hapus test orientasi/layout, tambah state tetap), `SettingsRepositoryImplTest.sanitize` (nilai lama dipaksa), `SessionViewModelTest` (codec nilai lama), `CalculatePageLayoutUseCaseTest` tetap lulus. Manual: pengaturan lama → pratinjau 1 per halaman.

---

## T8.10 — Ekspor: label "Mode" → "Ekspor" (revisi 10)
**Baca:** `04-ui` §3 Ekspor
**File:** `res/values/strings.xml` (`export_mode`)
**Dokumen:** `04-ui` §3 Ekspor
**Selesai jika:** build sukses; label bagian pilihan mode di layar Ekspor bertuliskan "Ekspor"; tidak ada "Mode" tersisa di UI.
**Test:** manual — terang & gelap, locale lain tidak crash.

---

## T8.11 — Ekspor: Buat PDF langsung menyimpan ke Documents/JPG to PDF, Snackbar path, tombol "Buat baru" (revisi 11)
**⚠ KONFLIK:** F20 (Simpan lewat SAF), `03-integrasi` §6 langkah 2 (`CreateDocument`, `OpenDocumentTree`), §7 (tanpa izin penyimpanan), T5.3, T5.4. Diputuskan D30.
**Baca:** `03-integrasi` §6–§7; log T5.2–T5.6
**File:** `data/storage/DocumentSaver.kt` (→ penulis ke folder publik: `MediaStore.Files` dengan `RELATIVE_PATH = "Documents/JPG to PDF"` di API 29+; `File` + `mkdirs` di API 26–28), `domain/repository/ExportRepository.kt`, `data/repository/ExportRepositoryImpl.kt`, `domain/usecase/SaveExportUseCase.kt`, `ui/export/ExportViewModel.kt` (fase `Saved(lokasi)`), `ui/export/ExportFragment.kt`, `res/layout/fragment_export.xml` (hapus tombol Simpan; tombol bawah → "Buat baru" setelah berhasil), `AndroidManifest.xml` (`WRITE_EXTERNAL_STORAGE` `maxSdkVersion="28"`), `di/AppContainer.kt`, `strings.xml`
**Dokumen:** `03-integrasi` §6 & §7, `04-ui` §3 Ekspor, `00-overview` §3 (F20) & §5 (DocumentFile mungkin tak terpakai → catat di Usulan), `DECISIONS.md` D30

Langkah:
1. **Buat PDF** = buat file (progres & Batal seperti sekarang) lalu langsung simpan: Satu PDF → `Documents/JPG to PDF/<nama>.pdf`; per gambar → `Documents/JPG to PDF/<nama>/<nama>_001.pdf …`; ZIP → `Documents/JPG to PDF/<nama>.zip`. Folder dibuat jika belum ada; nama bentrok diberi akhiran agar tidak menimpa.
2. API 26–28: minta izin saat Buat PDF; ditolak → pesan jelas, tidak ada file setengah jadi.
3. Berhasil → Snackbar (durasi panjang) berisi path yang mudah dibaca, mis. "Tersimpan di Documents/JPG to PDF/<nama>.pdf"; kartu hasil tetap tampil; tombol bawah menjadi **Buat baru**.
4. **Buat baru** = kosongkan sesi + draft tersimpan + file sementara, ke Beranda, tanpa dialog (asumsi 4).
5. Mengubah mode/kualitas/nama setelah berhasil mengembalikan tombol menjadi **Buat PDF** (perilaku `04-ui` §3 dipertahankan).
6. Gagal menulis (penyimpanan penuh, dll.) → pesan error informatif (`ExportError.WRITE_FAILED`), file parsial dihapus.

**Selesai jika:** build sukses; file muncul di `Documents/JPG to PDF` pada aplikasi Files untuk ketiga mode; Snackbar menampilkan path; tombol berubah ke "Buat baru"; tidak ada tombol Simpan; tidak ada izin runtime di API 29+.
**Test:** unit — `PublicPathFormatterTest` (path tampil per mode, karakter ilegal pada nama), `SaveExportUseCaseTest` (fake: sukses, gagal, bentrok nama), `ExportViewModelTest` (fase Buat PDF → Saved, Batal, gagal, ubah opsi → kembali Buat PDF), `ExportViewModelTest` Buat baru. Instrumentasi — tulis ke MediaStore di emulator API 37 dan baca ulang. Manual: 3 mode, folder sudah ada/belum, nama bentrok, penyimpanan penuh (simulasi), jalur API 26–28 di emulator API 28 (butuh AVD tambahan; jika tak ada, catat sebagai belum diuji).

---

## T8.12 — Ekspor: dialog "Hapus file sebelumnya?" saat kualitas diganti (revisi 12)
**Baca:** `04-ui` §3 Ekspor; log T6.2 (dialog tahan rotasi)
**File:** `ui/export/ExportViewModel.kt` (catat hasil tersimpan terakhir + kualitas), `ui/export/ExportFragment.kt` (dialog tahan rotasi), `domain/repository/ExportRepository.kt` & `data/repository/ExportRepositoryImpl.kt` (`deleteSaved`), `strings.xml`
**Dokumen:** `04-ui` §3 Ekspor
**Prasyarat:** T8.11.

Langkah:
1. Setelah berhasil simpan, ViewModel mengingat file/folder yang ditulis dan kualitasnya (disimpan di `SavedStateHandle` agar tahan process death).
2. Jika kualitas diubah, lalu **Buat PDF** ditekan lagi untuk proyek yang sama → dialog "Hapus file sebelumnya?" **Ya / Tidak**, sebelum pembuatan dimulai.
3. **Ya:** hapus file hasil sebelumnya (seluruh folder/ZIP untuk mode non-tunggal), lalu buat yang baru. **Tidak:** simpan keduanya. Dismiss tanpa memilih = batal (asumsi 6).
4. Gagal menghapus (file sudah dipindah/dihapus pengguna) → tidak menghalangi pembuatan; pesan singkat.
5. Dialog tahan rotasi dan process death.

**Selesai jika:** build sukses; dialog muncul hanya saat kualitas berubah sejak simpan terakhir; Ya benar-benar menghapus file lama di Files; Tidak menyisakan dua file; tanpa dialog pada ekspor pertama.
**Test:** unit — `ExportViewModelTest`: butuh konfirmasi hanya jika kualitas berbeda, Ya → `deleteSaved` dipanggil lalu generate, Tidak → tidak dipanggil, dismiss → tidak generate, gagal hapus tetap lanjut, state pulih dari `SavedStateHandle`. Manual: 2 kali ekspor (Seimbang → Tinggi), Ya dan Tidak, rotasi saat dialog.

---

## T8.13 — Ekspor: tombol "Buka lokasi file" (revisi 13)
**Baca:** `04-ui` §3 Ekspor
**File:** `res/layout/fragment_export.xml` (tombol di kartu hasil), `ui/export/ExportFragment.kt`, `ui/export/ExportViewModel.kt` (URI/path folder tujuan), baru `ui/export/FileLocationIntent.kt` (pembuat Intent, bisa diuji), `strings.xml`
**Dokumen:** `04-ui` §3 Ekspor
**Prasyarat:** T8.11.

Langkah:
1. Tombol **Buka lokasi file** tampil di kartu hasil setelah berhasil simpan.
2. Buka folder `Documents/JPG to PDF` (atau subfoldernya untuk mode per gambar) di aplikasi pengelola file lewat `ACTION_VIEW` + `DocumentsContract` URI (`com.android.externalstorage.documents`).
3. Tidak ada aplikasi yang bisa menangani → Snackbar berisi path (tidak crash).

**Selesai jika:** build sukses; ketukan membuka Files tepat di folder hasil pada emulator; fallback tampil bila intent tak tertangani.
**Test:** unit — `FileLocationIntentTest` (URI/path untuk tiap mode, karakter spasi pada "JPG to PDF"). Manual: emulator API 37; tutup dan buka lagi dari state kartu hasil.

---

## T8.14 — Ekspor: hapus tombol "Mulai Baru" (revisi 14)
**⚠ KONFLIK:** `04-ui` §3 Ekspor, T5.6, dialog tahan rotasi T6.2. Fungsinya digantikan "Buat baru" (T8.11) dan dialog buang di Kelola (T8.2).
**Baca:** log T5.6, T6.2
**File:** `res/layout/fragment_export.xml` (`button_start_new`), `ui/export/ExportFragment.kt` (dialog + flag `start_new_dialog_open`), `strings.xml` (string dialog/tombol), `ui/SessionViewModel.kt` (`startNew` **dipertahankan**, dipakai Buat baru & Ya di T8.2)
**Dokumen:** `04-ui` §3 Ekspor, `03-integrasi` §9 (kolom "Dibersihkan": ganti "Mulai Baru" dengan "Buat baru / buang proyek")
**Prasyarat:** T8.11 dan T8.2.

Langkah:
1. Hapus tombol, dialog konfirmasi, dan flag penyimpanannya.
2. Pastikan pembersihan `cache/camera`, `cache/preview`, `cache/export` tetap terjadi lewat Buat baru dan buang proyek.

**Selesai jika:** build sukses; tidak ada tombol/teks "Mulai Baru" di UI; tidak ada kode mati terkait; cache tetap bersih setelah Buat baru.
**Test:** unit — `SessionViewModelTest.startNew` tetap lulus (membersihkan sesi & file sementara). Manual: ekspor → Buat baru → cek `cache/` kosong; layar Ekspor tanpa Mulai Baru di potret/lanskap/gelap.

---

## T8.15 — Kamera: tombol flash Otomatis/Nyala/Mati (permintaan 2026-12-09)
**Baca:** `03-integrasi` §2, log T8.5
**File:** `domain/model/FlashMode.kt` (baru), `ui/SessionViewModel.kt`, `ui/camera/CameraFragment.kt`, `res/layout/fragment_camera.xml`, `res/drawable/ic_flash_{auto,on,off}.xml` (baru), `strings.xml`, `SessionViewModelTest.kt`
**Dokumen:** `03-integrasi` §2, `DECISIONS.md` D38
**Prasyarat:** T8.5.

Langkah:
1. Tombol ikon di layar kamera; setiap ketukan berganti Otomatis → Nyala → Mati → Otomatis, diterapkan lewat `ImageCapture.flashMode`. Awal: Otomatis.
2. Tombol disembunyikan bila kamera yang dipakai tidak punya flash (`CameraInfo.hasFlashUnit()`) atau kamera tidak bisa dipakai.
3. Pilihan disimpan di `SavedStateHandle` (bertahan saat rotasi dan process death).

**Selesai jika:** build sukses; ketiga mode berganti dengan ikon yang sesuai; tombol tidak tampil di perangkat tanpa flash; pilihan bertahan setelah rotasi dan process death.
**Test:** unit — urutan siklus dan pemulihan di `SessionViewModelTest`. Manual (HP): flash menyala/tidak sesuai mode, rotasi, process death, kamera tanpa flash.
