# 03 — Integrasi Android, State, File Sementara

## 1. Impor gambar
- **Galeri:** `ActivityResultContracts.PickMultipleVisualMedia` dengan `ImageOnly`. Batas jumlah: `MediaStore.getPickImagesMaxLimit()` jika tersedia, selain itu 100.
- **File:** `ActivityResultContracts.OpenMultipleDocuments` dengan MIME `image/jpeg`, `image/png`, `image/webp`.
- Urutan hasil picker dipertahankan.
- Coba `takePersistableUriPermission(FLAG_GRANT_READ_URI_PERMISSION)` dalam `try/catch`; jika gagal, akses berlaku selama sesi.
- **Melepas izin (D42, T9.2):** Android membatasi jumlah izin permanen per aplikasi, jadi izin dilepas lewat kontrak domain `UriPermissionReleaser` (implementasi `ContentUriPermissionReleaser`: `releasePersistableUriPermission` dengan flag baca; `SecurityException` dan `IllegalArgumentException` ditelan). Hanya untuk gambar `isTempFile = false` (URI picker); URI FileProvider kamera/draft tidak pernah disentuh.
  - Sebuah URI boleh dilepas **hanya jika tidak dipakai** oleh foto lain di sesi sekarang **dan** draft tersimpan (`UriPermissionPolicy.inUse` / `releasable`). Draft menyimpan URI di `draft.json`, jadi foto yang dihapus dari sesi tetapi masih ada di draft tetap dipegang sampai draft diganti atau dihapus.
  - Titik pelepasan di `SessionViewModel`: hapus foto (setelah Urungkan tidak mungkin lagi), `startNew` (buang proyek, **Buat baru**, setelah **Simpan draft**), draft diganti (**Simpan draft**) atau dihapus, dan impor yang dibuang karena `startNew`. Kegagalan melepas tidak pernah membuat crash.
- Gambar **tidak disalin**; simpan URI + metadata.
- Validasi: MIME didukung **dan** `BitmapFactory` dengan `inJustDecodeBounds = true` menghasilkan lebar/tinggi > 0 **dan** gambar dalam batas `ImageLimits` (ukuran file dari penyedia jika dilaporkan, piksel dari bounds; D43). Jika gagal → `isValid = false`. Batas jumlah (200 per proyek) dicek saat gambar ditambahkan, bukan di sini.
- Pembacaan metadata dijalankan di `Dispatchers.IO`.

## 2. Kamera (CameraX, beruntun — D27, T8.5)
Layar dalam aplikasi `ui/camera/CameraFragment` (`PreviewView` + `ImageCapture`, `bindToLifecycle(viewLifecycleOwner)`), dibuka dari **Ambil Foto** (Beranda) dan menu **Kamera** (Kelola) lewat aksi global `action_global_camera`.
1. `ImageSourceLauncher.takePhoto()`: tidak ada kamera (`FEATURE_CAMERA_ANY`) → pesan; izin `CAMERA` sudah ada → buka layar; belum → `RequestPermission`. Ditolak → pesan + arahan ke Pengaturan; ditolak permanen (tanpa rationale) → Snackbar dengan tombol **Pengaturan** (halaman info aplikasi).
2. Tiap jepretan: `SessionViewModel.prepareCapture()` → `TempFileManager` membuat `cache/camera/IMG_<timestamp>.jpg` (URI `FileProvider`, dicatat sebagai *pending* di `SavedStateHandle`) → CameraX menulis JPEG ke `OutputStream` URI itu → `addCapturedPhoto(uri, saved)`. Berhasil dan file > 0 byte → masuk akhir sesi (`isTempFile = true`), penanda jumlah naik; selain itu file dihapus. Rana nonaktif sampai foto tersimpan, dan foto masuk sesi berurutan (Mutex).
3. Kamera tetap terbuka. **Selesai**/Back → layar asal (dari Beranda: event `ImportFinished` membuka Kelola).
4. Orientasi: `targetRotation` mengikuti perangkat (`OrientationEventListener`), CameraX menulis tag EXIF orientasi; rotasi EXIF dibaca seperti gambar lain.
5. Jumlah foto kunjungan ini (`cameraShotCount`) di `SavedStateHandle`. Jepretan yang terpotong process death (masih *pending*) dihapus saat ViewModel dipulihkan.
6. Izin hilang saat layar dibuka lagi (mis. dicabut) atau kamera gagal dibuka → pesan di layar (tidak crash), plus tombol buka pengaturan untuk izin.
7. Flash (D38, T8.15): tombol ikon bersiklus Otomatis → Nyala → Mati (`ImageCapture.flashMode`), awal Otomatis; tersembunyi bila `CameraInfo.hasFlashUnit()` false. Pilihan di `SavedStateHandle`.

