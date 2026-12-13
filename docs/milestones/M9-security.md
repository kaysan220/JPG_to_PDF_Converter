# M9 — Security Hardening

**Tujuan:** menutup celah privasi dan keamanan yang ditemukan setelah rilis kandidat M7. Satu sesi = satu task.

---

## T9.1 — Draft tidak ikut backup dan transfer perangkat
**Baca:** `DECISIONS.md` D41, `spec/03-android-integration.md` §9 (lokasi `filesDir/draft/photos/`)
**File:** `res/xml/backup_rules.xml`, `res/xml/data_extraction_rules.xml`

Langkah:
1. `backup_rules.xml` (Android 11 ke bawah): `<exclude domain="file" path="draft" />`.
2. `data_extraction_rules.xml` (Android 12 ke atas): exclude yang sama di `cloud-backup` **dan** `device-transfer`. Hapus komentar template.
3. Jangan ubah `allowBackup`, kode Kotlin, atau fitur lain.

**Selesai jika:** `assembleDebug`, `testDebugUnitTest`, dan `lintDebug` sukses; lint tidak melaporkan error baru terkait backup.

## T9.2 — Lepas izin URI permanen
Lepas izin baca URI persisten (`takePersistableUriPermission`) yang sudah tidak dipakai, agar aplikasi tidak menahan akses ke file pengguna lebih lama dari perlu. Detail dirinci saat task dimulai.

## T9.3 — Validasi nama folder dan canonical path
Validasi nama folder ekspor dan pastikan path hasil canonical tetap berada di dalam folder tujuan (cegah `..` / path traversal). Detail dirinci saat task dimulai.

## T9.4 — Batas input gambar
Tetapkan batas dimensi/ukuran gambar masukan agar gambar sangat besar atau berbahaya tidak menghabiskan memori. Detail dirinci saat task dimulai.

## T9.5 — Update Gradle Wrapper
Perbarui Gradle Wrapper ke versi terbaru yang kompatibel dengan AGP proyek. Detail dirinci saat task dimulai.
