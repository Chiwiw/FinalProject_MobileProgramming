# 07 — Skrip Presentasi ANTRIAN-LIVE

Skrip ini untuk **dipahami, bukan dihafal kata per kata**. Tiap slide punya satu *pesan inti*. Kalau pesan inti itu tersampaikan, slide tersebut berhasil, apa pun kata-kata yang kamu pakai.

Deck: `ANTRIAN-LIVE - Presentasi.pptx` (11 slide). Cover dan penutup memakai template ITS. Slide isi disusun ulang mengikuti **tiga hal yang dinilai: background, UI/UX, dan kecanggihan aplikasi**. Label kecil di atas judul tiap slide (BACKGROUND, UI/UX, KECANGGIHAN) menunjukkan bagian mana yang sedang dibahas.

---

## Benang merah (ingat ini kalau semua yang lain lupa)

> **"Kita selalu baru tahu tempat itu ramai setelah sampai. ANTRIAN-LIVE memberi tahu lebih dulu, memakai GPS, tiga sensor HP, dan AI yang kami latih sendiri."**

Satu cerita, tiga babak (sama dengan aspek penilaian):

1. **Background** (slide 2–3): masalahnya nyata, dan solusinya sederhana untuk pengguna.
2. **UI/UX** (slide 4–5): aplikasinya rapi, konsisten, dan AI-nya terlihat.
3. **Kecanggihan** (slide 6–9): sensor, dua model AI buatan sendiri, filter anomali, dan asisten Gemini.

Lalu **demo** (slide 10) dan **penutup** (slide 11).

## Pembagian waktu (±10 menit + tanya jawab)

| Slide | Waktu | Catatan |
|---|---|---|
| 1 · Judul | 15 detik | Nama aplikasi dan anggota |
| 2 · Background | 1 menit | Bangun rasa "iya, aku juga pernah" |
| 3 · Solusi | 45 detik | Tiga langkah, satu kalimat per langkah |
| 4 · UI/UX: lima layar | 40 detik | Biarkan gambar yang bicara |
| 5 · UI/UX: prinsip desain | 45 detik | Empat poin, tunjuk HP terang vs gelap |
| 6 · Sensor | 1 menit | Satu kalimat per sensor |
| 7 · AI | 1,5 menit | **Bagian terpenting untuk nilai kecanggihan** |
| 8 · Keandalan | 45 detik | Tunjuk kotak merah "ditolak" |
| 9 · Asisten | 40 detik | Gemini tidak mengarang angka |
| 10 · Demo | 3 menit | Lihat bagian Demo |
| 11 · Terima kasih | 20 detik | Tutup dengan kalimat kunci |

Kalau waktunya lebih pendek, singkat slide 3, 4, dan 9. **Jangan memotong slide 2, 5, dan 7**: masing-masing mewakili satu aspek penilaian.

---

## Slide 1 · Judul

**Pesan inti:** perkenalan singkat, langsung ke inti.

*"Selamat pagi/siang. Kami Dimas, Daniswara, dan Hanif, membawakan ANTRIAN-LIVE: aplikasi yang memprediksi keramaian tempat umum memakai sensor HP dan AI."*

---

## Slide 2 · Background: "Baru tahu ramai setelah sampai"

**Pesan inti:** semua orang pernah kecele datang ke tempat yang penuh, dan fasilitas kampus belum dipantau siapa pun.

**Pembuka (pilih salah satu):**
- Pertanyaan: *"Siapa di sini yang pernah jalan ke kantin, sampai sana antreannya panjang, lalu balik lagi?"* Tunggu sebentar.
- Cerita singkat: *"Minggu lalu saya ke perpustakaan mau belajar, ternyata semua kursi penuh. Lima belas menit terbuang hanya untuk jalan."*

**Poin bicara (ikuti urutan slide):**
- Kiri, tiga contoh dekat: kantin saat jam istirahat, perpustakaan menjelang ujian, parkir motor pagi hari.
- Kartu putih, kenapa belum terpecahkan: Google Maps punya "jam sibuk", tapi itu rata-rata historis untuk tempat besar. Kantin jurusan atau parkiran motor tidak dipantau siapa pun, apalagi kondisinya *saat ini*.
- Kartu kuning, ide kami: *"HP orang yang sedang ada di lokasi menjadi sensornya, lalu AI menghitung keramaiannya."*

**Transisi:** *"Bagi pengguna, caranya cukup tiga langkah."*

---

