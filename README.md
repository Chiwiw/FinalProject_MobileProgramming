# ANTRIAN-LIVE

**Aplikasi Estimasi dan Prediksi Keramaian Tempat Umum Berbasis AI dengan Data Crowdsourced dari Sensor GPS, Accelerometer, Mikrofon, dan Proximity.** Final project mata kuliah Pemrograman Mobile.

Cek keramaian kantin, perpustakaan, lobi, dan parkiran kampus sebelum berangkat. Pengguna yang sedang berada di lokasi menyumbang kondisi sekitar lewat sensor HP, lalu AI mengubahnya menjadi skor keramaian, prediksi per jam, dan jawaban asisten.

## Fitur

- **Peta keramaian live** (OpenStreetMap): marker hijau/kuning/merah, carousel tempat, kamera mengikuti tempat terpilih.
- **Kontribusi dari GPS + 3 sensor**: GPS (geofence tempat), accelerometer (diam / mengantre / berjalan), mikrofon (**hanya level dB**, audio tidak direkam), proximity (HP di saku/tas: data teredam ditolak filter AI).
- **AI 1 · Klasifikasi keramaian**: regresi logistik yang dilatih sendiri (akurasi 87% vs aturan manual 75%), plus filter anomali yang menolak data janggal beserta alasannya.
- **AI 2 · Prediksi per jam**: Random Forest yang dilatih sendiri dan dikoreksi skor terkini (meleset ±5,9 poin vs ±10,6 untuk rata-rata per jam). Menampilkan "waktu terbaik berkunjung" dengan memperhatikan jam buka.
- **AI 3 · Asisten Gemini**: menjawab pertanyaan dalam bahasa sehari-hari, hanya dari data kedua model di atas. Kalau offline atau tanpa API key, asisten otomatis beralih ke mode aturan.
- Light/dark mode, ikon adaptif, splash screen, dan perekam data latih berlabel (ekspor CSV).

> Catatan: model saat ini dilatih dengan **data simulasi** berlabel sama (lihat `ml/`). Angka di atas membuktikan alur AI-nya bekerja; untuk akurasi dunia nyata, latih ulang dengan rekaman asli.

## Cara menjalankan

### Yang dibutuhkan
- **Android Studio** Ladybug (2024.2) atau lebih baru, dengan JDK 17 (sudah termasuk di Android Studio).
- HP Android 8.0 (API 26) ke atas, atau emulator. HP asli disarankan agar sensornya benar-benar bekerja.
- Opsional: API key Gemini, untuk asisten AI.

### 1. Clone dan buka proyek
```bash
git clone https://github.com/Chiwiw/FinalProject_MobileProgramming.git
```
Buka foldernya di Android Studio (**File › Open**), lalu tunggu Gradle sync selesai.

### 2. Masukkan API key Gemini (opsional, tapi disarankan)
Peta **tidak** butuh API key. Key hanya dipakai untuk asisten Gemini. Tanpa key, aplikasi tetap jalan dan asisten memakai mode offline (aturan).

1. Buat key gratis di **Google AI Studio**: https://aistudio.google.com/apikey (login akun Google → *Create API key*).
2. Di folder root proyek, buka file `local.properties`. File ini dibuat otomatis oleh Android Studio dan berisi `sdk.dir=...`. Kalau belum ada, salin dari `local.properties.example`.
3. Tambahkan baris berikut, dengan key milikmu sendiri:
   ```properties
   GEMINI_API_KEY=key_kamu_di_sini
   ```
4. Opsional: atur urutan model yang dicoba (dipakai bila model sebelumnya sibuk atau kuota habis):
   ```properties
   GEMINI_MODELS=gemini-flash-lite-latest,gemini-flash-latest
   ```
5. Sync ulang Gradle (**File › Sync Project with Gradle Files**), lalu build ulang.

> ⚠️ `local.properties` sudah ada di `.gitignore`. **Jangan pernah commit API key**, dan jangan membagikan APK yang dibuat dengan key-mu ke publik, karena key bisa diambil dari APK.

### 3. Jalankan
**Dari Android Studio:** pilih perangkat/emulator, lalu klik **Run ▶**.

**Dari terminal:**
```bash
./gradlew installDebug        # Windows: gradlew.bat installDebug
```
APK hasil build ada di `app/build/outputs/apk/debug/app-debug.apk`.

### 4. Coba fiturnya
1. **Peta**: geser kartu di bawah, lalu ketuk tempat untuk membuka Detail (grafik prediksi AI + waktu terbaik).
2. **Kontribusi**: izinkan lokasi dan mikrofon, lalu nyalakan "Bagikan kondisi sekitar". Setelah ±10 detik kartu *Prediksi AI* muncul. Tidak sedang di kampus? Pilih tempat lewat **Mode demo**.
3. **Asisten**: tanya misalnya "Kantin mana yang paling lega?".
4. **Profil**: ringkasan ketiga AI beserta angka akurasinya.

> Status buka/tutup mengikuti jam perangkat. Di luar jam buka, tempat tampil "Tutup" (Lobby Tower 2 buka 24 jam).

### Perintah lain
```bash
./gradlew assembleDebug        # build APK
./gradlew testDebugUnitTest    # unit test
./gradlew lint                 # lint
```

## Melatih ulang model (opsional)
Script Python ada di `ml/` (lihat `ml/README.md`). Model diekspor ke `app/src/main/assets/` sebagai JSON dan dijalankan dengan Kotlin murni, tanpa library ML tambahan.
```bash
pip install -r ml/requirements.txt
python ml/train_classifier.py      # klasifikasi keramaian -> assets/crowd_classifier.json
python ml/train_forecaster.py      # prediksi per jam -> assets/crowd_forecaster.json
```
Data asli bisa direkam dari layar Kontribusi (*Rekam data latih AI* → *Bagikan CSV*).

## Teknologi
Kotlin 2.0 · Jetpack Compose + Material 3 · Navigation Compose · ViewModel + StateFlow · osmdroid (OpenStreetMap) · Fused Location Provider · Gemini API (REST) · scikit-learn (pelatihan).

## Privasi
- Mikrofon hanya menghitung level dB. Audio tidak direkam, disimpan, atau dikirim.
- Kontributor anonim, tanpa akun dan tanpa nama. Lokasi hanya dibaca saat "Bagikan kondisi sekitar" aktif.

## Dokumen
`docs/01-product-brief.md` · `02-milestones.md` · `03-ui-design-spec.md` · `04-architecture-and-data.md` · `05-presentasi-5-slide.md` · `06-course-coverage.md` · `07-skrip-presentasi.md`

Peta © OpenStreetMap contributors.
