# 07 — Skrip Presentasi ANTRIAN-LIVE

Skrip ini untuk **dipahami, bukan dihafal kata per kata**. Tiap slide punya satu *pesan inti*. Kalau pesan inti itu tersampaikan, slide tersebut berhasil, apa pun kata-kata yang kamu pakai.

Deck: https://claude.ai/artifact/SfjNdqDDhj47KHBeYDs4za

---

## Benang merah (ingat ini kalau semua yang lain lupa)

> **"Kita selalu baru tahu tempat itu ramai setelah sampai. ANTRIAN-LIVE memberi tahu lebih dulu, memakai sensor HP yang sudah kita bawa dan AI yang kami latih sendiri."**

Satu cerita, lima langkah:

1. **Masalah**: datang ke tempat yang ternyata penuh.
2. **Solusi**: HP pengguna menjadi sensor keramaian.
3. **Cara kerja**: tiga lapis AI, dua di antaranya kami latih sendiri.
4. **Bukti**: AI kami terukur lebih akurat daripada aturan manual.
5. **Penutup**: dampak, demo, langkah berikutnya.

## Pembagian waktu (±8 menit + tanya jawab)

| Bagian | Waktu | Catatan |
|---|---|---|
| Slide 1 · Masalah | 1 menit | Bangun rasa "iya, aku juga pernah" |
| Slide 2 · Solusi | 1 menit | GPS + 3 sensor + privasi |
| Slide 3 · Cara kerja AI | 1,5 menit | Bagian terpenting untuk nilai AI |
| Slide 4 · Hasil | 1,5 menit | Angka + kejujuran soal data |
| Demo langsung | 3 menit | Lihat bagian Demo |
| Slide 5 · Penutup | 30 detik | Tutup dengan kalimat kunci |

Kalau waktunya lebih pendek, singkat slide 1 dan 2. **Jangan memotong slide 3 dan 4**, karena di situ nilai AI-nya.

---

## Slide 1 · Masalah

**Pesan inti:** semua orang pernah kecele datang ke tempat yang penuh, dan belum ada alat yang memantau fasilitas kampus.

**Pembuka (pilih salah satu):**
- Pertanyaan: *"Siapa di sini yang pernah jalan ke kantin, sampai sana antreannya panjang, lalu balik lagi?"* Tunggu sebentar, biarkan ada yang mengangkat tangan.
- Cerita singkat: *"Minggu lalu saya ke perpustakaan mau belajar, ternyata semua kursi penuh. Lima belas menit terbuang hanya untuk jalan."*

**Poin bicara:**
- Contoh dekat dengan audiens: kantin saat jam istirahat, perpustakaan menjelang ujian, parkiran motor pagi hari.
- Sebut angka survei: *"Dari [__] teman yang kami tanya, [__] pernah batal atau putar balik karena tempatnya terlalu ramai."*
- Kenapa belum ada solusinya: Google Maps punya "jam sibuk", tapi itu untuk tempat besar dan berupa rata-rata, bukan kondisi saat ini. Kantin jurusan atau parkiran motor tidak dipantau.

**Transisi:** *"Jadi bagaimana caranya tahu kondisi sebuah tempat tanpa harus datang ke sana? Jawabannya ada di saku kita."*

---

## Slide 2 · Solusi

**Pesan inti:** tidak perlu alat tambahan. HP pengguna yang sedang berada di lokasi menjadi sensornya.

**Poin bicara:**
- Cara pakainya: pengguna yang sedang di lokasi menyalakan "Bagikan kondisi sekitar". Setiap 10 detik HP membaca suasana dan menyumbangkannya ke peta.
- Jelaskan sensor dengan analogi, bukan istilah teknis:
  - **GPS**: *"tahu kamu sedang di kantin mana."*
  - **Accelerometer**: *"tahu kamu sedang diam, mengantre pelan-pelan, atau berjalan."* Orang yang mengantre punya pola gerak khas.
  - **Mikrofon**: *"mengukur seberapa bising, dalam desibel."* Tempat ramai cenderung lebih bising.
- **Privasi** (katakan dengan tegas, karena ini pasti ditanya): *"Suara tidak pernah direkam. Aplikasi hanya membaca satu angka, yaitu desibel. Tidak ada akun dan tidak ada nama."*
- Tunjuk dua layar di kanan: kiri layar kontribusi dengan sensor live, kanan detail tempat dengan prediksi AI.

**Transisi:** *"Angka-angka sensor ini belum berarti apa-apa kalau tidak diolah. Di sinilah AI bekerja."*

---

## Slide 3 · Cara kerja AI

**Pesan inti:** ini bukan sekadar aplikasi yang memanggil API AI. Dua model kami latih sendiri dan berjalan langsung di HP.

