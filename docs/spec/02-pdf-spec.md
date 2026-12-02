# 02 — Spesifikasi PDF

Semua aturan di sini adalah **logika domain** dan wajib diuji dengan unit test.

## 1. Satuan
- Semua perhitungan layout memakai **point** (1/72 inci).
- `point = mm / 25.4 * 72`
- Pembulatan hanya dilakukan di `PdfGenerator` saat membuat `PageInfo` (lebar/tinggi halaman harus `Int`).

## 2. Ukuran halaman
Dimensi potret. Lanskap menukar lebar dan tinggi.

| Preset | Lebar | Tinggi |
|---|---|---|
| A3 | 297 mm | 420 mm |
| A4 (default) | 210 mm | 297 mm |
| A5 | 148 mm | 210 mm |
| F4 | 215 mm | 330 mm |
| Letter | 215,9 mm | 279,4 mm |
| Legal | 215,9 mm | 355,6 mm |
| Kustom | 50–1000 mm | 50–1000 mm |
| Sesuai Gambar | dinamis | dinamis |

Kustom diisi dalam bentuk potret; orientasi tetap berlaku.

### Sesuai Gambar
- Satu gambar per halaman; rasio halaman = rasio gambar **setelah rotasi** (`orientedWidth / orientedHeight`).
- Sisi terpanjang **area gambar** = 297 mm. Halaman = area gambar + margin.
- Layout dipaksa 1/halaman, orientasi diabaikan (mengikuti gambar).

## 3. Orientasi
- **PORTRAIT / LANDSCAPE**: berlaku untuk semua halaman.
- **AUTO**, per halaman, berdasarkan gambar yang ada di halaman itu:
  - Gambar dianggap lanskap jika `orientedWidth > orientedHeight`, potret jika lebih kecil, persegi jika sama.
  - **1/halaman:** lanskap → halaman lanskap; potret & persegi → potret.
  - **2/halaman:** mayoritas lanskap → halaman **potret** (gambar disusun atas-bawah); mayoritas potret → halaman **lanskap** (kiri-kanan); seimbang/persegi → potret.
  - **4/halaman:** mayoritas lanskap → lanskap; selain itu potret.

## 4. Layout

| Preset | Halaman potret | Halaman lanskap |
|---|---|---|
| 1 | 1 × 1 | 1 × 1 |
| 2 | 2 baris × 1 kolom | 1 baris × 2 kolom |
| 4 | 2 × 2 | 2 × 2 |

- Area isi = halaman − margin.
- Gutter (jarak antar sel) = **5 mm**; **0** jika margin preset NONE.
- Sel dibagi rata setelah gutter dikurangi.
- Gambar dibagi ke halaman berurutan: halaman 1 berisi gambar 1..n, dst. Halaman terakhir boleh terisi sebagian; sel kosong dibiarkan.
- Mode ekspor per gambar: layout dipaksa 1/halaman.

## 5. Margin
| Preset | Nilai |
|---|---|
| NONE | 0 mm |
| NARROW | 5 mm |
| NORMAL (default) | 10 mm |
| WIDE | 20 mm |
| CUSTOM | atas, bawah, kiri, kanan 0–50 mm |

Validasi: lebar dan tinggi area isi ≥ 20 mm. Jika tidak, pengaturan ditolak dan UI menampilkan pesan.

## 6. Penyesuaian gambar dalam sel
| Mode | Perilaku |
|---|---|
| CONTAIN (default) | Skala = `min(selW/imgW, selH/imgH)`. Seluruh gambar terlihat, di tengah sel |
| COVER | Skala = `max(selW/imgW, selH/imgH)`. Sel terisi penuh, di tengah, bagian luar sel di-clip |

`imgW`/`imgH` adalah dimensi **setelah rotasi**. Hasil berupa `RectPt` tujuan gambar; untuk COVER, `PdfGenerator` wajib `clipRect` ke sel.

## 7. Kualitas
`PdfDocument` tidak punya pengaturan kompresi, jadi kualitas = **resolusi efektif maksimum** gambar terhadap ukuran tampilnya di halaman.

| Preset | DPI maksimum |
|---|---|
| HIGH | 300 |
| BALANCED (default) | 150 |
| SMALL | 96 |
| Pratinjau (internal) | 72 |

Perhitungan piksel target: `targetPx = ukuranTujuanPt / 72 * maxDpi`.
- Hanya memperkecil, **tidak pernah** memperbesar.
- File sumber tidak pernah diubah.
- Nilai DPI diverifikasi di T3.5; perubahan dicatat di `DECISIONS.md`.

## 8. Nama file
Nama dasar: `JPG to PDF-<yyyyMMdd>-<HHmmss>`, memakai waktu saat **Buat PDF** ditekan, format 24 jam, zona waktu perangkat.

| Mode | Hasil |
|---|---|
| SINGLE_PDF | `JPG to PDF-20261201-191034.pdf` |
| SEPARATE_TO_FOLDER | `JPG to PDF-20261201-191034_001.pdf`, `_002.pdf`, … |
| SEPARATE_TO_ZIP | `JPG to PDF-20261201-191034.zip` berisi file `_001.pdf`, … |

Aturan:
- Nama dasar boleh diubah pengguna; ekstensi ditambahkan otomatis (jika pengguna mengetik `.pdf`, tidak digandakan).
- Hapus karakter `/ \ : * ? " < > |` dan karakter kontrol; trim spasi.
- Nama kosong setelah dibersihkan → kembali ke nama otomatis.
- Panjang maksimum nama dasar 100 karakter.
- Nomor urut minimal 3 digit; melebar otomatis jika ≥ 1000 gambar (`_0001`).
- Konflik nama di lokasi tujuan diserahkan ke document provider.
- Untuk testabilitas, waktu disuntikkan (parameter `Clock`/`LocalDateTime`), bukan dibaca langsung di dalam fungsi.
