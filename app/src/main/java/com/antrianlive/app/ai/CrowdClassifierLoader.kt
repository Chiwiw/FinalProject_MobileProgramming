package com.antrianlive.app.ai

import android.content.Context
import android.util.Log
import com.antrianlive.app.domain.CrowdLevel
import com.antrianlive.app.domain.ModelInfo
import com.antrianlive.app.domain.PredictionSource
import org.json.JSONArray
import org.json.JSONObject

/**
 * Memuat model dari assets/crowd_classifier.json lalu MENGUJI DIRI dengan vektor uji dari Python.
 * Jika file rusak atau hasil Kotlin berbeda dari Python, aplikasi tetap jalan memakai aturan cadangan.
 */
object CrowdClassifierLoader {
    private const val TAG = "CrowdClassifier"
    private const val ASSET = "crowd_classifier.json"
    private const val TOLERANCE = 1e-4

    fun load(context: Context): CrowdClassifier = runCatching {
        val json = JSONObject(context.assets.open(ASSET).bufferedReader().use { it.readText() })
        val metrics = json.optJSONObject("metrics")
        val classes = json.getJSONArray("classes").strings().map { CrowdLevel.valueOf(it) }
        val scoreJson = json.getJSONObject("classScore")
        val model = LogisticCrowdClassifier(
            classes = classes,
            mean = json.getJSONArray("mean").doubles(),
            scale = json.getJSONArray("scale").doubles(),
            coef = json.getJSONArray("coef").let { a -> Array(a.length()) { a.getJSONArray(it).doubles() } },
            intercept = json.getJSONArray("intercept").doubles(),
            classScore = classes.associateWith { scoreJson.optInt(it.name, 50) },
            info = ModelInfo(
                source = PredictionSource.MODEL,
                name = "Regresi logistik",
                dataSource = json.optString("dataSource").ifBlank { null },
                accuracy = metrics?.optDouble("accuracy")?.toFloat(),
                baselineAccuracy = metrics?.optDouble("baselineAccuracy")?.toFloat(),
                testWindows = metrics?.optInt("testWindows"),
                trainedAt = json.optString("trainedAt").ifBlank { null },
            ),
        )
        val vectors = json.optJSONArray("testVectors")?.let { a ->
            (0 until a.length()).map { i ->
                val v = a.getJSONObject(i)
                v.getJSONArray("x").doubles() to v.getJSONArray("p").doubles()
            }
        }.orEmpty()
        val err = model.maxSelfTestError(vectors)
        check(err <= TOLERANCE) { "Self-test gagal: selisih $err" }
        Log.i(TAG, "Model dimuat, self-test OK (${vectors.size} vektor, selisih maks $err)")
        model
    }.getOrElse { e ->
        Log.e(TAG, "Model gagal dimuat, memakai aturan cadangan", e)
        RuleCrowdClassifier()
    }

    private fun JSONArray.doubles() = DoubleArray(length()) { getDouble(it) }
    private fun JSONArray.strings() = List(length()) { getString(it) }
}
