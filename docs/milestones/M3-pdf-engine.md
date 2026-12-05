# M3 — Engine PDF

**Tujuan:** logika layout yang teruji dan engine yang membuat PDF benar tanpa kehabisan memori.
**Selesai jika:** unit test layout lulus dan uji instrumentasi menghasilkan PDF dengan halaman yang benar.

Milestone ini **belum** menyentuh UI.

---

## T3.1 — Model PdfSettings
**Baca:** `spec/01-architecture.md` §3, `spec/02-pdf-spec.md` §2, §5
**File:** `domain/model/PdfSettings.kt`, `domain/model/PageLayout.kt`, `domain/model/SettingsValidator.kt`, `test/...`

Langkah:
1. Semua model sesuai spesifikasi, termasuk default.
2. `SettingsValidator`: margin & ukuran kustom dalam batas, area isi ≥ 20 mm. Mengembalikan daftar error (bukan exception).
3. Fungsi `mmToPt`.

**Selesai jika:** build & unit test sukses.

---

## T3.2 — CalculatePageLayoutUseCase + unit test
**Baca:** `spec/02-pdf-spec.md` (seluruhnya kecuali §7, §8), `spec/05-testing.md` §2
**File:** `domain/usecase/CalculatePageLayoutUseCase.kt`, `domain/model/FitImage.kt`, `test/...`

Langkah:
1. Input: `List<ImageItem>` (hanya yang valid), `PdfSettings`, `forceOnePerPage: Boolean`.
2. Output: `List<PageLayout>`.
3. Implementasikan: ukuran halaman, orientasi (termasuk AUTO), pembagian sel + gutter, Sesuai Gambar.
4. `fitImage(imgW, imgH, cell, mode): RectPt` untuk CONTAIN & COVER.
5. Tulis **semua** kasus uji di `spec/05-testing.md` §2 untuk use case ini.

**Selesai jika:** build & unit test sukses; semua kasus wajib ada.

---

## T3.3 — BitmapDecoder
**Baca:** `spec/03-android-integration.md` §4 (BitmapDecoder)
**File:** `data/image/BitmapDecoder.kt`

Langkah:
1. `decode(uri, targetW, targetH, rotation): Bitmap` sesuai langkah di spesifikasi.
2. `inSampleSize` pangkat 2; skala akhir hanya memperkecil; rotasi dengan `Matrix`; recycle bitmap antara.
3. Lempar exception khusus jika tidak bisa dibaca, agar pemanggil bisa membedakan dengan OOM.

**Selesai jika:** build sukses.

---

## T3.4 — PdfGenerator & PdfRepository
**Baca:** `spec/03-android-integration.md` §4, `spec/02-pdf-spec.md` §1, §7
**File:** `data/pdf/PdfGenerator.kt`, `domain/repository/PdfRepository.kt`, `data/repository/PdfRepositoryImpl.kt`, `domain/model/ExportResult.kt`, `di/AppContainer.kt`, `data/storage/TempFileManager.kt`

Langkah:
1. `PdfGenerator.generate(images, settings, dpi, forceOnePerPage, outFile, onProgress)` sesuai alur di spesifikasi.
2. Hitung target piksel dari ukuran tujuan (pt) dan DPI.
3. Latar halaman putih; COVER memakai `clipRect`.
4. `try/finally` untuk `PdfDocument.close()`; hapus file saat gagal/batal; `ensureActive()` per halaman; tangkap `OutOfMemoryError`.
5. `PdfRepository`: `generate(...)` → `ExportResult`; tambahkan folder `export/` dan `preview/` di `TempFileManager`.

**Selesai jika:** build sukses.

---

## T3.5 — Uji engine & ukuran file per kualitas
**Baca:** `spec/05-testing.md` §3
**File:** `androidTest/.../PdfGeneratorTest.kt`, `androidTest/assets/` (gambar contoh)

Langkah:
1. Siapkan ≥ 10 gambar contoh (campuran potret/lanskap/PNG; minimal beberapa ≥ 12 MP).
2. Uji: jumlah halaman & ukuran halaman benar untuk 1/2/4 dan Sesuai Gambar (baca dengan `PdfRenderer`).
3. Buat PDF dengan HIGH, BALANCED, SMALL; catat ukuran file di `PROGRESS.md`.
4. Jika hasilnya tidak wajar (mis. SMALL masih terlalu besar), usulkan DPI baru di `PROGRESS.md` bagian Usulan — **jangan** langsung mengubah spesifikasi.

**Selesai jika:** build sukses; `connectedDebugAndroidTest` lulus (atau dicatat jika perangkat tidak tersedia); ukuran file tercatat.

---

## T3.6 — Penulis PDF JPEG
*Ditambahkan 2026-12-05 setelah T3.5 (D26: menggantikan `PdfDocument`).*

**Baca:** `DECISIONS.md` D26, `spec/02-pdf-spec.md` §1, §6, §7, `spec/03-android-integration.md` §4, `spec/05-testing.md` §3
**File:** `data/pdf/JpegPdfWriter.kt` (baru), `data/pdf/PdfGenerator.kt`, `domain/repository/PdfRepository.kt`, `data/repository/PdfRepositoryImpl.kt`, `androidTest/.../PdfGeneratorTest.kt`

Langkah:
1. `JpegPdfWriter`: penulis PDF minimal yang menulis langsung ke `OutputStream` (streaming): header, objek Catalog, Pages, Page (`MediaBox` dalam pt), content stream, Image XObject (`/Filter /DCTDecode`, `/ColorSpace /DeviceRGB`, `/BitsPerComponent 8`), tabel `xref` dengan offset byte yang tepat, dan `trailer`. Tanpa dependency baru.
2. `PdfGenerator` memakai `JpegPdfWriter`, bukan `PdfDocument`. Per gambar: `BitmapDecoder.decode` → komposit ke latar putih jika ada alpha → `compress(JPEG, jpegQuality)` → tulis XObject → `recycle()`. Satu bitmap & satu buffer JPEG dalam satu waktu.
3. Content stream: balik koordinat (origin PDF di kiri bawah); clip persegi sel (`re W n`) di dalam `q … Q` agar COVER tidak keluar sel.
4. Parameter `dpi` diganti `maxDpi` + `jpegQuality` di `PdfGenerator` dan `PdfRepository`.
5. Aturan error, batal, dan penghapusan file setengah jadi tetap seperti T3.4.
6. `PdfGeneratorTest`: semua test T3.5 tetap lulus; tambah uji PNG transparan → piksel putih, COVER tidak keluar sel, isi file memuat `/DCTDecode`; ukur ulang HIGH/BALANCED/SMALL dan catat di `PROGRESS.md` berdampingan dengan angka T3.5.
7. Jika ukuran/kualitas tidak wajar, usulkan nilai DPI/kualitas JPEG baru di `PROGRESS.md` bagian Usulan — **jangan** langsung mengubah spesifikasi.

**Selesai jika:** `assembleDebug` & `testDebugUnitTest` sukses; `connectedDebugAndroidTest` lulus (atau dicatat jika perangkat tidak tersedia); PDF bisa dibuka `PdfRenderer`; ukuran file baru tercatat.
