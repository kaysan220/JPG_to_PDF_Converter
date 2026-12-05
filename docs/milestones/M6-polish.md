# M6 — Penyempurnaan UI & Ketahanan

**Tujuan:** semua kondisi tidak normal tertangani dan tampilan konsisten.
**Selesai jika:** tidak ada layar yang kosong tanpa penjelasan, dan aplikasi pulih dari process death.

---

## T6.1 — Empty, loading, error state
**Baca:** `spec/04-ui.md` §1, §3
**File:** layout & Fragment terkait, `strings.xml`

Langkah:
1. Periksa keempat layar terhadap spesifikasi: empty, loading, success, error.
2. Pesan error informatif per `ExportError` (gambar tidak bisa dibaca, memori tidak cukup, gagal menulis, dll.).
3. Tombol nonaktif saat proses berjalan untuk mencegah klik ganda.

**Selesai jika:** build sukses; setiap state dicoba manual.

---

## T6.2 — Pemulihan process death
**Baca:** `spec/03-android-integration.md` §8
**File:** `SessionViewModel.kt`, `ImageRepositoryImpl.kt`, Fragment terkait

Langkah:
1. Aktifkan "Don't keep activities" di Developer Options, uji di setiap layar.
2. Sesi (gambar, urutan, rotasi, pengaturan) pulih; URI yang tidak lagi terbaca ditandai tidak valid + pesan.
3. Ekspor yang terputus karena process death: tampilkan state awal **Buat PDF**, bukan progres palsu.

**Selesai jika:** build sukses; tidak ada crash atau data hilang di semua layar.

---

## T6.3 — Dark mode & konsistensi visual
**Baca:** `spec/04-ui.md` §4
**File:** `res/values*/`, layout

Langkah:
1. Cek kontras di mode gelap; latar pratinjau & halaman putih sesuai spesifikasi.
2. Cek Dynamic Color di API 31+ dan fallback di API 26–30.
3. Rapikan jarak, ukuran teks, dan bentuk komponen agar konsisten (pakai `dimens.xml` & style).
4. Cek tidak ada teks/warna hardcode di layout.
5. Pengaturan di lanskap (usulan T4.1, disetujui 2026-12-05): `layout-land/fragment_settings.xml` dengan pratinjau di kiri dan opsi (scroll) + tombol Lanjut di kanan, karena susunan bertumpuk menyisakan area opsi yang sempit di ponsel lanskap. Id view sama dengan layout potret; tetap memperhitungkan insets keyboard.

**Selesai jika:** build sukses; screenshot terang & gelap tiap layar terlihat konsisten; Pengaturan di lanskap menampilkan pratinjau dan opsi berdampingan.
