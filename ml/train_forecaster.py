"""Melatih model PREDIKSI keramaian per jam (M3) + koreksi skor terkini.

Model = dua bagian yang mudah dijelaskan:
1. Random Forest: pola umum skor dari [jam, hari, akhir pekan, kategori tempat].
2. Koreksi skor terkini: selisih skor SEKARANG dengan tebakan model diteruskan ke jam berikutnya
   dan meluruh: prediksi(jam+k) = RF(jam+k) + phi^k * (skor_sekarang - RF(jam_sekarang)).
   phi dipelajari dari data (korelasi selisih antar jam berurutan).

Evaluasi jujur: latih di minggu-minggu awal, uji di 2 minggu TERAKHIR (data masa depan yang belum dilihat).
Dibandingkan dengan:
- "Profil jam" (rata-rata skor per kategori x jam) = cara lama yang dipakai SeedData
- "Skor tetap" (anggap keramaian sekarang tidak berubah)

Jalankan:  python ml/train_forecaster.py
Hasil:     app/src/main/assets/crowd_forecaster.json, ml/reports/forecaster_report.md, ml/reports/forecast_example.png
"""
import argparse
import json
from datetime import datetime
from pathlib import Path

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
import numpy as np
import pandas as pd
from sklearn.ensemble import RandomForestRegressor

ROOT = Path(__file__).resolve().parent
REPO = ROOT.parent
CATEGORIES = ["CANTEEN", "LIBRARY", "LOBBY", "PARKING"]
FEATURES = ["hour", "dayOfWeek", "isWeekend"] + [f"cat_{c}" for c in CATEGORIES]
HORIZONS = [1, 2, 3]
DAY_NAMES = {1: "Sen", 2: "Sel", 3: "Rab", 4: "Kam", 5: "Jum", 6: "Sab", 7: "Min"}


def features(df: pd.DataFrame) -> np.ndarray:
    """Urutan fitur HARUS sama dengan ForestForecaster.kt featuresOf()."""
    out = df[["hour", "dayOfWeek", "isWeekend"]].copy()
    for c in CATEGORIES:
        out[f"cat_{c}"] = (df["category"] == c).astype(int)
    return out[FEATURES].to_numpy(dtype=float)


def export_tree(est) -> dict:
    t = est.tree_
    return {
        "left": t.children_left.tolist(),
        "right": t.children_right.tolist(),
        "feature": t.feature.tolist(),
        "threshold": [round(float(v), 4) for v in t.threshold],
        "value": [round(float(v), 4) for v in t.value[:, 0, 0]],
    }


