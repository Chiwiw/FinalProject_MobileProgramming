# 07 — Skrip Presentasi ANTRIAN-LIVE

Skrip ini untuk **dipahami, bukan dihafal kata per kata**. Tiap slide punya satu *pesan inti*. Kalau pesan inti itu tersampaikan, slide tersebut berhasil, apa pun kata-kata yang kamu pakai.

Deck: `ANTRIAN-LIVE - Presentasi.pptx` (15 slide, memakai template PPT dari dosen).

---

## Benang merah (ingat ini kalau semua yang lain lupa)

> **"Kita selalu baru tahu tempat itu ramai setelah sampai. ANTRIAN-LIVE memberi tahu lebih dulu, memakai peta, tiga sensor HP, dan AI yang kami latih sendiri."**

Satu cerita, lima babak (sama dengan urutan daftar isi template):

1. **Masalah** (slide 1–3): datang ke tempat yang ternyata penuh.
2. **Sensor** (slide 4–8): Maps + accelerometer, mikrofon, proximity. Tiap sensor punya tugas jelas.
3. **Kode dan AI** (slide 9–11): dari angka sensor sampai tebakan Sepi/Sedang/Ramai.
4. **Tampilan** (slide 12–13): rapi, konsisten, ada mode gelap.
5. **Demo dan penutup** (slide 14–15): tunjukkan langsung, lalu tutup.

## Pembagian waktu (±10 menit + tanya jawab)

| Slide | Waktu | Catatan |
|---|---|---|
| 1 · Judul | 15 detik | Sebut nama aplikasi dan kelompok |
| 2 · Daftar isi | 15 detik | Jangan dibaca satu per satu |
| 3 · Background | 45 detik | Bangun rasa "iya, aku juga pernah" |
| 4 · Maps + 3 Sensor | 30 detik | Peta jalan bagian sensor |
| 5 · Maps | 45 detik | GPS = geofence |
| 6 · Accelerometer | 40 detik | Diam / mengantre / berjalan |
| 7 · Mikrofon | 40 detik | **Privasi**: tegaskan tidak merekam |
| 8 · Proximity | 45 detik | Sensor ini menjaga kualitas data AI |
| 9 · Code | 45 detik | Proximity → filter anomali |
| 10 · Code 2 | 45 detik | Satu kalimat per sensor |
| 11 · Code 3 · AI | 1,5 menit | **Bagian terpenting untuk nilai AI** |
| 12 · UI/UX | 30 detik | Tiga poin saja |
| 13 · Tampilan Aplikasi | 20 detik | Biarkan gambar yang bicara |
| 14 · Demo Fungsi | 3 menit | Lihat bagian Demo |
| 15 · Terima kasih | 20 detik | Tutup dengan kalimat kunci |

Kalau waktunya lebih pendek, singkat slide 2, 4, 10, dan 12. **Jangan memotong slide 8 dan 11**: di sanalah sensor keempat dan nilai AI-nya.

---

## Slide 1 · Judul

**Pesan inti:** perkenalan singkat, langsung ke inti.

*"Selamat pagi/siang. Kami kelompok [nama kelompok], membawakan ANTRIAN-LIVE: aplikasi yang memprediksi keramaian tempat umum memakai sensor HP dan AI."*

---

## Slide 2 · Daftar isi

**Pesan inti:** audiens tahu arah presentasi.

*"Kami akan mulai dari latar belakang, lalu sensor yang dipakai dan fungsinya, kodenya, tampilan aplikasi, dan terakhir demo langsung."* Langsung lanjut, jangan membaca keenam poin.

---

## Slide 3 · Background Aplikasi

**Pesan inti:** semua orang pernah kecele datang ke tempat yang penuh, dan fasilitas kampus belum dipantau siapa pun.

**Pembuka (pilih salah satu):**
- Pertanyaan: *"Siapa di sini yang pernah jalan ke kantin, sampai sana antreannya panjang, lalu balik lagi?"* Tunggu sebentar.
- Cerita singkat: *"Minggu lalu saya ke perpustakaan mau belajar, ternyata semua kursi penuh. Lima belas menit terbuang hanya untuk jalan."*

