# 01 — Arsitektur, Struktur Folder, Model Data

## 1. Lapisan

```
Fragment / Adapter (XML)
        │  aksi ↓   ↑ UI State (StateFlow)
        ▼
    ViewModel
        │
        ▼
     Use Case ──────► Repository interface (domain)
                              ▲
                              │ implementasi
                     Repository Impl (data) ──► Data Source
                     (JpegPdfWriter, PdfRenderer, ContentResolver,
                      DataStore, SAF, ZIP)
```

**Presentation (`ui/`)**
- Fragment, Adapter, XML, ViewBinding. Mengamati StateFlow, mengirim aksi.
- Tidak mengakses file, stream URI, atau engine PDF.
- Pengecualian: peluncur Activity Result (picker, kamera, SAF) ada di Fragment; URI hasilnya langsung diserahkan ke ViewModel.

**ViewModel**
- UI State lewat `StateFlow`; event satu kali (pesan, navigasi) lewat `Channel` → `receiveAsFlow()`.
- Mengelola loading/berhasil/gagal. Memanggil Use Case. Tanpa aturan bisnis.
- Tidak menyimpan referensi Activity, Fragment, View, atau Context Activity.

**Domain (`domain/`)**
- Kotlin murni, **tanpa import Android**.
- Model, kontrak repository, Use Case.
- URI disimpan sebagai `String`.

**Data (`data/`)**
- Implementasi repository & sumber data. Satu-satunya lapisan yang menyentuh `ContentResolver`, penulis PDF (`JpegPdfWriter`), `PdfRenderer`, DataStore, dan file.
- Memakai `applicationContext`.

**Aturan dependensi**
- UI → ViewModel → Use Case → Repository interface.
- Implementasi dirakit di `AppContainer`.
- Domain tidak bergantung pada Data maupun UI.
- Use Case dibuat hanya jika ada aturan bisnis. Operasi trivial (memindah item list) cukup berupa fungsi murni di domain.

## 2. Struktur folder

Dibuat **bertahap** sesuai task, bukan sekaligus.

```text
app/src/main/java/com/kn/jpgtopdf/
├── JpgToPdfApp.kt                 ← Application, membuat AppContainer
├── MainActivity.kt                ← host NavHostFragment
├── di/
│   ├── AppContainer.kt
│   └── ViewModelFactory.kt
├── core/
│   └── DispatcherProvider.kt
├── domain/
│   ├── model/        ImageItem, PdfSettings, ExportOptions, PageLayout, ExportResult, ImageListOps
│   ├── repository/   ImageRepository, PdfRepository, ExportRepository, SettingsRepository
│   └── usecase/      LoadImagesUseCase, SortImagesUseCase, CalculatePageLayoutUseCase,
│                     GeneratePreviewUseCase, GeneratePdfUseCase, SaveExportUseCase,
│                     GenerateFileNameUseCase
├── data/
│   ├── repository/   ImageRepositoryImpl, PdfRepositoryImpl, ExportRepositoryImpl, SettingsRepositoryImpl
│   ├── image/        ImageMetadataReader, BitmapDecoder
│   ├── pdf/          PdfGenerator, PdfPreviewRenderer
│   ├── storage/      TempFileManager, DocumentSaver, ZipWriter
│   └── local/        SettingsDataStore
└── ui/
    ├── SessionViewModel.kt        ← sesi bersama, scope nav graph
    ├── home/         HomeFragment
    ├── manage/       ManageFragment, ImageAdapter, ImageDragCallback
    ├── settings/     SettingsFragment, SettingsViewModel
    └── export/       ExportFragment, ExportViewModel

app/src/main/res/
├── layout/        activity_main, fragment_home, fragment_manage, item_image,
│                  fragment_settings, fragment_export, dialog_image_viewer
├── navigation/    nav_graph.xml
├── menu/          menu_manage.xml
├── values/        colors, strings, themes, dimens
├── values-night/  colors, themes
└── xml/           file_paths.xml

app/src/test/java/com/kn/jpgtopdf/          ← unit test domain & ViewModel
app/src/androidTest/java/com/kn/jpgtopdf/   ← uji instrumentasi (engine PDF)
```