## 3. Kelola gambar
- `RecyclerView` + `ListAdapter` + `DiffUtil` (berdasarkan `id`) + `ItemTouchHelper`.
- Thumbnail dimuat Coil sesuai ukuran sel, dengan rotasi `totalRotation` diterapkan saat tampil.
- Bitmap asli tidak pernah masuk state.

## 4. Engine PDF (`data/pdf/PdfGenerator`)
Satu engine untuk **ekspor dan pratinjau**.

PDF ditulis oleh penulis PDF minimal buatan sendiri (`data/pdf/JpegPdfWriter`, D26), **bukan** `PdfDocument`. Gambar disimpan sebagai JPEG (`DCTDecode`). Tanpa dependency baru.

```text
List<ImageItem> + PdfSettings + maxDpi + jpegQuality
        │
        ▼
CalculatePageLayoutUseCase → List<PageLayout>
        │
        ▼  buka JpegPdfWriter(FileOutputStream(cacheFile))   ← menulis langsung (streaming)
        ▼  untuk setiap PageLayout:
mulai halaman (MediaBox widthPt × heightPt)
        │
        ▼  untuk setiap PlacedImage:
fitImage() → RectPt tujuan
BitmapDecoder.decode(uri, targetW, targetH, totalRotation, crop)
jika bitmap punya alpha → komposit ke latar putih
bitmap.compress(JPEG, jpegQuality) → byte JPEG
bitmap.recycle()
tulis Image XObject (/Filter /DCTDecode, /DeviceRGB, 8 bit, lebar/tinggi piksel)
content stream: q · clip persegi sel (re W n) · cm ke RectPt tujuan · Do · Q
        │
        ▼
selesai halaman → onProgress(halaman, total) → coroutineContext.ensureActive()
        │
        ▼
Pages, Catalog, tabel xref, trailer → close()
```

Aturan:
- Koordinat `RectPt` (origin kiri atas) dibalik ke koordinat PDF (origin kiri bawah): `yPdf = tinggiHalaman − top − height`.
- Latar halaman putih (halaman PDF kosong = putih). Area transparan PNG menjadi putih karena dikomposit sebelum kompresi JPEG (spec 02 §7).
- COVER: clip ke sel wajib; CONTAIN boleh memakai clip yang sama (tidak berpengaruh).
- Hanya **satu bitmap besar** dan **satu buffer JPEG** di memori dalam satu waktu; byte JPEG langsung ditulis ke file lalu dibuang.
- Dijalankan di `Dispatchers.Default` (decode di dalamnya boleh memanggil IO).
- Writer/stream selalu ditutup (`try/finally`), termasuk saat gagal atau dibatalkan. File setengah jadi dihapus saat gagal/batal.
- `OutOfMemoryError` ditangkap per gambar dan dikembalikan sebagai `ExportError.OUT_OF_MEMORY`.
- PDF hasil harus bisa dibuka `PdfRenderer` (pratinjau, §5) dan aplikasi PDF umum.

### BitmapDecoder
1. Baca bounds (`inJustDecodeBounds`).
2. Hitung `inSampleSize` pangkat 2 terbesar yang hasilnya masih ≥ target (dari ukuran wilayah crop jika ada crop).
3. Ada crop (D28, T8.8a): wilayah piksel = `CropMath.toPixelRect(crop, lebar, tinggi)` (sama dengan yang dipakai layout lewat `ImageItem.orientedWidth/Height`); hanya wilayah itu yang di-decode dengan `BitmapRegionDecoder`. Format yang tidak didukung `BitmapRegionDecoder` → decode penuh bersampel lalu dipotong.
4. Decode dengan `inPreferredConfig = ARGB_8888` (alpha dipertahankan; komposit ke latar putih dilakukan `PdfGenerator` sebelum kompresi JPEG).
5. Skala ke ukuran target jika masih lebih besar (tidak pernah diperbesar).
6. Terapkan rotasi dengan `Matrix` (setelah crop; crop disimpan pada gambar mentah sebelum rotasi).
7. Bitmap antara langsung di-recycle.

## 5. Pratinjau (`data/pdf/PdfPreviewRenderer`)
- ViewModel memakai `debounce(300)` pada perubahan pengaturan, lalu `collectLatest` (proses lama otomatis batal).
- PDF pratinjau dibuat dengan DPI 72 dan kualitas JPEG 80 (spec 02 §7) ke `cache/preview/preview.pdf` (ditimpa).
- Hanya halaman yang sedang ditampilkan yang dirender `PdfRenderer` → `Bitmap` selebar view.
- `PdfRenderer`, `Page`, dan `ParcelFileDescriptor` selalu ditutup.
- Rendering di luar main thread; `PdfRenderer` tidak thread-safe, jadi akses diserialkan (`Mutex`).

