# M0 — Inisialisasi Project

**Tujuan:** project kosong yang bisa di-build, punya tema, navigasi 4 layar, dan wadah dependency injection.
**Selesai jika:** aplikasi terbuka dan bisa pindah dari layar 1 ke 4 dan kembali.

---

## T0.1 — Project & Gradle
**Baca:** `spec/00-overview.md` §2, §4, §5
**File:** `settings.gradle.kts`, `build.gradle.kts`, `app/build.gradle.kts`, `gradle/libs.versions.toml`, `gradle.properties`, `AndroidManifest.xml`, `.gitignore`

Langkah:
1. Buat project Android "Empty Views Activity" (bukan Compose), nama `JpgToPdf`, package `com.kn.jpgtopdf`, Kotlin DSL.
2. `minSdk = 26`, `compileSdk`/`targetSdk` = stabil terbaru, `jvmTarget` 17.
3. Aktifkan `viewBinding = true`. Pastikan `compose` **tidak** aktif dan tidak ada dependency Compose.
4. Masukkan **semua** dependency dari `spec/00-overview.md` §5 ke version catalog dan `app/build.gradle.kts`, supaya task berikutnya tidak perlu mengubah Gradle.
5. Hapus file contoh yang tidak dipakai (mis. layout/ikon Compose jika ada).

**Selesai jika:**
- `./gradlew assembleDebug` sukses.
- Versi AGP, Kotlin, Gradle, compileSdk dicatat di `PROGRESS.md`.

---

## T0.2 — Tema Material 3 & strings
**Baca:** `spec/04-ui.md` §1, §4
**File:** `res/values/{colors,themes,strings,dimens}.xml`, `res/values-night/{colors,themes}.xml`, `JpgToPdfApp.kt`, `AndroidManifest.xml`

Langkah:
1. Tema `Theme.JpgToPdf` turunan `Theme.Material3.DayNight.NoActionBar`, palet light & dark.
2. Buat `JpgToPdfApp : Application`, panggil `DynamicColors.applyToActivitiesIfAvailable(this)`. Daftarkan di manifest.
3. `strings.xml`: `app_name` = "JPG to PDF Converter" + judul 4 layar.

**Selesai jika:** build sukses; aplikasi tampil benar di mode terang & gelap.

---

## T0.3 — Navigasi & 4 Fragment kosong
**Baca:** `spec/04-ui.md` §2, `spec/01-architecture.md` §2
**File:** `MainActivity.kt`, `activity_main.xml`, `res/navigation/nav_graph.xml`, `ui/home/HomeFragment.kt`, `ui/manage/ManageFragment.kt`, `ui/settings/SettingsFragment.kt`, `ui/export/ExportFragment.kt`, 4 layout fragment

Langkah:
1. `MainActivity` dengan `MaterialToolbar` + `NavHostFragment`, toolbar terhubung ke NavController (tombol kembali).
2. 4 Fragment kosong memakai ViewBinding (binding di-null-kan di `onDestroyView`).
3. Sementara: tiap Fragment punya tombol "Lanjut" untuk berpindah (akan diganti di milestone berikutnya).

**Selesai jika:** build sukses; navigasi maju-mundur jalan; rotasi layar tidak crash.

---

## T0.4 — Application, AppContainer, ViewModelFactory
**Baca:** `spec/01-architecture.md` §1, §2
**File:** `di/AppContainer.kt`, `di/ViewModelFactory.kt`, `core/DispatcherProvider.kt`, `JpgToPdfApp.kt`

Langkah:
1. `DispatcherProvider` (interface + implementasi default: main, io, default).
2. `AppContainer(context: Context)` yang memegang `applicationContext` dan `DispatcherProvider`. Masih kosong; repository ditambahkan di task berikutnya.
3. `JpgToPdfApp` membuat `AppContainer` (lazy).
4. `ViewModelFactory` berbasis `CreationExtras` agar bisa membuat ViewModel dengan `SavedStateHandle` dan dependency dari `AppContainer`.

**Selesai jika:** build sukses; tidak ada perubahan perilaku aplikasi.
