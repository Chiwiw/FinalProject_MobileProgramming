# AGENTS.md — ANTRIAN-LIVE

## 1. Konteks proyek
Final project mata kuliah Pemrograman Mobile (Android).
**Judul resmi:** *ANTRIAN-LIVE: Aplikasi Estimasi dan Prediksi Keramaian Tempat Umum Berbasis AI dengan Data Crowdsourced dari Sensor GPS, Accelerometer, Mikrofon, dan Proximity*

Kriteria dosen:
1. Memakai Maps/GPS + minimal 3 sensor lain (sesuai template PPT dosen). Di sini: **GPS + Accelerometer, Mikrofon (level dB), Proximity**.
2. Mengimplementasikan sebanyak mungkin materi kuliah (lihat `docs/06-course-coverage.md`).
3. Fitur AI sangat dianjurkan sebagai nilai tambah.
4. Dipresentasikan memakai **template PPT dosen** (deck `ANTRIAN-LIVE - Presentasi.pptx`, skrip `docs/07-skrip-presentasi.md`).
5. Ide tidak boleh sama dengan ide mahasiswa lain. Jangan menambah fitur yang membuatnya mirip: pelaporan foto, marketplace, tracking lari, itinerary wisata, navigasi/rute, AR.

Urutan prioritas penilaian: (1) demo stabil, (2) **fitur AI yang nyata dan bisa dijelaskan** (model dilatih sendiri + Gemini), (3) GPS + 3 sensor benar-benar bekerja, (4) hasil akhir aplikasi / UI rapi dan konsisten, (5) cakupan materi, (6) slide.
Tenggat < 1 minggu: M0–M6 wajib, M7 opsional (lihat `docs/02-milestones.md`).

## 2. Tech stack (jangan ganti tanpa alasan kuat)
- Kotlin 2.0, Jetpack Compose + Material 3, Navigation Compose, ViewModel + StateFlow
- Peta: OpenStreetMap via osmdroid (`TileSourceFactory.MAPNIK`, gratis tanpa API key); lokasi: Fused Location Provider
- Manual DI lewat `AppContainer` (tanpa Hilt, supaya sederhana)
- AI: model kecil dilatih di Python (`ml/`), diekspor ke JSON di `assets/`, inferensi Kotlin murni (M2–M3); Gemini API untuk asisten (M4)
- Backend (opsional, M7): Firebase Auth + Firestore
- minSdk 26, target/compile 35
- **Asumsi:** materi kuliah memakai Android native Kotlin. Jika ternyata kuliah memakai XML/Views atau Flutter, TANYA user sebelum migrasi. Jangan migrasi sendiri.

## 3. Perintah
```
./gradlew assembleDebug        # build (jika gradlew belum ada: buka di Android Studio, atau jalankan `gradle wrapper`)
./gradlew installDebug         # pasang ke perangkat/emulator
./gradlew lint                 # lint
```
Setup awal: tidak perlu API key untuk peta. Mulai M4, isi `GEMINI_API_KEY` di `local.properties` (lihat `local.properties.example`).

## 4. Struktur kode (`app/src/main/java/com/antrianlive/app/`)
```
AntrianLiveApp.kt, MainActivity.kt   entry + AppContainer (DI manual)
domain/    model murni Kotlin (Place, CrowdLevel, CrowdSample, CrowdScoring). Tanpa import Android/Compose
data/      PlaceRepository (interface), FakePlaceRepository, SeedData  -> M7: FirestorePlaceRepository
sensor/    LocationTracker (GPS), MotionActivityDetector (accelerometer), NoiseLevelMeter (mikrofon). Semua Flow
ai/        CrowdClassifier + filter anomali (M2), CrowdForecaster (M3), AssistantClient/GeminiAssistant (M4)
ml/        (root repo) script Python pelatihan model + dataset CSV
ui/theme/      Color, Type, Theme  (SATU-SATUNYA tempat token desain)
ui/components/ komponen reusable (PlaceCard, CrowdBadge, CrowdGauge, ForecastChart, SensorTile, ...)
ui/screens/    layar penuh, stateless: menerima state + callback
ui/viewmodel/  ViewModel + AppViewModelProvider
ui/navigation/ AppNav.kt (bottom nav + NavHost)
```
Aliran data: `sensor/*` (Flow) -> `ContributeViewModel` -> `CrowdSample` -> `PlaceRepository` -> `StateFlow<List<Place>>` -> UI.

