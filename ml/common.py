"""Aturan bersama untuk pipeline ML ANTRIAN-LIVE.

Fungsi di sini adalah CERMIN dari kode Kotlin di aplikasi:
- anomaly_reasons()   <-> app/.../ai/AnomalyFilter.kt
- rule_baseline()     <-> app/.../domain/CrowdScoring.kt
- feature_matrix()    <-> app/.../ai/CrowdClassifier.kt (transformasi fitur)
Jika salah satu diubah, ubah pasangannya juga.
"""
import numpy as np
import pandas as pd

CLASSES = ["QUIET", "MODERATE", "BUSY"]
CLASS_LABEL_ID = {"QUIET": "Sepi", "MODERATE": "Sedang", "BUSY": "Ramai"}
RAW_FEATURES = ["dbMean", "dbStd", "dbMax", "dbP90", "accelVar"]
MODEL_FEATURES = ["dbMean", "dbStd", "dbMax", "dbP90", "accelVarLog"]

# Ambang filter anomali (sama dengan AnomalyFilter.kt)
MIN_DB = 20.0
MAX_DB = 110.0
MAX_GPS_ACCURACY_M = 50.0
SPIKE_DB = 20.0          # dbMax - dbP90 saat diam -> lonjakan sesaat
POCKET_MAX_DB = 30.0     # berjalan + suara sangat redup & datar -> HP di saku/tas
POCKET_MAX_STD = 1.0


def anomaly_reasons(row) -> list:
    """Alasan sebuah jendela ditolak (kosong = diterima).
    Aturan pencilan per tempat hanya ada di aplikasi karena butuh riwayat sampel live."""
    reasons = []
    if row["dbMean"] < MIN_DB or row["dbMax"] > MAX_DB:
        reasons.append("db_out_of_range")
    acc = row.get("gpsAccuracyM")
    if acc is not None and not pd.isna(acc) and float(acc) > MAX_GPS_ACCURACY_M:
        reasons.append("gps_inaccurate")
    if row["activity"] == "STILL" and (row["dbMax"] - row["dbP90"]) > SPIKE_DB:
        reasons.append("short_spike")
    if row["activity"] == "WALKING" and row["dbMean"] < POCKET_MAX_DB and row["dbStd"] < POCKET_MAX_STD:
        reasons.append("in_pocket")
    return reasons


def rule_baseline(row) -> str:
    """Skor aturan lama (CrowdScoring.kt) -> level. Dipakai sebagai pembanding model."""
    quiet_db, loud_db = 35.0, 75.0
    noise = min(max((row["dbMean"] - quiet_db) / (loud_db - quiet_db), 0.0), 1.0)
    activity = {"STILL": 0.3, "WALKING": 0.6, "QUEUEING": 1.0}.get(row["activity"], 0.5)
    score = round((0.65 * noise + 0.35 * activity) * 100)
    if score < 35:
        return "QUIET"
    if score < 70:
        return "MODERATE"
    return "BUSY"


def feature_matrix(df: pd.DataFrame) -> np.ndarray:
    """accelVar sangat miring (0.001 .. 10), jadi dipakai log1p-nya."""
    out = df[["dbMean", "dbStd", "dbMax", "dbP90"]].copy()
    out["accelVarLog"] = np.log1p(df["accelVar"].clip(lower=0))
    return out[MODEL_FEATURES].to_numpy(dtype=float)
