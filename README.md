# ANTRIAN-LIVE

Aplikasi estimasi dan prediksi keramaian tempat umum/fasilitas kampus berbasis AI, dengan data crowdsourced dari sensor **GPS, Accelerometer, dan Mikrofon**. Final project Pemrograman Mobile.

Ini adalah **scaffold awal**: UI dasar + data palsu + sensor sudah tersambung, siap dikerjakan per milestone.

## Mulai cepat
1. Buka folder ini di **Android Studio** (Ladybug atau lebih baru, JDK 17). Biarkan Gradle sync.
2. Salin `local.properties.example` menjadi `local.properties`, isi `MAPS_API_KEY` (Maps SDK for Android).
3. Run di perangkat sungguhan (disarankan, untuk sensor) atau emulator.
4. Lanjutkan sesuai `docs/02-milestones.md`. Jika memakai Claude Code, `AGENTS.md` dibaca otomatis lewat `CLAUDE.md`.

## Status scaffold
Sudah ada: tema + komponen UI, 5 tab (Peta, Tempat, Kontribusi, Asisten, Profil) plus halaman detail, sensor GPS/accelerometer/mikrofon, skor keramaian awal, asisten berbasis aturan.
Belum ada: Firebase, model prediksi sungguhan, Gemini, notifikasi, offline cache, ikon aplikasi. Semuanya ada di milestone.
Catatan: kode belum pernah dikompilasi di sini. Error kecil saat sync pertama itu wajar dan ditangani di M0.