## Slide 3 · Solusi: "Cek keramaian sebelum berangkat"

**Pesan inti:** data datang dari pengunjung di lokasi, AI-nya jalan di HP, hasilnya bisa dilihat semua orang.

Satu kalimat per langkah:
1. *"Pengunjung yang sedang di lokasi cukup menyalakan satu tombol, Bagikan kondisi sekitar. GPS dan tiga sensor membaca sekitar secara anonim."*
2. *"AI di HP menilai tiap 10 detik: Sepi, Sedang, atau Ramai, lengkap dengan persen yakin."*
3. *"Hasilnya muncul untuk semua orang: peta berwarna, jam paling lega hari ini, dan asisten untuk bertanya."*

Tunjuk dua HP di kanan: peta dan daftar tempat yang diurutkan dari yang paling sepi.

**Transisi:** *"Sekarang kita lihat tampilannya."*

---

## Slide 4 · UI/UX: "Lima layar, satu alur yang jelas"

**Pesan inti:** biarkan gambarnya bicara, cukup sebut alurnya.

*"Alurnya: buka Peta, warna titik langsung menunjukkan keramaian. Tab Tempat mengurutkan dari yang paling sepi. Ketuk satu tempat, Detail menampilkan grafik prediksi AI per jam dan waktu terbaik berkunjung. Kontribusi menampilkan empat sensor yang terbaca langsung. Asisten bisa ditanya pakai bahasa santai."*

---

## Slide 5 · UI/UX: "Rapi, konsisten, dan AI selalu terlihat"

**Pesan inti:** aplikasinya bukan sekadar jalan, tapi dirancang dengan aturan desain yang jelas.

Sebut empat poin di slide:
- **Satu bahasa warna:** hijau sepi, kuning sedang, merah ramai. Sama di peta, daftar, grafik, dan lencana, jadi pengguna tidak perlu belajar ulang.
- **AI tidak disembunyikan:** setiap hasil AI ditandai ikon kilau, lengkap dengan alasan (misalnya "suara tenang, rata-rata 36 dB") dan nama modelnya.
- **Mode terang dan gelap:** tunjuk dua HP di kanan. *"Layar yang sama, warna keramaiannya tetap terbaca."* Semua warna berasal dari satu tema Material 3.
- **Ramah untuk semua:** bahasa santai, tombol minimal 48 dp, label untuk pembaca layar, dan setiap layar punya tampilan saat memuat, kosong, dan error.

**Transisi:** *"Itu tampilannya. Sekarang yang di balik layar: kecanggihannya, mulai dari sensor."*

---

## Slide 6 · Kecanggihan · Sensor: "GPS + 3 sensor, dibaca bersamaan"

**Pesan inti:** tiap sensor punya tugas jelas, dan semuanya digabung jadi satu input AI.

Satu kalimat per kartu:
- **GPS:** *"Tiap tempat punya radius 50 sampai 80 meter. Begitu kita masuk radius itu, aplikasi otomatis tahu kita di tempat mana."*
- **Accelerometer:** *"Dari seberapa banyak HP bergoyang tiap 2 detik, aplikasi tahu kita diam, mengantre, atau berjalan."*
- **Mikrofon:** tegaskan privasinya. *"Kami hanya membaca angka desibel, suara tidak pernah direkam."* Tiap 250 ms dihitung, lalu diringkas jadi rata-rata, puncak, dan persentil 90.
- **Proximity:** *"Kalau HP di saku, mikrofonnya teredam dan angkanya menipu. Proximity mendeteksi itu, jadi datanya ditolak sebelum masuk AI."*

Tunjuk pita biru di bawah: *"Semua sensor ditulis sebagai Kotlin Flow, digabung tiap 10 detik jadi satu jendela fitur untuk AI."* Tunjuk HP di kanan: ini layar Kontribusi dengan keempat sensor menyala.

---

## Slide 7 · Kecanggihan · AI: "Tiga lapis AI, dua kami latih sendiri"

**Pesan inti:** ini bukan aplikasi yang sekadar memanggil API AI. **Dua model kami latih sendiri** dan berjalan langsung di HP, lalu Gemini merangkai jawabannya.

**Ceritakan seperti satu alur:**
*"Tiap 10 detik, fitur sensor masuk ke AI pertama yang menebak keramaian saat ini. AI kedua memperkirakan keramaian jam-jam berikutnya. Gemini menjawab pertanyaan pengguna memakai hasil keduanya."*

