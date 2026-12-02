# M1 — Beranda & Impor

**Tujuan:** gambar dari galeri, file manager, dan kamera masuk ke sesi dengan metadata lengkap.
**Selesai jika:** setelah impor/foto, aplikasi pindah ke layar Kelola dan sesi berisi gambar yang benar.

---

## T1.1 — Model ImageItem & kontrak ImageRepository
**Baca:** `spec/01-architecture.md` §1, §3 (ImageItem)
**File:** `domain/model/ImageItem.kt`, `domain/repository/ImageRepository.kt`, `test/.../ImageItemTest.kt`

Langkah:
1. `ImageItem` persis seperti spesifikasi, termasuk `totalRotation`, `orientedWidth`, `orientedHeight`.
2. `interface ImageRepository { suspend fun loadMetadata(uris: List<String>, isTemp: Boolean): List<ImageItem> }`
3. Unit test untuk properti turunan rotasi.

**Selesai jika:** build & unit test sukses; tidak ada import Android di `domain/`.

---

## T1.2 — ImageMetadataReader & ImageRepositoryImpl
**Baca:** `spec/03-android-integration.md` §1
**File:** `data/image/ImageMetadataReader.kt`, `data/repository/ImageRepositoryImpl.kt`, `di/AppContainer.kt`

Langkah:
1. `ImageMetadataReader` membaca: nama & ukuran (`OpenableColumns`), MIME (`ContentResolver.getType`), lebar/tinggi (`inJustDecodeBounds`), rotasi EXIF (`ExifInterface` dari `InputStream`), tanggal (EXIF `DateTimeOriginal`, fallback `DATE_TAKEN`/`DATE_MODIFIED` jika ada).
2. Semua `try/catch`; kegagalan → `isValid = false`, tidak melempar exception.
3. Berjalan di `Dispatchers.IO` lewat `DispatcherProvider`.
4. Daftarkan di `AppContainer`.

**Selesai jika:** build sukses.

---

## T1.3 — LoadImagesUseCase & SessionViewModel
**Baca:** `spec/01-architecture.md` §1, `spec/03-android-integration.md` §8
**File:** `domain/usecase/LoadImagesUseCase.kt`, `domain/model/ImageListOps.kt`, `ui/SessionViewModel.kt`, `di/ViewModelFactory.kt`, `test/...`

Langkah:
1. `LoadImagesUseCase` memanggil repository, membuat `id` UUID, mengembalikan list sesuai urutan input.
2. `ImageListOps`: fungsi murni `add`, `remove`, `move`, `rotate` (dipakai juga di M2). Unit test.
3. `SessionViewModel` (`StateFlow<SessionState>`): `images`, `isLoading`; aksi `addImages(uris, isTemp)`.
4. Simpan daftar gambar ke `SavedStateHandle` (serialisasi sederhana tanpa library tambahan) dan pulihkan saat dibuat ulang.
5. Fragment mengambil ViewModel dengan `navGraphViewModels(R.id.nav_graph) { factory }`.

**Selesai jika:** build & unit test sukses.

---

## T1.4 — Beranda: impor galeri & file
**Baca:** `spec/04-ui.md` §3 Beranda, `spec/03-android-integration.md` §1
**File:** `ui/home/HomeFragment.kt`, `fragment_home.xml`, `strings.xml`

Langkah:
1. UI Beranda sesuai spesifikasi (tanpa tombol kamera aktif dulu; boleh ditampilkan nonaktif).
2. Tombol Impor → pilihan Galeri (`PickMultipleVisualMedia`) / File (`OpenMultipleDocuments`).
3. Coba `takePersistableUriPermission` untuk tiap URI.
4. URI → `SessionViewModel.addImages`. Saat loading tampilkan indikator.
5. Setelah selesai dan ada gambar → navigasi ke Kelola. Jika batal memilih → tetap di Beranda.
6. Tampilkan "Lanjutkan (n gambar)" jika sesi sudah berisi gambar.
7. Ganti tombol sementara dari T0.3 di Beranda.

**Selesai jika:** build sukses; impor 1 dan banyak gambar dari galeri & file berhasil; batal memilih tidak crash.

---

## T1.5 — Kamera & FileProvider
**Baca:** `spec/03-android-integration.md` §2, §9
**File:** `data/storage/TempFileManager.kt`, `res/xml/file_paths.xml`, `AndroidManifest.xml` (provider), `ui/home/HomeFragment.kt`, `ui/SessionViewModel.kt`, `di/AppContainer.kt`

Langkah:
1. `TempFileManager`: `createCameraFile()`, `deleteFile(path)`, `clearCamera()`; folder `cache/camera/`.
2. `FileProvider` dengan authority `${applicationId}.fileprovider`.
3. ViewModel menyiapkan URI tujuan dan menyimpannya di `SavedStateHandle` sebelum kamera dibuka.
4. `TakePicture`: sukses & file > 0 byte → `addImages([uri], isTemp = true)`; gagal → hapus file.
5. Tangani `ActivityNotFoundException` dengan pesan.
6. Pastikan manifest **tidak** berisi izin `CAMERA`.

**Selesai jika:** build sukses; foto resolusi penuh masuk ke sesi; batal kamera tidak meninggalkan file kosong; rotasi layar saat kamera terbuka tidak kehilangan foto.