**Penempatan kode**
| Jenis | Lokasi |
|---|---|
| Activity & Fragment | `ui/<fitur>/` (MainActivity di root) |
| Adapter & ViewModel fitur | `ui/<fitur>/` |
| ViewModel bersama | `ui/SessionViewModel.kt` |
| Model | `domain/model/` |
| Kontrak repository | `domain/repository/` |
| Use Case | `domain/usecase/` |
| Implementasi repository | `data/repository/` |
| Engine PDF | `data/pdf/` |
| File, SAF, ZIP | `data/storage/` |
| DataStore | `data/local/` |

## 3. Model data

```kotlin
// domain/model/ImageItem.kt
data class ImageItem(
    val id: String,            // UUID
    val uri: String,
    val displayName: String?,
    val dateTaken: Long?,      // epoch millis
    val widthPx: Int,          // dimensi mentah sebelum rotasi
    val heightPx: Int,
    val sizeBytes: Long?,
    val mimeType: String?,
    val exifRotation: Int,     // 0/90/180/270
    val userRotation: Int,     // 0/90/180/270
    val isValid: Boolean,
    val isTempFile: Boolean    // true untuk foto kamera di cache
) {
    val totalRotation: Int get() = (exifRotation + userRotation) % 360
    // Dimensi setelah rotasi, dipakai layout
    val orientedWidth: Int get() = if (totalRotation % 180 == 0) widthPx else heightPx
    val orientedHeight: Int get() = if (totalRotation % 180 == 0) heightPx else widthPx
}

// domain/model/PdfSettings.kt
enum class PaperType(val widthMm: Float, val heightMm: Float) {
    A3(297f, 420f), A4(210f, 297f), A5(148f, 210f),
    F4(215f, 330f), LETTER(215.9f, 279.4f), LEGAL(215.9f, 355.6f)
}
sealed interface PageSize {
    data class Preset(val type: PaperType) : PageSize
    data object FitToImage : PageSize
    data class Custom(val widthMm: Float, val heightMm: Float) : PageSize
}
enum class Orientation { PORTRAIT, LANDSCAPE, AUTO }
enum class LayoutPreset(val perPage: Int) { ONE(1), TWO(2), FOUR(4) }
enum class FitMode { CONTAIN, COVER }
enum class MarginPreset(val mm: Float?) { NONE(0f), NARROW(5f), NORMAL(10f), WIDE(20f), CUSTOM(null) }
data class Margins(val topMm: Float, val bottomMm: Float, val leftMm: Float, val rightMm: Float)

data class PdfSettings(
    val pageSize: PageSize = PageSize.Preset(PaperType.A4),
    val orientation: Orientation = Orientation.AUTO,
    val layout: LayoutPreset = LayoutPreset.ONE,
    val marginPreset: MarginPreset = MarginPreset.NORMAL,
    val margins: Margins = Margins(10f, 10f, 10f, 10f),
    val fitMode: FitMode = FitMode.CONTAIN
)

// domain/model/PageLayout.kt — satuan point (1/72 inci)
data class RectPt(val left: Float, val top: Float, val width: Float, val height: Float)
data class PlacedImage(val imageId: String, val cell: RectPt)
data class PageLayout(val widthPt: Float, val heightPt: Float, val images: List<PlacedImage>)

// domain/model/ExportOptions.kt
enum class ExportMode { SINGLE_PDF, SEPARATE_TO_FOLDER, SEPARATE_TO_ZIP }
// Kualitas = DPI maksimum + kualitas JPEG (spec 02 §7, D26)
enum class Quality(val maxDpi: Int, val jpegQuality: Int) {
    HIGH(300, 90), BALANCED(150, 85), SMALL(96, 75)
}
data class ExportOptions(
    val mode: ExportMode = ExportMode.SINGLE_PDF,
    val quality: Quality = Quality.BALANCED,
    val baseName: String
)

// domain/model/ExportResult.kt
enum class ExportError { NO_VALID_IMAGES, IMAGE_UNREADABLE, OUT_OF_MEMORY, WRITE_FAILED, UNKNOWN }
sealed interface ExportResult {
    data class Success(val cacheFiles: List<String>, val pageCount: Int, val totalBytes: Long) : ExportResult
    data class Failure(val error: ExportError, val detail: String? = null) : ExportResult
    data object Cancelled : ExportResult
}
```

`PageLayout` hanya berisi **sel** tempat gambar diletakkan. Perhitungan Contain/Cover di dalam sel dilakukan oleh fungsi murni `fitImage(...)` di domain, lalu dipakai `PdfGenerator`.

Default: A4, Otomatis, 1/halaman, Normal 10 mm, Pas, Satu PDF, Seimbang.
