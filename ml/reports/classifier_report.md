# Laporan model klasifikasi keramaian

> **Perhatian:** model ini dilatih dengan DATA SINTETIS (dummy). Angka di bawah hanya membuktikan pipeline bekerja, BUKAN akurasi di dunia nyata. Latih ulang setelah data asli dari HP tersedia.

- Dilatih: 2026-12-07 20:38 Â· sumber data: **synthetic**
- Total jendela: 1080 Â· ditolak filter anomali: 43 ({'short_spike': 17, 'in_pocket': 14, 'gps_inaccurate': 12, 'db_out_of_range': 6})
- Pembagian per sesi rekaman: latih 774 jendela, uji 263 jendela (180 sesi)

## Akurasi pada data uji
| Metode | Akurasi |
|---|---|
| Aturan lama (`CrowdScoring`, bobot tebakan) | 74.5% |
| Pohon keputusan (kedalaman 4) | 84.0% |
| **Regresi logistik (dipakai di aplikasi)** | **87.1%** |
| Regresi logistik, validasi silang 5-fold per sesi | 87.4% Â± 2.2% |

## Confusion matrix â€” regresi logistik
| asli \ prediksi | Sepi | Sedang | Ramai |
|---|---|---|---|
| **Sepi** | 94 | 3 | 0 |
| **Sedang** | 12 | 82 | 2 |
| **Ramai** | 0 | 17 | 53 |

## Confusion matrix â€” aturan lama
| asli \ prediksi | Sepi | Sedang | Ramai |
|---|---|---|---|
| **Sepi** | 75 | 22 | 0 |
| **Sedang** | 17 | 73 | 6 |
| **Ramai** | 1 | 21 | 48 |

![confusion matrix](confusion_matrix.png)

## Detail per kelas (regresi logistik)
```
              precision    recall  f1-score   support

        Sepi      0.887     0.969     0.926        97
      Sedang      0.804     0.854     0.828        96
       Ramai      0.964     0.757     0.848        70

    accuracy                          0.871       263
   macro avg      0.885     0.860     0.867       263
weighted avg      0.877     0.871     0.870       263

```

## Bobot model (fitur sudah distandardisasi)
| Kelas | dbMean | dbStd | dbMax | dbP90 | accelVarLog |
|---|---|---|---|---|---|
| Sepi | -2.02 | -0.33 | -1.20 | -1.58 | -0.25 |
| Sedang | -0.15 | +0.12 | +0.13 | +0.22 | -0.00 |
| Ramai | +2.17 | +0.20 | +1.07 | +1.35 | +0.25 |

Bobot positif besar = fitur itu mendorong prediksi ke kelas tersebut. Aplikasi memakai bobot ini untuk
menampilkan alasan prediksi (mis. "bising, rata-rata 66 dB").
