# AGENTS.md — Panduan Kerja AI untuk JPG to PDF Converter

File ini **selalu dibaca pertama** di setiap sesi. Isinya sengaja singkat. Detail ada di `docs/` dan hanya dibaca jika task memintanya.

## Identitas
- Aplikasi: **JPG to PDF Converter**, Android native
- Package & Application ID: `com.kn.jpgtopdf`
- Kotlin + XML (ViewBinding), MVVM + Domain Layer, minSdk 26
- Bahasa UI: Indonesia (di `strings.xml`). Bahasa kode: English.

## Aturan wajib
1. Kotlin sebagai bahasa utama. Java hanya jika benar-benar diperlukan, tanpa duplikasi fungsi dengan Kotlin.
2. Seluruh layout UI memakai XML. **Dilarang** memakai Jetpack Compose.
3. MVVM. Pisahkan UI, business logic, penyimpanan lokal, dan repository (lihat `docs/spec/01-architecture.md`).
4. Paket `domain/` tidak boleh meng-import apa pun dari Android.
5. Business logic tidak boleh berada di Activity, Fragment, atau Adapter.
6. Jangan mengubah file yang tidak berkaitan dengan task tanpa alasan teknis. Jika terpaksa, sebutkan alasannya di laporan.
7. Jangan menambah dependency di luar daftar `docs/spec/00-overview.md` tanpa persetujuan.
8. Jangan menambah fitur di luar task. Ide baru dicatat di bagian "Usulan" `docs/PROGRESS.md`, bukan langsung dikerjakan.
9. Jika spesifikasi tidak jelas atau bertentangan: **berhenti dan tanya**. Jangan menebak.

## Alur kerja per sesi
**Satu sesi = satu task.** Jangan mengerjakan beberapa task sekaligus.

1. Baca `docs/PROGRESS.md` untuk mengetahui task berikutnya (atau task yang diminta pengguna).
2. Buka file milestone task itu di `docs/milestones/`.
3. Baca **hanya** dokumen dan bagian yang disebut di baris "Baca" task tersebut.
4. Kerjakan hanya file yang disebut di baris "File". File lain hanya dibaca jika perlu.
5. Jalankan build:
   ```bash
   ./gradlew assembleDebug
   ```
   Jika task punya unit test, jalankan juga:
   ```bash
   ./gradlew testDebugUnitTest
   ```
6. Perbaiki **semua** error sampai build sukses. Jangan menyatakan berhasil sebelum ada output `BUILD SUCCESSFUL`.
7. Periksa setiap poin "Selesai jika" pada task.
8. Perbarui `docs/PROGRESS.md`: status task, hasil build/test, file yang diubah, catatan.
9. Laporkan ke pengguna, lalu **berhenti**. Jangan lanjut ke task berikutnya tanpa diminta.

## Peta dokumen
| File | Isi | Kapan dibaca |
|---|---|---|
| `docs/PROGRESS.md` | Status semua task | Setiap sesi |
| `docs/DECISIONS.md` | Riwayat keputusan & alasannya | Jika ragu mengapa sesuatu diputuskan |
| `docs/spec/00-overview.md` | Ringkasan, ruang lingkup, teknologi, dependency | M0, atau saat menambah dependency |
| `docs/spec/01-architecture.md` | Lapisan, struktur folder, model data | Saat membuat class baru |
| `docs/spec/02-pdf-spec.md` | Aturan halaman, layout, margin, kualitas, nama file | M3–M5 |
| `docs/spec/03-android-integration.md` | Picker, kamera, engine, pratinjau, simpan, state, file sementara | Sesuai rujukan task |
| `docs/spec/04-ui.md` | Isi tiap layar, tema, state UI | Saat membuat layout |
| `docs/spec/05-testing.md` | Unit test, uji fungsional, Definition of Done | Saat menulis test, M7 |
| `docs/milestones/M0–M7` | Daftar task per milestone | Sesuai task |
