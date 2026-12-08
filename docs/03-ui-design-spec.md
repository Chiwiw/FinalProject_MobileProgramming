# 03 — UI Design Spec

Tujuan: terasa seperti produk sungguhan, bukan tugas kuliah. Bersih, hangat, informatif sekilas.

## Prinsip
1. **Status terbaca sekilas:** warna + label + angka, bukan warna saja (aksesibilitas).
2. **Satu aksi utama per layar.**
3. **Ruang napas:** padding 16dp, jarak antar kartu 12dp, sudut besar membulat.
4. **Live terasa hidup:** titik LIVE berkedip, gauge beranimasi, perubahan skor halus.
5. **Konsisten:** semua lewat token di `ui/theme/` dan komponen di `ui/components/`.

## Token
| Token | Light | Dark |
|---|---|---|
| Primary (indigo) | #4F46E5 | #818CF8 |
| Secondary (teal) | #0D9488 | #2DD4BF |
| Background | #F6F7FB | #0B1020 |
| Surface (kartu) | #FFFFFF | #131A33 |
| Status Sepi | #16A34A | sama |
| Status Sedang | #F59E0B | sama |
| Status Ramai | #EF4444 | sama |
Skor → level: < 35 Sepi, 35–69 Sedang, ≥ 70 Ramai. Bentuk: kecil 10dp, sedang 16dp, besar 24dp, ekstra 32dp (chip/search pill).
Tipografi: Headline Bold 30/24, Title SemiBold 20/16, Body 16/14, Label 12. Font kustom (Plus Jakarta Sans/Inter) opsional di M5.

## AI harus terlihat
Setiap hasil model ditandai label kecil "Prediksi AI" dan menampilkan keyakinan (mis. "Ramai · 82% yakin") serta alasan singkat ("bising 71 dB, banyak gerak kecil"). Sampel yang ditolak filter anomali ditampilkan dengan alasannya, bukan disembunyikan.

## Layar
**Peta (Home).** Peta penuh. Atas: pill "● ANTRIAN-LIVE keramaian sekarang" + chip kategori. Bawah: carousel `PlaceCard` (lebar 300dp). Marker berwarna sesuai level. Ketuk marker → kartu terkait terpilih; ketuk info window → detail.
**Tempat.** Judul besar, search pill, chip kategori, daftar kartu urut paling sepi. Kosong: `EmptyState`.
**Detail.** Hero gradient (warna level, 22%) → nama, kategori, jam; `CrowdGauge` + badge + jumlah kontributor + "diperbarui X mnt lalu". Kartu "Prediksi hari ini" (`ForecastChart`, jam sekarang menonjol). Kartu hijau-teal "Waktu terbaik berkunjung". Tombol utama "Kontribusi data sekarang".
**Kontribusi.** Kartu toggle (primaryContainer) → 4 `SensorTile` (GPS, Accelerometer, Mikrofon, Proximity; aktif = ikon berwarna) → kartu "Prediksi AI" live (level, keyakinan, alasan, status anomali) → chip "Mode demo" → kartu privasi (ikon gembok) → tombol kirim → konfirmasi terkirim. Bagian "Rekam data latih" (pilih label, jumlah jendela terekam, ekspor CSV).
**Asisten.** Bubble chat (user: primary, asisten: surface), chip saran pertanyaan, input pill, indikator mengetik, penanda kecil "Gemini" / "Mode offline".
**Profil.** Pengaturan tema; poin dan leaderboard opsional (M7).

## State wajib per layar
Loading (skeleton), Empty (ikon + judul + saran), Error (pesan ramah + tombol coba lagi), Izin ditolak (jelaskan alasan + tombol ke pengaturan).

## Copywriting (nada ramah, singkat)
"Perpustakaan sedang lega" · "Paling sepi sekitar 13.00–14.00" · "Terima kasih sudah berkontribusi!" · Error: "Yah, gagal memuat. Coba lagi ya."

## Checklist kualitas UI (cek tiap milestone UI)
- [ ] Light dan dark sama-sama enak dilihat
- [ ] Tidak ada teks terpotong di layar kecil / font scale 130%
- [ ] Tidak ada warna/dp acak; semua dari token
- [ ] Setiap tombol ≥ 48dp dan punya feedback sentuhan
- [ ] Semua ikon bermakna punya contentDescription
- [ ] Animasi ≤ 400ms kecuali gauge/loading
- [ ] Screenshot layar ini layak masuk slide
