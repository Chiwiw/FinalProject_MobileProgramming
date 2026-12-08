# 01 — Product Brief

**Judul:** ANTRIAN-LIVE: Aplikasi Estimasi dan Prediksi Keramaian Tempat Umum Berbasis AI dengan Data Crowdsourced dari Sensor GPS, Accelerometer, Mikrofon, dan Proximity

## Masalah
Mahasiswa sering datang ke tempat yang ternyata penuh: kantin jam makan siang, perpustakaan saat ujian, lobi gedung saat pergantian kelas, parkiran pagi hari. Google "popular times" bersifat umum, tidak real-time untuk fasilitas kampus, dan tidak mencakup tempat kecil.

## Solusi
Pengguna yang sedang berada di sebuah tempat menyumbang data keramaian secara otomatis dan anonim. Aplikasi menampilkan kondisi saat ini (hijau/kuning/merah), memprediksi jam sepi/ramai, dan menjawab pertanyaan lewat asisten.

## Peran GPS + 3 sensor
| Sensor | Fungsi |
|---|---|
| GPS | Geofence: deteksi pengguna berada di dalam tempat tertentu |
| Accelerometer | Aktivitas: diam / mengantri (gerak kecil berulang) / berjalan; memastikan pengguna benar-benar di lokasi |
| Mikrofon | Level kebisingan (dB) sebagai indikator keramaian. Audio TIDAK direkam |
| Proximity | Mendeteksi HP di saku/tas (mikrofon teredam); jendela seperti itu ditolak filter anomali AI |

## Fitur AI (inti penilaian)
1. **Klasifikasi keramaian dari sensor:** model kecil dilatih sendiri dari data rekaman berlabel (dB + gerak), jalan di HP, menampilkan level + keyakinan
2. **Filter anomali:** menolak sampel tidak masuk akal (dB ekstrem, GPS tidak akurat, lonjakan sesaat, pencilan) beserta alasannya
3. **Prediksi per jam + waktu terbaik berkunjung:** model dilatih sendiri, dibandingkan dengan baseline
4. **Asisten Gemini:** menjawab dari data tempat dan hasil model; fallback rule-based saat offline

## Fitur inti (scope)
1. Peta keramaian dengan marker berwarna + kartu tempat
2. Daftar tempat dengan pencarian dan filter kategori
3. Detail tempat: gauge skor, prediksi per jam (AI), waktu terbaik berkunjung
4. Kontribusi: toggle sensor, tampilan live GPS + 3 sensor, prediksi AI live, kirim data
5. Perekam data berlabel (fitur angka ke CSV, tanpa audio) untuk melatih model
6. Asisten AI tentang keramaian
7. Opsional (M7): Firebase real-time, notifikasi "sudah sepi", cache offline, poin kontribusi

## Pembeda dari ide lain
Berbeda dari aplikasi pelaporan (foto), navigasi/rute, tracking aktivitas, atau analisis suasana tempat makan: fokus pada **ukuran objektif keramaian + prediksi waktu kunjungan terbaik**, dengan kontribusi pasif dari sensor.
Risiko kemiripan: dekat dengan "SANTAP" (mikrofon, tempat makan). Tegaskan di slide bahwa ANTRIAN-LIVE mengukur keramaian dan memprediksi waktu, bukan atmosfer/perasaan. Konfirmasi ke dosen.

## Risiko dan mitigasi
- **Data kosong saat demo (cold start):** pakai data seed + "Mode demo" di layar Kontribusi + kontribusi nyata dari teman saat demo.
- **Privasi mikrofon:** hanya dB, jelaskan di UI dan slide.
- **Baterai:** sampling berkala dan hanya saat toggle aktif.
- **Mikrofon di saku mengecil:** filter anomali (M2) dan bobot aktivitas.
- **Data latih sedikit:** rekam sendiri di 3–4 tempat (M2); data per jam sebagian sintetis dan disebut jujur di slide.
- **Crowdsourced belum multi-perangkat tanpa Firebase:** Firebase di M7; tanpa itu demo memakai satu HP + seed.
- **API key Gemini di APK bisa diekstrak:** cukup untuk demo, APK tidak dibagikan publik.