**Poin bicara:**
- Contoh dekat: kantin saat istirahat, perpustakaan menjelang ujian, parkiran motor pagi hari.
- Google Maps punya "jam sibuk", tapi itu rata-rata untuk tempat besar. Kantin jurusan atau parkiran motor tidak dipantau.
- Solusi kami: HP pengunjung yang sedang ada di tempat itu menjadi sensornya, anonim, lalu AI memprediksi jam paling lega.

**Transisi:** *"Supaya HP bisa 'merasakan' keramaian, kami memakai satu peta dan tiga sensor."*

---

## Slide 4 · Maps + 3 Sensor

**Pesan inti:** satu kalimat untuk tiap sensor. Ini peta jalan untuk empat slide berikutnya.

*"Maps dan GPS tahu kamu sedang di tempat mana. Accelerometer tahu kamu diam, mengantre, atau berjalan. Mikrofon mengukur seberapa bising, tanpa merekam. Proximity tahu HP-mu sedang di saku, supaya datanya tidak dipakai."*

**Transisi:** *"Kita bahas satu per satu, mulai dari peta."*

---

## Slide 5 · Maps

**Pesan inti:** GPS menentukan *tempat mana* yang sedang diukur.

**Poin bicara:**
- Peta memakai OpenStreetMap (osmdroid), gratis dan tanpa API key. Warna marker = tingkat keramaian: hijau sepi, kuning sedang, merah ramai.
- **Geofence**: tiap tempat punya radius 50–80 m. Kalau posisi GPS pengguna masuk radius itu, data sensornya otomatis dihitung untuk tempat tersebut. Pengguna tidak perlu memilih manual.
- Privasi: lokasi hanya dibaca saat tombol "Bagikan kondisi sekitar" aktif, dan berhenti otomatis saat keluar layar.

**Transisi:** *"Tahu tempatnya saja belum cukup. Kita juga perlu tahu apa yang sedang dilakukan orang di situ."*

---

## Slide 6 · Sensor 2 · Accelerometer

**Pesan inti:** pola gerak HP membedakan orang diam, mengantre, dan berjalan.

**Poin bicara:**
- Accelerometer membaca percepatan 3 sumbu. Tiap 2 detik dihitung **variansi** besarnya, yaitu seberapa banyak HP bergoyang.
- Variansi kecil = diam. Sedang = mengantre, karena orang mengantre maju sedikit-sedikit. Besar = berjalan.
- Tunjuk dua kartu di slide: *"Kiri saat HP diam, variansi 0. Kanan saat berjalan, variansi 7,6."* Keduanya hasil tes asli di emulator.
- Nilai variansi ini juga menjadi salah satu input model AI.

**Transisi:** *"Sensor ketiga yang paling langsung berhubungan dengan keramaian: suara."*

---

## Slide 7 · Sensor 3 · Mikrofon

**Pesan inti:** tempat ramai lebih bising, dan kami hanya mengambil angkanya, bukan suaranya.

**Poin bicara:**
- **Privasi dulu** (katakan dengan tegas, karena pasti ditanya): *"Suara tidak pernah direkam. Aplikasi hanya membaca satu angka, yaitu desibel. Audio langsung dibuang dari memori, tidak disimpan dan tidak dikirim."*
- Cara kerjanya: tiap 250 ms dihitung kekuatan sinyal (RMS), lalu diubah ke desibel.
- Tiap 10 detik diringkas menjadi rata-rata, simpangan, puncak, dan persentil 90. Angka-angka ini fitur utama model AI.

**Transisi:** *"Tapi ada masalah: kalau HP ada di saku, mikrofonnya teredam dan angkanya jadi menipu. Di sinilah sensor keempat masuk."*

---

## Slide 8 · Sensor 4 · Proximity

**Pesan inti:** proximity bukan tempelan. Ia **menjaga kualitas data yang masuk ke AI**.

