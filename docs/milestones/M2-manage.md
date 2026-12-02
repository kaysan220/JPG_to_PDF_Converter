# M2 — Kelola Gambar

**Tujuan:** daftar gambar bisa dilihat, ditambah, dihapus, diurutkan, dan diputar.
**Selesai jika:** semua operasi bertahan setelah rotasi layar.

Semua operasi daftar memakai `ImageListOps` (T1.3) lewat `SessionViewModel`. Fragment/Adapter tidak memodifikasi list sendiri.

---

## T2.1 — Grid thumbnail
**Baca:** `spec/04-ui.md` §3 Kelola, `spec/03-android-integration.md` §3
**File:** `ui/manage/ManageFragment.kt`, `ui/manage/ImageAdapter.kt`, `fragment_manage.xml`, `item_image.xml`, `strings.xml`, `dimens.xml`

Langkah:
1. `RecyclerView` grid 2 kolom (3 jika lebar ≥ 600dp) + `ListAdapter`/`DiffUtil` berdasarkan `id`.
2. Thumbnail via Coil sesuai ukuran sel; nomor urut di pojok.
3. Toolbar menampilkan "n gambar".
4. Tombol **Lanjut** ke Pengaturan; nonaktif jika tidak ada gambar valid. Ganti tombol sementara T0.3.

**Selesai jika:** build sukses; 50 gambar di-scroll lancar.

---

## T2.2 — Hapus & tambah gambar
**Baca:** `spec/04-ui.md` §3 Kelola, `spec/03-android-integration.md` §9
**File:** `ManageFragment.kt`, `ImageAdapter.kt`, `item_image.xml`, `SessionViewModel.kt`

Langkah:
1. Tombol hapus per item → `removeImage(id)`; Snackbar **Urungkan** mengembalikan item ke posisi semula.
2. Jika item adalah file kamera (`isTempFile`), file baru dihapus setelah Snackbar hilang tanpa diurungkan.
3. FAB Tambah → Galeri / File / Kamera, memakai logika yang sama dengan Beranda. Pindahkan logika peluncur ke helper bersama di `ui/` agar **tidak diduplikasi**.
4. Empty state jika daftar kosong.

**Selesai jika:** build sukses; hapus, urungkan, tambah berjalan.

---

## T2.3 — Drag & drop urutan
**Baca:** `spec/03-android-integration.md` §3
**File:** `ui/manage/ImageDragCallback.kt`, `ManageFragment.kt`, `ImageAdapter.kt`, `SessionViewModel.kt`

Langkah:
1. `ItemTouchHelper` dengan long-press drag ke 4 arah, tanpa swipe.
2. Saat drag: perbarui adapter secara lokal untuk animasi. Saat dilepas: kirim `moveImage(from, to)` ke ViewModel sekali saja.
3. Nomor urut diperbarui setelah dilepas.

**Selesai jika:** build sukses; urutan benar setelah beberapa kali seret dan setelah rotasi layar.

---

## T2.4 — Urutkan otomatis
**Baca:** `spec/05-testing.md` §2 (SortImagesUseCase)
**File:** `domain/usecase/SortImagesUseCase.kt`, `res/menu/menu_manage.xml`, `ManageFragment.kt`, `SessionViewModel.kt`, `test/...`

Langkah:
1. `enum SortOrder { NAME_ASC, NAME_DESC, DATE_ASC, DATE_DESC }`.
2. Sort stabil; nilai null di akhir; nama dibandingkan tanpa membedakan huruf besar/kecil dan "natural" (`img2` sebelum `img10`).
3. Menu Urutkan di toolbar.

**Selesai jika:** build & unit test sukses.

---

## T2.5 — Putar 90° & rotasi EXIF
**Baca:** `spec/01-architecture.md` §3 (ImageItem), `spec/03-android-integration.md` §3
**File:** `item_image.xml`, `ImageAdapter.kt`, `SessionViewModel.kt`

Langkah:
1. Tombol putar → `rotateImage(id)` (`userRotation` +90, kembali ke 0 setelah 270).
2. Thumbnail ditampilkan dengan `totalRotation` (transformasi Coil atau rotasi ImageView), tanpa memuat ulang file berukuran penuh.
3. Pastikan foto potret kamera yang ber-EXIF tampil tegak.

**Selesai jika:** build sukses; foto kamera tegak; putar 4× kembali ke posisi semula.

---

## T2.6 — Penanda tidak valid & lihat gambar
**Baca:** `spec/04-ui.md` §3 Kelola
**File:** `item_image.xml`, `ImageAdapter.kt`, `res/layout/dialog_image_viewer.xml`, `ManageFragment.kt`, `strings.xml`

Langkah:
1. Item `isValid = false`: latar redup, ikon peringatan, tombol putar nonaktif.
2. Info "n gambar tidak bisa dibaca dan akan dilewati" di atas tombol Lanjut jika ada.
3. Ketuk item valid → dialog berisi gambar lebih besar (Coil, sesuai ukuran layar, dengan rotasi).

**Selesai jika:** build sukses; file rusak tidak membuat crash.
