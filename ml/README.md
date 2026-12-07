# ml/ — Pelatihan model AI ANTRIAN-LIVE

Model dilatih di laptop (Python), diekspor ke JSON, lalu dijalankan di HP dengan Kotlin murni (tanpa TFLite).

## Isi
| File | Fungsi |
|---|---|
| `common.py` | Aturan bersama: filter anomali, baseline aturan, transformasi fitur. **Cermin** dari `AnomalyFilter.kt`, `CrowdScoring.kt`, `CrowdClassifier.kt` |
| `generate_synthetic.py` | Membuat data DUMMY dengan skema CSV yang sama dengan perekam di aplikasi |
| `train_classifier.py` | Melatih + mengevaluasi model, mengekspor `app/src/main/assets/crowd_classifier.json` dan laporan |
| `generate_hourly.py` | (M3) Data DUMMY skor keramaian per jam: 70 hari × 5 tempat × jam 07–21 |
| `train_forecaster.py` | (M3) Random Forest + koreksi skor terkini, uji di 2 minggu terakhir, ekspor `assets/crowd_forecaster.json` |
| `data/` | Dataset klasifikasi. `data/hourly/` = dataset prediksi per jam. `synthetic_*.csv` = dummy; CSV lain = data asli dari tombol "Bagikan CSV" |
| `reports/` | `classifier_report.md` + `confusion_matrix.png` (bahan slide) |

## Cara pakai
```
pip install -r ml/requirements.txt
python ml/generate_synthetic.py        # data dummy (sementara)
python ml/train_classifier.py          # latih -> assets/crowd_classifier.json + laporan
python ml/generate_hourly.py           # (M3) data dummy per jam
python ml/train_forecaster.py          # (M3) latih -> assets/crowd_forecaster.json + laporan
./gradlew installDebug                 # model baru ikut terpasang
```

## Saat data asli sudah ada
1. Di HP: Kontribusi → nyalakan sensor → pilih Sepi/Sedang/Ramai → Mulai rekam (±50 baris per label).
2. "Bagikan CSV" → simpan ke `ml/data/` (nama bebas, mis. `real_2026-12-08.csv`).
3. Hapus atau pindahkan `data/synthetic_crowd.csv` agar model murni dari data asli
   (jika dibiarkan, laporan menandai sumber data sebagai `mixed`).
4. `python ml/train_classifier.py`, lalu build ulang aplikasi. Kartu "Prediksi AI" otomatis menampilkan sumber data dan akurasi baru.

## Jaminan konsistensi Python ↔ Kotlin
JSON model menyertakan 20 vektor uji (input mentah + probabilitas dari Python). Saat aplikasi memuat model,
`CrowdClassifierLoader` menghitung ulang dengan Kotlin; jika selisih > 1e-4 model ditolak dan aplikasi memakai
aturan cadangan. Hasil self-test tampil di logcat dengan tag `CrowdClassifier`.