**Ceritakan alurnya kiri ke kanan seperti satu kalimat panjang:**
*"Sensor mengirim suara, gerakan, dan lokasi. Setiap 10 detik datanya diringkas jadi rata-rata, puncak, dan variasi. Data yang janggal dibuang dulu oleh filter anomali. Sisanya masuk ke AI pertama yang menebak Sepi, Sedang, atau Ramai. AI kedua memperkirakan seramai apa jam-jam berikutnya. Terakhir, asisten Gemini menjawab pertanyaan pengguna dalam bahasa sehari-hari."*

**Hal yang perlu ditekankan:**
- **Filter anomali**: contohnya HP dibenturkan ke meja (lonjakan suara sesaat), HP di saku, atau GPS tidak akurat. Data seperti itu ditolak, dan aplikasi menampilkan alasannya.
- **AI 1, klasifikasi** (regresi logistik): menebak tingkat keramaian dari angka sensor, lengkap dengan persentase keyakinannya.
- **AI 2, prediksi per jam** (Random Forest): belajar pola jam, hari, dan jenis tempat. Misalnya kantin ramai jam 12, perpustakaan ramai sore. Prediksinya dikoreksi dengan skor terkini, jadi kalau hari ini lebih ramai dari biasanya, prediksi jam berikutnya ikut naik.
- **AI 3, Gemini**: *"Gemini tidak mengarang angka. Ia hanya merangkai jawaban dari angka hasil dua model kami."* Kalau internet mati, asisten tetap menjawab memakai aturan offline.
- Empat angka di bawah, cukup sebut sekilas: 1.080 contoh latih, 43 data janggal tersaring, 5.250 catatan per jam, dan nol library ML tambahan.

**Transisi:** *"Pertanyaan berikutnya: apakah AI ini benar-benar lebih baik daripada aturan sederhana?"*

---

## Slide 4 · Hasil

**Pesan inti:** AI-nya terukur, dan hasilnya jelas lebih baik daripada cara sederhana.

**Poin bicara:**
- **Klasifikasi:** *"Model kami menebak keramaian dengan tepat 87% dari waktu, sedangkan aturan manual if-else hanya 75%."* Pengujian memakai data yang tidak pernah dilihat model saat latihan.
- **Prediksi per jam:** *"Rata-rata meleset sekitar 6 poin dari skala 100. Kalau hanya memakai rata-rata per jam, melesetnya hampir dua kali lipat, sekitar 11 poin."*
- **Confusion matrix** (cukup satu kalimat): *"Kalau model salah, salahnya ke kelas tetangga, misalnya Ramai dikira Sedang. Ia hampir tidak pernah menukar Sepi dengan Ramai."*
- Tunjuk layar asisten di kanan: Gemini menjawab "Lobby Tower 2 jam 8 malam diprediksi sepi, skor 9", dan angka itu berasal dari model kami.
- **Kejujuran soal data.** Sampaikan dengan percaya diri, bukan sambil minta maaf: *"Saat ini model dilatih dengan data simulasi yang labelnya sama dengan data asli. Angka ini membuktikan seluruh alurnya bekerja. Begitu rekaman asli terkumpul, model tinggal dilatih ulang tanpa mengubah aplikasi."*

**Transisi ke demo:** *"Cukup angkanya, sekarang kita lihat langsung."*

---

## Demo langsung (3 menit)

Urutan dan kalimat pengiringnya:

1. **Peta (20 detik).** Tunjukkan marker berwarna: hijau sepi, kuning sedang, merah ramai. Geser kartu di bawah, kamera ikut pindah. Ketuk **Kantin Biologi** → Detail.
   *"Ini grafik prediksi AI untuk hari ini. Aplikasi juga menyarankan jam terbaik untuk datang."*
2. **Kontribusi (70 detik).** Ketuk "Kontribusi data sekarang" → nyalakan toggle.
   *"Sekarang sensor HP ini aktif: lokasi, gerakan, desibel, dan proximity."* Tunggu sekitar 10 detik sampai kartu Prediksi AI muncul. Ajak audiens bersuara atau bertepuk agar desibel naik dan prediksinya berubah. Kirim data, lalu buka tab Tempat: skornya berubah.
3. **Asisten (40 detik).** Ketuk "Kantin mana yang paling lega?", lalu ketik "Lobby Tower 2 sepi nggak jam 8 malam?". Setelah itu nyalakan mode pesawat dan bertanya lagi.
   *"Tanpa internet pun asisten tetap menjawab, dengan label Mode offline."*
4. **Dark mode + Profil (20 detik).** Tunjukkan bagian "AI di ANTRIAN-LIVE" di Profil: ketiga AI beserta angkanya.
5. Kembali ke slide 5.

**Kondisi jam 16.00:** Kantin Pusat sudah **Tutup** (jam bukanya 07.00–16.00). Ini justru bisa dipamerkan: *"Aplikasi tahu jam buka, jadi tempat yang tutup tidak disarankan."* Kantin Biologi masih buka sampai 17.00, Perpustakaan dan Parkir buka, Lobby Tower 2 buka 24 jam.

