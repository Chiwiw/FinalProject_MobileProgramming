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

## Bukti dan angka evaluasi AI

Semua angka di bawah berasal dari skrip pelatihan yang bisa dijalankan ulang (`ml/train_*.py`). Hasilnya tersimpan di `ml/reports/` dan di metadata model (`app/src/main/assets/crowd_*.json`). Model dievaluasi pada data uji yang **tidak dipakai saat latihan**, lalu dibandingkan dengan cara lama (baseline).

### AI 1 · Klasifikasi keramaian (Sepi / Sedang / Ramai)
Regresi logistik multinomial, 5 fitur dari jendela sensor 10 detik: dB rata-rata, simpangan dB, dB puncak, dB persentil-90, dan variansi gerak.

| Metode (data uji yang sama, 263 jendela) | Akurasi |
|---|---|
| Aturan manual lama (if-else `CrowdScoring`) | 74,5% |
| Pohon keputusan (kedalaman 4) | 84,0% |
| **Regresi logistik (dipakai di aplikasi)** | **87,1%** |
| Regresi logistik, validasi silang 5-fold per sesi | 87,4% ± 2,2% |

| Kelas | Precision | Recall | F1 | Jumlah data uji |
|---|---|---|---|---|
| Sepi | 0,887 | 0,969 | 0,926 | 97 |
| Sedang | 0,804 | 0,854 | 0,828 | 96 |
| Ramai | 0,964 | 0,757 | 0,848 | 70 |
| **Rata-rata (macro)** | **0,885** | **0,860** | **0,867** | 263 |

Confusion matrix (baris = label asli, kolom = prediksi):

| Model AI | Sepi | Sedang | Ramai | | Aturan lama | Sepi | Sedang | Ramai |
|---|---|---|---|---|---|---|---|---|
| **Sepi** | **94** | 3 | 0 | | **Sepi** | **75** | 22 | 0 |
| **Sedang** | 12 | **82** | 2 | | **Sedang** | 17 | **73** | 6 |
| **Ramai** | 0 | 17 | **53** | | **Ramai** | 1 | 21 | **48** |

- Model AI **tidak pernah** tertukar dua tingkat (Sepi ↔ Ramai = 0 kasus). Aturan lama masih punya 1 kasus.
- Tebakan "Ramai" hampir selalu benar (precision 96%). Kesalahan terbanyak adalah Ramai yang terbaca Sedang, karena kedua kelas itu memang paling mirip.
- Data: 1.080 jendela dari 180 sesi. **43 jendela ditolak filter anomali** sebelum latihan: 17 lonjakan suara sesaat, 14 HP di saku, 12 GPS tidak akurat, 6 dB di luar rentang. Sisanya dibagi 774 jendela untuk latih dan 263 untuk uji.
- Data dibagi **per sesi rekaman**, bukan per baris. Jendela berurutan dari sesi yang sama tidak bisa muncul di latih dan uji sekaligus, jadi tidak ada kebocoran data.
- Bobot model bisa dibaca, sehingga keputusannya bisa dijelaskan. dB rata-rata adalah pendorong terkuat (+2,17 ke Ramai, −2,02 ke Sepi), disusul dB persentil-90 dan dB puncak. Bobot ini juga yang dipakai aplikasi untuk menampilkan alasan prediksi.

Grafik: [`ml/reports/confusion_matrix.png`](ml/reports/confusion_matrix.png) · laporan lengkap: [`ml/reports/classifier_report.md`](ml/reports/classifier_report.md)

### AI 2 · Prediksi keramaian per jam
Random Forest 30 pohon (fitur: jam, hari, akhir pekan, kategori tempat) ditambah koreksi skor terkini, φ = 0,53. Dilatih dengan data 56 hari dan diuji pada **14 hari terakhir** yang belum pernah dilihat model (split berdasarkan waktu).

Galat rata-rata (MAE, skala skor 0–100, makin kecil makin baik) untuk tebakan 1–3 jam ke depan:

| Metode | MAE rata-rata | +1 jam | +2 jam | +3 jam |
|---|---|---|---|---|
| Skor tetap (anggap keramaian tidak berubah) | 18,7 | 13,6 | 20,0 | 23,1 |
| Profil rata-rata per jam (cara lama) | 10,6 | 10,6 | 10,6 | 10,7 |
| Random Forest | 6,3 | 6,4 | 6,3 | 6,2 |
| **Random Forest + koreksi skor terkini (dipakai)** | **5,9** | **5,5** | 6,1 | 6,2 |

- Galatnya **44% lebih kecil** dibanding cara lama (10,6 → 5,9).
- Koreksi skor terkini paling terasa untuk jam terdekat (+1 jam: 6,4 → 5,5).
- φ tidak ditebak, melainkan dipelajari dari selisih *out-of-bag* data latih.

Grafik: [`ml/reports/forecast_example.png`](ml/reports/forecast_example.png) · laporan lengkap: [`ml/reports/forecaster_report.md`](ml/reports/forecaster_report.md)

### Bukti model di HP identik dengan model yang dievaluasi
Setiap file model membawa *test vector*, yaitu input beserta output yang diharapkan dari Python. Saat aplikasi dibuka, model dijalankan pada vektor-vektor itu, dan kalau selisihnya > 0,0001 model ditolak lalu aplikasi beralih ke aturan cadangan. Log dari emulator (9 Des 2026):

```
I CrowdForecaster: Model dimuat (30 pohon), self-test OK (25 vektor, selisih maks 5.3e-05)
I CrowdClassifier: Model dimuat, self-test OK (20 vektor, selisih maks 5.5e-09)
```

Selisih maksimum pada klasifikasi 0,0000000055 dan pada prediksi 0,000053 poin (skala 0–100). Artinya, hasil Kotlin sama dengan scikit-learn.

### Bukti teknis lain
| Bukti | Angka / keterangan | Lokasi |
|---|---|---|
| Ukuran model, jalan offline di HP | Klasifikasi **4 KB**, prediksi **334 KB** (JSON). Tanpa TFLite atau library ML | `app/src/main/assets/` |
| Unit test logika prediksi | 4 test **lulus**: koreksi meluruh, skor basi/tutup diabaikan, jam buka, jam terbaik | `app/src/test/.../ForecastLogicTest.kt` (`./gradlew testDebugUnitTest`) |
| Filter anomali, 7 aturan | Proximity tertutup ≥ 50%, dB < 20 / > 110, GPS > 50 m, lonjakan > 20 dB, HP di saku, pencilan z > 2,5. Aturan yang sama dipakai di Python dan Kotlin | `ai/AnomalyFilter.kt` ↔ `ml/common.py` |
| Model bisa dilatih ulang | Satu perintah per model; data asli direkam dari layar Kontribusi (ekspor CSV) dengan format kolom yang sama | `ml/train_classifier.py`, `ml/train_forecaster.py` |
| Asisten tidak mengarang angka | Gemini hanya diberi data dari kedua model (JSON) dengan instruksi "jawab HANYA dari DATA", temperature 0,3 | `ai/GeminiAssistant.kt`, `ai/AssistantContext.kt` |
| Tahan gangguan | Gemini: beberapa model dicoba berurutan + 1× ulang, batas 30 detik, lalu mode offline. Model gagal dimuat → aturan cadangan, aplikasi tidak crash | `ai/AssistantClient.kt`, `ai/*Loader.kt` |
| Privasi mikrofon | Hanya angka dB per 250 ms; buffer audio ditimpa dan dikosongkan, tidak pernah ditulis ke disk atau dikirim | `sensor/NoiseLevelMeter.kt` |

> **Keterbatasan:** semua angka di atas berasal dari **data simulasi** (asumsi: Sepi ≈ 38 dB, Sedang ≈ 53 dB, Ramai ≈ 66 dB; ~4% label sengaja salah; ~3% data anomali). Angka ini membuktikan bahwa pipeline AI (pembersihan data → latih → evaluasi jujur → ekspor → verifikasi di HP) bekerja dan unggul dari baseline, **bukan** klaim akurasi di dunia nyata. Pipeline yang sama tinggal dijalankan ulang dengan rekaman asli.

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
