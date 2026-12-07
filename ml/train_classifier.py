"""Melatih model klasifikasi keramaian (Sepi / Sedang / Ramai) dari jendela fitur sensor.

Alur:
1. Baca semua CSV di ml/data/ (dummy sintetis dan/atau CSV asli dari tombol "Bagikan CSV" di aplikasi).
2. Buang jendela anomali (aturan sama dengan AnomalyFilter.kt).
3. Bagi data per SESI rekaman (bukan per baris) agar tidak bocor: 75% latih, 25% uji.
4. Bandingkan: baseline aturan lama (CrowdScoring), pohon keputusan, regresi logistik.
5. Model terpilih (regresi logistik, karena memberi probabilitas = tingkat keyakinan dan mudah dijelaskan)
   dilatih ulang dengan semua data lalu diekspor ke JSON untuk dijalankan di HP dengan Kotlin murni.

Jalankan:  python ml/train_classifier.py
Hasil:     app/src/main/assets/crowd_classifier.json, ml/reports/classifier_report.md, ml/reports/confusion_matrix.png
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
from sklearn.linear_model import LogisticRegression
from sklearn.metrics import accuracy_score, classification_report, confusion_matrix
from sklearn.model_selection import GroupKFold, GroupShuffleSplit
from sklearn.pipeline import make_pipeline
from sklearn.preprocessing import StandardScaler
from sklearn.tree import DecisionTreeClassifier

from common import (CLASSES, CLASS_LABEL_ID, MODEL_FEATURES, RAW_FEATURES, anomaly_reasons, feature_matrix,
                    rule_baseline)

ROOT = Path(__file__).resolve().parent
REPO = ROOT.parent


def load(data_dir: Path) -> tuple[pd.DataFrame, str]:
    frames, kinds = [], set()
    for f in sorted(data_dir.glob("*.csv")):
        df = pd.read_csv(f)
        synthetic = f.name.startswith("synthetic")
        kinds.add("synthetic" if synthetic else "real")
        if "session" not in df.columns:
            # CSV dari aplikasi: satu sesi = baris berurutan dengan label sama dan jeda < 60 detik.
            df = df.sort_values("ts")
            new = (df["label"] != df["label"].shift()) | (df["ts"].diff() > 60_000)
            df["session"] = new.cumsum()
        df["session"] = f.stem + ":" + df["session"].astype(str)
        df["source"] = "synthetic" if synthetic else "real"
        frames.append(df)
    if not frames:
        raise SystemExit(f"Tidak ada CSV di {data_dir}. Jalankan dulu: python ml/generate_synthetic.py")
    source = "mixed" if len(kinds) > 1 else kinds.pop()
    return pd.concat(frames, ignore_index=True), source


def plot_confusion(ax, cm, title):
    ax.imshow(cm, cmap="Blues")
    labels = [CLASS_LABEL_ID[c] for c in CLASSES]
    ax.set_xticks(range(3), labels)
    ax.set_yticks(range(3), labels)
    ax.set_xlabel("Prediksi")
    ax.set_ylabel("Label asli")
    ax.set_title(title)
    for i in range(3):
        for j in range(3):
            ax.text(j, i, int(cm[i, j]), ha="center", va="center",
                    color="white" if cm[i, j] > cm.max() / 2 else "black", fontsize=12)


def md_confusion(cm) -> str:
    labels = [CLASS_LABEL_ID[c] for c in CLASSES]
    lines = ["| asli \\ prediksi | " + " | ".join(labels) + " |", "|---|" + "---|" * 3]
    for i, l in enumerate(labels):
        lines.append(f"| **{l}** | " + " | ".join(str(int(v)) for v in cm[i]) + " |")
    return "\n".join(lines)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--data", default=str(ROOT / "data"))
    ap.add_argument("--out", default=str(REPO / "app" / "src" / "main" / "assets" / "crowd_classifier.json"))
    ap.add_argument("--reports", default=str(ROOT / "reports"))
    args = ap.parse_args()

    df, source = load(Path(args.data))
    df = df[df["label"].isin(CLASSES)].reset_index(drop=True)
    total = len(df)
    df["reasons"] = df.apply(anomaly_reasons, axis=1)
    rejected = df[df["reasons"].map(len) > 0]
    reason_counts = pd.Series([r for rs in rejected["reasons"] for r in rs]).value_counts().to_dict()
    df = df[df["reasons"].map(len) == 0].reset_index(drop=True)

    X = feature_matrix(df)
    y = df["label"].map(CLASSES.index).to_numpy()
    groups = df["session"].to_numpy()

    split = GroupShuffleSplit(n_splits=1, test_size=0.25, random_state=42)
    tr, te = next(split.split(X, y, groups))

    logreg = make_pipeline(StandardScaler(), LogisticRegression(C=1.0, max_iter=2000))
    tree = DecisionTreeClassifier(max_depth=4, min_samples_leaf=8, random_state=42)
    logreg.fit(X[tr], y[tr])
    tree.fit(X[tr], y[tr])

    pred_lr = logreg.predict(X[te])
    pred_tree = tree.predict(X[te])
    pred_rule = df.iloc[te].apply(rule_baseline, axis=1).map(CLASSES.index).to_numpy()
    acc = {
        "logreg": accuracy_score(y[te], pred_lr),
        "tree": accuracy_score(y[te], pred_tree),
        "rule": accuracy_score(y[te], pred_rule),
    }
    n_groups = len(np.unique(groups))
    cv = []
    for a, b in GroupKFold(n_splits=min(5, n_groups)).split(X, y, groups):
        m = make_pipeline(StandardScaler(), LogisticRegression(C=1.0, max_iter=2000)).fit(X[a], y[a])
        cv.append(accuracy_score(y[b], m.predict(X[b])))
    cm_lr = confusion_matrix(y[te], pred_lr, labels=[0, 1, 2])
    cm_rule = confusion_matrix(y[te], pred_rule, labels=[0, 1, 2])

    # Model final: dilatih ulang dengan semua data bersih.
    final = make_pipeline(StandardScaler(), LogisticRegression(C=1.0, max_iter=2000)).fit(X, y)
    scaler, lr = final.named_steps["standardscaler"], final.named_steps["logisticregression"]

    # Vektor uji: input mentah + probabilitas yang diharapkan, diverifikasi Kotlin saat model dimuat.
    vec_rows = df.sample(n=min(20, len(df)), random_state=7)
    vec_probs = final.predict_proba(feature_matrix(vec_rows))
    test_vectors = [
        {"x": [round(float(r[f]), 5) for f in RAW_FEATURES], "p": [round(float(v), 8) for v in p]}
        for (_, r), p in zip(vec_rows.iterrows(), vec_probs)
    ]

    model = {
        "version": 1,
        "type": "logistic_regression",
        "dataSource": source,
        "trainedAt": datetime.now().strftime("%Y-%m-%d %H:%M"),
        "classes": CLASSES,
        "rawFeatures": RAW_FEATURES,
        "features": MODEL_FEATURES,
        "mean": [round(float(v), 8) for v in scaler.mean_],
        "scale": [round(float(v), 8) for v in scaler.scale_],
        "coef": [[round(float(v), 8) for v in row] for row in lr.coef_],
        "intercept": [round(float(v), 8) for v in lr.intercept_],
        "classScore": {"QUIET": 15, "MODERATE": 50, "BUSY": 85},
        "metrics": {
            "accuracy": round(acc["logreg"], 4),
            "baselineAccuracy": round(acc["rule"], 4),
            "treeAccuracy": round(acc["tree"], 4),
            "cvAccuracy": round(float(np.mean(cv)), 4),
            "trainWindows": int(len(tr)),
            "testWindows": int(len(te)),
            "rejectedWindows": int(len(rejected)),
        },
        "testVectors": test_vectors,
    }
    out = Path(args.out)
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(json.dumps(model, indent=1), encoding="utf-8")

    # ---------- Laporan ----------
    rep = Path(args.reports)
    rep.mkdir(parents=True, exist_ok=True)
    fig, axes = plt.subplots(1, 2, figsize=(10, 4.2))
    plot_confusion(axes[0], cm_lr, f"Model AI (regresi logistik) â€” {acc['logreg']:.0%}")
    plot_confusion(axes[1], cm_rule, f"Aturan lama (CrowdScoring) â€” {acc['rule']:.0%}")
    fig.suptitle(f"Confusion matrix data uji ({len(te)} jendela, data: {source})")
    fig.tight_layout()
    fig.savefig(rep / "confusion_matrix.png", dpi=150)

    names = [CLASS_LABEL_ID[c] for c in CLASSES]
    coef_lines = "\n".join(
        f"| {CLASS_LABEL_ID[c]} | " + " | ".join(f"{v:+.2f}" for v in lr.coef_[i]) + " |" for i, c in enumerate(CLASSES)
    )
    warn = ("> **Perhatian:** model ini dilatih dengan DATA SINTETIS (dummy). Angka di bawah hanya membuktikan "
            "pipeline bekerja, BUKAN akurasi di dunia nyata. Latih ulang setelah data asli dari HP tersedia.\n\n"
            if source != "real" else "")
    report = f"""# Laporan model klasifikasi keramaian