**Poin bicara:**
- Proximity adalah sensor jarak di atas layar, yang biasanya mematikan layar saat kita menelepon.
- Kalau tertutup (HP di saku atau tas), mikrofon teredam, jadi dB-nya rendah padahal tempatnya mungkin ramai.
- Status proximity dicuplik tiap 250 ms. Kalau lebih dari separuh jendela 10 detik HP tertutup, **filter anomali menolak data itu sebelum masuk model**, dan aplikasi menampilkan alasannya.
- Tunjuk tangkapan layar di kanan: *"Ini hasil tes asli: proximity Tertutup, dan kotak merah menunjukkan data ditolak dengan alasan HP tertutup."*

**Transisi:** *"Sekarang kita lihat bagaimana semua ini ditulis di kode."*

---

## Slide 9 · Code

**Pesan inti:** setiap sensor dibungkus rapi sebagai Kotlin Flow, lalu digabung dan diperiksa sebelum masuk AI.

**Poin bicara:**
- Semua sensor berbentuk **Flow**: aliran data yang otomatis berhenti saat layar ditutup (hemat baterai dan menjaga privasi).
- Tunjuk kode kiri atas: *"ProximityDetector mendaftarkan listener sensor proximity dan mengirim true saat ada benda di dekat layar."*
- Tunjuk bagian bawah kode: *"Di AnomalyFilter cukup satu aturan: kalau setengah jendela tertutup, tolak."*
- ViewModel menggabungkan keempat sensor tiap 10 detik menjadi satu "jendela fitur".

---

## Slide 10 · Code 2 · Dari Sensor ke Fitur

**Pesan inti:** satu kalimat untuk tiap kotak kode. Jangan membaca kodenya baris per baris.

- **GPS:** *"Jarak ke tiap tempat dihitung, tempat terdekat yang radiusnya mencakup pengguna dipilih."*
- **Accelerometer:** *"Hitung besar percepatan, lalu variansinya. Ambang 0,05 dan 1,5 memisahkan diam, mengantre, berjalan."*
- **Mikrofon:** *"Kuadratkan sampel, ambil akarnya, ubah ke desibel dengan 20 log10. Buffer lalu dikosongkan."*

**Transisi:** *"Angka-angka ini belum berarti apa-apa sampai diolah AI."*

---

## Slide 11 · Code 3 · AI di ANTRIAN-LIVE

**Pesan inti:** ini bukan sekadar aplikasi yang memanggil API AI. **Dua model kami latih sendiri** dan berjalan langsung di HP, lalu Gemini merangkai jawabannya.

**Ceritakan seperti satu alur:**
*"Setiap 10 detik, fitur sensor yang lolos filter masuk ke AI pertama. AI kedua memperkirakan keramaian jam-jam berikutnya. Gemini menjawab pertanyaan pengguna memakai hasil keduanya."*

**Per kotak:**
1. **Klasifikasi (regresi logistik):** dilatih di Python dengan scikit-learn, bobotnya diekspor ke JSON, lalu dihitung di HP dengan Kotlin murni tanpa library ML. Hasilnya Sepi/Sedang/Ramai plus persentase keyakinan. **Akurasi uji 87%**, sedangkan aturan if-else manual hanya 75%.
2. **Prediksi per jam (Random Forest):** belajar pola jam, hari, dan jenis tempat, misalnya kantin ramai jam 12 dan perpustakaan ramai sore. Prediksinya dikoreksi dengan skor terkini. **Rata-rata meleset 6 poin** dari skala 100, cara rata-rata biasa 11 poin.
3. **Asisten Gemini:** *"Gemini tidak mengarang angka. Ia hanya menerima data dari dua model kami."* Tanpa internet, asisten tetap menjawab dengan aturan offline.

**Kejujuran soal data** (sampaikan dengan percaya diri): *"Saat ini model dilatih dengan data simulasi berlabel. Aplikasi sudah punya perekam data latih yang bisa diekspor ke CSV, jadi begitu data asli terkumpul, model tinggal dilatih ulang tanpa mengubah aplikasi."*

---

## Slide 12 · UI/UX

**Pesan inti:** aplikasinya rapi dan konsisten, bukan sekadar jalan.

