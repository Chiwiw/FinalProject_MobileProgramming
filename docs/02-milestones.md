# 02 — Milestones

Centang `[x]` saat selesai. **Fokus penilaian: cara AI dipakai dan hasil akhir aplikasi.** Tenggat < 1 minggu, jadi **M0–M6 wajib**, M7 hanya jika ada sisa waktu. Target hari bersifat panduan.

## M0 — Setup dan build hijau (Hari 1)
- [x] Gradle wrapper ada, Gradle sync dan `assembleDebug` sukses (perbaiki error kompilasi scaffold)
- [x] Peta gratis tanpa API key: Google Maps diganti OpenStreetMap (osmdroid, `TileSourceFactory.MAPNIK`)
- [x] Aplikasi jalan di perangkat: semua tab dan Detail terbuka tanpa crash (emulator)
- [x] Peta menampilkan ubin + marker berwarna, ketuk marker → info → Detail, dark mode
- [x] `git init`, commit pertama, `local.properties` tidak ikut, terhubung ke repo GitHub
**Selesai jika:** build hijau dan semua tab bisa dibuka tanpa crash.

## M1 — Tiga sensor + perekam data berlabel (Hari 1–2)
- [x] Alur izin runtime lokasi + mikrofon dengan rationale dan state "ditolak"
- [x] GPS: update lokasi, geofence ke tempat terdaftar, tampil akurasi
- [x] Accelerometer: variansi gerak + aktivitas STILL / QUEUEING / WALKING tampil live
- [x] Mikrofon: level dB tampil live, tanpa menyimpan audio
- [x] Sampling berhenti saat keluar layar / toggle mati
- [x] **Perekam data berlabel:** pilih label Sepi/Sedang/Ramai, simpan jendela fitur angka (rata-rata, simpangan, puncak dB, variansi gerak, jam, hari, kategori, akurasi GPS) ke CSV. Tidak ada audio
- [x] CSV bisa diekspor/dibagikan dari HP ke laptop
- [ ] Uji di HP nyata: nilai berubah wajar saat diam, berjalan, dan di tempat berisik *(oleh user; emulator sudah lulus)*
**Selesai jika:** CSV dari HP nyata bisa diambil, nilai sensor berubah wajar saat diam, berjalan, dan di tempat berisik.

## M2 — AI 1: klasifikasi keramaian + filter anomali (Hari 2–3)
- [ ] Rekam data di 3–4 tempat dalam kondisi sepi/sedang/ramai (target ≥ 150 jendela berlabel) *(ditunda; sementara data dummy `ml/data/synthetic_crowd.csv`, 1080 jendela)*
- [x] Notebook/script Python (`ml/`): latih model kecil (pohon keputusan / regresi logistik), laporkan akurasi + confusion matrix, bandingkan dengan `CrowdScoring` (baseline aturan)
- [x] Ekspor model ke JSON di `app/src/main/assets/`, inferensi dengan Kotlin murni (tanpa dependency baru)
- [x] `CrowdClassifier` di `ai/`: keluarkan level + skor + keyakinan; `CrowdScoring` jadi fallback
- [x] **Filter anomali:** dB di luar 20–110, akurasi GPS > 50 m, lonjakan sesaat, pencilan terhadap sampel lain di tempat yang sama; sampel ditolak disertai alasan
- [x] Prediksi live tampil di layar Kontribusi
- [ ] Latih ulang dengan data asli dan perbarui angka akurasi *(setelah user merekam)*
**Selesai jika:** prediksi tampil live di HP, ada angka akurasi dan confusion matrix untuk slide.

## M3 — AI 2: prediksi per jam + waktu terbaik (Hari 3)
- [x] Dataset per jam: data rekaman + data sintetis berbasis profil (disebut jujur di slide) *(sementara sintetis saja: `ml/data/hourly/synthetic_hourly.csv`, 70 hari)*
- [x] Latih model prediksi (fitur: jam, hari, akhir pekan, kategori tempat, skor terkini), laporkan MAE vs baseline (rata-rata profil jam)
- [x] Ekspor ke `assets/`, ganti isi `ai/CrowdForecaster.kt`
- [x] Grafik detail dan "waktu terbaik berkunjung" berasal dari model
**Selesai jika:** grafik detail berasal dari model, ada angka error dibanding baseline.

## M4 — AI 3: asisten Gemini (Hari 4)
- [x] `GeminiAssistant` mengimplementasi `AssistantClient`: konteks JSON ringkas berisi tempat, skor terkini, keyakinan model, dan prediksi jam ke depan
- [x] Instruksi sistem: jawab hanya dari data, Bahasa Indonesia, singkat
- [x] Fallback otomatis ke `RuleBasedAssistant` saat offline / tanpa key / error
- [x] API key Gemini lewat `local.properties` → BuildConfig, tidak di-commit
**Selesai jika:** asisten menjawab dari data aplikasi dan tetap jalan saat offline.

## M5 — Hasil akhir aplikasi (Hari 5)
- [x] AI terlihat di UI: keyakinan model, alasan singkat (fitur dominan), jumlah sampel ditolak, label "Prediksi AI"
- [x] Ganti `SeedData` dengan nama dan koordinat tempat asli yang dipakai demo
- [x] Peta → Detail → Kontribusi → Asisten mulus; kamera peta animasi ke tempat terpilih
- [x] Loading / Empty / Error / Izin ditolak di semua layar
- [x] Light dan dark mode dicek, teks konsisten Bahasa Indonesia
- [x] Ikon aplikasi (adaptive) + splash
**Selesai jika:** alur demo mulus dan tidak ada layar yang terlihat "belum jadi".

## M6 — Demo dan presentasi (Hari 6)
- [x] Isi `05-presentasi-5-slide.md` jadi 5 slide sungguhan (screenshot nyata, angka akurasi M2–M3) *(angka survei slide 1 diisi user)*
- [x] Latih skenario demo 3 menit, siapkan data demo yang hidup *(emulator; gladi di HP nyata oleh user)*
- [x] Rekam video cadangan demo *(rekaman emulator, `dist/`)*
- [x] Build APK final, uji di perangkat bersih *(uninstall + install bersih di emulator; HP nyata oleh user)*
**Selesai jika:** demo 3 menit berjalan 3x berturut-turut tanpa masalah.

## M7 — Opsional (sisa waktu, urut prioritas)
- [ ] Firebase Auth anonim + Firestore: stream skor real-time, kirim sampel anonim (`uidHash`)
- [ ] Notifikasi lokal "Perpustakaan sudah sepi" (+ izin POST_NOTIFICATIONS)
- [ ] Cache offline (DataStore/Room)
- [ ] Poin kontribusi di Profil
**Selesai jika:** dua HP melihat skor yang sama (untuk bagian Firebase).
