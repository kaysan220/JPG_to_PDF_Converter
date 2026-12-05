# M4 — Pengaturan & Pratinjau

**Tujuan:** pengguna mengatur halaman dan melihat pratinjau hasil asli; pengaturan diingat.
**Selesai jika:** pratinjau selalu sama dengan PDF hasil, dan pengaturan bertahan setelah aplikasi ditutup.

---

## T4.1 — Layar Pengaturan (UI & state)
**Baca:** `spec/04-ui.md` §3 Pengaturan, `spec/02-pdf-spec.md` §2–§6 (hanya untuk nilai pilihan)
**File:** `ui/settings/SettingsFragment.kt`, `ui/settings/SettingsViewModel.kt`, `fragment_settings.xml`, `strings.xml`, `dimens.xml`, `SessionViewModel.kt`

Langkah:
1. Layout sesuai spesifikasi (pratinjau di atas sebagai placeholder dulu).
2. `PdfSettings` disimpan di `SessionViewModel` (bagian dari sesi, ikut `SavedStateHandle`).
3. `SettingsViewModel` memetakan aksi UI → perubahan `PdfSettings`; UI di-render dari state (hindari loop listener saat set nilai programatik).
4. Input kustom (mm) divalidasi dengan `SettingsValidator`; error ditampilkan di field.
5. Ganti tombol sementara T0.3 dengan **Lanjut ke Ekspor**.

**Selesai jika:** build sukses; semua opsi bisa diubah dan bertahan setelah rotasi layar.

---

## T4.2 — Aturan opsi nonaktif & validasi
**Baca:** `spec/02-pdf-spec.md` §2 (Sesuai Gambar), §4, §5
**File:** `SettingsViewModel.kt`, `SettingsFragment.kt`, `strings.xml`

Langkah:
1. Sesuai Gambar → Orientasi & Gambar per halaman nonaktif + teks bantuan.
2. Pengaturan tidak valid → tombol Lanjut nonaktif.
3. Logika "opsi mana yang aktif" berada di ViewModel/domain, bukan di Fragment.

**Selesai jika:** build sukses.

---

## T4.3 — Pratinjau PdfRenderer
**Baca:** `spec/03-android-integration.md` §5
**File:** `data/pdf/PdfPreviewRenderer.kt`, `domain/usecase/GeneratePreviewUseCase.kt`, `PdfRepository` (tambah fungsi render halaman), `SettingsViewModel.kt`, `SettingsFragment.kt`, `fragment_settings.xml`

Langkah:
1. Perubahan pengaturan/gambar → `debounce(300)` → `collectLatest` → buat `preview.pdf` (72 DPI, JPEG q80) memakai `PdfGenerator` yang sama.
2. Render halaman aktif ke `Bitmap` selebar view dengan `PdfRenderer`; akses diserialkan dengan `Mutex`; semua resource ditutup.
3. Navigasi halaman `‹ x dari y ›`; jika jumlah halaman berkurang, halaman aktif disesuaikan.
4. Loading indicator saat render; pesan jika gagal.

**Selesai jika:** build sukses; pratinjau sama dengan hasil ekspor untuk beberapa kombinasi pengaturan; mengubah pengaturan cepat berkali-kali tidak menyebabkan lag atau crash.

---

## T4.4 — Simpan pengaturan (DataStore)
**Baca:** `spec/01-architecture.md` §1
**File:** `data/local/SettingsDataStore.kt`, `domain/repository/SettingsRepository.kt`, `data/repository/SettingsRepositoryImpl.kt`, `di/AppContainer.kt`, `SessionViewModel.kt`

Langkah:
1. Simpan `PdfSettings` dan pilihan ekspor (mode & kualitas; **bukan** nama file).
2. Sesi baru memakai pengaturan tersimpan; jika belum ada → default.
3. Simpan setiap kali pengaturan valid berubah.
4. Nilai tersimpan yang rusak/tidak dikenal → default, tanpa crash.

**Selesai jika:** build sukses; tutup paksa aplikasi lalu buka lagi → pengaturan terakhir dipakai.
