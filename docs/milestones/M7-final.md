# M7 — Pengujian Akhir & Release

**Tujuan:** release candidate yang sudah diuji di perangkat nyata.

---

## T7.1 — Uji fungsional lengkap
**Baca:** `spec/05-testing.md` §4
**File:** tidak ada (kecuali perbaikan bug yang ditemukan)

Langkah:
1. Jalankan seluruh tabel uji fungsional; catat hasil per baris di `PROGRESS.md`.
2. Setiap bug dicatat sebagai task perbaikan terpisah (`T7.1-fixN`) lalu dikerjakan satu per satu, masing-masing dengan build.
3. **Crop (dari T8.8c):** uji crop pada foto **EXIF 6 dan 8** serta foto **12 MP** dari HP asli (bukan emulator): bingkai tepat di atas foto, hasil di thumbnail Kelola (grid & list), penampil, pratinjau, dan PDF berorientasi dan berproporsi benar, tidak OOM. Uji juga thumbnail mode List, foto tak valid (Snackbar), dan 53 foto.
4. **Ekspor ke Documents (dari T8.11–T8.12), di perangkat nyata:**
   - Mode **ZIP**: Buat PDF → file `<nama>.zip` di `Documents/JPG to PDF`, bisa dibuka di Files; nama bentrok mendapat `(2)`.
   - Mode **folder**: subfolder `Documents/JPG to PDF/<nama>/` berisi `_001.pdf …`; nama folder bentrok; dialog **Hapus file sebelumnya?** menghapus seluruh folder lama saat **Ya**.
   - **API 26–28** (perangkat atau AVD API 28): izin `WRITE_EXTERNAL_STORAGE` diminta saat Buat PDF; ditolak → pesan, tidak ada file; diterima → file tertulis dengan `File` dan muncul di Files.
   - Mode satu PDF sudah diuji di emulator API 37 (T8.11–T8.12); ulangi di perangkat nyata.
   - **Buka lokasi file (dari T8.13):** uji tombol di mode **ZIP** (harus membuka `Documents/JPG to PDF`, tempat ZIP berada); uji juga dengan **pengelola file selain bawaan** (mis. aplikasi Files pihak ketiga). Tanpa aplikasi yang bisa membuka folder → Snackbar berisi path, tidak crash.

**Selesai jika:** semua baris uji lulus atau bug-nya tercatat dan diperbaiki.

---

## T7.2 — Uji memori & performa
**Baca:** `spec/03-android-integration.md` §4, `spec/05-testing.md` §4 (Memori)
**File:** sesuai temuan

Langkah:
1. Ekspor 50 foto ≥ 12 MP dengan kualitas HIGH; pantau memori di Android Studio Profiler.
2. Pastikan tidak ada lonjakan memori yang terus naik (leak) setelah beberapa kali ekspor.
3. Pastikan UI tetap responsif selama ekspor (tidak ada ANR).

**Selesai jika:** tanpa OOM dan tanpa leak; hasil dicatat.

---

## T7.3 — Release build
**Baca:** `spec/05-testing.md` §1
**File:** `app/build.gradle.kts`, `proguard-rules.pro`, ikon aplikasi (`mipmap/`)

Langkah:
1. Ikon aplikasi final.
2. `isMinifyEnabled = true`, `isShrinkResources = true`; tambah aturan ProGuard hanya jika dibutuhkan.
3. `./gradlew assembleRelease`; uji APK release di perangkat (alur lengkap sekali).
4. `versionCode`/`versionName` = 1 / "1.0.0".

**Selesai jika:** release build sukses dan alur lengkap berjalan di APK release.
