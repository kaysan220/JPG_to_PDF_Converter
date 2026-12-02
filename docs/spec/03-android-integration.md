# 03 — Integrasi Android, State, File Sementara

## 1. Impor gambar
- **Galeri:** `ActivityResultContracts.PickMultipleVisualMedia` dengan `ImageOnly`. Batas jumlah: `MediaStore.getPickImagesMaxLimit()` jika tersedia, selain itu 100.
- **File:** `ActivityResultContracts.OpenMultipleDocuments` dengan MIME `image/jpeg`, `image/png`, `image/webp`.
- Urutan hasil picker dipertahankan.
- Coba `takePersistableUriPermission(FLAG_GRANT_READ_URI_PERMISSION)` dalam `try/catch`; jika gagal, akses berlaku selama sesi.
- Gambar **tidak disalin**; simpan URI + metadata.
- Validasi: MIME didukung **dan** `BitmapFactory` dengan `inJustDecodeBounds = true` menghasilkan lebar/tinggi > 0. Jika gagal → `isValid = false`.
- Pembacaan metadata dijalankan di `Dispatchers.IO`.

## 2. Kamera
`ActivityResultContracts.TakePicture` (berbasis `ACTION_IMAGE_CAPTURE` + `EXTRA_OUTPUT`):
1. `TempFileManager` membuat file kosong `cache/camera/IMG_<timestamp>.jpg`.
2. URI dari `FileProvider` (authority `${applicationId}.fileprovider`, path di `res/xml/file_paths.xml`).
3. URI disimpan di `SavedStateHandle` sebelum kamera dibuka (Activity bisa dihancurkan saat kamera terbuka).
4. Hasil `true` dan file > 0 byte → masuk sesi dengan `isTempFile = true`. Selain itu file dihapus.
5. Hasil adalah foto resolusi penuh, bukan thumbnail.

**Jangan** mendeklarasikan izin `CAMERA` di manifest; jika dideklarasikan, intent kamera wajib meminta izin runtime.
Jika tidak ada aplikasi kamera (`ActivityNotFoundException`), tampilkan pesan.

## 3. Kelola gambar
- `RecyclerView` + `ListAdapter` + `DiffUtil` (berdasarkan `id`) + `ItemTouchHelper`.
- Thumbnail dimuat Coil sesuai ukuran sel, dengan rotasi `totalRotation` diterapkan saat tampil.
- Bitmap asli tidak pernah masuk state.

## 4. Engine PDF (`data/pdf/PdfGenerator`)
Satu engine untuk **ekspor dan pratinjau**.

```text
List<ImageItem> + PdfSettings + dpi
        │
        ▼
CalculatePageLayoutUseCase → List<PageLayout>
        │
        ▼  untuk setiap PageLayout:
startPage(PageInfo(widthPt.roundToInt(), heightPt.roundToInt(), nomor))
        │
        ▼  untuk setiap PlacedImage:
fitImage() → RectPt tujuan
BitmapDecoder.decode(uri, targetW, targetH, totalRotation)
canvas.save(); clipRect(sel); drawBitmap(bitmap, null, tujuan, Paint(FILTER_BITMAP_FLAG)); canvas.restore()
bitmap.recycle()
        │
        ▼
finishPage → onProgress(halaman, total) → coroutineContext.ensureActive()
        │
        ▼
writeTo(FileOutputStream(cacheFile)) → close()
```

Aturan:
- Hanya **satu bitmap besar** di memori dalam satu waktu.
- Dijalankan di `Dispatchers.Default` (decode di dalamnya boleh memanggil IO).
- `PdfDocument.close()` selalu dipanggil (`try/finally`), termasuk saat gagal atau dibatalkan. File setengah jadi dihapus saat gagal/batal.
- `OutOfMemoryError` ditangkap per gambar dan dikembalikan sebagai `ExportError.OUT_OF_MEMORY`.

