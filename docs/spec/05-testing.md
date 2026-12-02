# 05 — Pengujian, Build, Definition of Done

## 1. Perintah
```bash
./gradlew assembleDebug                # wajib di setiap task
./gradlew testDebugUnitTest            # jika task punya unit test
./gradlew connectedDebugAndroidTest    # jika ada emulator/perangkat
./gradlew assembleRelease              # T7.3
```
Build sukses tidak otomatis membuktikan fitur benar. Uji di perangkat tetap diperlukan.

## 2. Unit test (JVM)
| Target | Kasus wajib |
|---|---|
| `CalculatePageLayoutUseCase` | Semua `PaperType`; Kustom; Potret/Lanskap; AUTO dengan gambar potret, lanskap, persegi, campuran untuk 1/2/4; margin preset & kustom; gutter 0 saat NONE; halaman terakhir sebagian; Sesuai Gambar (rasio benar, sisi terpanjang 297 mm + margin, memaksa 1/halaman); mode per gambar memaksa 1/halaman; gambar dengan rotasi 90° memakai dimensi tertukar; konversi mm → pt |
| `fitImage` | CONTAIN & COVER: gambar lebih lebar/lebih tinggi dari sel, rasio sama, posisi di tengah |
| Validasi pengaturan | Area isi < 20 mm ditolak; Kustom di luar 50–1000 mm ditolak |
| `GenerateFileNameUseCase` | Format waktu tetap (Clock disuntik); `_001`; ≥ 1000 → `_0001`; karakter terlarang; nama kosong; `.pdf` tidak digandakan; panjang > 100 dipotong |
| `SortImagesUseCase` | Nama & tanggal naik/turun; nama/tanggal null di akhir; stabil untuk nilai sama |
| `ImageListOps` | Pindah item, hapus, tambah, putar (0→90→180→270→0) |
| ViewModel | Alur state utama dengan repository palsu + `kotlinx-coroutines-test` |

Toleransi perbandingan float: `0.01f`.

## 3. Uji instrumentasi
| Target | Yang diuji |
|---|---|
| `PdfGenerator` | Buat PDF dari gambar contoh di `androidTest/assets`; jumlah halaman benar (dibaca dengan `PdfRenderer`); ukuran halaman sesuai |
| Ukuran per kualitas (T3.5) | Catat ukuran file HIGH/BALANCED/SMALL untuk 10 foto contoh |

## 4. Uji fungsional (manual di perangkat)
| Area | Pengujian |
|---|---|
| Impor | 1 & banyak gambar; JPG/PNG/WebP; galeri & file |
| Kamera | Foto resolusi penuh; batal ambil foto; rotasi layar saat kamera terbuka |
| Validasi | File rusak ditandai, tidak crash |
| Kelola | Tambah, hapus + urungkan, seret, urutkan, putar |
| EXIF | Foto potret kamera tidak miring di thumbnail, pratinjau, dan PDF |
| Layout & margin | Hasil PDF sama dengan pratinjau |
| Orientasi | Potret, Lanskap, Otomatis dengan gambar campuran |
| Fitting | Pas, Penuh |
| Ekspor | Satu PDF, folder, ZIP; nama file benar |
| Kualitas | Bandingkan visual & ukuran tiap preset |
| Simpan & Bagikan | Penyimpanan lokal, Google Drive (jika ada), WhatsApp/email |
| Lifecycle | Rotasi layar di semua layar; pindah aplikasi; "Don't keep activities" |
| Memori | 50 foto ≥ 12 MP, tanpa OOM |
| Batal | Batal di tengah ekspor → tidak ada file setengah jadi |
| Tema | Light, Dark, Dynamic Color (API 31+), fallback (API 26–30) |
| Versi Android | Minimal API 26 (emulator) dan versi terbaru |

## 5. Definition of Done (per task)
- [ ] Sesuai spesifikasi task dan dokumen yang dirujuk.
- [ ] UI memakai XML; tanpa Compose.
- [ ] Business logic tidak di Activity, Fragment, atau Adapter.
- [ ] `domain/` tanpa import Android.
- [ ] Tidak ada duplikasi fungsi.
- [ ] `./gradlew assembleDebug` → `BUILD SUCCESSFUL`.
- [ ] Unit test relevan lulus.
- [ ] Tidak ada regresi fitur sebelumnya.
- [ ] Error handling tersedia.
- [ ] Tidak ada perubahan file tak terkait tanpa alasan.
- [ ] `docs/PROGRESS.md` diperbarui.
