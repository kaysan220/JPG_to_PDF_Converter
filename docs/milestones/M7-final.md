# M7 — Pengujian Akhir & Release

**Tujuan:** release candidate yang sudah diuji di perangkat nyata.

---

## T7.1 — Uji fungsional lengkap (checklist perangkat nyata)
**Baca:** `spec/05-testing.md` §4
**File:** tidak ada (kecuali perbaikan bug yang ditemukan)

Langkah:
1. Centang setiap baris di bawah saat diuji di HP asli. Catat hasilnya di `PROGRESS.md`.
2. Setiap bug dicatat sebagai task perbaikan terpisah (`T7.1-fixN`) lalu dikerjakan satu per satu, masing-masing dengan build.
3. Item yang hanya bisa diuji di perangkat tertentu (API 26–28, HP tanpa kamera) boleh ditandai **dilewati** dengan alasan, bukan dianggap lulus.

**Selesai jika:** semua baris lulus atau bug-nya tercatat dan diperbaiki.

### A. Ekspor ke Documents (T8.11–T8.13)
- [ ] **Mode satu PDF:** Buat PDF → file `<nama>.pdf` di `Documents/JPG to PDF`, Snackbar berisi path, bisa dibuka di aplikasi Files.
- [ ] **Mode satu PDF — nama bentrok:** Buat PDF dua kali dengan nama sama → file kedua diberi `(2)`, file pertama tidak tertimpa.
- [ ] **Mode ZIP:** Buat PDF → `<nama>.zip` di `Documents/JPG to PDF`, bisa dibuka di Files; nama bentrok mendapat `(2)`.
- [ ] **Mode folder:** subfolder `Documents/JPG to PDF/<nama>/` berisi `_001.pdf …`; nama folder bentrok mendapat akhiran.
- [ ] **Mode folder — kualitas diganti + Buat PDF:** dialog **Hapus file sebelumnya?** → **Ya** menghapus seluruh folder lama; **Tidak** menyisakan dua folder.
- [ ] **Mode ZIP — kualitas diganti + Buat PDF:** dialog **Hapus file sebelumnya?** → **Ya** menghapus ZIP lama di Files; **Tidak** menyisakan dua ZIP.
- [ ] **Dialog Hapus file sebelumnya?** tetap terbuka saat rotasi layar dan setelah proses dimatikan (`am kill` / tutup dari Recents lalu buka lagi).
- [ ] **Penyimpanan penuh (jika bisa disimulasikan):** pesan error jelas; tidak ada file parsial tertinggal.
- [ ] **API 26–28** (HP Android 8–9 atau AVD API 28): Buat PDF pertama kali → izin `WRITE_EXTERNAL_STORAGE` diminta.
- [ ] **API 26–28 — izin ditolak:** muncul pesan, tidak ada file dibuat.
- [ ] **API 26–28 — izin diterima:** file tertulis dan muncul di Files (mode satu PDF, ZIP, dan folder).
- [ ] **Buka lokasi file — mode ZIP:** membuka `Documents/JPG to PDF` (tempat ZIP berada).
- [ ] **Buka lokasi file — mode folder:** membuka subfolder hasil.
- [ ] **Buka lokasi file — pengelola file selain bawaan** (mis. aplikasi Files pihak ketiga) membuka folder yang benar.
- [ ] **Buka lokasi file — tanpa aplikasi yang bisa membuka folder:** Snackbar berisi path, tidak crash.

### B. Bagikan (T5.5)
- [ ] **WhatsApp:** Bagikan satu PDF, folder (banyak PDF), dan ZIP → file terkirim/terlampir dengan benar.
- [ ] **Google Drive:** Bagikan satu PDF, folder, dan ZIP → file terunggah dan nama benar.

### C. Crop (T8.8a–T8.8c)
- [ ] **Foto EXIF 6:** bingkai crop tepat di atas foto; hasil benar di thumbnail Kelola (grid & list), penampil, pratinjau Pengaturan, dan PDF (orientasi & proporsi).
- [ ] **Foto EXIF 8:** sama seperti EXIF 6.
- [ ] **Foto 12 MP:** crop berhasil, tanpa OOM, hasil di semua tampilan di atas benar.
- [ ] **Crop + rotasi (90/180/270):** bingkai terpetakan benar setelah diputar.
- [ ] **Thumbnail mode List** menampilkan foto yang sudah di-crop.
- [ ] **53 foto:** Kelola tetap responsif; crop dan rotasi pada beberapa foto tidak mengubah foto lain.
- [ ] **Foto tak valid:** tombol crop memunculkan Snackbar, tidak crash.
- [ ] **Tombol Up saat mode crop:** keluar dari crop sebagai Batal (crop lama tetap).
- [ ] **Kedipan crop:** setelah Terapkan / Batal, foto tidak berkedip atau tampil utuh lama (sebelum diuji secara visual).

