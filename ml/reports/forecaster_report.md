# Laporan model prediksi keramaian per jam

> **Perhatian:** model ini dilatih dengan DATA SINTETIS (dummy). Angka di bawah membuktikan pipeline bekerja, BUKAN akurasi di dunia nyata.

- Dilatih: 2026-12-07 21:02 · sumber data: **synthetic**
- Data latih: 56 hari · data uji: 14 hari terakhir (tidak dilihat saat latihan)
- Random Forest 30 pohon, kedalaman maks 9 · file model 334 KB
- Koefisien koreksi skor terkini phi = **0.53** (selisih jam ini terbawa 53% ke jam berikutnya)

## Galat rata-rata (MAE, skala skor 0–100, makin kecil makin baik)
Tebakan 1–3 jam ke depan dari setiap jam pada hari uji.

| Metode | MAE rata-rata | +1 jam | +2 jam | +3 jam |
|---|---|---|---|---|
| Profil jam (cara lama) | 10.6 | 10.6 | 10.6 | 10.7 |
| Skor tetap | 18.7 | 13.6 | 20.0 | 23.1 |
| Random Forest | 6.3 | 6.4 | 6.3 | 6.2 |
| Random Forest + koreksi skor terkini | 5.9 | 5.5 | 6.1 | 6.2 |

Seharian penuh tanpa skor terkini: profil jam 10.7 vs Random Forest 6.4.

**Kesimpulan:** Random Forest menangkap pola hari (Jumat siang, akhir pekan) yang tidak bisa ditangkap profil jam,
dan koreksi skor terkini membuat tebakan jam-jam terdekat mengikuti kondisi nyata hari itu.

![contoh prediksi](forecast_example.png)