{warn}- Dilatih: {model['trainedAt']} Â· sumber data: **{source}**
- Total jendela: {total} Â· ditolak filter anomali: {len(rejected)} ({reason_counts})
- Pembagian per sesi rekaman: latih {len(tr)} jendela, uji {len(te)} jendela ({n_groups} sesi)

## Akurasi pada data uji
| Metode | Akurasi |
|---|---|
| Aturan lama (`CrowdScoring`, bobot tebakan) | {acc['rule']:.1%} |
| Pohon keputusan (kedalaman 4) | {acc['tree']:.1%} |
| **Regresi logistik (dipakai di aplikasi)** | **{acc['logreg']:.1%}** |
| Regresi logistik, validasi silang 5-fold per sesi | {np.mean(cv):.1%} Â± {np.std(cv):.1%} |

## Confusion matrix â€” regresi logistik
{md_confusion(cm_lr)}

## Confusion matrix â€” aturan lama
{md_confusion(cm_rule)}

![confusion matrix](confusion_matrix.png)

## Detail per kelas (regresi logistik)
```
{classification_report(y[te], pred_lr, labels=[0, 1, 2], target_names=names, digits=3, zero_division=0)}
```

## Bobot model (fitur sudah distandardisasi)
| Kelas | {' | '.join(MODEL_FEATURES)} |
|---|{'---|' * len(MODEL_FEATURES)}
{coef_lines}

Bobot positif besar = fitur itu mendorong prediksi ke kelas tersebut. Aplikasi memakai bobot ini untuk
menampilkan alasan prediksi (mis. "bising, rata-rata 66 dB").
"""
    (rep / "classifier_report.md").write_text(report, encoding="utf-8")

    print(f"Data: {source}, {total} jendela, ditolak {len(rejected)}")
    print(f"Akurasi uji  -> aturan {acc['rule']:.3f} | pohon {acc['tree']:.3f} | logreg {acc['logreg']:.3f} | CV {np.mean(cv):.3f}")
    print(f"Model -> {out}")
    print(f"Laporan -> {rep / 'classifier_report.md'}")


if __name__ == "__main__":
    main()
