package com.antrianlive.app.ai

import android.content.Context
import android.util.Log
import com.antrianlive.app.domain.ModelInfo
import com.antrianlive.app.domain.PredictionSource
import org.json.JSONArray
import org.json.JSONObject

/**
 * Memuat model prediksi per jam dari assets/crowd_forecaster.json dan MENGUJI DIRI dengan vektor uji Python.
 * Gagal dimuat / hasil berbeda -> pakai profil contoh agar aplikasi tetap stabil saat demo.
 */
object CrowdForecasterLoader {
    private const val TAG = "CrowdForecaster"
    private const val ASSET = "crowd_forecaster.json"
    private const val TOLERANCE = 1e-2

    fun load(context: Context): CrowdForecaster = runCatching {
        val json = JSONObject(context.assets.open(ASSET).bufferedReader().use { it.readText() })
        val metrics = json.optJSONObject("metrics")
        val hours = json.getJSONArray("hours").let { it.getInt(0)..it.getInt(1) }
        val trees = json.getJSONArray("trees").let { arr ->
            List(arr.length()) { i ->
                val t = arr.getJSONObject(i)
                RegressionTree(
                    left = t.getJSONArray("left").ints(),
                    right = t.getJSONArray("right").ints(),
                    feature = t.getJSONArray("feature").ints(),
                    threshold = t.getJSONArray("threshold").doubles(),
                    value = t.getJSONArray("value").doubles(),
                )
            }
        }
        val model = ForestForecaster(
            trees = trees,
            phi = json.getDouble("phi"),
            categories = json.getJSONArray("categories").let { a -> List(a.length()) { a.getString(it) } },
            hours = hours,
            info = ModelInfo(
                source = PredictionSource.MODEL,
                name = "Random Forest",
                dataSource = json.optString("dataSource").ifBlank { null },
                trainedAt = json.optString("trainedAt").ifBlank { null },
                mae = metrics?.optDouble("mae")?.toFloat(),
                baselineMae = metrics?.optDouble("baselineMae")?.toFloat(),
            ),
        )
        val vectors = json.optJSONArray("testVectors")?.let { a ->
            List(a.length()) { i -> a.getJSONObject(i).let { it.getJSONArray("x").doubles() to it.getDouble("y") } }
        }.orEmpty()
        val err = model.maxSelfTestError(vectors)
        check(err <= TOLERANCE) { "Self-test gagal: selisih $err" }
        Log.i(TAG, "Model dimuat (${trees.size} pohon), self-test OK (${vectors.size} vektor, selisih maks $err)")
        model
    }.getOrElse { e ->
        Log.e(TAG, "Model gagal dimuat, memakai profil contoh", e)
        ProfileForecaster()
    }

    private fun JSONArray.ints() = IntArray(length()) { getInt(it) }
    private fun JSONArray.doubles() = DoubleArray(length()) { getDouble(it) }
}