### D. Editor & penampil (T8.4, T8.8b, T8.8d)
- [ ] **Process death di editor** (Home → kill → buka lagi): editor kembali di foto yang sama dengan rotasi tetap.
- [ ] **Hapus foto terakhir dari editor:** kembali ke Kelola dengan jumlah benar.
- [ ] **Process death di halaman Tambah foto:** kembali ke foto terakhir (bukan halaman tambah).
- [ ] **Tambah foto — Galeri:** pilih foto nyata dari Galeri → masuk ke akhir daftar, editor pindah ke foto baru.
- [ ] **Tambah foto — File:** pilih foto nyata dari picker File → masuk ke akhir daftar.
- [ ] **Tambah foto — Kamera:** jepret → masuk ke akhir daftar (lihat juga bagian E).
- [ ] **Penampil (T8.4):** geser, hapus di posisi pertama/tengah/terakhir/satu-satunya, Urungkan, rotasi layar, dan process death.

### E. Kamera beruntun (T8.5)
- [ ] **Beruntun di HP asli:** ≥ 5 jepretan berturut-turut → penanda 1…5, kamera tetap terbuka, urutan benar.
- [ ] **Orientasi:** foto tidak salah putar saat HP benar-benar diputar (EXIF), tanpa putar manual.
- [ ] **Izin ditolak sekali:** Snackbar "Izin kamera ditolak…".
- [ ] **Izin ditolak + "jangan tanya lagi":** Snackbar + tombol **Pengaturan** membuka pengaturan aplikasi (tombol belum pernah diketuk).
- [ ] **Process death di tengah kamera beruntun:** foto yang sudah diambil tetap ada setelah dibuka lagi.
- [ ] **Process death saat foto kamera tertunda** (`KEY_PENDING_CAMERA_URI`, dari T6.2): foto tidak hilang.
- [ ] **Perangkat tanpa kamera** (jika tersedia): pesan, tidak crash.

### F. Draft & dialog tinggalkan proyek (T8.1, T8.2)
- [ ] **Simpan draft → kill → buka lagi:** tombol "Draft (n foto)" muncul dengan jumlah benar; ketuk → Kelola berisi foto yang sama.
- [ ] **Process death saat Kelola terbuka dari draft:** Kelola tetap benar setelah dibuka lagi.
- [ ] **Foto kamera dalam draft:** tetap ada setelah proses dimatikan dan setelah cache dibersihkan.
- [ ] **Dialog Tinggalkan dan buang proyek? — rotasi:** dialog tetap terbuka saat potret ↔ lanskap (dicoba 3 kali; pada uji sebelumnya dialog sekali tidak muncul — perlu dipastikan tidak terulang).
- [ ] **Dialog Tinggalkan — process death:** dialog terbuka lagi setelah proses dimatikan saat dialog tampil.
- [ ] **Dialog Tinggalkan — tiga pilihan:** Ya (hapus) mengosongkan sesi tanpa menghapus draft; Tidak tetap di Kelola; Simpan draft kembali ke Beranda.

### G. Kelola & Pengaturan (T8.3, T8.6, T8.7, T8.9)
- [ ] **Putar di editor → thumbnail Kelola** (grid & list) dan PDF ikut terputar (tanpa ikon putar di daftar).
- [ ] **Mode List (T8.3):** 53 gambar, seret untuk mengubah urutan, hapus, dan penanda tidak valid berfungsi; rotasi layar mempertahankan posisi scroll.
- [ ] **Grid ↔ List bolak-balik:** posisi scroll tidak hilang.
- [ ] **Pengaturan — teks "Klik foto untuk pratinjau dan edit lanjutan":** terlihat di potret, lanskap, mode gelap; tidak menutupi tombol; tidak tampil saat pratinjau kosong/error.
- [ ] **Keyboard terbuka** (field margin Kustom): teks hint tidak menutupi kontrol.
- [ ] **Pengaturan lama (Lanskap + 4 per halaman, tersimpan di perangkat):** berubah ke 1 per halaman tanpa crash; pratinjau benar.

### H. Tampilan, tema & locale (T6.3, T8.10)
- [ ] **Palet statis API 26–30** (tanpa Dynamic Color), mode terang: Beranda, Kelola, Pengaturan, Ekspor terbaca.
- [ ] **Palet statis API 26–30**, mode gelap: Beranda, Kelola, Pengaturan, Ekspor terbaca; halaman pratinjau tetap tampil putih.
- [ ] **Label "Ekspor"** (T8.10): terbaca di terang & gelap.
- [ ] **Locale lain** (jika tersedia): aplikasi tidak crash di layar Ekspor dan Kelola.

### I. Gagal simpan (T5.3, T5.4)
- [ ] **Izin penyimpanan / penyedia dicabut saat menyimpan:** pesan gagal muncul, tidak ada file setengah jadi.
- [ ] **Simpan folder ke penyedia cloud (Drive):** semua file tersimpan dan nama benar.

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

---

## T7.4 — Dokumentasi
**Baca:** `spec/00-overview.md`, `spec/01-architecture.md`, `DECISIONS.md`
**File:** `README.md` (root), `docs/ARCHITECTURE.md`, `docs/USER_GUIDE.md`

Langkah:
1. `README.md`: deskripsi, fitur, cara build, struktur proyek.
2. `docs/ARCHITECTURE.md`: lapisan, alur data, ringkasan keputusan penting dari `DECISIONS.md`.
3. `docs/USER_GUIDE.md`: panduan pengguna singkat (bahasa Indonesia, sesuai teks UI).
4. Tidak ada perubahan kode.

**Selesai jika:** ketiga dokumen ada, isinya sesuai kode & spesifikasi terkini, dan build tetap sukses.