## 6. Ekspor, simpan, bagikan
1. **Buat PDF** → file di `cache/export/`. Jumlah halaman & ukuran dibaca dari hasil.
2. **Simpan otomatis (D30, T8.11):** setelah file dibuat, langsung disalin ke `Documents/JPG to PDF` tanpa pemilih lokasi (`data/storage/DocumentSaver`):
   - API 29+: `MediaStore.Files` dengan `RELATIVE_PATH = "Documents/JPG to PDF/"`. Baris dibuat dengan `IS_PENDING = 1`, lalu dibuka dengan `IS_PENDING = 0`. Tanpa izin.
   - API 26–28: `File` di `Environment.getExternalStorageDirectory()/Documents/JPG to PDF/`; folder dibuat bila belum ada.
   - SINGLE_PDF / ZIP: satu file di folder ekspor. SEPARATE_TO_FOLDER: folder baru bernama nama dasar, berisi tiap PDF.
   - Nama bentrok diberi akhiran `(2)`, `(3)`, … (`PublicPathFormatter`), tidak menimpa file lain. Gagal menulis atau dibatalkan → file yang sudah ditulis di Documents dihapus.
3. **Bagikan:** URI `FileProvider` dari file cache → `ACTION_SEND` (1 file) atau `ACTION_SEND_MULTIPLE`, `FLAG_GRANT_READ_URI_PERMISSION`, lewat `Intent.createChooser`. Mode ZIP membagikan file ZIP.
4. ZIP dibuat dengan `java.util.zip.ZipOutputStream`.

## 7. Izin
Izin runtime: `CAMERA` (D27), diminta saat kamera dibuka; `uses-feature android.hardware.camera required="false"`. Photo Picker dan FileProvider tidak memerlukan izin. Penyimpanan ke Documents (D30): `WRITE_EXTERNAL_STORAGE` dengan `maxSdkVersion="28"`, diminta saat Buat PDF; API 29+ memakai MediaStore tanpa izin. Manifest **tidak** mendeklarasikan `READ_EXTERNAL_STORAGE` atau `READ_MEDIA_IMAGES`.

## 8. State & lifecycle
| Kategori | Isi | Tempat |
|---|---|---|
| UI State | Tampilan, loading, error | ViewModel (`StateFlow`) |
| Data sesi | Gambar (URI + metadata), urutan, rotasi, pengaturan | `SessionViewModel` + `SavedStateHandle` |
| Pengaturan tersimpan | Pengaturan PDF & ekspor terakhir | DataStore |
| File sementara | Kamera, pratinjau, ekspor | `cache/` |
| Draft | Satu proyek tersimpan: gambar, urutan, rotasi, pengaturan PDF (gambar tak valid dilewati) | `filesDir/draft/draft.json` (JSON berversi, tulis ke `.tmp` lalu rename; rusak/versi asing = tidak ada draft) |

- **Tidak ada Bitmap** di state atau `SavedStateHandle`.
- `SessionViewModel` di-scope ke nav graph (`navGraphViewModels(R.id.nav_graph)`).
- `SavedStateHandle` menyimpan daftar `ImageItem` dalam bentuk sederhana (mis. JSON string lewat serialisasi manual, atau Bundle) — tanpa dependency serialisasi tambahan.
- Setelah process death, URI yang tidak bisa dibaca lagi ditandai tidak valid dan pengguna diberi tahu.

## 9. File sementara (`TempFileManager`)
| Folder | Isi | Dibersihkan |
|---|---|---|
| `cache/camera/` | Foto kamera | Saat gambar dihapus dari sesi, saat Buat baru / buang proyek, saat aplikasi dibuka tanpa sesi aktif |
| `cache/preview/` | 1 PDF pratinjau | Ditimpa setiap pratinjau; dihapus saat Buat baru / buang proyek |
| `cache/export/` | Hasil ekspor | Dikosongkan sebelum ekspor baru & saat Buat baru / buang proyek |
| `filesDir/draft/photos/` | Foto kamera milik draft (disalin dari `cache/camera/` saat **Simpan draft**; URI `…/draft_photos/<nama>` lewat FileProvider) | **Bukan cache**: tidak disentuh pembersihan di atas. Dihapus saat gambarnya dihapus dari sesi, atau saat draft diganti dan foto itu tak dipakai lagi |
