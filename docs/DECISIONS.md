# DECISIONS — Riwayat Keputusan

Dokumen ini mencatat **mengapa** sesuatu diputuskan. AI tidak perlu membacanya di setiap sesi. Baca hanya jika ragu atau ingin mengubah keputusan.

Perubahan terhadap baseline harus ditambahkan di bagian "Perubahan setelah baseline" beserta alasannya.

## Asal dokumen
Baseline v2.0 adalah gabungan `PERENCANAAN.md` (rencana awal) dan `Image_to_PDF_Project_Plan.md` (referensi). Kerangka arsitektur dan proses diambil dari referensi; keputusan fitur diambil dari rencana awal.

## Keputusan baseline
| # | Keputusan | Alasan |
|---|---|---|
| D01 | Nama **JPG to PDF Converter**, package `com.kn.jpgtopdf` | Ditetapkan pemilik proyek |
| D02 | Nama file `JPG to PDF-yyyyMMdd-HHmmss` | Ditetapkan pemilik proyek |
| D03 | Nomor urut 3 digit (`_001`) | Urutan file tetap benar jika gambar > 99 |
| D04 | `PdfDocument` bawaan Android, tanpa library PDF — **diganti D26** | Ditetapkan pemilik proyek; tanpa dependency tambahan |
| D05 | Tanpa database & riwayat ekspor; pengaturan di DataStore | Ditetapkan pemilik proyek |
| D06 | Kontrak repository di `domain/repository` | ViewModel & Use Case bisa diuji dengan repository palsu |
| D07 | 4 repository kecil, bukan 1 repository besar | Single Responsibility |
| D08 | Tanpa `AppNavigator.kt` | Navigation Component sudah cukup |
| D09 | `core/` hanya berisi `DispatcherProvider` | Menghindari folder kosong |
| D10 | Pratinjau memakai `PdfRenderer` dari engine yang sama dengan ekspor | Pratinjau pasti sama dengan hasil; logika gambar tidak ditulis dua kali |
| D11 | Ukuran file asli ditampilkan setelah PDF dibuat di cache, tanpa rumus estimasi | Lebih akurat |
| D12 | Tanpa mode Stretch | Mengubah rasio gambar; tidak cocok untuk dokumen |
| D13 | Custom grid ditunda | Preset 1/2/4 cukup untuk versi pertama |
| D14 | F4 = 215 × 330 mm | Ukuran F4/Folio yang umum di Indonesia |
| D15 | Sesuai Gambar: sisi terpanjang 297 mm | Ukuran dari piksel menghasilkan halaman > 1 m untuk foto besar |
| D16 | Kualitas lewat DPI maksimum (300/150/96) — **direvisi D26** (DPI + kualitas JPEG) | `PdfDocument` tidak menyediakan pengaturan kompresi |
| D17 | Impor dari galeri **dan** file manager | Sebagian gambar tidak muncul di Photo Picker |
| D18 | Putar 90°, urutkan otomatis, Bagikan, ZIP, ingat pengaturan | Sering dipakai, bukan edit foto |
| D19 | DI manual (`AppContainer`), tanpa Hilt | Lebih sederhana, lebih sedikit sumber error build |
| D20 | Engine PDF (M3) sebelum layar Pengaturan (M4) | Pratinjau di Pengaturan butuh engine |
| D21 | Dokumen dipecah per topik & per milestone, 1 sesi = 1 task | AI cukup membaca bagian yang relevan; risiko bug per perubahan lebih kecil |

## Perubahan setelah baseline
| Tanggal | Perubahan | Alasan |
|---|---|---|
| 2026-12-02 | **D22** — Kotlin Gradle Plugin (KGP) dinaikkan ke 2.4.21 lewat `buildscript` classpath di `build.gradle.kts` root (T0.1) | Kotlin bawaan AGP 9.5.3 (KGP 2.2.10) tidak bisa membaca library yang dikompilasi dengan Kotlin 2.4 (kotlin-stdlib 2.4.x dari AndroidX/Coil terbaru), sehingga kompilasi Kotlin gagal |
| 2026-12-02 | **D23** — Kontrak `domain/repository/TempFileRepository` (berbasis URI String), diimplementasikan oleh `data/storage/TempFileManager` (T1.5; dipilih pengguna) | `SessionViewModel` perlu membuat/mengecek/menghapus file kamera tanpa meng-import `data/` dan tetap bisa diuji dengan repository palsu (D06); `TempFileManager` butuh `Context` sehingga tidak bisa dipakai langsung di unit test |
| 2026-12-04 | **D24** — Orientasi AUTO (2/4 per halaman): "mayoritas" = jumlah gambar lanskap dibandingkan jumlah potret di halaman itu; gambar persegi netral (T3.2; dipilih pengguna) | Spec 02 §3 tidak menjelaskan peran gambar persegi. Contoh: 4/hal 2 lanskap + 1 persegi + 1 potret → lanskap; 2/hal 1 potret + 1 persegi → halaman lanskap |
| 2026-12-04 | **D25** — Ukuran Kustom dinormalisasi: halaman potret = sisi pendek sebagai lebar, lanskap = sisi panjang sebagai lebar, apa pun urutan input (T3.2; dipilih pengguna) | Spec 02 §2 "diisi dalam bentuk potret" tidak menjelaskan input lebar > tinggi; normalisasi membuat Potret/Lanskap/AUTO selalu konsisten dengan bentuk halaman |
| 2026-12-05 | **D26** — **Mengganti D04** (dan merevisi D16): PDF ditulis oleh penulis PDF minimal buatan sendiri di `data/pdf/` yang menyimpan setiap gambar sebagai JPEG (`DCTDecode`, `Bitmap.compress(JPEG, q)`), tanpa dependency baru. Kualitas = DPI maksimum + kualitas JPEG (usulan awal HIGH 300/q90, BALANCED 150/q85, SMALL 96/q75; diverifikasi di T3.6). Pratinjau tetap dibaca dengan `PdfRenderer` (D10 tetap berlaku) (T3.6; dipilih pengguna, opsi 2 dari Usulan T3.5) | Hasil T3.5: `PdfDocument` menyimpan bitmap tanpa kompresi lossy, sehingga 10 foto 8–16 MP (sumber 20,19 MB) menjadi 128,08 / 39,36 / 17,03 MB untuk HIGH/BALANCED/SMALL — SMALL pun ≈ ukuran semua JPEG sumber, HIGH 6× lebih besar. Menurunkan DPI saja tidak cukup (ukuran ∝ DPI²; 72 DPI masih ± 9,6 MB dengan kualitas cetak buruk). Library pihak ketiga ditolak agar tetap tanpa dependency (aturan 7) |
