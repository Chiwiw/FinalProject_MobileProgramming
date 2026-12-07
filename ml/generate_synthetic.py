"""Membuat dataset DUMMY (sintetis) dengan skema yang sama persis dengan CSV perekam di aplikasi (M1).

Dipakai sementara sampai data asli dari HP tersedia. Asumsi distribusi (dB relatif ponsel, bukan dB SPL):
- Sepi   : rata-rata ~38 dB, suara stabil, kebanyakan diam
- Sedang : rata-rata ~53 dB, campuran diam/antri/jalan
- Ramai  : rata-rata ~66 dB, naik-turun, banyak antri/jalan
Data dibuat per "sesi" (beberapa jendela berurutan di tempat yang sama) agar mirip rekaman nyata,
diberi tumpang tindih antar kelas, ~4% label salah, dan ~3% jendela anomali (HP di saku, lonjakan, GPS buruk).

Jalankan:  python ml/generate_synthetic.py
"""
import argparse
from pathlib import Path

import numpy as np
import pandas as pd

HEADER = ["label", "placeId", "category", "hour", "dayOfWeek", "dbMean", "dbStd", "dbMax", "dbP90",
          "accelVar", "activity", "gpsAccuracyM", "ts", "session"]

PLACES = [
    ("kantin-biologi", "CANTEEN"),
    ("perpustakaan", "LIBRARY"),
    ("lobby-tower2", "LOBBY"),
    ("parkir-motor-elektro", "PARKING"),
    ("kantin-pusat", "CANTEEN"),
]

# (rata-rata dB sesi, sd antar sesi, std dB dalam jendela, peluang aktivitas STILL/QUEUEING/WALKING)
PROFILE = {
    "QUIET":    dict(db=38.0, db_sd=4.5, std=2.6, act=[0.70, 0.20, 0.10]),
    "MODERATE": dict(db=53.0, db_sd=5.0, std=4.4, act=[0.40, 0.40, 0.20]),
    "BUSY":     dict(db=66.0, db_sd=5.5, std=6.0, act=[0.25, 0.50, 0.25]),
}
ACTIVITIES = ["STILL", "QUEUEING", "WALKING"]
# variansi percepatan (m/s^2)^2: median lognormal per aktivitas
ACCEL_MEDIAN = {"STILL": 0.015, "QUEUEING": 0.35, "WALKING": 3.0}
NEIGHBOR = {"QUIET": ["MODERATE"], "MODERATE": ["QUIET", "BUSY"], "BUSY": ["MODERATE"]}


def window(rng, label, session_db, activity):
    p = PROFILE[label]
    db_mean = session_db + rng.normal(0, 2.0)
    db_std = max(0.6, rng.gamma(shape=6.0, scale=p["std"] / 6.0))
    db_p90 = db_mean + 1.28 * db_std + rng.normal(0, 0.8)
    db_max = db_p90 + abs(rng.normal(2.5 + 0.6 * db_std, 2.0))
    accel = float(rng.lognormal(np.log(ACCEL_MEDIAN[activity]), 0.7))
    return db_mean, db_std, db_max, db_p90, accel


def make_anomaly(rng, row):
    kind = rng.choice(["pocket", "spike", "gps"])
    if kind == "pocket":
        row.update(activity="WALKING", dbMean=rng.uniform(16, 27), dbStd=rng.uniform(0.2, 0.9))
        row["dbP90"] = row["dbMean"] + 1.0
        row["dbMax"] = row["dbP90"] + 1.0
        row["accelVar"] = float(rng.lognormal(np.log(3.0), 0.5))
    elif kind == "spike":
        row.update(activity="STILL")
        row["dbMax"] = row["dbP90"] + rng.uniform(22, 35)
    else:
        row["gpsAccuracyM"] = round(float(rng.uniform(60, 200)), 2)
    return row


def generate(sessions_per_label: int, windows_per_session: int, seed: int) -> pd.DataFrame:
    rng = np.random.default_rng(seed)
    rows = []
    t0 = 1796600000000  # Des 2026, cap waktu hanya penanda urutan
    sid = 0
    for label, p in PROFILE.items():
        for _ in range(sessions_per_label):
            sid += 1
            place, category = PLACES[rng.integers(len(PLACES))]
            hour = int(rng.integers(7, 21))
            dow = int(rng.integers(1, 8))
            session_db = rng.normal(p["db"], p["db_sd"])
            for w in range(windows_per_session):
                activity = rng.choice(ACTIVITIES, p=p["act"])
                db_mean, db_std, db_max, db_p90, accel = window(rng, label, session_db, activity)
                row = dict(
                    label=label, placeId=place, category=category, hour=hour, dayOfWeek=dow,
                    dbMean=db_mean, dbStd=db_std, dbMax=db_max, dbP90=db_p90, accelVar=accel,
                    activity=activity, gpsAccuracyM=round(float(rng.uniform(3, 25)), 2),
                    ts=t0 + sid * 3_600_000 + w * 10_000, session=sid,
                )
                if rng.random() < 0.03:
                    row = make_anomaly(rng, row)
                if rng.random() < 0.04:  # pelabel manusia kadang salah menilai
                    row["label"] = rng.choice(NEIGHBOR[label])
                rows.append(row)
    df = pd.DataFrame(rows, columns=HEADER)
    for c in ["dbMean", "dbStd", "dbMax", "dbP90"]:
        df[c] = df[c].round(2)
    df["accelVar"] = df["accelVar"].round(5)
    return df


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--sessions", type=int, default=60, help="sesi per label")
    ap.add_argument("--windows", type=int, default=6, help="jendela 10 detik per sesi")
    ap.add_argument("--seed", type=int, default=42)
    ap.add_argument("--out", default=str(Path(__file__).parent / "data" / "synthetic_crowd.csv"))
    args = ap.parse_args()
    df = generate(args.sessions, args.windows, args.seed)
    Path(args.out).parent.mkdir(parents=True, exist_ok=True)
    df.to_csv(args.out, index=False)
    print(f"{len(df)} baris -> {args.out}")
    print(df["label"].value_counts().to_string())


if __name__ == "__main__":
    main()
