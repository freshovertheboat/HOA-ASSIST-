package com.hoa.catassistant.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path

@Composable
fun PolyCatLogoCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        fun poly(color: Color, vararg pts: Pair<Float, Float>) {
            val path = Path().apply {
                moveTo(pts[0].first * w, pts[0].second * h)
                for (i in 1 until pts.size) {
                    lineTo(pts[i].first * w, pts[i].second * h)
                }
                close()
            }
            drawPath(path, color)
        }

        poly(Color(0xFF2E2E36), 0.16f to 0.44f, 0.24f to 0.10f, 0.42f to 0.32f)
        poly(Color(0xFF141418), 0.24f to 0.10f, 0.30f to 0.38f, 0.42f to 0.32f)
        poly(Color(0xFF2E2E36), 0.84f to 0.44f, 0.76f to 0.10f, 0.58f to 0.32f)
        poly(Color(0xFF0A0A0C), 0.76f to 0.10f, 0.70f to 0.38f, 0.58f to 0.32f)

        poly(Color(0xFFF59E0B), 0.25f to 0.19f, 0.30f to 0.34f, 0.38f to 0.30f)
        poly(Color(0xFFD97706), 0.75f to 0.19f, 0.70f to 0.34f, 0.62f to 0.30f)

        poly(Color(0xFF3F3F4A), 0.42f to 0.32f, 0.58f to 0.32f, 0.50f to 0.52f)
        poly(Color(0xFF25252C), 0.16f to 0.44f, 0.42f to 0.32f, 0.50f to 0.52f)
        poly(Color(0xFF1B1B21), 0.84f to 0.44f, 0.58f to 0.32f, 0.50f to 0.52f)
        poly(Color(0xFF141418), 0.16f to 0.44f, 0.50f to 0.52f, 0.28f to 0.74f)
        poly(Color(0xFF0D0D10), 0.84f to 0.44f, 0.50f to 0.52f, 0.72f to 0.74f)

        poly(Color(0xFF2B2B33), 0.28f to 0.74f, 0.50f to 0.52f, 0.50f to 0.86f)
        poly(Color(0xFF18181D), 0.72f to 0.74f, 0.50f to 0.52f, 0.50f to 0.86f)

        poly(Color(0xFFFBBF24), 0.29f to 0.52f, 0.42f to 0.55f, 0.36f to 0.62f)
        poly(Color(0xFFFBBF24), 0.71f to 0.52f, 0.58f to 0.55f, 0.64f to 0.62f)
        poly(Color(0xFFF59E0B), 0.45f to 0.68f, 0.55f to 0.68f, 0.50f to 0.74f)
    }
}
