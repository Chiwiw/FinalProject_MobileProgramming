# 05 — Presentasi 5 Slide

> **Diperbarui 2026-12-08:** dosen meminta template PPT resmi. Deck final kini `ANTRIAN-LIVE - Presentasi.pptx` (15 slide, struktur template dosen), skripnya di `docs/07-skrip-presentasi.md`. Dokumen ini disimpan sebagai sumber isi dan angka.

Gunakan screenshot nyata dari M5. Satu pesan per slide, sedikit teks. **AI adalah bintang utama.**

**Deck jadi (M6):** https://claude.ai/artifact/SfjNdqDDhj47KHBeYDs4za (bisa diekspor ke PPTX/PDF). Skrip bicara ada di catatan pembicara tiap slide.
Angka di slide: akurasi klasifikasi 87,1% vs aturan 74,5% (263 jendela uji); MAE prediksi 5,9 vs profil jam 10,6 (14 hari uji). Data latih masih dummy, disebut jujur di slide 4.
Yang masih harus diisi: angka survei di slide 1 (`[__ dari __]`).

1. **Masalah dan latar belakang.** Keramaian tak terduga di kantin/perpus/lobi gedung/parkir; popular times Google tidak cukup. Tambah 1 angka (survei kecil 10–20 teman).
2. **Solusi, GPS + 3 sensor.** Peta keramaian live, kontribusi pasif. Tabel GPS/Accelerometer/Mikrofon/Proximity dan fungsinya. Tekankan privasi: hanya dB. 2–3 screenshot.
3. **Pipeline AI.** Diagram: sensor → fitur → filter anomali → model klasifikasi → skor → model prediksi per jam → asisten Gemini. Sebutkan data latih (jumlah jendela, tempat, label).
4. **Hasil AI.** Akurasi + confusion matrix klasifikasi vs baseline aturan; MAE prediksi vs baseline profil jam; contoh jawaban asisten. Jujur soal data sintetis.
5. **Demo, dampak, dan pengembangan lanjutan.** Dampak (hemat waktu, kurangi penumpukan), rencana: Firebase multi-perangkat, lebih banyak data, lebih banyak kampus.

## Skrip demo 3 menit
1. (20 dtk) Buka Peta: marker berwarna, ketuk Kantin Biologi → detail + grafik prediksi AI + waktu terbaik.
2. (70 dtk) Layar Kontribusi di HP nyata: nyalakan toggle, semua sensor berubah, tutup sensor proximity dengan tangan untuk menunjukkan data ditolak, kartu "Prediksi AI" berubah saat ditepuk/berisik, tunjukkan sampel ditolak filter anomali, kirim data, skor tempat berubah.
3. (40 dtk) Asisten: "Lobby Tower 2 sepi nggak jam 2 nanti?" (jawaban dari prediksi model). Matikan internet → fallback tetap menjawab.
4. (20 dtk) Dark mode.
5. (30 dtk) Penutup: angka akurasi, dampak, rencana.

Catatan demo jam 16.00: Kantin Pusat sudah "Tutup" (07.00–16.00), Kantin Biologi buka sampai 17.00, Perpustakaan dan Parkir masih buka, Lobby Tower 2 buka 24 jam.
Sebelum maju: buka Asisten sekali (koneksi pertama setelah HP menyala bisa gagal), dan jangan menepuk HP di 10 detik pertama sensor (jendela pertama bisa ditolak filter anomali, tombol Kirim menunggu jendela berikutnya).
Gladi di emulator: skenario otomatis (`dist/demo_run.ps1`, tidak di-commit) lulus 4 dari 6 putaran, ±126 detik, tanpa crash; 2 putaran gagal karena tombol Kirim masih menunggu prediksi AI saat skrip mengetuk. Video cadangan: `dist/ANTRIAN-LIVE-demo-cadangan.mp4`.

## Pertanyaan penguji yang mungkin muncul
- Bagaimana akurasinya? (akurasi + confusion matrix M2, MAE M3, dibanding baseline)
- Modelnya dilatih dari data apa? (rekaman sendiri berlabel; data per jam sebagian sintetis)
- Kenapa tidak cukup pakai aturan if-else? (bandingkan angka model vs `CrowdScoring`)
- Bagaimana privasi mikrofon? (hanya dB, tidak ada audio)
- Bagaimana kalau tidak ada pengguna? (cold start: model prediksi + seed)
- Apa bedanya dengan Google popular times? (real-time, fasilitas kampus, tempat kecil)
