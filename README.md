# JPG to PDF Converter

Aplikasi Android native untuk mengubah satu atau banyak gambar menjadi PDF dengan langkah sesedikit mungkin. Semua proses berjalan **lokal di perangkat**, tanpa internet dan tanpa akun.

**Alur:** Impor → Kelola → Atur & Pratinjau → Ekspor

- Package / Application ID: `com.kn.jpgtopdf`
- Versi: 1.1.0 (versionCode 1.1)
- minSdk 26 (Android 8.0), target/compileSdk 37
- Bahasa UI: Indonesia

## Fitur

| Area | Fitur |
|---|---|
| Impor | Galeri (Photo Picker) dan file manager, banyak gambar sekaligus; rotasi EXIF otomatis; gambar rusak ditandai dan dilewati |
| Kamera | Kamera dalam aplikasi (CameraX), jepret beruntun dengan penanda jumlah; flash Otomatis/Nyala/Mati |
| Kelola | Tampilan Grid atau List, thumbnail bernomor, seret untuk mengubah urutan, hapus dengan Urungkan, penampil layar penuh |
| Editor | Crop non-destruktif, putar kiri/kanan, hapus, tambah foto dari Kamera/File/Galeri |
| Pengaturan PDF | Ukuran halaman (A3, A4, A5, F4, Letter, Legal, Sesuai Gambar, Kustom), margin (preset atau kustom per sisi), penyesuaian Pas/Penuh; pratinjau halaman asli |
| Ekspor | Satu PDF, satu PDF per gambar ke folder, atau per gambar ke ZIP; kualitas Tinggi/Seimbang/Kecil; nama file otomatis yang bisa diubah |
| Simpan & bagikan | Disimpan otomatis ke `Documents/JPG to PDF`; tombol Bagikan dan Buka lokasi file |
| Draft | Satu proyek bisa disimpan sebagai draft dan dibuka lagi nanti |
| Lainnya | Pengaturan diingat (DataStore), tahan rotasi layar & process death, tema Material 3 terang/gelap + Dynamic Color (API 31+) |

## Teknologi

Kotlin, XML + ViewBinding (tanpa Compose), Material 3, MVVM + domain layer, Single Activity + Navigation Component, Coroutines + StateFlow, DataStore Preferences, Coil, CameraX, ExifInterface. DI manual (`AppContainer`). PDF ditulis oleh penulis PDF minimal buatan sendiri (gambar sebagai JPEG/`DCTDecode`); pratinjau memakai `PdfRenderer`. Tanpa database dan tanpa library PDF pihak ketiga.

## Cara build

Kebutuhan: Android Studio terbaru (AGP 9.5), JDK 17+, Android SDK 37.

```bash
./gradlew assembleDebug          # APK debug
./gradlew testDebugUnitTest      # unit test JVM
./gradlew connectedDebugAndroidTest   # uji instrumentasi (perlu emulator/perangkat)
./gradlew assembleRelease        # APK release (R8 penuh + resource shrinking)
```

Di Windows gunakan `gradlew.bat`. APK release yang dihasilkan **belum ditandatangani**; tanda tangan rilis memakai keystore milik pemilik proyek yang **tidak** disimpan di repo.

## Struktur proyek

```text
app/src/main/java/com/kn/jpgtopdf/
├── JpgToPdfApp.kt, MainActivity.kt
├── di/          AppContainer, ViewModelFactory (DI manual)
├── core/        DispatcherProvider
├── domain/      Kotlin murni (tanpa import Android)
│   ├── model/       ImageItem, PdfSettings, PageLayout, ExportOptions, Draft, CropRect, ...
│   ├── repository/  kontrak: Image, Pdf, Export, Settings, Draft, TempFile
│   └── usecase/     LoadImages, CalculatePageLayout, GeneratePreview, GeneratePdf, SaveExport, GenerateFileName
├── data/        implementasi
│   ├── repository/  *RepositoryImpl
│   ├── image/       ImageMetadataReader, BitmapDecoder
│   ├── pdf/         JpegPdfWriter, PdfGenerator, PdfPreviewRenderer
│   ├── storage/     TempFileManager, DocumentSaver, ZipWriter
│   └── local/       SettingsDataStore
└── ui/          SessionViewModel + home, manage, viewer, editor, camera, settings, export

app/src/test/         unit test domain & ViewModel
app/src/androidTest/  uji instrumentasi (engine PDF, decoder)
docs/                 spesifikasi, milestone, progres, keputusan
```

## Dokumentasi

| File | Isi |
|---|---|
| [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) | Lapisan, alur data, keputusan penting |
| [`docs/USER_GUIDE.md`](docs/USER_GUIDE.md) | Panduan pengguna |
| [`docs/spec/`](docs/spec/) | Spesifikasi lengkap (ringkasan, arsitektur, PDF, integrasi Android, UI, pengujian) |
| [`docs/DECISIONS.md`](docs/DECISIONS.md) | Riwayat keputusan & alasannya |
| [`docs/PROGRESS.md`](docs/PROGRESS.md) | Status dan log setiap task |
| [`AGENTS.md`](AGENTS.md) | Aturan kerja untuk asisten AI |

## Unduh

Link tautan aplikasi (APK Android): <https://bit.ly/JPG_to_PDF_Converter>

**Dikarenakan aplikasi ini belum dirilis di Play Store, maka download dilakukan secara manual dan perlu untuk mengikuti
instruksi keamanan android supaya dapat diinstall dan digunakan sepenuhnya.**

## Saran dan masukan

Link formulir saran dan masukan : <https://forms.gle/gK4YeQaXJMvs1VdW6>