## 5. Cara kerja (WAJIB)
- Kerjakan **satu milestone per sesi** sesuai `docs/02-milestones.md`. Jangan loncat.
- Awali tiap milestone dengan rencana singkat (file yang akan diubah), lalu kerjakan.
- Akhiri dengan: build hijau, centang checklist milestone di `docs/02-milestones.md`, ringkasan 5 baris, lalu **berhenti dan tunggu konfirmasi user** sebelum milestone berikutnya.
- Satu milestone = satu git commit (atau lebih) dengan pesan `M<n>: <ringkasan>`.
- Build tidak boleh rusak di akhir langkah. Jika gagal, perbaiki dulu sebelum lanjut.
- Jika ada keputusan yang mengubah scope/arsitektur, atau kebutuhan ambigu: tanya user (maks 3 pertanyaan). Jangan mengarang.
- Kode di scaffold belum pernah dikompilasi. Pada M0 perbaiki error build apa pun yang muncul, itu normal.
- Jangan menambah dependency tanpa alasan. Sebutkan alasannya di ringkasan milestone.

## 6. Aturan UI (hasil akhir harus rapi; AI harus terlihat di UI)
Baca `docs/03-ui-design-spec.md` sebelum menyentuh `ui/`.
- Warna hanya dari `MaterialTheme.colorScheme` atau `CrowdLevel.color()`. **Dilarang** hardcode `Color(0x...)` di luar `ui/theme/`.
- Spacing kelipatan 4dp (utamakan 8/12/16/24). Sudut membulat dari `MaterialTheme.shapes`.
- Teks hanya dari `MaterialTheme.typography`. Tidak ada `fontSize` acak (kecuali label chart).
- Screen stateless: menerima data + lambda. Logika di ViewModel.
- Setiap layar punya state **Loading, Empty, Error** (bukan cuma kondisi sukses).
- Dukung **light dan dark mode**. Cek keduanya di tiap perubahan UI.
- Touch target >= 48dp, semua ikon bermakna punya `contentDescription`, kontras teks cukup.
- Komponen reusable punya `@Preview` (light + dark).
- Bahasa UI: **Bahasa Indonesia**, singkat, ramah, tidak kaku.
- Animasi seperlunya (gauge, transisi, titik live). Jangan berlebihan dan jangan menghambat performa.

## 7. Privasi dan keamanan
- Mikrofon: HANYA hitung level dB. Dilarang menyimpan, menulis ke disk, atau mengirim audio. Pertahankan komentar privasi di `NoiseLevelMeter`.
- Lokasi yang dikirim ke server harus anonim (ID pengguna di-hash, tanpa nama). Hanya diambil saat toggle "Bagikan kondisi sekitar" aktif.
- Jangan commit API key atau `google-services.json`. Kunci dibaca dari `local.properties`.
- Peta OSM: pertahankan User-Agent osmdroid (`AntrianLiveApp`) dan teks atribusi "© OpenStreetMap contributors".
- Minta izin runtime hanya saat dibutuhkan, dan tangani kondisi izin ditolak dengan UI yang jelas.

## 8. Larangan
- Jangan ganti `applicationId`/package `com.antrianlive.app`.
- Jangan menaruh logika bisnis di composable.
- Jangan membuat fitur yang tidak ada di `docs/01-product-brief.md` tanpa persetujuan user.
- Jangan mengubah dokumen di `docs/` kecuali mencentang milestone atau atas permintaan user.

## 9. Definition of Done (per milestone)
1. `./gradlew assembleDebug` sukses tanpa error.
2. Berjalan di perangkat/emulator tanpa crash pada alur yang disentuh.
3. Memenuhi *acceptance criteria* milestone.
4. Tidak melanggar aturan UI (bagian 6) dan privasi (bagian 7).
5. Checklist milestone dicentang dan ringkasan dilaporkan ke user.

## 10. Dokumen lain
`docs/01-product-brief.md` · `02-milestones.md` · `03-ui-design-spec.md` · `04-architecture-and-data.md` · `05-presentasi-5-slide.md` · `06-course-coverage.md`