Sebut tiga poin di slide:
- **Konsisten:** komponen yang sama dipakai di semua layar, dan warna keramaian selalu hijau-kuning-merah.
- **Mode gelap:** mengikuti pengaturan HP, kontras tetap terbaca.
- **Ramah:** Bahasa Indonesia santai, tombol minimal 48 dp, ikon punya keterangan untuk pembaca layar. Setiap layar juga punya tampilan saat memuat, kosong, dan error.

---

## Slide 13 · Tampilan Aplikasi

**Pesan inti:** biarkan gambarnya bicara.

*"Ini lima layar utamanya: peta, kontribusi dengan empat sensor live, detail tempat dengan grafik prediksi AI, asisten Gemini, dan mode gelap. Semuanya akan saya tunjukkan langsung."*

---

## Slide 14 · Demo Fungsi (3 menit)

**Pesan inti:** satu tombol dinyalakan, sensor bekerja, AI menilai, peta berubah.

Sebut empat langkah di slide sekilas, lalu pindah ke HP. Urutan demo dan kalimat pengiringnya:

1. **Peta (20 detik).** Tunjukkan marker berwarna. Geser kartu di bawah, kamera ikut pindah. Ketuk sebuah tempat yang buka → Detail.
   *"Ini grafik prediksi AI untuk hari ini, dan jam terbaik untuk datang."*
2. **Kontribusi (70 detik).** Ketuk "Kontribusi data sekarang" → nyalakan toggle.
   *"Sekarang empat sensor aktif: lokasi, gerakan, desibel, dan proximity."* Tunggu sekitar 10 detik sampai kartu Prediksi AI muncul. Ajak audiens bertepuk agar desibel naik dan prediksinya berubah.
3. **Proximity (30 detik).** Tutup bagian atas layar dengan telapak tangan. Kartu proximity berubah jadi "Tertutup". Tunggu jendela 10 detik berikutnya: muncul kotak merah "HP tertutup (sensor proximity)".
   *"Data saat HP di saku otomatis ditolak, AI tidak tertipu."* Lepaskan tangan, lalu kirim data dan buka tab Tempat: skornya berubah.
4. **Asisten (40 detik).** Ketuk "Kantin mana yang paling lega?". Setelah itu nyalakan mode pesawat dan bertanya lagi.
   *"Tanpa internet pun asisten tetap menjawab, dengan label Mode offline."*
5. **Profil (10 detik).** Tunjukkan bagian "AI di ANTRIAN-LIVE": ketiga AI beserta angkanya. Kembali ke slide 15.

**Soal jam buka:** kantin tutup sore hari (Kantin Pusat 16.00, Kantin Biologi 17.00). Kalau demonya sore, pamerkan justru itu: *"Aplikasi tahu jam buka, jadi tempat yang tutup tidak disarankan."* Lobby Tower 2 buka 24 jam, jadi selalu aman untuk demo.

**Kalau ada yang tidak berjalan:**
- Tombol Kirim masih "Menunggu prediksi AI…": jendela pertama mungkin ditolak filter anomali. *"Filternya baru saja menolak data yang janggal, ini justru fitur."* Tunggu 10 detik.
- Proximity tidak berubah: sensornya ada di dekat kamera depan. Tutup area itu, bukan tengah layar.
- Asisten menjawab "Mode offline" padahal internet nyala: *"Ini jalur cadangan, aplikasi tetap menjawab."* Coba lagi sekali.
- Ada masalah besar: putar video cadangan `dist/ANTRIAN-LIVE-demo-cadangan.mp4`.

---

## Slide 15 · Terima kasih

**Pesan inti:** aplikasinya sudah berjalan, dan arah pengembangannya jelas.

- **Langkah berikutnya** (satu kalimat): melatih ulang model dengan data asli, sinkronisasi antarperangkat lewat Firebase, dan notifikasi saat tempat favorit mulai sepi.
- **Kalimat penutup:** *"Dengan ANTRIAN-LIVE, kita datang saat lega, bukan saat penuh. Terima kasih."*

---

## Persiapan tanya jawab