**Kalau ada yang tidak berjalan:**
- Tombol Kirim masih "Menunggu prediksi AI…": jendela pertama mungkin ditolak filter anomali. *"Filternya baru saja menolak data yang janggal, ini justru fitur."* Tunggu 10 detik.
- Asisten menjawab "Mode offline" padahal internet nyala: *"Ini jalur cadangan, aplikasi tetap menjawab."* Coba lagi sekali.
- Ada masalah besar: putar video cadangan `dist/ANTRIAN-LIVE-demo-cadangan.mp4`.

---

## Slide 5 · Penutup

**Pesan inti:** aplikasinya sudah berjalan, dan arah pengembangannya jelas.

**Poin bicara:**
- **Dampak:** waktu tidak habis untuk mengantre, dan keramaian menyebar ke jam-jam yang lebih sepi.
- **Langkah berikutnya:** melatih ulang model dengan data asli, sinkronisasi real-time antarperangkat lewat Firebase, notifikasi saat tempat favorit mulai sepi, lalu menjangkau kampus lain.
- **Kalimat penutup:** *"Dengan ANTRIAN-LIVE, kita datang saat lega, bukan saat penuh. Terima kasih."*

---

## Persiapan tanya jawab

| Pertanyaan | Inti jawaban |
|---|---|
| Seberapa akurat? | Klasifikasi 87% vs aturan manual 75%. Prediksi per jam meleset ±6 poin vs ±11 poin. Diuji pada data yang tidak dipakai saat latihan. |
| Datanya dari mana? | Saat ini data simulasi dengan label yang sama (Sepi/Sedang/Ramai, 5 tempat). Aplikasi sudah punya perekam data berlabel yang bisa diekspor ke CSV, jadi tinggal merekam data asli lalu melatih ulang. |
| Kenapa tidak cukup if-else? | Sudah dibandingkan: if-else 75%, model 87%. Model belajar kombinasi fitur (dB rata-rata, puncak, variasi, gerakan) yang sulit ditulis manual. |
| Kenapa regresi logistik, bukan deep learning? | Datanya kecil, modelnya harus ringan di HP dan bisa dijelaskan. Bobot modelnya dipakai untuk menampilkan alasan, misalnya "suara tenang, rata-rata 37 dB". Pohon keputusan juga dicoba dan hasilnya 84%. |
| Kenapa Random Forest untuk prediksi? | Bisa menangkap pola tidak linear, seperti Jumat siang dan akhir pekan, yang tidak bisa ditangkap rata-rata per jam. |
| Bagaimana privasi mikrofon? | Hanya angka desibel. Audio tidak direkam, tidak disimpan, tidak dikirim. Tidak ada akun dan nama. Izin diminta hanya saat fitur dipakai. |
| Bagaimana kalau belum ada pengguna di sebuah tempat? | Masalah cold start ditangani model prediksi per jam: tanpa data live, aplikasi tetap bisa memperkirakan dari pola jam dan hari. |
| Bagaimana kalau ada yang mengirim data palsu? | Filter anomali menolak data janggal, termasuk yang jauh berbeda dari sampel lain di tempat yang sama. Ke depan bisa ditambah batas per perangkat. |
| Apa bedanya dengan Google Maps? | Google memakai rata-rata historis untuk tempat besar. Kami memakai data saat ini dari pengguna di lokasi, untuk fasilitas kampus yang kecil. |
| Gemini mengarang jawaban? | Tidak. Gemini hanya menerima data JSON dari model kami dan diberi instruksi untuk menjawab hanya dari data itu. Kalau gagal atau offline, otomatis beralih ke aturan. |
| Materi kuliah apa yang dipakai? | Jetpack Compose, Navigation, ViewModel + StateFlow, sensor (GPS, accelerometer, mikrofon, proximity), izin runtime, peta OSM, koneksi jaringan, dark mode. |

**Kalau tidak tahu jawabannya:** *"Pertanyaan bagus, itu belum kami uji. Dugaan saya …, dan itu masuk rencana pengembangan."* Jujur lebih baik daripada mengarang.

---

## Checklist sebelum maju

- [ ] Angka survei di slide 1 sudah diisi (ganti `[__ dari __]`).
- [ ] HP terisi penuh, mode Jangan Ganggu aktif, kecerahan maksimal.
- [ ] Izin lokasi dan mikrofon sudah diberikan (supaya tidak muncul dialog saat demo).
- [ ] Asisten sudah dibuka sekali dan menjawab via Gemini (koneksi siap).
- [ ] Mode terang aktif di awal (dark mode ditunjukkan saat demo).
- [ ] Video cadangan sudah ada di laptop dan bisa langsung diputar.
- [ ] Gladi minimal satu kali dengan stopwatch.