def estimate_phi(df: pd.DataFrame, resid_col: str) -> float:
    """Kemiringan (lewat titik nol) selisih jam t+1 terhadap selisih jam t, dalam hari & tempat yang sama."""
    xs, ys = [], []
    for _, g in df.sort_values("hour").groupby(["date", "placeId"]):
        r = g[resid_col].to_numpy()
        xs.append(r[:-1])
        ys.append(r[1:])
    x, y = np.concatenate(xs), np.concatenate(ys)
    return float(np.clip((x * y).sum() / (x * x).sum(), 0.0, 0.95))


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--data", default=str(ROOT / "data" / "hourly"))
    ap.add_argument("--test-weeks", type=int, default=2)
    ap.add_argument("--out", default=str(REPO / "app" / "src" / "main" / "assets" / "crowd_forecaster.json"))
    ap.add_argument("--reports", default=str(ROOT / "reports"))
    args = ap.parse_args()

    files = sorted(Path(args.data).glob("*.csv"))
    if not files:
        raise SystemExit("Tidak ada data. Jalankan dulu: python ml/generate_hourly.py")
    df = pd.concat([pd.read_csv(f) for f in files], ignore_index=True)
    source = "synthetic" if all(f.name.startswith("synthetic") for f in files) else (
        "real" if not any(f.name.startswith("synthetic") for f in files) else "mixed")

    last_week = df["week"].max()
    train = df[df["week"] <= last_week - args.test_weeks].copy()
    test = df[df["week"] > last_week - args.test_weeks].copy()

    rf_params = dict(n_estimators=30, max_depth=9, min_samples_leaf=4, random_state=42, n_jobs=-1)
    rf = RandomForestRegressor(oob_score=True, **rf_params).fit(features(train), train["score"])
    # phi dari selisih OUT-OF-BAG (bukan selisih data latih yang sudah dihafal model)
    train["resid"] = train["score"] - rf.oob_prediction_
    phi = estimate_phi(train, "resid")

    profile = train.groupby(["category", "hour"])["score"].mean()
    test["rf"] = rf.predict(features(test))
    test["profile"] = [profile[(c, h)] for c, h in zip(test["category"], test["hour"])]

    # Simulasi: pada setiap jam "sekarang" h0, tebak skor h0+1..h0+3 memakai skor yang teramati di h0.
    rows = []
    for _, g in test.groupby(["date", "placeId"]):
        g = g.set_index("hour").sort_index()
        for h0 in g.index:
            for k in HORIZONS:
                h = h0 + k
                if h not in g.index:
                    continue
                obs_now, actual = g.at[h0, "score"], g.at[h, "score"]
                rows.append(dict(
                    k=k, actual=actual,
                    profile=g.at[h, "profile"],
                    persist=obs_now,
                    rf=g.at[h, "rf"],
                    rf_corr=g.at[h, "rf"] + phi ** k * (obs_now - g.at[h0, "rf"]),
                ))
    ev = pd.DataFrame(rows)
    methods = {"profile": "Profil jam (cara lama)", "persist": "Skor tetap", "rf": "Random Forest",
               "rf_corr": "Random Forest + koreksi skor terkini"}
    mae = {m: float((ev[m] - ev["actual"]).abs().mean()) for m in methods}
    mae_k = {m: {k: float((g[m] - g["actual"]).abs().mean()) for k, g in ev.groupby("k")} for m in methods}
    day_mae = {
        "profile": float((test["profile"] - test["score"]).abs().mean()),
        "rf": float((test["rf"] - test["score"]).abs().mean()),
    }

    # Model final: latih ulang dengan SEMUA data.
    final = RandomForestRegressor(**rf_params).fit(features(df), df["score"])
    vec_rows = df.sample(n=25, random_state=3)
    test_vectors = [
        {"x": [float(v) for v in x], "y": round(float(y), 4)}
        for x, y in zip(features(vec_rows), final.predict(features(vec_rows)))
    ]
    model = {
        "version": 1,
        "type": "random_forest_regressor",
        "dataSource": source,
        "trainedAt": datetime.now().strftime("%Y-%m-%d %H:%M"),
        "features": FEATURES,
        "categories": CATEGORIES,
        "hours": [int(df["hour"].min()), int(df["hour"].max())],
        "phi": round(phi, 4),
        "metrics": {
            "mae": round(mae["rf_corr"], 2),
            "baselineMae": round(mae["profile"], 2),
            "maeNoCorrection": round(mae["rf"], 2),
            "persistenceMae": round(mae["persist"], 2),
            "testDays": int(test["date"].nunique()),
            "trainDays": int(train["date"].nunique()),
        },
        "trees": [export_tree(e) for e in final.estimators_],
        "testVectors": test_vectors,
    }
    out = Path(args.out)
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(json.dumps(model, separators=(",", ":")), encoding="utf-8")

    # ---------- Laporan + grafik contoh ----------
    rep = Path(args.reports)
    rep.mkdir(parents=True, exist_ok=True)
    ex_date = sorted(test["date"].unique())[2]
    fig, axes = plt.subplots(2, 2, figsize=(11, 6.5), sharex=True)
    for ax, (pid, _cat, *_rest) in zip(axes.flat, [("kantin-biologi", 0), ("perpustakaan", 0), ("lobby-tower2", 0), ("parkir-motor-elektro", 0)]):
        g = test[(test["date"] == ex_date) & (test["placeId"] == pid)].sort_values("hour")
        ax.plot(g["hour"], g["score"], "o-", color="black", label="Skor sebenarnya")
        ax.plot(g["hour"], g["profile"], "--", color="gray", label="Profil jam (cara lama)")
        ax.plot(g["hour"], g["rf"], "-", color="#4F46E5", label="Random Forest")
        ax.set_title(pid)
        ax.set_ylim(0, 100)
        ax.grid(alpha=0.3)
    axes[0, 0].legend(fontsize=8)
    dow = int(test[test["date"] == ex_date]["dayOfWeek"].iloc[0])
    fig.suptitle(f"Contoh prediksi pada hari uji {ex_date} ({DAY_NAMES[dow]}), data: {source}")
    fig.tight_layout()
    fig.savefig(rep / "forecast_example.png", dpi=140)

    warn = ("> **Perhatian:** model ini dilatih dengan DATA SINTETIS (dummy). Angka di bawah membuktikan pipeline "
            "bekerja, BUKAN akurasi di dunia nyata.\n\n" if source != "real" else "")
    lines = "\n".join(
        f"| {methods[m]} | {mae[m]:.1f} | " + " | ".join(f"{mae_k[m][k]:.1f}" for k in HORIZONS) + " |" for m in methods
    )
    size_kb = out.stat().st_size / 1024
    report = f"""# Laporan model prediksi keramaian per jam

{warn}- Dilatih: {model['trainedAt']} · sumber data: **{source}**
- Data latih: {model['metrics']['trainDays']} hari · data uji: {model['metrics']['testDays']} hari terakhir (tidak dilihat saat latihan)
- Random Forest {rf_params['n_estimators']} pohon, kedalaman maks {rf_params['max_depth']} · file model {size_kb:.0f} KB
- Koefisien koreksi skor terkini phi = **{phi:.2f}** (selisih jam ini terbawa {phi:.0%} ke jam berikutnya)

## Galat rata-rata (MAE, skala skor 0–100, makin kecil makin baik)
Tebakan 1–3 jam ke depan dari setiap jam pada hari uji.

| Metode | MAE rata-rata | +1 jam | +2 jam | +3 jam |
|---|---|---|---|---|
{lines}

Seharian penuh tanpa skor terkini: profil jam {day_mae['profile']:.1f} vs Random Forest {day_mae['rf']:.1f}.

**Kesimpulan:** Random Forest menangkap pola hari (Jumat siang, akhir pekan) yang tidak bisa ditangkap profil jam,
dan koreksi skor terkini membuat tebakan jam-jam terdekat mengikuti kondisi nyata hari itu.

![contoh prediksi](forecast_example.png)
"""
    (rep / "forecaster_report.md").write_text(report, encoding="utf-8")

    print(f"Data: {source} · latih {model['metrics']['trainDays']} hari, uji {model['metrics']['testDays']} hari · phi={phi:.3f}")
    for m in methods:
        print(f"  MAE {methods[m]:<40} {mae[m]:.2f}")
    print(f"Model -> {out} ({size_kb:.0f} KB)")


if __name__ == "__main__":
    main()
