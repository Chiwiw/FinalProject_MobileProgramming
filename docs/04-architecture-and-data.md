# 04 — Arsitektur dan Data

```
Sensor (GPS, Accel, Mic) -> ContributeViewModel -> CrowdSample (anonim)
   -> PlaceRepository -> (Firestore) -> agregasi skor per tempat
   -> StateFlow<List<Place>> -> UI (Peta, Daftar, Detail, Notifikasi)
                          \-> CrowdForecaster / AssistantClient (AI)
```
Arsitektur: UI (Compose, stateless) → ViewModel (StateFlow) → Repository (interface) → sumber data (Fake / Firestore). Sensor dibungkus sebagai `Flow` agar mudah dibatalkan dan diuji.

## Skor keramaian
Per sampel (M2): `CrowdClassifier` (model terlatih) memberi probabilitas Sepi/Sedang/Ramai → skor = rata-rata berbobot probabilitas (Sepi 15, Sedang 50, Ramai 85), keyakinan = probabilitas tertinggi.
Baseline/fallback: `CrowdScoring`, `skor = 0.65 * noiseNorm + 0.35 * aktivitas`, dengan `noiseNorm = clamp((dB − QUIET_DB) / (LOUD_DB − QUIET_DB))` dan aktivitas: STILL 0.3, WALKING 0.6, QUEUEING 1.0. Dipakai jika model gagal dimuat dan sebagai pembanding akurasi.
Per tempat: rata-rata berbobot sampel 15 menit terakhir, bobot meluruh eksponensial terhadap umur sampel. Jika kontributor < 2, campur dengan profil per jam: `skor = a * skorSensor + (1 − a) * profilJam`, `a` naik dengan jumlah kontributor.
Anomali (M2): buang sampel jika dB di luar 20–110, atau (aktivitas STILL dan lonjakan dB < 2 detik), atau akurasi GPS > 50 m, atau pencilan (|z| > 2.5) terhadap sampel lain di tempat yang sama. Setiap penolakan menyimpan alasan.

## Dataset latih (M1–M2)
Satu baris CSV = satu jendela ~10 detik: `label, placeId, category, hour, dayOfWeek, dbMean, dbStd, dbMax, dbP90, accelVar, activity, gpsAccuracyM, ts`. Tidak ada audio; hanya angka.

## Skema Firestore (opsional, M7)
- `places/{placeId}`: name, category, lat, lng, radiusM, openHours, score, contributors, updatedAt, hourlyProfile[15]
- `places/{placeId}/samples/{autoId}`: noiseDb, activity, ts, uidHash  (TTL 24 jam; ringkas dengan Cloud Function atau agregasi di klien untuk MVP)
- `users/{uid}`: displayName, points, contributions
Aturan keamanan: baca publik untuk `places`; tulis `samples` hanya untuk pengguna terautentikasi, validasi rentang nilai.

## AI
Semua model dilatih di Python (scikit-learn, folder `ml/`), diekspor ke JSON di `app/src/main/assets/`, dijalankan dengan Kotlin murni (tanpa TFLite / dependency baru).
- **Klasifikasi (M2):** fitur [dbMean, dbStd, dbMax, dbP90, accelVar] → Sepi/Sedang/Ramai. Pohon keputusan kecil atau regresi logistik. Laporkan akurasi + confusion matrix vs `CrowdScoring`.
- **Prediksi (M3):** fitur [jam, hari, akhir pekan, kategori, skor terkini] → skor per jam. Laporkan MAE vs baseline profil jam. Data per jam sebagian sintetis.
- **Asisten (M4):** `GeminiAssistant` mengirim ringkasan tempat + skor + keyakinan + prediksi sebagai konteks JSON; instruksi sistem agar hanya menjawab dari data; fallback `RuleBasedAssistant`.

## Privasi
Hanya angka dB; tanpa audio. Lokasi hanya untuk geofence dan tidak disimpan sebagai jejak. ID pengguna di-hash. Pengambilan data hanya saat toggle aktif.
