# M5 — Ekspor

**Tujuan:** PDF dibuat, disimpan, dan dibagikan dalam tiga mode.
**Selesai jika:** ketiga mode bisa disimpan dan dibagikan dengan nama file sesuai spesifikasi.

---

## T5.1 — ExportOptions & GenerateFileNameUseCase
**Baca:** `spec/02-pdf-spec.md` §8, `spec/05-testing.md` §2 (GenerateFileNameUseCase)
**File:** `domain/model/ExportOptions.kt`, `domain/usecase/GenerateFileNameUseCase.kt`, `test/...`

Langkah:
1. Model sesuai spesifikasi.
2. Use case: `defaultBaseName(time)`, `sanitize(input)`, `fileNames(base, mode, count)`.
3. Waktu disuntikkan; tanpa import Android.

**Selesai jika:** build & unit test sukses; semua kasus wajib ada.

---

## T5.2 — Layar Ekspor: buat PDF, progres, batal
**Baca:** `spec/04-ui.md` §3 Ekspor, `spec/03-android-integration.md` §6 (langkah 1), §9
**File:** `ui/export/ExportFragment.kt`, `ui/export/ExportViewModel.kt`, `fragment_export.xml`, `domain/usecase/GeneratePdfUseCase.kt`, `strings.xml`

Langkah:
1. UI mode, kualitas, nama file sesuai spesifikasi.
2. **Buat PDF**: kosongkan `cache/export/`, buat nama dasar dari waktu sekarang (jika pengguna tidak mengubahnya), panggil `GeneratePdfUseCase`:
   - SINGLE_PDF → 1 file, layout sesuai pengaturan.
   - SEPARATE_* → 1 file per gambar valid, `forceOnePerPage = true`.
   - SEPARATE_TO_ZIP → setelah semua PDF jadi, gabungkan ke ZIP (`ZipWriter`), PDF individual boleh dihapus.
3. Progres "Halaman x dari y" (total halaman seluruh file); tombol Batal membatalkan job dan menghapus hasil parsial.
4. State hasil: jumlah halaman, jumlah file, ukuran total (format KB/MB).
5. Perubahan opsi setelah hasil jadi → hasil dibuang, kembali ke **Buat PDF**.
6. Proses berjalan di `viewModelScope`, bertahan saat rotasi layar.

**Selesai jika:** build sukses; ketiga mode menghasilkan file di cache; batal tidak meninggalkan file.

---

## T5.3 — Simpan satu PDF / ZIP
**Baca:** `spec/03-android-integration.md` §6 (langkah 2)
**File:** `data/storage/DocumentSaver.kt`, `domain/repository/ExportRepository.kt`, `data/repository/ExportRepositoryImpl.kt`, `domain/usecase/SaveExportUseCase.kt`, `ExportFragment.kt`, `ExportViewModel.kt`, `di/AppContainer.kt`

Langkah:
1. `CreateDocument` dengan nama file & MIME sesuai mode (PDF atau ZIP).
2. Salin dari cache ke URI tujuan di `Dispatchers.IO` dengan buffer stream.
3. Snackbar berhasil / pesan gagal.

**Selesai jika:** build sukses; file tersimpan bisa dibuka di aplikasi PDF/file manager.

---

## T5.4 — Simpan ke folder
**Baca:** `spec/03-android-integration.md` §6 (langkah 2)
**File:** `DocumentSaver.kt`, `ExportRepositoryImpl.kt`, `ExportFragment.kt`, `ExportViewModel.kt`

Langkah:
1. `OpenDocumentTree` → `DocumentFile.createFile` per file, dengan progres.
2. Jika salah satu gagal: lanjutkan yang lain, lalu laporkan jumlah yang gagal.

**Selesai jika:** build sukses; semua file `_001..` muncul di folder pilihan.

---

## T5.5 — Bagikan
**Baca:** `spec/03-android-integration.md` §6 (langkah 3)
**File:** `ExportFragment.kt`, `ExportViewModel.kt`, `res/xml/file_paths.xml`

Langkah:
1. URI `FileProvider` dari file di `cache/export/`.
2. `ACTION_SEND` (1 file atau ZIP) / `ACTION_SEND_MULTIPLE` (folder mode), `FLAG_GRANT_READ_URI_PERMISSION`, `createChooser`.
3. Pembuatan Intent di Fragment; daftar file dari ViewModel.

**Selesai jika:** build sukses; berhasil dibagikan ke minimal 2 aplikasi.

---

## T5.6 — Mulai Baru & bersihkan cache
**Baca:** `spec/03-android-integration.md` §9, `spec/04-ui.md` §2
**File:** `ExportFragment.kt`, `SessionViewModel.kt`, `TempFileManager.kt`, `JpgToPdfApp.kt`

Langkah:
1. **Mulai Baru** → dialog konfirmasi → kosongkan sesi (gambar saja; pengaturan tetap) → hapus `camera/`, `preview/`, `export/` → kembali ke Beranda dengan back stack bersih.
2. Saat aplikasi dibuka tanpa sesi tersimpan → bersihkan sisa file sementara.

**Selesai jika:** build sukses; folder cache kosong setelah Mulai Baru.
