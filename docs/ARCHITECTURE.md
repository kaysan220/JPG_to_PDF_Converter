# Arsitektur — JPG to PDF Converter

Ringkasan arsitektur. Detail lengkap: [`spec/01-architecture.md`](spec/01-architecture.md); alasan setiap keputusan: [`DECISIONS.md`](DECISIONS.md).

## 1. Lapisan

```
Fragment / Adapter (XML + ViewBinding)
        │ aksi ↓        ↑ UI state (StateFlow), event satu kali (Channel)
        ▼
    ViewModel  (SessionViewModel bersama + ViewModel per layar)
        │
        ▼
     Use Case ──────► Repository interface (domain/repository)
                              ▲ implementasi
                     Repository Impl (data/repository)
                              │
                     Sumber data: ContentResolver, BitmapDecoder, JpegPdfWriter,
                     PdfRenderer, DataStore, MediaStore/File, ZIP, file JSON draft
```

| Lapisan | Paket | Tanggung jawab | Larangan |
|---|---|---|---|
| Presentation | `ui/` | Fragment, Adapter, layout XML; mengamati state, mengirim aksi; peluncur Activity Result (picker, kamera, izin) | Tidak membaca file/URI, tidak memanggil engine PDF, tanpa logika bisnis |
| ViewModel | `ui/**/…ViewModel` | State layar, loading/berhasil/gagal, memanggil Use Case, `SavedStateHandle` untuk process death | Tidak menyimpan referensi Activity/View |
| Domain | `domain/` | Model, kontrak repository, Use Case, fungsi murni (layout halaman, `fitImage`, operasi daftar, matematika crop, codec draft) | **Tanpa import Android** |
| Data | `data/` | Satu-satunya lapisan yang menyentuh `ContentResolver`, file, DataStore, MediaStore, engine PDF | — |

Dependensi satu arah: UI → ViewModel → Use Case → kontrak repository. Implementasi dirakit di `di/AppContainer` (DI manual) dan diberikan ke ViewModel lewat `ViewModelFactory`. Domain bisa diuji di JVM dengan repository palsu.

## 2. Navigasi & state

- Single Activity (`MainActivity`) + Navigation Component: Beranda → Kelola → (Penampil / Editor / Kamera) → Pengaturan → Ekspor.
- `SessionViewModel` (scope nav graph) memegang sesi: daftar `ImageItem`, rotasi, crop, hasil ekspor terakhir. Disimpan di `SavedStateHandle` sehingga bertahan saat rotasi dan process death.
- Pengaturan PDF disimpan di DataStore; satu draft disimpan sebagai file JSON.

## 3. Alur data

**Impor**
1. Picker/kamera mengembalikan URI → Fragment menyerahkannya ke `SessionViewModel`.
2. `LoadImagesUseCase` → `ImageRepository` → `ImageMetadataReader` (ukuran, MIME, EXIF) → `ImageItem` (URI disimpan sebagai `String`, gambar rusak `isValid = false`).
3. Foto kamera ditulis ke cache oleh `TempFileManager` (`isTempFile = true`).

**Pratinjau (Pengaturan)**
1. `CalculatePageLayoutUseCase` menghitung sel halaman (point) dari `PdfSettings` + dimensi gambar setelah rotasi.
2. `GeneratePreviewUseCase` → `PdfRepository` membuat PDF satu halaman di cache memakai engine yang sama dengan ekspor, lalu `PdfPreviewRenderer` (`PdfRenderer`) merendernya menjadi bitmap.

**Ekspor**
1. `GeneratePdfUseCase` → `PdfGenerator`: untuk setiap gambar, `BitmapDecoder` men-decode hanya area crop dengan subsampling sesuai DPI maksimum, menerapkan rotasi, lalu `JpegPdfWriter` menulis halaman dengan gambar JPEG (`DCTDecode`). Satu gambar di memori pada satu waktu → tanpa OOM.
2. Mode per gambar menghasilkan banyak PDF; mode ZIP dikemas oleh `ZipWriter`.
3. `SaveExportUseCase` → `DocumentSaver` menyalin hasil cache ke `Documents/JPG to PDF` (MediaStore di API 29+, `File` + izin tulis di API 26–28), dengan akhiran `(2)` bila nama bentrok.
4. Bagikan memakai `FileProvider`; file cache dibersihkan saat proyek dibuang atau "Buat baru".

**Draft**
`DraftRepositoryImpl` menulis `filesDir/draft/draft.json` (berversi, tulis atomik lewat `DraftCodec`) dan menyalin foto kamera ke `filesDir/draft/photos/`. Beranda membaca draft untuk menampilkan "Draft (n foto)".

## 4. Keputusan penting (ringkas)

| # | Keputusan |
|---|---|
| D05, D29 | Tanpa database. Pengaturan di DataStore; satu draft sebagai file JSON |
| D06, D07, D23 | Kontrak repository kecil di domain agar ViewModel/Use Case bisa diuji dengan repository palsu |
| D10 | Pratinjau dirender dari PDF asli buatan engine yang sama dengan ekspor |
| D11 | Ukuran file ditampilkan dari hasil sebenarnya, bukan estimasi |
| D15 | "Sesuai Gambar": sisi terpanjang halaman 297 mm |
| D19 | DI manual (`AppContainer`), tanpa Hilt |
| D26 | Penulis PDF sendiri dengan gambar JPEG; kualitas = DPI maks + kualitas JPEG (Tinggi 300/q90, Seimbang 150/q85, Kecil 96/q75) |
| D27, D38 | Kamera beruntun dalam aplikasi (CameraX), flash Otomatis/Nyala/Mati |
| D28 | Crop non-destruktif buatan sendiri (`CropView`), persegi ternormalisasi diterapkan saat decode |
| D30, D37 | Simpan langsung ke `Documents/JPG to PDF` tanpa pemilih lokasi; tiga mode ekspor; dialog "Hapus file sebelumnya?" menghapus hasil lama sebelum membuat yang baru |
| D31 | Orientasi dikunci Otomatis dan 1 gambar per halaman (kode 2/4 per halaman tetap ada, tidak aktif) |
| D32, D33, D34 | Kelola: Grid/List + drag & drop (tanpa urutkan otomatis); penampil layar penuh; putar hanya di editor |
| D39 | Release memakai R8 penuh tanpa aturan keep tambahan |
| D40 | Logo/ikon vector dari desain pemilik proyek |

## 5. Pengujian

- **Unit test JVM** (`app/src/test`): domain (layout, fit, crop, nama file, codec draft, validasi) dan ViewModel dengan repository palsu.
- **Uji instrumentasi** (`app/src/androidTest`): engine PDF dan `BitmapDecoder` di perangkat.
- **Uji manual**: checklist perangkat di [`milestones/M7-final.md`](milestones/M7-final.md) (T7.1), uji memori (T7.2), uji APK release (T7.3).