**Per kartu (sebut angka besarnya):**
1. **87%**: klasifikasi dengan regresi logistik dari 5 fitur sensor (rata-rata, simpangan, puncak, dan persentil 90 level dB, ditambah gerakan). Aturan if-else biasa hanya 75%.
2. **±6**: Random Forest 30 pohon memprediksi skor keramaian per jam dari pola jam, hari, dan jenis tempat, lalu dikoreksi dengan skor terkini. Rata-rata hanya meleset 6 poin dari skala 100, cara rata-rata biasa meleset 11.
3. **2 jalur**: online lewat Gemini, offline tetap menjawab dengan aturan.

Tunjuk pita kuning: *"Model dilatih di Python dengan scikit-learn, bobotnya diekspor ke JSON, lalu dihitung di HP dengan Kotlin murni. Tanpa library ML dan tanpa internet."*

**Kejujuran soal data** (sampaikan dengan percaya diri): *"Saat ini model dilatih dengan data simulasi berlabel. Aplikasi sudah punya perekam data latih yang bisa diekspor ke CSV, jadi begitu data asli terkumpul, model tinggal dilatih ulang tanpa mengubah aplikasi."*

---

## Slide 8 · Kecanggihan · Keandalan: "AI yang tahu kapan data tidak bisa dipercaya"

**Pesan inti:** AI yang bagus bukan cuma menebak, tapi juga tahu kapan tidak boleh menebak.

- **Filter anomali:** sebelum masuk model, tiap jendela 10 detik diperiksa: HP tertutup, lonjakan suara sesaat, akurasi GPS buruk, atau angka yang jauh berbeda dari pengguna lain di tempat yang sama. Yang janggal ditolak.
- Tunjuk kotak merah di kanan: *"Ini hasil tes asli. Proximity tertutup, filter menolak datanya dan menulis alasannya."*
- **Bisa dijelaskan:** tiap tebakan disertai persen yakin dan alasannya.
- **Privasi:** mikrofon hanya angka dB, lokasi hanya dibaca saat tombol aktif, tanpa akun.

---

## Slide 9 · Kecanggihan · Asisten: "Tanya keramaian pakai bahasa sehari-hari"

**Pesan inti:** Gemini tidak mengarang angka.

- *"Sebelum bertanya ke Gemini, aplikasi mengirim tiga hal: skor terkini tiap tempat, prediksi per jam dari Random Forest, dan jam buka. Gemini diperintahkan menjawab hanya dari data itu."*
- Tunjuk HP di kiri: contoh jawaban asli untuk "Kantin mana yang paling lega?".
- *"Kalau internet putus, asisten otomatis pindah ke jawaban berbasis aturan dengan label Mode offline. Demo tidak pernah macet."*

**Transisi:** *"Langsung kita coba."*

---

## Slide 10 · Demo (3 menit)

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
5. **Profil (10 detik, opsional).** Tunjukkan bagian "AI di ANTRIAN-LIVE": ketiga AI beserta angkanya. Kembali ke slide 11.

**Soal jam buka:** kantin tutup sore hari (Kantin Pusat 16.00, Kantin Biologi 17.00). Kalau demonya sore, pamerkan justru itu: *"Aplikasi tahu jam buka, jadi tempat yang tutup tidak disarankan."* Lobby Tower 2 buka 24 jam, jadi selalu aman untuk demo.

**Kalau ada yang tidak berjalan:**
- Tombol Kirim masih "Menunggu prediksi AI…": jendela pertama mungkin ditolak filter anomali. *"Filternya baru saja menolak data yang janggal, ini justru fitur."* Tunggu 10 detik.
- Proximity tidak berubah: sensornya ada di dekat kamera depan. Tutup area itu, bukan tengah layar.
- Asisten menjawab "Mode offline" padahal internet nyala: *"Ini jalur cadangan, aplikasi tetap menjawab."* Coba lagi sekali.
- Ada masalah besar: putar video cadangan `dist/ANTRIAN-LIVE-demo-cadangan.mp4`.

---

## Slide 11 · Terima kasih

**Pesan inti:** aplikasinya sudah berjalan, dan arah pengembangannya jelas.

- **Langkah berikutnya** (satu kalimat): melatih ulang model dengan data asli, sinkronisasi antarperangkat lewat Firebase, dan notifikasi saat tempat favorit mulai sepi.
- **Kalimat penutup:** *"Dengan ANTRIAN-LIVE, kita datang saat lega, bukan saat penuh. Terima kasih."*

