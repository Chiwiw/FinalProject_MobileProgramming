"""Membuat dataset DUMMY skor keramaian PER JAM untuk melatih model prediksi (M3).

Satu baris = skor keramaian 0..100 sebuah tempat pada satu jam (07..21) di satu tanggal.
Pola yang ditanam (asumsi, BUKAN pengukuran):
- Profil harian per kategori (kantin puncak makan siang, perpustakaan sore, lobi pergantian kelas, parkir pagi & sore)
- Efek hari: Jumat siang sepi saat salat Jumat lalu ramai sesudahnya, Sabtu jauh lebih sepi, Minggu nyaris kosong
- Jam buka: di luar jam buka skor mendekati 0
- Gangguan acak yang BERKORELASI antar jam (AR(1)): kalau jam ini lebih ramai dari biasanya,
  jam berikutnya cenderung ikut lebih ramai. Inilah yang dimanfaatkan koreksi "skor terkini".

Jalankan:  python ml/generate_hourly.py
"""
import argparse
from datetime import date, timedelta
from pathlib import Path

import numpy as np
import pandas as pd

HOURS = list(range(7, 22))

# id, kategori, skala, jam buka, jam tutup (selaras dengan SeedData.kt)
PLACES = [
    ("kantin-biologi", "CANTEEN", 1.00, 7.0, 17.0),
    ("perpustakaan", "LIBRARY", 1.00, 7.5, 20.0),
    ("lobby-tower2", "LOBBY", 1.00, 6.0, 21.0),
    ("parkir-motor-elektro", "PARKING", 1.00, 6.0, 21.0),
    ("kantin-pusat", "CANTEEN", 1.10, 7.0, 16.0),
]

# Profil per kategori: daftar (jam puncak, tinggi, lebar)
PROFILE = {
    "CANTEEN": [(9.5, 35, 1.0), (12.2, 85, 1.1), (15.5, 40, 1.2)],
    "LIBRARY": [(10.0, 50, 1.6), (14.5, 78, 1.8), (18.5, 35, 1.2)],
    "LOBBY": [(7.3, 72, 0.7), (9.8, 45, 0.8), (12.8, 68, 0.9), (15.4, 55, 0.8)],
    "PARKING": [(7.4, 88, 1.0), (12.5, 45, 1.5), (16.6, 72, 1.0)],
}
DAY_FACTOR = {1: 1.0, 2: 1.0, 3: 1.0, 4: 0.95, 5: 0.85, 6: 0.35, 7: 0.12}


def base_score(category: str, hour: int, dow: int) -> float:
    v = max(h * np.exp(-((hour - c) ** 2) / (2 * w * w)) for c, h, w in PROFILE[category])
    v = v * DAY_FACTOR[dow] + 6
    if dow == 5 and category != "LIBRARY":  # Jumat: salat Jumat ~11.30-13.00
        if hour == 12:
            v *= 0.45
        elif hour == 13:
            v *= 1.25
    return v


def generate(weeks: int, start: date, seed: int) -> pd.DataFrame:
    rng = np.random.default_rng(seed)
    rows = []
    for d in range(weeks * 7):
        day = start + timedelta(days=d)
        dow = day.isoweekday()
        for pid, cat, scale, open_h, close_h in PLACES:
            noise = rng.normal(0, 8)
            for hour in HOURS:
                noise = 0.65 * noise + rng.normal(0, 7)  # AR(1): gangguan terbawa ke jam berikutnya
                is_open = open_h <= hour + 0.5 <= close_h
                score = base_score(cat, hour, dow) * scale + noise if is_open else rng.uniform(0, 4)
                rows.append(dict(
                    date=day.isoformat(), week=d // 7, placeId=pid, category=cat,
                    hour=hour, dayOfWeek=dow, isWeekend=int(dow >= 6),
                    score=int(np.clip(round(score), 0, 100)),
                ))
    return pd.DataFrame(rows)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--weeks", type=int, default=10)
    ap.add_argument("--start", default="2026-09-07", help="Senin pertama (awal semester ganjil)")
    ap.add_argument("--seed", type=int, default=7)
    ap.add_argument("--out", default=str(Path(__file__).parent / "data" / "hourly" / "synthetic_hourly.csv"))
    args = ap.parse_args()
    df = generate(args.weeks, date.fromisoformat(args.start), args.seed)
    Path(args.out).parent.mkdir(parents=True, exist_ok=True)
    df.to_csv(args.out, index=False)
    print(f"{len(df)} baris ({df['date'].nunique()} hari x {df['placeId'].nunique()} tempat x {len(HOURS)} jam) -> {args.out}")


if __name__ == "__main__":
    main()