| Pertanyaan | Inti jawaban |
|---|---|
| Sensornya apa saja? | Maps/GPS ditambah tiga sensor: accelerometer, mikrofon, dan proximity. |
| Kenapa proximity? Bukannya tidak berhubungan dengan keramaian? | Proximity tidak mengukur keramaian, tapi menjaga agar data mikrofon tidak menipu. HP di saku membuat dB rendah, padahal tempatnya bisa ramai. Data seperti itu ditolak sebelum masuk AI. |
| Seberapa akurat? | Klasifikasi 87% vs aturan manual 75%. Prediksi per jam meleset ±6 poin vs ±11 poin. Diuji pada data yang tidak dipakai saat latihan. |
| Datanya dari mana? | Saat ini data simulasi dengan label yang sama (Sepi/Sedang/Ramai). Aplikasi sudah punya perekam data berlabel yang bisa diekspor ke CSV, jadi tinggal merekam data asli lalu melatih ulang. |
| Kenapa tidak cukup if-else? | Sudah dibandingkan: if-else 75%, model 87%. Model belajar kombinasi fitur (dB rata-rata, puncak, variasi, gerakan) yang sulit ditulis manual. |
| Kenapa regresi logistik, bukan deep learning? | Datanya kecil, modelnya harus ringan di HP dan bisa dijelaskan. Bobot modelnya dipakai untuk menampilkan alasan, misalnya "suara tenang, rata-rata 37 dB". Pohon keputusan juga dicoba dan hasilnya 84%. |
| Kenapa Random Forest untuk prediksi? | Bisa menangkap pola tidak linear, seperti Jumat siang dan akhir pekan, yang tidak bisa ditangkap rata-rata per jam. |
| Bagaimana privasi mikrofon? | Hanya angka desibel. Audio tidak direkam, tidak disimpan, tidak dikirim. Tidak ada akun dan nama. Izin diminta hanya saat fitur dipakai. |
| Bagaimana kalau belum ada pengguna di sebuah tempat? | Model prediksi per jam tetap bisa memperkirakan dari pola jam, hari, dan jenis tempat. |
| Bagaimana kalau ada yang mengirim data palsu? | Filter anomali menolak data janggal, termasuk yang jauh berbeda dari sampel lain di tempat yang sama. Ke depan bisa ditambah batas per perangkat. |
| Apa bedanya dengan Google Maps? | Google memakai rata-rata historis untuk tempat besar. Kami memakai data saat ini dari pengguna di lokasi, untuk fasilitas kampus yang kecil. |
| Gemini mengarang jawaban? | Tidak. Gemini hanya menerima data dari model kami dan diberi instruksi untuk menjawab hanya dari data itu. Kalau gagal atau offline, otomatis beralih ke aturan. |
| Materi kuliah apa yang dipakai? | Jetpack Compose, Navigation, ViewModel + StateFlow, sensor (GPS, accelerometer, mikrofon, proximity), izin runtime, peta OSM, koneksi jaringan, dark mode. |

**Kalau tidak tahu jawabannya:** *"Pertanyaan bagus, itu belum kami uji. Dugaan saya …, dan itu masuk rencana pengembangan."* Jujur lebih baik daripada mengarang.

---

## Checklist sebelum maju

- [ ] Nama anggota dan NRP di slide 1 sudah diisi (ganti `[isi nama]` dan `[isi NRP]`).
- [ ] APK terbaru (dengan sensor proximity) sudah terpasang di HP demo.
- [ ] HP terisi penuh, mode Jangan Ganggu aktif, kecerahan maksimal.
- [ ] Izin lokasi dan mikrofon sudah diberikan (supaya tidak muncul dialog saat demo).
- [ ] Sudah dicoba sekali: menutup sensor proximity mengubah kartu jadi "Tertutup".
- [ ] Asisten sudah dibuka sekali dan menjawab via Gemini (koneksi siap).
- [ ] Mode terang aktif di awal (dark mode ditunjukkan lewat slide 13).
- [ ] Video cadangan sudah ada di laptop dan bisa langsung diputar (rekam ulang jika belum menampilkan proximity).
- [ ] Gladi minimal satu kali dengan stopwatch.