### BitmapDecoder
1. Baca bounds (`inJustDecodeBounds`).
2. Hitung `inSampleSize` pangkat 2 terbesar yang hasilnya masih ≥ target.
3. Decode dengan `inPreferredConfig = ARGB_8888` (PNG transparan digambar di atas latar putih).
4. Skala ke ukuran target jika masih lebih besar (tidak pernah diperbesar).
5. Terapkan rotasi dengan `Matrix`.
6. Bitmap antara langsung di-recycle.

## 5. Pratinjau (`data/pdf/PdfPreviewRenderer`)
- ViewModel memakai `debounce(300)` pada perubahan pengaturan, lalu `collectLatest` (proses lama otomatis batal).
- PDF pratinjau dibuat dengan DPI 72 ke `cache/preview/preview.pdf` (ditimpa).
- Hanya halaman yang sedang ditampilkan yang dirender `PdfRenderer` → `Bitmap` selebar view.
- `PdfRenderer`, `Page`, dan `ParcelFileDescriptor` selalu ditutup.
- Rendering di luar main thread; `PdfRenderer` tidak thread-safe, jadi akses diserialkan (`Mutex`).

## 6. Ekspor, simpan, bagikan
1. **Buat PDF** → file di `cache/export/`. Jumlah halaman & ukuran dibaca dari hasil.
2. **Simpan:**
   - SINGLE_PDF / ZIP: `ActivityResultContracts.CreateDocument("application/pdf" | "application/zip")` → salin dari cache ke URI.
   - SEPARATE_TO_FOLDER: `ActivityResultContracts.OpenDocumentTree` → `DocumentFile.fromTreeUri(...).createFile("application/pdf", nama)` untuk tiap file.
3. **Bagikan:** URI `FileProvider` dari file cache → `ACTION_SEND` (1 file) atau `ACTION_SEND_MULTIPLE`, `FLAG_GRANT_READ_URI_PERMISSION`, lewat `Intent.createChooser`. Mode ZIP membagikan file ZIP.
4. ZIP dibuat dengan `java.util.zip.ZipOutputStream`.

## 7. Izin
Tidak ada izin runtime. Photo Picker, SAF, intent kamera, dan FileProvider tidak memerlukannya. Manifest **tidak** mendeklarasikan `CAMERA`, `READ_EXTERNAL_STORAGE`, `READ_MEDIA_IMAGES`, atau `WRITE_EXTERNAL_STORAGE`.

## 8. State & lifecycle
| Kategori | Isi | Tempat |
|---|---|---|
| UI State | Tampilan, loading, error | ViewModel (`StateFlow`) |
| Data sesi | Gambar (URI + metadata), urutan, rotasi, pengaturan | `SessionViewModel` + `SavedStateHandle` |
| Pengaturan tersimpan | Pengaturan PDF & ekspor terakhir | DataStore |
| File sementara | Kamera, pratinjau, ekspor | `cache/` |

- **Tidak ada Bitmap** di state atau `SavedStateHandle`.
- `SessionViewModel` di-scope ke nav graph (`navGraphViewModels(R.id.nav_graph)`).
- `SavedStateHandle` menyimpan daftar `ImageItem` dalam bentuk sederhana (mis. JSON string lewat serialisasi manual, atau Bundle) — tanpa dependency serialisasi tambahan.
- Setelah process death, URI yang tidak bisa dibaca lagi ditandai tidak valid dan pengguna diberi tahu.

## 9. File sementara (`TempFileManager`)
| Folder | Isi | Dibersihkan |
|---|---|---|
| `cache/camera/` | Foto kamera | Saat gambar dihapus dari sesi, saat Mulai Baru, saat aplikasi dibuka tanpa sesi aktif |
| `cache/preview/` | 1 PDF pratinjau | Ditimpa setiap pratinjau; dihapus saat Mulai Baru |
| `cache/export/` | Hasil ekspor | Dikosongkan sebelum ekspor baru & saat Mulai Baru |