---

## Persiapan tanya jawab

| Pertanyaan | Inti jawaban |
|---|---|
| Sensornya apa saja? | GPS ditambah tiga sensor: accelerometer, mikrofon, dan proximity. |
| Kenapa proximity? Bukannya tidak berhubungan dengan keramaian? | Proximity tidak mengukur keramaian, tapi menjaga agar data mikrofon tidak menipu. HP di saku membuat dB rendah, padahal tempatnya bisa ramai. Data seperti itu ditolak sebelum masuk AI. |
| Seberapa akurat? | Klasifikasi 87% vs aturan manual 75%. Prediksi per jam meleset ±6 poin vs ±11 poin. Diuji pada data yang tidak dipakai saat latihan. |
| Datanya dari mana? | Saat ini data simulasi dengan label yang sama (Sepi/Sedang/Ramai). Aplikasi sudah punya perekam data berlabel yang bisa diekspor ke CSV, jadi tinggal merekam data asli lalu melatih ulang. |
| Kenapa tidak cukup if-else? | Sudah dibandingkan: if-else 75%, model 87%. Model belajar kombinasi fitur (dB rata-rata, puncak, variasi, gerakan) yang sulit ditulis manual. |
| Kenapa regresi logistik, bukan deep learning? | Datanya kecil, modelnya harus ringan di HP dan bisa dijelaskan. Bobot modelnya dipakai untuk menampilkan alasan, misalnya "suara tenang, rata-rata 37 dB". Pohon keputusan juga dicoba dan hasilnya 84%. |
| Kenapa Random Forest untuk prediksi? | Bisa menangkap pola tidak linear, seperti Jumat siang dan akhir pekan, yang tidak bisa ditangkap rata-rata per jam. |
| Kenapa model dijalankan di HP, bukan di server? | Lebih cepat, tetap jalan tanpa internet, dan data sensor mentah tidak perlu dikirim ke mana pun. |
| Bagaimana privasi mikrofon? | Hanya angka desibel. Audio tidak direkam, tidak disimpan, tidak dikirim. Tidak ada akun dan nama. Izin diminta hanya saat fitur dipakai. |
| Bagaimana kalau belum ada pengguna di sebuah tempat? | Model prediksi per jam tetap bisa memperkirakan dari pola jam, hari, dan jenis tempat. |
| Bagaimana kalau ada yang mengirim data palsu? | Filter anomali menolak data janggal, termasuk yang jauh berbeda dari sampel lain di tempat yang sama. Ke depan bisa ditambah batas per perangkat. |
| Apa bedanya dengan Google Maps? | Google memakai rata-rata historis untuk tempat besar. Kami memakai data saat ini dari pengguna di lokasi, untuk fasilitas kampus yang kecil. |
| Gemini mengarang jawaban? | Tidak. Gemini hanya menerima data dari model kami dan diberi instruksi untuk menjawab hanya dari data itu. Kalau gagal atau offline, otomatis beralih ke aturan. |
| Desain UI-nya pakai apa? | Jetpack Compose dengan Material 3. Warna, huruf, dan bentuk diatur dari satu tema, jadi mode gelap dan konsistensi warna didapat otomatis. |
| Materi kuliah apa yang dipakai? | Jetpack Compose, Navigation, ViewModel + StateFlow, sensor (GPS, accelerometer, mikrofon, proximity), izin runtime, peta OSM, koneksi jaringan, dark mode. |

**Kalau tidak tahu jawabannya:** *"Pertanyaan bagus, itu belum kami uji. Dugaan saya …, dan itu masuk rencana pengembangan."* Jujur lebih baik daripada mengarang.

---

## Checklist sebelum maju

- [ ] APK terbaru sudah terpasang di HP demo.
- [ ] HP terisi penuh, mode Jangan Ganggu aktif, kecerahan maksimal.
- [ ] Izin lokasi dan mikrofon sudah diberikan (supaya tidak muncul dialog saat demo).
- [ ] Sudah dicoba sekali: menutup sensor proximity mengubah kartu jadi "Tertutup".
- [ ] Asisten sudah dibuka sekali dan menjawab via Gemini (koneksi siap).
- [ ] Mode terang aktif di awal (mode gelap ditunjukkan lewat slide 5).
- [ ] Video cadangan sudah ada di laptop dan bisa langsung diputar.
- [ ] Gladi minimal satu kali dengan stopwatch.
