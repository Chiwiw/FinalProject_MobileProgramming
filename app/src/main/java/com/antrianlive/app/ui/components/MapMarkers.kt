package com.antrianlive.app.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import kotlin.math.roundToInt

/** Filter tile untuk dark mode: warna dibalik dan sedikit diredupkan supaya tidak menyilaukan. */
val DarkTileFilter: ColorFilter = ColorMatrixColorFilter(
    floatArrayOf(
        -0.9f, 0f, 0f, 0f, 230f,
        0f, -0.9f, 0f, 0f, 230f,
        0f, 0f, -0.9f, 0f, 235f,
        0f, 0f, 0f, 1f, 0f,
    ),
)

/**
 * Ikon marker peta: lingkaran warna level keramaian dengan tepi kontras.
 * Warna dikirim dari pemanggil (token tema / CrowdLevel.color()), bukan di-hardcode di sini.
 */
fun crowdMarkerDrawable(
    context: Context,
    fillArgb: Int,
    strokeArgb: Int,
    sizeDp: Int = 28,
): Drawable {
    val density = context.resources.displayMetrics.density
    val size = (sizeDp * density).roundToInt()
    val stroke = 3f * density
    val radius = size / 2f
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    paint.color = strokeArgb
    canvas.drawCircle(radius, radius, radius, paint)
    paint.color = fillArgb
    canvas.drawCircle(radius, radius, radius - stroke, paint)
    return BitmapDrawable(context.resources, bitmap)
}
